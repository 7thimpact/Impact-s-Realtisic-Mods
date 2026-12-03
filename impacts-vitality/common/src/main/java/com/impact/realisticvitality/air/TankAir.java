package com.impact.realisticvitality.air;

import com.impact.lib.ResourceIds;
import com.impact.lib.backslot.BackSlot;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.advancement.VitalityAchievements;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.item.AirTankItem;
import com.impact.realisticvitality.item.BreathingMaskItem;
import com.impact.realisticvitality.link.AirLink;
import com.impact.realisticvitality.link.VitalityLinks;
import com.impact.realisticvitality.player.Headwear;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Air Tanks on top of Thin Air: with a mask that takes a hose on (a Rebreather, or Thin Air's Respirator, with or
 * without anything else), a tank with air carried anywhere or worn on the back supplies air underwater and wherever
 * Thin Air's air runs out (yellow and red air, lava smoke included). Tanks refill slowly in good air and, past their
 * rating, leak back down to it.
 */
public final class TankAir {
    public static final ResourceLocation THIN_AIR_RESPIRATOR = ResourceIds.of("thinair", "respirator");
    private static final int TICKS_PER_SECOND = 20;
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);
    /** The game tick each player last breathed from a tank, so the second's rest step leaves those tanks alone. */
    private static final Map<UUID, Long> LAST_TANK_BREATH = new ConcurrentHashMap<>();

    private TankAir() {
    }

    /** A worn mask with a hose for a tank: Vitality's Rebreathers or Thin Air's Respirator, in the helmet or Curios head slot. */
    public static Optional<ItemStack> hoseMask(Player player) {
        return Headwear.find(player, TankAir::takesHose);
    }

    public static boolean takesHose(ItemStack head) {
        if (head.getItem() instanceof BreathingMaskItem mask) {
            return mask.mask.connectsTanks();
        }
        return !head.isEmpty() && ResourceIds.itemId(head.getItem()).equals(THIN_AIR_RESPIRATOR);
    }

    /** Whether the player would run out of air here without a tank: underwater, or in air Thin Air says isn't breathable. */
    public static boolean needsTankAir(Player player, boolean canBreatheAnyway) {
        if (!canBreatheAnyway) {
            return true;
        }
        AirLink air = VitalityLinks.air();
        return air.isSensitive(player) && !air.qualityAt(player.level(), player.getEyePosition()).isBreathable();
    }

    /** With a hose mask on, a tank with air. */
    public static boolean hasTankAir(Player player) {
        if (hoseMask(player).isEmpty()) {
            return false;
        }
        boolean[] found = new boolean[1];
        forEachTank(player, tank -> found[0] |= pressure(tank) > 0);
        return found[0];
    }

    /** The highest pressure among the player's tanks, for the Pressure Gauge, or nothing without a tank. */
    public static Optional<TankReading> fullestTank(Player player) {
        TankReading[] fullest = new TankReading[1];
        forEachTank(player, tank -> {
            AirTank kind = ((AirTankItem) tank.getItem()).tank;
            int pressure = kind.pressure(tank);
            if (fullest[0] == null || pressure > fullest[0].pressure()) {
                fullest[0] = new TankReading(pressure, kind.rating());
            }
        });
        return Optional.ofNullable(fullest[0]);
    }

    /**
     * Each tick a player would run out of air: a tank supplies it when they wear a hose mask and have air. Returns
     * whether it did; the tank's PSI is taken once a second.
     */
    public static boolean supplyAir(ServerPlayer player) {
        if (!hasTankAir(player)) {
            return false;
        }
        long gameTime = player.level().getGameTime();
        LAST_TANK_BREATH.put(player.getUUID(), gameTime);
        if (gameTime % TICKS_PER_SECOND == 0) {
            breatheSecond(player);
        }
        return true;
    }

    /** Whether the player breathed from a tank within the last second. */
    public static boolean isBreathingFromTank(Player player) {
        Long lastBreath = LAST_TANK_BREATH.get(player.getUUID());
        return lastBreath != null && player.level().getGameTime() - lastBreath < TICKS_PER_SECOND;
    }

    /** Called when a player leaves. */
    public static void forget(Player player) {
        LAST_TANK_BREATH.remove(player.getUUID());
    }

    /** Once a second while the tank supplies air: PSI at the player's breathing rate (less with a Rebreather). A tank over its rating may burst. */
    public static void breatheSecond(ServerPlayer player) {
        double lifeMultiplier = hoseMask(player).filter(mask -> mask.getItem() instanceof BreathingMaskItem)
                .map(mask -> ((BreathingMaskItem) mask.getItem()).mask.tankLifeMultiplier()).orElse(1.0);
        boolean[] breathed = new boolean[1];
        forEachTank(player, tank -> {
            AirTank kind = ((AirTankItem) tank.getItem()).tank;
            int pressure = kind.pressure(tank);
            if (breathed[0] || pressure <= 0) {
                return;
            }
            breathed[0] = true;
            int used = (int) Math.max(1, Math.round(kind.psiPerSecond() * Breathing.rate(player) / lifeMultiplier));
            if (kind.isOverRated(tank) && TankBursts.roll(player)) {
                TankBursts.burst(player, kind, tank, "breathed from over its rating");
                return;
            }
            kind.setPressure(tank, pressure - used);
            VitalityAchievements.gearUsed(player, "air_tank");
            if (pressure - used <= 0) {
                LOG.debug(VitalityLogCategories.AIR, "tank empty", "player", player.getScoreboardName(), "tank", kind.itemPath);
            }
        });
    }

    /**
     * Once a second while not breathing from a tank: tanks refill in good air, once {@code breathing.tankRefillDelayTicks}
     * have passed since the last breath from one, and leak down to their rating.
     */
    public static void restSecond(ServerPlayer player) {
        AirLink air = VitalityLinks.air();
        boolean isGoodAir = air.qualityAt(player.level(), player.getEyePosition()) == AirLink.Quality.GREEN && !player.isUnderWater();
        if (isGoodAir && hasRestedSinceLastBreath(player)) {
            refillTanks(player);
        }
        leakOverRatedTanks(player);
    }

    private static boolean hasRestedSinceLastBreath(Player player) {
        Long lastBreath = LAST_TANK_BREATH.get(player.getUUID());
        int delayTicks = VitalityServerConfig.get().breathing.tankRefillDelayTicks.get();
        return lastBreath == null || player.level().getGameTime() - lastBreath >= delayTicks;
    }

    // In good air an unused tank slowly fills back to its rating, never past it: only a compressor pumps past.
    private static void refillTanks(ServerPlayer player) {
        int refillTicks = VitalityServerConfig.get().breathing.tankRefillTicks.get();
        forEachTank(player, tank -> {
            AirTank kind = ((AirTankItem) tank.getItem()).tank;
            int pressure = kind.pressure(tank);
            if (pressure >= kind.rating()) {
                return;
            }
            int perSecond = Math.max(1, kind.rating() * TICKS_PER_SECOND / refillTicks);
            kind.setPressure(tank, Math.min(kind.rating(), pressure + perSecond));
            if (pressure + perSecond >= kind.rating()) {
                LOG.debug(VitalityLogCategories.AIR, "tank refilled", "player", player.getScoreboardName(), "tank", kind.itemPath);
            }
        });
    }

    // Off the compressor, a tank pumped past its rating leaks back down to it, 1% of its rating a second.
    private static void leakOverRatedTanks(ServerPlayer player) {
        forEachTank(player, tank -> {
            AirTank kind = ((AirTankItem) tank.getItem()).tank;
            if (kind.isOverRated(tank)) {
                kind.setPressure(tank, Math.max(kind.rating(), kind.pressure(tank) - Math.max(1, kind.rating() / 100)));
            }
        });
    }

    /** Every tank the player carries: the back slot first (written back after), then the inventory. */
    private static void forEachTank(Player player, Consumer<ItemStack> action) {
        ItemStack onBack = BackSlot.get(player);
        if (onBack.getItem() instanceof AirTankItem) {
            ItemStack backTank = onBack.copy();
            action.accept(backTank);
            if (!ItemStack.matches(backTank, onBack)) {
                BackSlot.set(player, backTank);
            }
        }
        player.getInventory().items.stream().filter(stack -> stack.getItem() instanceof AirTankItem).forEach(action);
        player.getInventory().offhand.stream().filter(stack -> stack.getItem() instanceof AirTankItem).forEach(action);
    }

    private static int pressure(ItemStack tank) {
        return ((AirTankItem) tank.getItem()).tank.pressure(tank);
    }

    /** A tank's pressure and its rating, in PSI. */
    public record TankReading(int pressure, int rating) {
    }
}
