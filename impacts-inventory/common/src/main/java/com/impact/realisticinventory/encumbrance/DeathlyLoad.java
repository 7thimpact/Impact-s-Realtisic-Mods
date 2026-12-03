package com.impact.realisticinventory.encumbrance;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What a deathly load does to health. Like poison, it takes {@code deathlyLoad.damagePerSecond} every second down to
 * {@code deathlyLoad.healthLeft} and no further. After {@code deathlyLoad.foldSeconds} deathly-encumbered in a row, a
 * player down to that last bit of health folds under pressure and dies.
 */
public final class DeathlyLoad {
    public static final ResourceKey<DamageType> FOLDED_UNDER_PRESSURE =
            ResourceKey.create(Registries.DAMAGE_TYPE, ResourceIds.of(InventoryMod.MOD_ID, "folded_under_pressure"));
    private static final int TICKS_PER_SECOND = 20;
    private static final float KILLING_DAMAGE = Float.MAX_VALUE;
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);
    private static final Map<UUID, Integer> DEATHLY_TICKS = new ConcurrentHashMap<>();

    private DeathlyLoad() {
    }

    /** Server, once a tick per player. Returns true on the ticks the load hurt the player (for the achievement). */
    public static boolean tick(ServerPlayer player) {
        if (Encumbrance.state(player) != EncumbranceState.DEATHLY_ENCUMBERED || !player.isAlive()) {
            DEATHLY_TICKS.remove(player.getUUID());
            return false;
        }
        int deathlyTicks = DEATHLY_TICKS.merge(player.getUUID(), 1, Integer::sum);
        if (deathlyTicks % TICKS_PER_SECOND != 0) {
            return false;
        }
        InventoryServerConfig.EncumbranceSettings.DeathlyLoadSettings settings = InventoryServerConfig.get().encumbrance.deathlyLoad;
        float healthLeft = settings.healthLeft.get().floatValue();
        boolean isOnLastHealth = player.getHealth() <= healthLeft;
        if (isOnLastHealth && deathlyTicks >= settings.foldSeconds.get() * TICKS_PER_SECOND) {
            fold(player, deathlyTicks);
            return true;
        }
        float damage = Math.min(settings.damagePerSecond.get().floatValue(), player.getHealth() - healthLeft);
        if (damage <= 0.0F) {
            return false;
        }
        return player.hurt(damageSource(player), damage);
    }

    /** How long this player has been deathly-encumbered, in ticks. */
    public static int deathlyTicks(ServerPlayer player) {
        return DEATHLY_TICKS.getOrDefault(player.getUUID(), 0);
    }

    /** Forgets a player who left or died. */
    public static void forget(ServerPlayer player) {
        DEATHLY_TICKS.remove(player.getUUID());
    }

    private static void fold(ServerPlayer player, int deathlyTicks) {
        LOG.debug(InventoryLogCategories.ENCUMBRANCE, "folded under pressure", "player", player.getGameProfile().getName(),
                "deathlySeconds", deathlyTicks / TICKS_PER_SECOND);
        player.hurt(damageSource(player), KILLING_DAMAGE);
        DEATHLY_TICKS.remove(player.getUUID());
    }

    private static DamageSource damageSource(ServerPlayer player) {
        return new DamageSource(player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(FOLDED_UNDER_PRESSURE));
    }
}
