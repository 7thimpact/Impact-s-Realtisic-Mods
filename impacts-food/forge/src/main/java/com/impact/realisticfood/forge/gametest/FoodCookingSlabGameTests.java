package com.impact.realisticfood.forge.gametest;

import com.impact.lib.counter.ImpactsCounters;
import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.advancement.FoodTriggers;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.food.FoodBase;
import com.impact.realisticfood.food.FoodStyle;
import com.impact.realisticfood.registry.FoodItems;
import com.impact.realisticfood.slab.CookingSlabBlock;
import com.impact.realisticfood.slab.CookingSlabBlockEntity;
import com.impact.realisticfood.slab.CookingSlabKind;
import com.impact.realisticfood.slab.CookingSlabs;
import com.impact.realisticfood.slab.SlabWear;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Mods.md's Cooking Slab: heated from below, it cooks raw food and sears cooked food, wears with heat and every cook,
 * burns whatever stands on it without lighting it, is repaired with its polished block, and explodes when worn out,
 * turning its food into Burnt Scraps without breaking blocks.
 */
@GameTestHolder(FoodMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoodCookingSlabGameTests {
    private static final BlockPos HEAT = BlockPos.ZERO;
    private static final BlockPos SLAB = HEAT.above();
    private static final int SPEC_DURABILITY = 1100;
    private static final int SPEC_SEAR_TICKS = 200;
    private static final int SPEC_RAW_COOK_TICKS = 300;
    private static final int SPEC_COOK_WEAR = 20;
    private static final int TICKS_PER_SECOND = 20;
    private static final int SPEC_IRON_MULTIPLIER = 3;
    private static final int SHORT_DURABILITY = 10;

    private FoodCookingSlabGameTests() {
    }

    @GameTest(templateNamespace = FoodSkeletonGameTests.LIB_NAMESPACE, template = FoodSkeletonGameTests.EMPTY_TEMPLATE)
    public static void aSlabOverACampfireSearsCookedFood(GameTestHelper helper) {
        CookingSlabBlockEntity slab = slabOver(helper, Blocks.CAMPFIRE.defaultBlockState(), CookingSlabKind.ANDESITE);
        slab.placeFood(new ItemStack(Items.COOKED_BEEF));
        slab.placeFood(new ItemStack(Items.BEEF));
        tick(helper, slab, SPEC_SEAR_TICKS);
        helper.assertTrue(slab.food().get(0).is(FoodItems.styled(FoodBase.COOKED_BEEF, FoodStyle.SEARED).orElseThrow()), "Cooked beef sears in 10 seconds");
        tick(helper, slab, SPEC_RAW_COOK_TICKS - SPEC_SEAR_TICKS);
        helper.assertTrue(slab.food().get(1).is(Items.COOKED_BEEF), "Raw beef cooks on the slab");
        int heatWear = SPEC_RAW_COOK_TICKS / TICKS_PER_SECOND;
        helper.assertTrue(slab.wear() == heatWear + 2 * SPEC_COOK_WEAR, "1 durability a second of heat and 20 a cook (wear " + slab.wear() + ")");
        helper.assertTrue(helper.getBlockState(SLAB).getValue(CookingSlabBlock.HEATED), "The slab shows it's hot");
        helper.succeed();
    }

    @GameTest(templateNamespace = FoodSkeletonGameTests.LIB_NAMESPACE, template = FoodSkeletonGameTests.EMPTY_TEMPLATE)
    public static void aColdSlabDoesNothing(GameTestHelper helper) {
        CookingSlabBlockEntity slab = slabOver(helper, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false),
                CookingSlabKind.STONE);
        slab.placeFood(new ItemStack(Items.COOKED_BEEF));
        tick(helper, slab, SPEC_SEAR_TICKS);
        helper.assertTrue(slab.food().get(0).is(Items.COOKED_BEEF) && slab.wear() == 0, "An unlit campfire doesn't heat the slab");
        helper.succeed();
    }

    @GameTest(templateNamespace = FoodSkeletonGameTests.LIB_NAMESPACE, template = FoodSkeletonGameTests.EMPTY_TEMPLATE)
    public static void slabsWearInFourStagesAndRepair(GameTestHelper helper) {
        helper.assertTrue(CookingSlabKind.GRANITE.maximumDurability() == SPEC_DURABILITY, "A stone slab lasts 1100");
        helper.assertTrue(CookingSlabKind.IRON.maximumDurability() == SPEC_DURABILITY * SPEC_IRON_MULTIPLIER, "The iron slab lasts three times as long");
        helper.assertTrue(SlabWear.stageFor(SPEC_DURABILITY, SPEC_DURABILITY) == SlabWear.LIKE_NEW, "Like new when unused");
        helper.assertTrue(SlabWear.stageFor(SPEC_DURABILITY / 2, SPEC_DURABILITY) == SlabWear.HALF_WORN, "Cracked at half");
        helper.assertTrue(SlabWear.stageFor(SPEC_DURABILITY / 3, SPEC_DURABILITY) == SlabWear.TWO_THIRDS_WORN, "More cracked at a third");
        helper.assertTrue(SlabWear.stageFor(SPEC_DURABILITY / 4, SPEC_DURABILITY) == SlabWear.MOST_WORN, "Most cracked at a quarter");
        CookingSlabBlockEntity slab = slabOver(helper, Blocks.LAVA.defaultBlockState(), CookingSlabKind.DIORITE);
        for (int cook = 0; cook < SPEC_DURABILITY / 2 / SPEC_COOK_WEAR + 1; cook++) {
            slab.placeFood(new ItemStack(Items.COOKED_BEEF));
            tick(helper, slab, SPEC_SEAR_TICKS);
            slab.takeFood();
        }
        helper.assertTrue(helper.getBlockState(SLAB).getValue(CookingSlabBlock.WEAR) > SlabWear.LIKE_NEW, "Lava heats it, and the wear shows");
        helper.assertTrue(slab.repair(CookingSlabKind.DIORITE.repairPerItem()) && slab.wear() == 0, "A polished diorite block repairs it fully");
        helper.assertTrue(helper.getBlockState(SLAB).getValue(CookingSlabBlock.WEAR) == SlabWear.LIKE_NEW, "and it looks like new again");
        helper.succeed();
    }

    @GameTest(templateNamespace = FoodSkeletonGameTests.LIB_NAMESPACE, template = FoodSkeletonGameTests.EMPTY_TEMPLATE)
    public static void aHotSlabBurnsWithoutLightingAFire(GameTestHelper helper) {
        slabOver(helper, Blocks.CAMPFIRE.defaultBlockState(), CookingSlabKind.BLACKSTONE);
        Pig pig = helper.spawn(EntityType.PIG, SLAB.above());
        float healthBefore = pig.getHealth();
        CookingSlabs.burn(helper.getLevel(), pig);
        helper.assertTrue(pig.getHealth() < healthBefore, "Standing on a hot slab hurts");
        helper.assertFalse(pig.isOnFire(), "but doesn't set you alight");
        pig.discard();
        helper.succeed();
    }

    @GameTest(templateNamespace = FoodSkeletonGameTests.LIB_NAMESPACE, template = FoodSkeletonGameTests.EMPTY_TEMPLATE)
    public static void aWornOutSlabExplodesIntoBurntScraps(GameTestHelper helper) {
        StrayItems.clearAround(helper, SLAB);
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            player.moveTo(helper.absoluteVec(SLAB.above().getCenter()));
            int caughtBefore = ImpactsCounters.get(player, FoodTriggers.SLAB_EXPLOSIONS_CAUGHT_COUNTER, null);
            // The iron slab lasts three times this: 30, gone by the end of the first cook.
            ConfigOverrides.withValue(FoodServerConfig.get().cookingSlabs.durability, SHORT_DURABILITY, () -> {
                CookingSlabBlockEntity slab = slabOver(helper, Blocks.CAMPFIRE.defaultBlockState(), CookingSlabKind.IRON);
                slab.placeFood(new ItemStack(Items.COOKED_PORKCHOP));
                slab.placeFood(new ItemStack(Items.BREAD));
                tick(helper, slab, SPEC_SEAR_TICKS);
            });
            helper.assertBlockNotPresent(CookingSlabs.block(CookingSlabKind.IRON), SLAB);
            helper.assertBlockPresent(Blocks.CAMPFIRE, HEAT);
            helper.assertItemEntityCountIs(FoodItems.fixedFood(FixedFood.BURNT_FOOD), SLAB, 2.0, 2);
            int caughtAfter = ImpactsCounters.get(player, FoodTriggers.SLAB_EXPLOSIONS_CAUGHT_COUNTER, null);
            helper.assertTrue(caughtAfter == caughtBefore + 1, "The player next to it was caught in the explosion");
        } finally {
            MockPlayers.leaveWorld(player);
            StrayItems.clearAround(helper, SLAB);
        }
        helper.succeed();
    }

    private static CookingSlabBlockEntity slabOver(GameTestHelper helper, BlockState heat, CookingSlabKind kind) {
        helper.setBlock(HEAT, heat);
        helper.setBlock(SLAB, CookingSlabs.block(kind));
        return (CookingSlabBlockEntity) helper.getBlockEntity(SLAB);
    }

    private static void tick(GameTestHelper helper, CookingSlabBlockEntity slab, int ticks) {
        BlockPos position = helper.absolutePos(SLAB);
        for (int tick = 0; tick < ticks && !slab.isRemoved(); tick++) {
            CookingSlabBlockEntity.serverTick(helper.getLevel(), position, helper.getLevel().getBlockState(position), slab);
        }
    }
}
