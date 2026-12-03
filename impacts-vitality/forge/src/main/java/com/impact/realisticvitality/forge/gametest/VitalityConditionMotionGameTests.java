package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.ResourceIds;
import com.impact.lib.gametest.MockPlayers;
import com.impact.lib.hold.HoldMotion;
import com.impact.lib.hold.WorkMotions;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.link.TemperatureLink;
import com.impact.realisticvitality.player.ConditionMotions;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.ContainerContents;
import com.impact.realisticvitality.thirst.HydrationPacks;
import com.impact.realisticvitality.thirst.WaterContainer;
import com.impact.realisticvitality.thirst.WaterPurity;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Optional;
import java.util.function.Consumer;

/** What Vitality tells Lib to show: a hydration-pack sip, and shivering or wiping the brow from Cold Sweat's body temperature. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityConditionMotionGameTests {
    private static final String LIB_NAMESPACE = VitalitySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = VitalitySkeletonGameTests.EMPTY_TEMPLATE;
    /** Crafting's own source. A craft has to keep showing while Vitality reports how the player feels. */
    private static final ResourceLocation CRAFTING_SOURCE = ResourceIds.of("impactscrafting", "crafting");
    private static final int PACK_DRINKS = 24;

    private VitalityConditionMotionGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void freezingBodyShivers(GameTestHelper helper) {
        withPlayer(helper, player -> {
            report(player, TemperatureLink.BodyStrain.COLD);
            assertShown(helper, player, HoldMotion.SHIVER, "A freezing player shivers");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void overheatingBodyWipesTheBrow(GameTestHelper helper) {
        withPlayer(helper, player -> {
            report(player, TemperatureLink.BodyStrain.HOT);
            assertShown(helper, player, HoldMotion.WIPE_BROW, "An overheating player wipes their brow");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void browWipeIsOneStrokeWithACooldown(GameTestHelper helper) {
        withPlayer(helper, player -> {
            long start = 1000;
            int strokeTicks = HoldMotion.WIPE_BROW.strokeTicks;
            int cooldownTicks = VitalityServerConfig.get().gestures.wipeBrowCooldownTicks.get();
            report(player, TemperatureLink.BodyStrain.HOT, start);
            assertShown(helper, player, HoldMotion.WIPE_BROW, "Becoming hot wipes the brow");
            report(player, TemperatureLink.BodyStrain.HOT, start + strokeTicks);
            helper.assertTrue(WorkMotions.shownMotion(player).isEmpty(), "Staying hot doesn't wipe again after the stroke");
            report(player, TemperatureLink.BodyStrain.NONE, start + strokeTicks + 1);
            report(player, TemperatureLink.BodyStrain.HOT, start + strokeTicks + 2);
            helper.assertTrue(WorkMotions.shownMotion(player).isEmpty(), "Becoming hot again within the cooldown doesn't wipe");
            report(player, TemperatureLink.BodyStrain.NONE, start + cooldownTicks);
            report(player, TemperatureLink.BodyStrain.HOT, start + cooldownTicks + 1);
            assertShown(helper, player, HoldMotion.WIPE_BROW, "Becoming hot after the cooldown wipes again");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void comfortableBodyShowsNothing(GameTestHelper helper) {
        withPlayer(helper, player -> {
            report(player, TemperatureLink.BodyStrain.NONE);
            helper.assertTrue(WorkMotions.shownMotion(player).isEmpty(), "A comfortable player shows no condition motion");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void hydrationPackSipShowsUntilTheCooldownEnds(GameTestHelper helper) {
        withPlayer(helper, player -> {
            fillWornPack(player);
            helper.assertTrue(HydrationPacks.sipWorn(player), "The worn pack can be sipped");
            report(player, TemperatureLink.BodyStrain.NONE);
            assertShown(helper, player, HoldMotion.SIP, "The sip shows while the pack is on cooldown");
            player.getCooldowns().removeCooldown(VitalityItems.container(WaterContainer.HYDRATION_PACK));
            report(player, TemperatureLink.BodyStrain.NONE);
            helper.assertTrue(WorkMotions.shownMotion(player).isEmpty(), "The sip stops when the cooldown ends");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void sipOutranksAShiver(GameTestHelper helper) {
        withPlayer(helper, player -> {
            fillWornPack(player);
            helper.assertTrue(HydrationPacks.sipWorn(player), "The worn pack can be sipped");
            report(player, TemperatureLink.BodyStrain.COLD);
            assertShown(helper, player, HoldMotion.SIP, "A sip outranks a shiver");
            player.getCooldowns().removeCooldown(VitalityItems.container(WaterContainer.HYDRATION_PACK));
            report(player, TemperatureLink.BodyStrain.COLD);
            assertShown(helper, player, HoldMotion.SHIVER, "The shiver is still there once the sip ends");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void exemptPlayersShowNothing(GameTestHelper helper) {
        withPlayer(helper, player -> {
            report(player, TemperatureLink.BodyStrain.COLD);
            assertShown(helper, player, HoldMotion.SHIVER, "A survival player still shivers");
            player.setGameMode(GameType.SPECTATOR);
            report(player, TemperatureLink.BodyStrain.COLD);
            helper.assertTrue(WorkMotions.shownMotion(player).isEmpty(), "A spectator shows nothing");
            player.setGameMode(GameType.CREATIVE);
            report(player, TemperatureLink.BodyStrain.HOT);
            helper.assertTrue(WorkMotions.shownMotion(player).isEmpty(), "A creative player shows nothing while exempt");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void craftingOutranksHowThePlayerFeels(GameTestHelper helper) {
        withPlayer(helper, player -> {
            WorkMotions.show(player, CRAFTING_SOURCE, Optional.of(HoldMotion.CRAFT));
            report(player, TemperatureLink.BodyStrain.NONE);
            assertShown(helper, player, HoldMotion.CRAFT, "A craft keeps showing on a comfortable player");
            report(player, TemperatureLink.BodyStrain.COLD);
            assertShown(helper, player, HoldMotion.CRAFT, "A craft outranks a shiver");
            WorkMotions.show(player, CRAFTING_SOURCE, Optional.empty());
            report(player, TemperatureLink.BodyStrain.COLD);
            assertShown(helper, player, HoldMotion.SHIVER, "The shiver shows once the craft ends");
        });
    }

    private static void report(ServerPlayer player, TemperatureLink.BodyStrain bodyStrain) {
        ConditionMotions.update(player, fixedStrain(bodyStrain));
    }

    private static void report(ServerPlayer player, TemperatureLink.BodyStrain bodyStrain, long gameTime) {
        ConditionMotions.update(player, fixedStrain(bodyStrain), gameTime);
    }

    private static TemperatureLink fixedStrain(TemperatureLink.BodyStrain bodyStrain) {
        return player -> bodyStrain;
    }

    private static void fillWornPack(ServerPlayer player) {
        ItemStack pack = new ItemStack(VitalityItems.container(WaterContainer.HYDRATION_PACK));
        ContainerContents.water(PACK_DRINKS, WaterPurity.PURIFIED).writeTo(pack);
        player.setItemSlot(EquipmentSlot.CHEST, pack);
    }

    private static void assertShown(GameTestHelper helper, ServerPlayer player, HoldMotion motion, String message) {
        helper.assertTrue(WorkMotions.shownMotion(player).orElse(null) == motion, message);
    }

    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> test) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        player.setGameMode(GameType.SURVIVAL);
        try {
            test.accept(player);
        } finally {
            WorkMotions.forget(player);
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }
}
