package com.impact.realisticvitality.player;

import com.impact.lib.ResourceIds;
import com.impact.lib.hold.HoldMotion;
import com.impact.lib.hold.WorkMotions;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.link.TemperatureLink;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.WaterContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tells Impact's Lib which motion this player shows for thirst and temperature. Two sources, because Lib keeps one
 * motion per source and then picks the highest priority: a sip has to outrank a shiver without erasing it.
 * <p>
 * Wiping the brow is a single stroke on a change of state: when the player becomes too hot, at most once per
 * {@code gestures.wipeBrowCooldownTicks}. Shivering lasts as long as the cold does.
 */
public final class ConditionMotions {
    private static final ResourceLocation DRINKING_SOURCE = ResourceIds.of(VitalityMod.MOD_ID, "drinking");
    private static final ResourceLocation TEMPERATURE_SOURCE = ResourceIds.of(VitalityMod.MOD_ID, "temperature");
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);
    private static final Map<UUID, BrowWiping> BROW_WIPING = new ConcurrentHashMap<>();

    private ConditionMotions() {
    }

    public static void update(ServerPlayer player, TemperatureLink temperature) {
        update(player, temperature, player.level().getGameTime());
    }

    /** As {@link #update(ServerPlayer, TemperatureLink)}, at the given game time. */
    public static void update(ServerPlayer player, TemperatureLink temperature, long gameTime) {
        if (VitalityExemptions.isExempt(player)) {
            WorkMotions.show(player, DRINKING_SOURCE, Optional.empty());
            WorkMotions.show(player, TEMPERATURE_SOURCE, Optional.empty());
            return;
        }
        WorkMotions.show(player, DRINKING_SOURCE, drinkingMotion(player));
        WorkMotions.show(player, TEMPERATURE_SOURCE, temperatureMotion(player, temperature.bodyStrain(player), gameTime));
    }

    /** Called when a player leaves. */
    public static void forget(ServerPlayer player) {
        BROW_WIPING.remove(player.getUUID());
    }

    private static Optional<HoldMotion> drinkingMotion(ServerPlayer player) {
        Item hydrationPack = VitalityItems.container(WaterContainer.HYDRATION_PACK);
        if (!player.getCooldowns().isOnCooldown(hydrationPack)) {
            return Optional.empty();
        }
        return Optional.of(HoldMotion.SIP);
    }

    private static Optional<HoldMotion> temperatureMotion(ServerPlayer player, TemperatureLink.BodyStrain bodyStrain, long gameTime) {
        BrowWiping wiping = BROW_WIPING.computeIfAbsent(player.getUUID(), playerId -> new BrowWiping());
        boolean becameHot = bodyStrain == TemperatureLink.BodyStrain.HOT && wiping.lastStrain != TemperatureLink.BodyStrain.HOT;
        wiping.lastStrain = bodyStrain;
        if (becameHot && gameTime >= wiping.nextWipeAllowedTick) {
            startWipe(player, wiping, gameTime);
        }
        return switch (bodyStrain) {
            case COLD -> Optional.of(HoldMotion.SHIVER);
            case HOT -> gameTime < wiping.wipeEndTick ? Optional.of(HoldMotion.WIPE_BROW) : Optional.empty();
            case NONE -> Optional.empty();
        };
    }

    private static void startWipe(ServerPlayer player, BrowWiping wiping, long gameTime) {
        int cooldownTicks = VitalityServerConfig.get().gestures.wipeBrowCooldownTicks.get();
        wiping.wipeEndTick = gameTime + HoldMotion.WIPE_BROW.strokeTicks;
        wiping.nextWipeAllowedTick = gameTime + Math.max(cooldownTicks, HoldMotion.WIPE_BROW.strokeTicks);
        LOG.debug(VitalityLogCategories.TEMPERATURE, "brow wiped", "player", player.getScoreboardName(), "cooldownTicks", cooldownTicks);
    }

    /** One player's brow wiping: the strain last seen, when the current stroke ends and when the next may start. */
    private static final class BrowWiping {
        private TemperatureLink.BodyStrain lastStrain = TemperatureLink.BodyStrain.NONE;
        private long wipeEndTick = Long.MIN_VALUE;
        private long nextWipeAllowedTick = Long.MIN_VALUE;
    }
}
