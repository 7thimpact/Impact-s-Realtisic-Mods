package com.impact.realisticfood.slab;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.advancement.FoodAchievements;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.debug.FoodLogCategories;
import com.impact.realisticfood.spoiling.Spoiling;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * A Cooking Slab's food (one item in each of its 4 spots), how far each has cooked, and the wear the slab has taken.
 * While heated it loses {@code cookingSlabs.heatWearIntervalTicks} durability per second and
 * {@code cookingSlabs.cookWear} per finished cook. Food stays on the slab and keeps cooking (seared food burns), so
 * it's taken off by hand. The wear is saved as {@code SlabWear}, which the dropped slab keeps.
 */
public final class CookingSlabBlockEntity extends BlockEntity {
    public static final int SPOT_COUNT = 4;
    public static final String WEAR_KEY = "SlabWear";
    private static final ImpactsLog LOG = ImpactsLog.of(FoodMod.MOD_ID);
    private static final String COOK_TICKS_KEY = "CookTicks";

    private final NonNullList<ItemStack> food = NonNullList.withSize(SPOT_COUNT, ItemStack.EMPTY);
    private final int[] cookTicks = new int[SPOT_COUNT];
    private int wear;
    private int heatedTicks;

    public CookingSlabBlockEntity(BlockPos position, BlockState state) {
        super(CookingSlabs.blockEntityType(), position, state);
    }

    public static void serverTick(Level level, BlockPos position, BlockState state, CookingSlabBlockEntity slab) {
        boolean isHeated = CookingSlabHeat.isHeatedFromBelow(level, position);
        if (state.getValue(CookingSlabBlock.HEATED) != isHeated) {
            level.setBlock(position, state.setValue(CookingSlabBlock.HEATED, isHeated), Block.UPDATE_ALL);
            LOG.debug(FoodLogCategories.COOKING_SLABS, isHeated ? "heated" : "cooled", "pos", position);
        }
        if (!isHeated || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        slab.cookOneTick(serverLevel);
        if (slab.isRemoved()) {
            return;
        }
        slab.heatedTicks++;
        if (slab.heatedTicks % FoodServerConfig.get().cookingSlabs.heatWearIntervalTicks.get() == 0) {
            slab.addWear(serverLevel, 1);
        }
    }

    public CookingSlabKind kind() {
        return ((CookingSlabBlock) getBlockState().getBlock()).kind();
    }

    public int durabilityLeft() {
        return Math.max(0, kind().maximumDurability() - wear);
    }

    public int wear() {
        return wear;
    }

    public List<ItemStack> food() {
        return food;
    }

    /** Puts one of the held items in the first free spot. False when every spot is taken. */
    public boolean placeFood(ItemStack held) {
        Optional<Integer> freeSpot = IntStream.range(0, SPOT_COUNT).filter(spot -> food.get(spot).isEmpty()).boxed().findFirst();
        if (freeSpot.isEmpty()) {
            return false;
        }
        food.set(freeSpot.get(), held.split(1));
        cookTicks[freeSpot.get()] = 0;
        changed();
        return true;
    }

    /** Takes the food last put down off the slab, or nothing when it's bare. */
    public ItemStack takeFood() {
        for (int spot = SPOT_COUNT - 1; spot >= 0; spot--) {
            if (!food.get(spot).isEmpty()) {
                ItemStack taken = food.set(spot, ItemStack.EMPTY);
                cookTicks[spot] = 0;
                startShelfLife(taken);
                changed();
                return taken;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Takes every piece of food off the slab: a sneaking empty-hand click, or the slab breaking or blowing up. */
    public List<ItemStack> takeAllFood() {
        List<ItemStack> taken = food.stream().filter(stack -> !stack.isEmpty()).toList();
        taken.forEach(this::startShelfLife);
        food.replaceAll(stack -> ItemStack.EMPTY);
        Arrays.fill(cookTicks, 0);
        changed();
        return taken;
    }

    // Food leaving the slab gets the same hourly spoiling time as everything taken off with it, so it stacks.
    private void startShelfLife(ItemStack taken) {
        if (level != null) {
            Spoiling.startShelfLife(taken, level.getGameTime());
        }
    }

    /** Gives back durability; false when the slab is already like new. */
    public boolean repair(int amount) {
        if (wear <= 0) {
            return false;
        }
        wear = Math.max(0, wear - amount);
        updateWearLook();
        changed();
        return true;
    }

    private void cookOneTick(ServerLevel level) {
        for (int spot = 0; spot < SPOT_COUNT; spot++) {
            ItemStack cooking = food.get(spot);
            Optional<SearingRecipe> recipe = SearingRecipes.find(level, cooking);
            if (recipe.isEmpty() || isRemoved()) {
                continue;
            }
            cookTicks[spot]++;
            if (cookTicks[spot] >= recipe.get().getCookingTime()) {
                finishCooking(level, spot, recipe.get());
            }
        }
    }

    private void finishCooking(ServerLevel level, int spot, SearingRecipe recipe) {
        ItemStack cooking = food.get(spot);
        ItemStack result = recipe.assemble(new SimpleContainer(cooking), level.registryAccess());
        Spoiling.startShelfLife(result, level.getGameTime());
        food.set(spot, result);
        cookTicks[spot] = 0;
        LOG.debug(FoodLogCategories.COOKING_SLABS, "cooked", "pos", worldPosition, "input", ResourceIds.itemId(cooking.getItem()),
                "result", ResourceIds.itemId(result.getItem()));
        FoodAchievements.onFoodMadeNear(level, worldPosition, result);
        changed();
        addWear(level, FoodServerConfig.get().cookingSlabs.cookWear.get());
    }

    private void addWear(ServerLevel level, int amount) {
        if (isRemoved()) {
            return;
        }
        wear += amount;
        setChanged();
        if (durabilityLeft() <= 0) {
            CookingSlabs.explode(level, worldPosition, this);
            return;
        }
        updateWearLook();
    }

    private void updateWearLook() {
        if (level == null) {
            return;
        }
        int stage = SlabWear.stageFor(durabilityLeft(), kind().maximumDurability());
        BlockState state = getBlockState();
        if (state.getValue(CookingSlabBlock.WEAR) != stage) {
            level.setBlock(worldPosition, state.setValue(CookingSlabBlock.WEAR, stage), Block.UPDATE_ALL);
            LOG.debug(FoodLogCategories.COOKING_SLABS, "wear stage", "pos", worldPosition, "stage", stage, "durability", durabilityLeft());
        }
    }

    private void changed() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        food.replaceAll(stack -> ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, food);
        int[] savedTicks = tag.getIntArray(COOK_TICKS_KEY);
        System.arraycopy(savedTicks, 0, cookTicks, 0, Math.min(savedTicks.length, SPOT_COUNT));
        wear = tag.getInt(WEAR_KEY);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, food, true);
        tag.putIntArray(COOK_TICKS_KEY, cookTicks);
        tag.putInt(WEAR_KEY, wear);
    }

    // Clients draw the food on the slab.
    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        ContainerHelper.saveAllItems(tag, food, true);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
