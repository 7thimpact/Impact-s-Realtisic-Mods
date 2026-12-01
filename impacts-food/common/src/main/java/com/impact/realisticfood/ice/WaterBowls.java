package com.impact.realisticfood.ice;

import com.impact.lib.ResourceIds;
import com.impact.lib.item.ImpactsItems;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.lib.temperature.Surroundings;
import com.impact.lib.temperature.TemperatureWord;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.debug.FoodLogCategories;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.Optional;

/**
 * Bowls of water: an empty bowl (wooden or glass) dipped in water fills, at the water's temperature; a bowl of water
 * freezes into a Bowl of Ice Cubes once its temperature reads Freezing (a cold biome, an iced container).
 */
public final class WaterBowls {
    private static final double REACH = 4.5;
    private static final ImpactsLog LOG = ImpactsLog.of(FoodMod.MOD_ID);

    private WaterBowls() {
    }

    /** Registers the freezing of both bowls of water with Lib's item temperatures. Called once, after items register. */
    public static void registerFreezing() {
        for (IceBowl bowl : IceBowl.values()) {
            ItemTemperatures.registerChange(bowl.waterBowl(), (stack, fahrenheit) -> frozen(stack, bowl, fahrenheit));
        }
    }

    private static Optional<ItemStack> frozen(ItemStack waterBowl, IceBowl bowl, double fahrenheit) {
        if (TemperatureWord.of(fahrenheit) != TemperatureWord.FREEZING || !FoodFeature.ICE_CUBES.isOn()) {
            return Optional.empty();
        }
        LOG.debug(FoodLogCategories.ICE, "bowl froze", "bowl", bowl.name(), "count", waterBowl.getCount(), "fahrenheit", Math.round(fahrenheit));
        return Optional.of(new ItemStack(bowl.iceBowl(), waterBowl.getCount()));
    }

    public static Optional<IceBowl> emptyBowlOf(ItemStack stack) {
        return Arrays.stream(IceBowl.values()).filter(bowl -> stack.is(bowl.emptyBowl())).findFirst();
    }

    /**
     * Fills one empty bowl in the hand from the water source the player looks at. False (and nothing done) when the
     * held item isn't an empty bowl or no water source is in reach, so the click goes on to vanilla and other mods.
     */
    public static boolean tryFillFromWorld(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        Optional<IceBowl> bowl = emptyBowlOf(held);
        if (bowl.isEmpty() || !FoodFeature.ICE_CUBES.isOn()) {
            return false;
        }
        Optional<BlockPos> water = waterSourceInSight(level, player);
        if (water.isEmpty()) {
            return false;
        }
        if (level.isClientSide()) {
            return true;
        }
        ItemStack filled = new ItemStack(bowl.get().waterBowl());
        ItemTemperatures.set(filled, Surroundings.waterAt(level, water.get()));
        held.shrink(1);
        ImpactsItems.giveOrDrop(player, filled);
        level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
        LOG.debug(FoodLogCategories.ICE, "bowl filled", "player", player.getScoreboardName(), "bowl", ResourceIds.itemId(filled.getItem()),
                "fahrenheit", ItemTemperatures.get(filled).orElse(0));
        return true;
    }

    private static Optional<BlockPos> waterSourceInSight(Level level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(REACH));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return Optional.empty();
        }
        BlockPos position = hit.getBlockPos();
        boolean isWater = level.getFluidState(position).is(FluidTags.WATER);
        return isWater && level.mayInteract(player, position) ? Optional.of(position) : Optional.empty();
    }
}
