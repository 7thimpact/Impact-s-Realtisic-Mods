package com.impact.realisticfood.slab;

import com.impact.lib.ResourceIds;
import com.impact.lib.item.ImpactsItems;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.advancement.FoodAchievements;
import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.debug.FoodLogCategories;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.registry.FoodItems;
import com.impact.realisticfood.registry.FoodTags;
import com.impact.realisticfood.spoiling.Spoiling;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * Food set down on any plain bottom slab, where it doesn't cook (only Cooking Slabs cook). Each piece is a vanilla
 * item display tagged {@value #DISPLAY_TAG}, lying flat in one of 4 spots, so it saves and draws without a block
 * entity. A lit campfire under the slab burns the food into Burnt Scraps at once, grants "Cutting Corners", and sets a
 * wooden slab alight. Food goes down with a sneaking click, so a plain click on a slab floor still eats. Using the
 * slab with an empty hand takes one piece off, or everything while sneaking. The loader's early block-click event calls
 * {@link #use}, because vanilla never lets a sneaking click with an item in hand reach the block.
 */
public final class PlainSlabFood {
    public static final String DISPLAY_TAG = FoodMod.MOD_ID + ".slab_food";
    private static final ImpactsLog LOG = ImpactsLog.of(FoodMod.MOD_ID);
    private static final double SLAB_TOP = 0.5;
    private static final double LIFT_ABOVE_TOP = 0.03;
    private static final double SPOT_OFFSET = 0.25;
    private static final float FOOD_SCALE = 0.4F;
    private static final float HALF_SQRT_TWO = (float) Math.sqrt(0.5);
    private static final double[][] SPOTS = {{-SPOT_OFFSET, -SPOT_OFFSET}, {SPOT_OFFSET, -SPOT_OFFSET}, {-SPOT_OFFSET, SPOT_OFFSET},
            {SPOT_OFFSET, SPOT_OFFSET}};
    private static final double SPOT_MATCH_DISTANCE = 0.1;

    private PlainSlabFood() {
    }

    public static boolean isPlainBottomSlab(BlockState state) {
        return state.getBlock() instanceof SlabBlock && state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM;
    }

    /**
     * Using a plain bottom slab's top: a sneaking click with food puts one piece down, an empty hand takes food off.
     * PASS for everything else, so a plain click with food eats it.
     */
    public static InteractionResult use(BlockState state, Level level, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!isOn() || !isPlainBottomSlab(state) || hit.getDirection() != Direction.UP) {
            return InteractionResult.PASS;
        }
        BlockPos position = hit.getBlockPos();
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            return isHoldingSomethingElse(player, hand) ? InteractionResult.PASS : takeFood(level, position, player);
        }
        if (!player.isShiftKeyDown() || !isFood(held)) {
            return InteractionResult.PASS;
        }
        return placeFood(level, position, player, held);
    }

    /** A block changed under a plain slab: a lit campfire there burns the food on it. */
    public static void onChangedBelow(ServerLevel level, BlockPos position, BlockState state) {
        if (isOn() && isPlainBottomSlab(state) && hasLitCampfireBelow(level, position)) {
            burn(level, position, state);
        }
    }

    /** The slab is gone or no longer a bottom slab: its food drops. */
    public static void onSlabChanged(ServerLevel level, BlockPos position, BlockState newState) {
        if (isPlainBottomSlab(newState)) {
            return;
        }
        List<Display.ItemDisplay> displays = foodOn(level, position);
        displays.forEach(display -> {
            ItemStack food = foodOf(display);
            display.discard();
            ImpactsItems.dropAt(level, position, food);
        });
        if (!displays.isEmpty()) {
            LOG.debug(FoodLogCategories.COOKING_SLABS, "plain slab food dropped", "pos", position, "count", displays.size());
        }
    }

    public static List<Display.ItemDisplay> foodOn(Level level, BlockPos position) {
        AABB above = new AABB(position.getX(), position.getY() + SLAB_TOP, position.getZ(), position.getX() + 1, position.getY() + 1,
                position.getZ() + 1);
        return level.getEntitiesOfClass(Display.ItemDisplay.class, above, display -> display.getTags().contains(DISPLAY_TAG));
    }

    public static ItemStack foodOf(Display.ItemDisplay display) {
        return ItemStack.of(display.saveWithoutId(new CompoundTag()).getCompound("item"));
    }

    private static boolean isOn() {
        return FoodFeature.COOKING_SLABS.isOn() && FoodServerConfig.get().cookingSlabs.plainSlabFood.get();
    }

    private static boolean isFood(ItemStack stack) {
        return stack.isEdible() || stack.is(FoodTags.SPOILS);
    }

    // An empty off hand behind a busy main hand isn't an empty-hand click: the main hand's item gets the click.
    private static boolean isHoldingSomethingElse(Player player, InteractionHand hand) {
        return hand == InteractionHand.OFF_HAND && !player.getMainHandItem().isEmpty();
    }

    private static InteractionResult placeFood(Level level, BlockPos position, Player player, ItemStack held) {
        Optional<Vec3> freeSpot = freeSpot(level, position);
        if (freeSpot.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack placed = player.getAbilities().instabuild ? held.copyWithCount(1) : held.split(1);
        spawnDisplay(serverLevel, freeSpot.get(), placed);
        level.playSound(null, position, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.5F, 1.0F);
        LOG.debug(FoodLogCategories.COOKING_SLABS, "plain slab food placed", "pos", position, "food", ResourceIds.itemId(placed.getItem()));
        if (hasLitCampfireBelow(serverLevel, position)) {
            burn(serverLevel, position, level.getBlockState(position));
        }
        return InteractionResult.CONSUME;
    }

    private static InteractionResult takeFood(Level level, BlockPos position, Player player) {
        List<Display.ItemDisplay> displays = foodOn(level, position);
        if (displays.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        List<Display.ItemDisplay> taken = player.isShiftKeyDown() ? displays : List.of(displays.get(displays.size() - 1));
        taken.forEach(display -> {
            ItemStack food = foodOf(display);
            display.discard();
            Spoiling.startShelfLife(food, level.getGameTime());
            ImpactsItems.giveOrDrop(player, food);
        });
        level.playSound(null, position, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 1.0F);
        LOG.debug(FoodLogCategories.COOKING_SLABS, "plain slab food taken", "pos", position, "count", taken.size());
        return InteractionResult.CONSUME;
    }

    private static Optional<Vec3> freeSpot(Level level, BlockPos position) {
        List<Display.ItemDisplay> displays = foodOn(level, position);
        for (double[] offset : SPOTS) {
            Vec3 spot = new Vec3(position.getX() + 0.5 + offset[0], position.getY() + SLAB_TOP + LIFT_ABOVE_TOP, position.getZ() + 0.5 + offset[1]);
            boolean isTaken = displays.stream().anyMatch(display -> display.position().distanceTo(spot) < SPOT_MATCH_DISTANCE);
            if (!isTaken) {
                return Optional.of(spot);
            }
        }
        return Optional.empty();
    }

    // Item displays read their item and look from NBT; building it here keeps to their public loading.
    private static void spawnDisplay(ServerLevel level, Vec3 spot, ItemStack food) {
        Display.ItemDisplay display = EntityType.ITEM_DISPLAY.create(level);
        if (display == null) {
            return;
        }
        display.moveTo(spot.x, spot.y, spot.z);
        CompoundTag tag = display.saveWithoutId(new CompoundTag());
        tag.put("item", food.save(new CompoundTag()));
        tag.putString("item_display", "fixed");
        tag.put("transformation", lyingFlat());
        display.load(tag);
        display.addTag(DISPLAY_TAG);
        level.addFreshEntity(display);
    }

    private static CompoundTag lyingFlat() {
        CompoundTag transformation = new CompoundTag();
        transformation.put("left_rotation", floats(-HALF_SQRT_TWO, 0.0F, 0.0F, HALF_SQRT_TWO));
        transformation.put("right_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
        transformation.put("translation", floats(0.0F, 0.0F, 0.0F));
        transformation.put("scale", floats(FOOD_SCALE, FOOD_SCALE, FOOD_SCALE));
        return transformation;
    }

    private static ListTag floats(float... values) {
        ListTag list = new ListTag();
        for (float value : values) {
            list.add(FloatTag.valueOf(value));
        }
        return list;
    }

    private static boolean hasLitCampfireBelow(Level level, BlockPos position) {
        return CampfireBlock.isLitCampfire(level.getBlockState(position.below()));
    }

    // Cutting corners: the food burns at once, and a wooden slab catches fire.
    private static void burn(ServerLevel level, BlockPos position, BlockState slab) {
        ItemStack burntScraps = new ItemStack(FoodItems.fixedFood(FixedFood.BURNT_FOOD));
        List<Display.ItemDisplay> displays = foodOn(level, position).stream().filter(display -> !foodOf(display).is(burntScraps.getItem())).toList();
        if (displays.isEmpty()) {
            return;
        }
        displays.forEach(display -> {
            Vec3 spot = display.position();
            display.discard();
            spawnDisplay(level, spot, burntScraps.copy());
        });
        level.playSound(null, position, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.6F, 1.2F);
        FoodAchievements.onFoodMadeNear(level, position, burntScraps.copyWithCount(displays.size()));
        FoodAchievements.onPlainSlabFoodBurnt(level, position);
        boolean isAlight = slab.is(BlockTags.WOODEN_SLABS) && setAlight(level, position.above());
        LOG.debug(FoodLogCategories.COOKING_SLABS, "plain slab food burnt", "pos", position, "count", displays.size(), "slabAlight", isAlight);
    }

    private static boolean setAlight(ServerLevel level, BlockPos firePosition) {
        if (!level.getBlockState(firePosition).isAir() || !BaseFireBlock.canBePlacedAt(level, firePosition, Direction.UP)) {
            return false;
        }
        return level.setBlockAndUpdate(firePosition, BaseFireBlock.getState(level, firePosition));
    }
}
