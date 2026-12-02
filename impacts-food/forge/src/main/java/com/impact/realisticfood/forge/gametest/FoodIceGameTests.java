package com.impact.realisticfood.forge.gametest;

import com.impact.lib.gametest.CraftingGrids;
import com.impact.lib.gametest.MockPlayers;
import com.impact.lib.temperature.ContainerTemperatures;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.lib.temperature.Surroundings;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.ice.IceBowl;
import com.impact.realisticfood.ice.IceMelting;
import com.impact.realisticfood.ice.WaterBowls;
import com.impact.realisticfood.registry.FoodItems;
import com.impact.realisticfood.spoiling.Spoiling;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Optional;

/** Bowls of water freeze into ice cubes, ice melts by the warmth around it, and an ice cube chills food in a grid. */
@GameTestHolder(FoodMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoodIceGameTests {
    private static final double COLD_CHEST_FAHRENHEIT = 13.0;
    private static final double HOT_CHEST_FAHRENHEIT = 90.0;
    private static final String LIB_NAMESPACE = FoodSkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = FoodSkeletonGameTests.EMPTY_TEMPLATE;
    private static final double FREEZING = 10.0;
    private static final double MILD = 65.0;
    private static final long START = 40_000L;

    private FoodIceGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aBowlDippedInWaterFills(GameTestHelper helper) {
        BlockPos water = new BlockPos(1, 1, 1);
        helper.setBlock(water, Blocks.WATER);
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            player.setGameMode(GameType.SURVIVAL);
            BlockPos absolute = helper.absolutePos(water);
            player.moveTo(absolute.getX() + 0.5, absolute.getY() + 1.0, absolute.getZ() + 0.5, 0.0F, 90.0F);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(FoodItems.glassBowl(), 2));
            helper.assertTrue(WaterBowls.tryFillFromWorld(helper.getLevel(), player, InteractionHand.MAIN_HAND), "Looking down into water, the bowl fills");
            helper.assertTrue(player.getMainHandItem().getCount() == 1, "using one bowl");
            helper.assertTrue(player.getInventory().countItem(IceBowl.GLASS.waterBowl()) == 1, "for a Glass Bowl of Water");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
            helper.assertFalse(WaterBowls.tryFillFromWorld(helper.getLevel(), player, InteractionHand.MAIN_HAND), "Anything but a bowl passes");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void waterFreezesIntoIceCubes(GameTestHelper helper) {
        ItemStack waterBowl = new ItemStack(IceBowl.WOODEN.waterBowl(), 2);
        ItemStack kept = ItemTemperatures.passTime(waterBowl, MILD, 20L, 1.0, START);
        helper.assertTrue(kept.is(IceBowl.WOODEN.waterBowl()), "A bowl of water stays water where it's mild");
        ItemStack frozen = ItemTemperatures.passTime(waterBowl, FREEZING, 20L, 1.0, START);
        helper.assertTrue(frozen.is(IceBowl.WOODEN.iceBowl()) && frozen.getCount() == 2, "and freezes where it's Freezing");
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(IceBowl.WOODEN.iceBowl()));
            player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
            int cubes = FoodServerConfig.get().ice.cubesPerBowl.get();
            helper.assertTrue(player.getInventory().countItem(FoodItems.iceCubes()) == cubes, "A bowl of ice tips out " + cubes + " ice cubes");
            helper.assertTrue(player.getInventory().countItem(Items.BOWL) == 1, "and gives the bowl back");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void iceMeltsByTheWarmthAroundIt(GameTestHelper helper) {
        long meltTicks = FoodServerConfig.get().ice.meltTicks.get();
        IceMelting melting = new IceMelting();
        ItemStack cubes = melting.aged(new ItemStack(FoodItems.iceCubes(), 4), MILD, 20L, START, 0.0);
        ItemStack frozen = melting.aged(cubes.copy(), FREEZING, meltTicks * 3, START + meltTicks * 3, 0.0);
        helper.assertTrue(frozen.is(FoodItems.iceCubes()), "Ice cubes don't melt where it's Freezing");
        ItemStack melted = melting.aged(cubes.copy(), MILD, meltTicks + 1000, START + meltTicks + 1000, 0.0);
        helper.assertTrue(melted.isEmpty(), "but melt away where it's mild");
        ItemStack iceBowl = melting.aged(new ItemStack(IceBowl.GLASS.iceBowl()), MILD, 20L, START, 0.0);
        ItemStack thawed = melting.aged(iceBowl, MILD, meltTicks + 1000, START + meltTicks + 1000, 0.0);
        helper.assertTrue(thawed.is(IceBowl.GLASS.waterBowl()), "A bowl of ice melts back into a bowl of water");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void iceCubesKeepAChestColdWhileTheyMelt(GameTestHelper helper) {
        BlockPos chestPosition = new BlockPos(1, 1, 1);
        helper.setBlock(chestPosition, Blocks.CHEST);
        BlockPos absolute = helper.absolutePos(chestPosition);
        ChestBlockEntity chest = (ChestBlockEntity) helper.getLevel().getBlockEntity(absolute);
        chest.setItem(0, new ItemStack(FoodItems.iceCubes(), 4));
        ContainerTemperatures temperatures = ContainerTemperatures.of(helper.getLevel());
        temperatures.forget(absolute);
        long now = helper.getLevel().getGameTime();
        temperatures.catchUpTo(helper.getLevel(), absolute, chest, now);
        temperatures.catchUpTo(helper.getLevel(), absolute, chest, now + 20);
        helper.assertTrue(ContainerTemperatures.temperatureOf(helper.getLevel(), absolute, chest) < 32.0, "Ice cubes keep the chest Freezing");
        helper.assertTrue(IceMelting.meltsAt(chest.getItem(0)).isPresent(), "and start melting by the air outside it");
        // The test world is snowy, so whether they melt depends on the air there.
        double meltRate = IceMelting.rateAt(Surroundings.airAt(helper.getLevel(), absolute));
        long waitTicks = meltRate > 0.0 ? (long) (FoodServerConfig.get().ice.meltTicks.get() * 2 / meltRate) : 24000L * 10;
        temperatures.catchUpTo(helper.getLevel(), absolute, chest, now + 20 + waitTicks);
        helper.assertTrue(chest.getItem(0).isEmpty() == (meltRate > 0.0), "They melt away in air above freezing and last in freezing air");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void foodSpoilsSlowerInAColdChestThanAHotOne(GameTestHelper helper) {
        helper.assertTrue(Spoiling.rateAt(COLD_CHEST_FAHRENHEIT) < Spoiling.rateAt(HOT_CHEST_FAHRENHEIT), "13 °F slows spoiling against 90 °F");
        Spoiling spoiling = new Spoiling();
        long start = helper.getLevel().getGameTime();
        ItemStack coldBread = spoiling.aged(new ItemStack(Items.BREAD), COLD_CHEST_FAHRENHEIT, 1L, start, 0.0);
        ItemStack hotBread = spoiling.aged(new ItemStack(Items.BREAD), HOT_CHEST_FAHRENHEIT, 1L, start, 0.0);
        long day = 24000L;
        coldBread = spoiling.aged(coldBread, COLD_CHEST_FAHRENHEIT, day, start + day, 0.0);
        hotBread = spoiling.aged(hotBread, HOT_CHEST_FAHRENHEIT, day, start + day, 0.0);
        long coldExpiry = Spoiling.expiresAt(coldBread).orElse(Long.MAX_VALUE);
        long hotExpiry = Spoiling.expiresAt(hotBread).orElse(start);
        helper.assertTrue(coldExpiry > hotExpiry, "After a day, bread in the cold chest keeps longer: " + coldExpiry + " against " + hotExpiry);
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void anIceCubeChillsAHandfulOfFood(GameTestHelper helper) {
        CraftingContainer grid = CraftingGrids.of(new ItemStack(FoodItems.iceCubes()), new ItemStack(Items.BREAD), new ItemStack(Items.BREAD),
                new ItemStack(Items.BREAD));
        Optional<CraftingRecipe> recipe = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel());
        helper.assertTrue(recipe.isPresent(), "An ice cube and bread make a recipe");
        ItemStack chilled = recipe.get().assemble(grid, helper.getLevel().registryAccess());
        helper.assertTrue(chilled.is(Items.BREAD) && chilled.getCount() == 3, "All three breads come out");
        helper.assertTrue(ItemTemperatures.get(chilled).orElse(100) < 50, "Cold: " + ItemTemperatures.get(chilled));
        helper.succeed();
    }
}
