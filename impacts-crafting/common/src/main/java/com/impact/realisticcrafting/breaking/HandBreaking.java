package com.impact.realisticcrafting.breaking;

import com.impact.lib.ResourceIds;
import com.impact.lib.gloves.Gloves;
import com.impact.lib.item.UsesDurability;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticcrafting.CraftingMod;
import com.impact.realisticcrafting.config.CraftingServerConfig;
import com.impact.realisticcrafting.debug.CraftingLogCategories;
import com.impact.realisticcrafting.item.PebbleItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Breaking blocks by hand. A bare hand breaks every block a hand can break at a fraction of vanilla's speed
 * ({@code handBreaking.bareHandSpeed}); a pebble in the main hand, or worn gloves, give vanilla's speed back. A pebble
 * that did the work loses a use per block. Wood broken bare-handed splinters the hand every so often while it's being
 * broken, never below {@code handBreaking.woodDamageFloor} health.
 */
public final class HandBreaking {
    private static final ImpactsLog LOG = ImpactsLog.of(CraftingMod.MOD_ID);
    private static final float NO_TOOL_SPEED = 1.0F;
    private static final Map<UUID, WoodBreaking> WOOD_BREAKING = new ConcurrentHashMap<>();

    private HandBreaking() {
    }

    /** The speed the player breaks the block at, from the speed vanilla (and other mods) worked out. */
    public static float breakSpeed(Player player, BlockState state, float speed) {
        if (!isBareHanded(player, state)) {
            return speed;
        }
        return speed * CraftingServerConfig.get().handBreaking.bareHandSpeed.get().floatValue();
    }

    /** Called every tick the server works out the player's breaking speed: wood splinters a bare hand. */
    public static void onBreakingTick(ServerPlayer player, BlockState state) {
        if (!state.is(Gloves.SPLINTERING_BLOCKS) || !isBareHanded(player, state)) {
            return;
        }
        long gameTime = player.level().getGameTime();
        WoodBreaking breaking = WOOD_BREAKING.computeIfAbsent(player.getUUID(), id -> new WoodBreaking());
        if (breaking.lastTick == gameTime) {
            return;
        }
        breaking.lastTick = gameTime;
        breaking.ticks++;
        if (breaking.ticks < CraftingServerConfig.get().handBreaking.woodDamageIntervalTicks.get()) {
            return;
        }
        breaking.ticks = 0;
        splinter(player);
    }

    /** A block was broken: a pebble that gave vanilla speed wears by one use. */
    public static void onBlockBroken(ServerPlayer player, BlockState state) {
        ItemStack held = player.getMainHandItem();
        boolean didPebbleWork = held.getItem() instanceof PebbleItem && isHandBreakable(state) && !player.getAbilities().instabuild;
        if (!didPebbleWork) {
            return;
        }
        String pebbleId = ResourceIds.itemId(held.getItem()).toString();
        if (UsesDurability.use(held, 1)) {
            held.shrink(1);
            player.broadcastBreakEvent(EquipmentSlot.MAINHAND);
            LOG.debug(CraftingLogCategories.HAND_BREAKING, "pebble worn out", "player", player.getScoreboardName(), "pebble", pebbleId);
        }
    }

    public static void forget(Player player) {
        WOOD_BREAKING.remove(player.getUUID());
    }

    /** No pebble, no gloves and nothing that breaks the block faster than a hand, on a block a hand can break. */
    public static boolean isBareHanded(Player player, BlockState state) {
        ItemStack held = player.getMainHandItem();
        boolean isHandHelped = held.getItem() instanceof PebbleItem || held.getDestroySpeed(state) > NO_TOOL_SPEED;
        return isHandBreakable(state) && !isHandHelped && Gloves.wornGloves(player).isEmpty();
    }

    private static boolean isHandBreakable(BlockState state) {
        return !state.requiresCorrectToolForDrops();
    }

    private static void splinter(ServerPlayer player) {
        CraftingServerConfig.HandBreakingSettings settings = CraftingServerConfig.get().handBreaking;
        float damage = settings.woodDamage.get().floatValue();
        if (player.getHealth() - damage < settings.woodDamageFloor.get()) {
            return;
        }
        DamageSource source = new DamageSource(player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(Gloves.SPLINTER));
        player.hurt(source, damage);
        LOG.debug(CraftingLogCategories.HAND_BREAKING, "wood splintered hand", "player", player.getScoreboardName(), "damage", damage,
                "health", player.getHealth());
    }

    private static final class WoodBreaking {
        private long lastTick = -1;
        private int ticks;
    }
}
