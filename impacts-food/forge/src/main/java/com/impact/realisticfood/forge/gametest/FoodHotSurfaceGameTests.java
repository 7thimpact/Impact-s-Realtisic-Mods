package com.impact.realisticfood.forge.gametest;

import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.advancement.FoodAdvancements;
import com.impact.realisticfood.boiling.BoilingPot;
import com.impact.realisticfood.boiling.CauldronPotHost;
import com.impact.realisticfood.boiling.CauldronPots;
import com.impact.realisticfood.boiling.HotCauldrons;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.registry.FoodItems;
import com.impact.realisticfood.slab.CookingSlabBlockEntity;
import com.impact.realisticfood.slab.CookingSlabKind;
import com.impact.realisticfood.slab.CookingSlabs;
import com.impact.realisticfood.slab.PlainSlabFood;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * The fourth playtest's hot surfaces: a boiling cauldron burns what stands in it and a hot one hurts what touches it;
 * food rests on plain slabs without cooking, and a campfire under one burns it ("Cutting Corners") and lights a wooden
 * slab; a Cooking Slab gives up all its food to a sneaking empty hand, in stacks that merge.
 */
@GameTestHolder(FoodMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoodHotSurfaceGameTests {
    private static final BlockPos BELOW = BlockPos.ZERO;
    private static final BlockPos ON_TOP = BELOW.above();
    private static final int SPEC_SEAR_TICKS = 200;

    private FoodHotSurfaceGameTests() {
    }

    @GameTest(templateNamespace = FoodSkeletonGameTests.LIB_NAMESPACE, template = FoodSkeletonGameTests.EMPTY_TEMPLATE)
    public static void aBoilingCauldronBurnsWhatStandsInIt(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(BELOW, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        helper.setBlock(ON_TOP, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
        BlockPos cauldron = helper.absolutePos(ON_TOP);
        Pig pig = helper.spawn(EntityType.PIG, ON_TOP);
        float healthBefore = pig.getHealth();
        HotCauldrons.onEntityInside(level, cauldron, pig);
        helper.assertTrue(pig.getHealth() == healthBefore, "A cauldron that isn't boiling yet doesn't burn");
        BoilingPot pot = CauldronPots.of(level).track(cauldron);
        pot.boilNow(new CauldronPotHost(level, cauldron));
        HotCauldrons.onEntityInside(level, cauldron, pig);
        helper.assertTrue(pig.getHealth() < healthBefore, "Standing in a boiling cauldron burns like fire");
        pig.discard();
        helper.succeed();
    }

    @GameTest(templateNamespace = FoodSkeletonGameTests.LIB_NAMESPACE, template = FoodSkeletonGameTests.EMPTY_TEMPLATE)
    public static void touchingAHotCauldronHurtsALittle(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(BELOW, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        helper.setBlock(ON_TOP, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
        BlockPos cauldron = helper.absolutePos(ON_TOP);
        Pig pig = helper.spawn(EntityType.PIG, ON_TOP.east());
        pig.moveTo(cauldron.getX() + 1.0 + pig.getBbWidth() / 2.0 + 0.01, cauldron.getY(), cauldron.getZ() + 0.5);
        float healthBefore = pig.getHealth();
        ConfigOverrides.withValue(FoodServerConfig.get().boiling.touchIntervalTicks, 1, () -> HotCauldrons.hurtTouching(level, cauldron));
        float expected = healthBefore - FoodServerConfig.get().boiling.touchDamage.get().floatValue();
        helper.assertTrue(Math.abs(pig.getHealth() - expected) < 0.01F, "Leaning on a hot cauldron deals a small hit (health " + pig.getHealth() + ")");
        pig.discard();
        helper.succeed();
    }

    @GameTest(templateNamespace = FoodSkeletonGameTests.LIB_NAMESPACE, template = FoodSkeletonGameTests.EMPTY_TEMPLATE)
    public static void foodRestsOnAPlainSlabAndBurnsOverACampfire(GameTestHelper helper) {
        helper.setBlock(ON_TOP, Blocks.OAK_SLAB);
        BlockPos slab = helper.absolutePos(ON_TOP);
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            player.moveTo(helper.absoluteVec(ON_TOP.above().getCenter()));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COOKED_BEEF, 2));
            helper.assertTrue(useTop(helper, slab, player) == InteractionResult.PASS, "A plain click with food eats it instead");
            player.setShiftKeyDown(true);
            helper.assertTrue(useTop(helper, slab, player) == InteractionResult.CONSUME, "A sneaking click sets food down on a plain slab");
            useTop(helper, slab, player);
            player.setShiftKeyDown(false);
            List<Display.ItemDisplay> food = PlainSlabFood.foodOn(helper.getLevel(), slab);
            helper.assertTrue(food.size() == 2 && player.getMainHandItem().isEmpty(), "Each use sets one piece down");
            helper.assertTrue(PlainSlabFood.foodOf(food.get(0)).is(Items.COOKED_BEEF), "It doesn't cook there");
            helper.setBlock(BELOW, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
            List<Display.ItemDisplay> burnt = PlainSlabFood.foodOn(helper.getLevel(), slab);
            helper.assertTrue(burnt.size() == 2 && burnt.stream().allMatch(display -> PlainSlabFood.foodOf(display).is(FoodItems.fixedFood(FixedFood.BURNT_FOOD))),
                    "A campfire under it burns the food at once");
            helper.assertBlockPresent(Blocks.FIRE, ON_TOP.above());
            boolean hasCuttingCorners = player.getAdvancements()
                    .getOrStartProgress(player.server.getAdvancements().getAdvancement(FoodAdvancements.CUTTING_CORNERS)).isDone();
            helper.assertTrue(hasCuttingCorners, "Watching it earns \"Cutting Corners\"");
            helper.setBlock(ON_TOP.above(), Blocks.AIR);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.setShiftKeyDown(true);
            useTop(helper, slab, player);
            helper.assertTrue(PlainSlabFood.foodOn(helper.getLevel(), slab).isEmpty(), "A sneaking empty hand takes everything");
            helper.assertTrue(player.getInventory().countItem(FoodItems.fixedFood(FixedFood.BURNT_FOOD)) == 2, "and gets it all");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = FoodSkeletonGameTests.LIB_NAMESPACE, template = FoodSkeletonGameTests.EMPTY_TEMPLATE)
    public static void aSneakingEmptyHandClearsACookingSlabIntoOneStack(GameTestHelper helper) {
        helper.setBlock(BELOW, Blocks.CAMPFIRE.defaultBlockState());
        helper.setBlock(ON_TOP, CookingSlabs.block(CookingSlabKind.STONE));
        CookingSlabBlockEntity slab = (CookingSlabBlockEntity) helper.getBlockEntity(ON_TOP);
        BlockPos position = helper.absolutePos(ON_TOP);
        for (int piece = 0; piece < CookingSlabBlockEntity.SPOT_COUNT; piece++) {
            slab.placeFood(new ItemStack(Items.BEEF));
        }
        for (int tick = 0; tick < SPEC_SEAR_TICKS + 100 && !slab.isRemoved(); tick++) {
            CookingSlabBlockEntity.serverTick(helper.getLevel(), position, helper.getLevel().getBlockState(position), slab);
        }
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            player.getInventory().clearContent();
            player.setShiftKeyDown(true);
            InteractionResult result = CookingSlabs.use(helper.getLevel(), position, player, InteractionHand.MAIN_HAND);
            helper.assertTrue(result == InteractionResult.CONSUME && slab.food().stream().allMatch(ItemStack::isEmpty), "Everything comes off at once");
            long cookedStacks = player.getInventory().items.stream().filter(stack -> stack.is(Items.COOKED_BEEF)).count();
            int cookedCount = player.getInventory().countItem(Items.COOKED_BEEF);
            helper.assertTrue(cookedStacks == 1 && cookedCount == CookingSlabBlockEntity.SPOT_COUNT,
                    "The cooked food merges into one stack (" + cookedStacks + " stacks of " + cookedCount + ")");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    private static InteractionResult useTop(GameTestHelper helper, BlockPos slab, ServerPlayer player) {
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(slab), Direction.UP, slab, false);
        return PlainSlabFood.use(helper.getLevel().getBlockState(slab), helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
    }
}
