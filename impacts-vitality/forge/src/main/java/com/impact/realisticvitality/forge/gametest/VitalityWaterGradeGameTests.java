package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.ResourceIds;
import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.CraftingGrids;
import com.impact.lib.gametest.MockPlayers;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.crafting.ChilledBottleRecipe;
import com.impact.realisticvitality.item.WaterBottleItem;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.temperature.BodyTemperature;
import com.impact.realisticvitality.thirst.BottledWater;
import com.impact.realisticvitality.thirst.ColdWater;
import com.impact.realisticvitality.thirst.DrinkValue;
import com.impact.realisticvitality.thirst.DrinkValues;
import com.impact.realisticvitality.thirst.Drinking;
import com.impact.realisticvitality.thirst.WaterPurity;
import com.impact.realisticvitality.thirst.WaterSources;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** The six waters (Filthy to Pure, and salt), throwing up from sooty water, and cold and frozen drinks by their own temperature. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityWaterGradeGameTests {
    private static final String LIB_NAMESPACE = VitalitySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = VitalitySkeletonGameTests.EMPTY_TEMPLATE;
    private static final double CLOSE = 1.0E-6;

    private VitalityWaterGradeGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void theGroundAroundWaterDecidesItsGrade(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos water = new BlockPos(1, 2, 1);
        for (BlockPos around : List.of(water.below(), water.north(), water.south(), water.east(), water.west())) {
            helper.setBlock(around, Blocks.STONE);
        }
        helper.assertTrue(WaterSources.byGround(level, helper.absolutePos(water)) == WaterPurity.UNCLEAN, "Water by stone is Unclean");
        helper.setBlock(water.below(), Blocks.DIRT);
        helper.assertTrue(WaterSources.byGround(level, helper.absolutePos(water)) == WaterPurity.DIRTY, "Water over dirt is Dirty");
        helper.setBlock(water.north(), Blocks.SAND);
        helper.setBlock(water.south(), Blocks.GRAVEL);
        helper.assertTrue(WaterSources.byGround(level, helper.absolutePos(water)) == WaterPurity.FILTHY, "Water among dirt, sand and gravel is Filthy");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void filtersCatchSootAndBoilingFinishesIt(GameTestHelper helper) {
        helper.assertTrue(WaterPurity.FILTHY.filtered() == WaterPurity.UNCLEAN && WaterPurity.DIRTY.filtered() == WaterPurity.UNCLEAN,
                "A Water Filter takes the soot out: Filthy and Dirty come out Unclean");
        helper.assertTrue(WaterPurity.UNCLEAN.filtered() == WaterPurity.CLEAN && WaterPurity.SALT.filtered() == WaterPurity.CLEAN, "Other water comes out Clean");
        helper.assertTrue(WaterPurity.CLEAN.isSafe() && WaterPurity.PURIFIED.isSafe(), "Clean and Pure are safe");
        helper.assertFalse(WaterPurity.DECENT.isSafe(), "Decent (rain) isn't quite");
        helper.assertTrue(WaterPurity.DIRTY.mixedWith(WaterPurity.CLEAN) == WaterPurity.DIRTY, "Mixing gives the worse water");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void everyWaterQuenchesThirstByItsGrade(GameTestHelper helper) {
        for (BottledWater water : BottledWater.values()) {
            Optional<DrinkValue> value = DrinkValues.of(VitalityItems.bottle(water));
            helper.assertTrue(value.isPresent(), water.itemPath + " has a drink value");
            boolean isQuenching = water == BottledWater.SALT ? value.get().thirst() < 0 : value.get().thirst() > 0;
            helper.assertTrue(isQuenching, water.itemPath + (water == BottledWater.SALT ? " makes thirst worse" : " quenches thirst"));
        }
        int clean = DrinkValues.of(VitalityItems.bottle(BottledWater.CLEAN)).orElseThrow().thirst();
        int filthy = DrinkValues.of(VitalityItems.bottle(BottledWater.FILTHY)).orElseThrow().thirst();
        helper.assertTrue(clean > filthy, "Clean water quenches more than Filthy water");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void sootyWaterCanMakeYouThrowUp(GameTestHelper helper) {
        withPlayer(helper, player -> ConfigOverrides.withValue(VitalityServerConfig.get().purity.vomitChances, List.of("filthy=1"), () -> {
            player.getFoodData().setFoodLevel(20);
            Drinking.drink(player, new DrinkValue(3, 1.0F), Optional.of(WaterPurity.FILTHY), "test", "drink");
            int expectedFood = 20 - VitalityServerConfig.get().purity.vomitHunger.get();
            helper.assertTrue(player.getFoodData().getFoodLevel() == expectedFood, "Throwing up costs hunger: " + player.getFoodData().getFoodLevel());
            helper.assertTrue(player.hasEffect(MobEffects.CONFUSION), "and leaves you sick");
            player.removeEffect(MobEffects.CONFUSION);
            player.getFoodData().setFoodLevel(20);
            Drinking.drink(player, new DrinkValue(3, 1.0F), Optional.of(WaterPurity.CLEAN), "test", "drink");
            helper.assertTrue(player.getFoodData().getFoodLevel() == 20 && !player.hasEffect(MobEffects.CONFUSION), "Clean water never does");
        }));
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void iceChillsABottleAndPackedIceFreezesIt(GameTestHelper helper) {
        ChilledBottleRecipe recipe = new ChilledBottleRecipe(ResourceIds.of(VitalityMod.MOD_ID, "chilled_bottle"), CraftingBookCategory.MISC);
        CraftingContainer withIce = CraftingGrids.of(VitalityItems.bottle(BottledWater.CLEAN), new ItemStack(Items.ICE));
        helper.assertTrue(recipe.matches(withIce, helper.getLevel()), "A water bottle and ice chill");
        ItemStack chilled = recipe.assemble(withIce, helper.getLevel().registryAccess());
        helper.assertTrue(chilled.is(VitalityItems.waterBottle(BottledWater.CLEAN)), "The bottle keeps its water");
        helper.assertTrue(ColdWater.isCold(chilled) && !ColdWater.isFrozen(chilled), "Ice makes it Cold, not frozen: " + ItemTemperatures.get(chilled));
        helper.assertTrue(recipe.getRemainingItems(withIce).stream().allMatch(ItemStack::isEmpty), "and leaves no extra glass bottle");
        ItemStack frozen = recipe.assemble(CraftingGrids.of(VitalityItems.bottle(BottledWater.CLEAN), new ItemStack(Items.PACKED_ICE)), helper.getLevel().registryAccess());
        helper.assertTrue(ColdWater.isFrozen(frozen), "Packed ice freezes it solid");
        withPlayer(helper, player -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, frozen);
            InteractionResultHolder<ItemStack> drink = frozen.use(player.level(), player, InteractionHand.MAIN_HAND);
            helper.assertFalse(drink.getResult().consumesAction(), "A frozen bottle can't be drunk");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void theOldColdWaterBottleBecomesColdPureWater(GameTestHelper helper) {
        ItemStack old = VitalityItems.bottle(BottledWater.COLD);
        ItemStack kept = ItemTemperatures.exchange(old, 70.0, 20L, 1.0, 0.5);
        helper.assertTrue(kept.is(VitalityItems.waterBottle(BottledWater.PURIFIED)), "It turns into Pure Water");
        helper.assertTrue(ItemTemperatures.get(kept).orElseThrow() == (int) ColdWater.CHILLED_FAHRENHEIT, "that's cold");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void coldAndHotThingsChangeBodyTemperature(GameTestHelper helper) {
        VitalityServerConfig.TemperatureSettings settings = VitalityServerConfig.get().temperature;
        ItemStack cold = ColdWater.chilled(BottledWater.CLEAN, 1);
        helper.assertTrue(Math.abs(BodyTemperature.foodTemperatureChange(cold).orElseThrow() - settings.coldItemChange.get()) < CLOSE, "A cold drink cools");
        ItemStack hotBread = new ItemStack(Items.BREAD);
        ItemTemperatures.set(hotBread, 160.0);
        helper.assertTrue(Math.abs(BodyTemperature.foodTemperatureChange(hotBread).orElseThrow() - settings.hotItemChange.get()) < CLOSE, "Hot bread warms");
        withPlayer(helper, player -> {
            player.getInventory().add(ColdWater.chilled(BottledWater.CLEAN, 1));
            player.getInventory().add(ColdWater.chilled(BottledWater.PURIFIED, 1));
            helper.assertTrue(Math.abs(BodyTemperature.carriedChill(player) - 2 * settings.carriedColdItemChill.get()) < CLOSE,
                    "Two cold bottles carried take the edge off the air: " + BodyTemperature.carriedChill(player));
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void everyBottleFromACauldronGetsWater(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos cauldron = helper.absolutePos(new BlockPos(1, 1, 1));
        withPlayer(helper, player -> {
            level.setBlockAndUpdate(cauldron, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 4));
            for (int use = 0; use < 3; use++) {
                ItemStack held = player.getMainHandItem();
                CauldronInteraction.WATER.get(Items.GLASS_BOTTLE).interact(level.getBlockState(cauldron), level, cauldron, player, InteractionHand.MAIN_HAND, held);
            }
            int bottles = countWaterBottles(player);
            helper.assertTrue(bottles == 3, "Three bottles from a full cauldron give three waters: " + bottles);
            helper.assertTrue(level.getBlockState(cauldron).is(Blocks.CAULDRON), "and empty it");
            player.getInventory().clearContent();
            player.setGameMode(GameType.CREATIVE);
            level.setBlockAndUpdate(cauldron, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
            for (int use = 0; use < 2; use++) {
                CauldronInteraction.WATER.get(Items.GLASS_BOTTLE).interact(level.getBlockState(cauldron), level, cauldron, player, InteractionHand.MAIN_HAND,
                        player.getMainHandItem());
            }
            helper.assertTrue(countWaterBottles(player) == 2, "In creative too, every bottle gets water: " + countWaterBottles(player));
        });
    }

    private static int countWaterBottles(ServerPlayer player) {
        int count = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).getItem() instanceof WaterBottleItem) {
                count += player.getInventory().getItem(slot).getCount();
            }
        }
        return count;
    }

    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> test) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        player.setGameMode(GameType.SURVIVAL);
        try {
            test.accept(player);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }
}
