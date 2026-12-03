package com.impact.lib.forge.gametest;

import com.impact.lib.ImpactsLib;
import com.impact.lib.config.LibServerConfig;
import com.impact.lib.forge.compat.curios.CuriosGloveSlot;
import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.lib.gloves.Gloves;
import com.impact.lib.temperature.ItemTemperatures;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Optional;
import java.util.function.Consumer;

/** Gloves: bare-handed wood leaves splinters (once another Impact mod is installed), and worn gloves take them instead. */
@GameTestHolder(ImpactsLib.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LibGloveGameTests {
    private static final String EMPTY_TEMPLATE = "empty";
    private static final int WOOD_BLOCKS_PER_SPLINTER = 4;
    private static final int FIRST_SLOT = 0;
    private static final double HOT_FAHRENHEIT = 300.0;

    private LibGloveGameTests() {
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void bareHandedWoodLeavesSplinters(GameTestHelper helper) {
        withPlayer(helper, player -> {
            float healthBefore = player.getHealth();
            breakLogs(player, WOOD_BLOCKS_PER_SPLINTER - 1);
            helper.assertTrue(player.getHealth() == healthBefore, "A few logs are fine");
            breakLogs(player, 1);
            boolean isHurting = !ImpactsLib.registeredImpactMods().isEmpty();
            float expected = isHurting ? healthBefore - 1.0F : healthBefore;
            helper.assertTrue(player.getHealth() == expected, (isHurting ? "Every 4th log leaves a splinter" : "Lib alone adds no gameplay") + ": " + player.getHealth());
        });
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void wornGlovesSpareTheHandsSometimes(GameTestHelper helper) {
        withPlayer(helper, player -> ConfigOverrides.withValue(LibServerConfig.get().gloves.glovedHurtChance, 0.0, () -> {
            ItemStack gloves = new ItemStack(Gloves.leatherGloves());
            CuriosApi.getCuriosInventory(player).resolve()
                    .flatMap(curios -> curios.getStacksHandler(CuriosGloveSlot.HANDS_SLOT_TYPE))
                    .ifPresent(handler -> handler.getStacks().setStackInSlot(FIRST_SLOT, gloves));
            helper.assertTrue(Gloves.wornGloves(player).is(Gloves.leatherGloves()), "Lib's data gives players Curios's hands slot for gloves");
            float healthBefore = player.getHealth();
            breakLogs(player, WOOD_BLOCKS_PER_SPLINTER);
            helper.assertTrue(player.getHealth() == healthBefore, "With no chance to hurt through them, gloves keep the hands whole");
            int expectedWear = ImpactsLib.registeredImpactMods().isEmpty() ? 0 : 1;
            helper.assertTrue(Gloves.wornGloves(player).getDamageValue() == expectedWear, "and lose a use for it");
        }));
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void aHotItemBurnsEitherHandUnlessTongsHoldIt(GameTestHelper helper) {
        ItemStack hot = new ItemStack(Items.STONE);
        ItemTemperatures.set(hot, HOT_FAHRENHEIT);
        helper.assertTrue(Gloves.burns(hot, true) && Gloves.burns(hot, false), "A hot item burns in either hand");
        helper.assertFalse(Gloves.burns(new ItemStack(Items.STONE), true), "A cool one doesn't");
        withPlayer(helper, player -> {
            player.tickCount = LibServerConfig.get().gloves.hotItemBurnIntervalTicks.get();
            float healthBefore = player.getHealth();
            player.setItemInHand(InteractionHand.MAIN_HAND, hot.copy());
            Gloves.onPlayerTick(player);
            boolean isHurting = !ImpactsLib.registeredImpactMods().isEmpty();
            helper.assertTrue((player.getHealth() < healthBefore) == isHurting,
                    (isHurting ? "A hot item in the bare main hand burns" : "Lib alone adds no gameplay") + ": " + player.getHealth());
            Optional<Item> tongs = ForgeRegistries.ITEMS.tags().getTag(Gloves.TONGS).stream().findFirst();
            tongs.ifPresent(tongItem -> {
                player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(tongItem));
                float healthWithTongs = player.getHealth();
                player.invulnerableTime = 0;
                Gloves.onPlayerTick(player);
                helper.assertTrue(player.getHealth() == healthWithTongs, "Tongs in the other hand hold it safely");
            });
        });
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void aHotItemBurnsAtFiresPace(GameTestHelper helper) {
        helper.assertTrue(LibServerConfig.get().gloves.hotItemBurnIntervalTicks.get() == 10, "Hot items burn every 10 ticks, like fire");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void theOffHandLetsGoOfAHotItem(GameTestHelper helper) {
        ItemStack hot = new ItemStack(Items.STONE);
        ItemTemperatures.set(hot, HOT_FAHRENHEIT);
        withPlayer(helper, player -> {
            player.setItemInHand(InteractionHand.OFF_HAND, hot.copy());
            Gloves.onPlayerTick(player);
            boolean isHurting = !ImpactsLib.registeredImpactMods().isEmpty();
            helper.assertTrue(player.getOffhandItem().isEmpty() == isHurting,
                    isHurting ? "A hot item leaves the off hand" : "Lib alone adds no gameplay");
            boolean isKept = player.getInventory().items.stream().anyMatch(stack -> stack.is(Items.STONE)) || !isHurting;
            helper.assertTrue(isKept, "and goes into the inventory");
        });
    }

    private static void breakLogs(ServerPlayer player, int count) {
        for (int log = 0; log < count; log++) {
            Gloves.onBlockBroken(player, Blocks.OAK_LOG.defaultBlockState());
        }
    }

    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> test) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        player.setGameMode(GameType.SURVIVAL);
        MockPlayers.endSpawnProtection(player);
        try {
            test.accept(player);
        } finally {
            Gloves.forget(player);
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }
}
