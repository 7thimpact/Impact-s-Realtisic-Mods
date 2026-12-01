package com.impact.realisticinventory.encumbrance;

import com.impact.realisticinventory.config.InventoryServerConfig;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Optional;

/**
 * A player's Heavy Load, like Project Zomboid's: level 0 up to the capacity (more with Strength), then levels 1 to 4 as
 * the carried weight passes each level's share of it ({@code encumbrance.levelN.at}). Creative and spectator players,
 * and everyone while {@code encumbrance.enabled} is off, are never encumbered.
 */
public final class Encumbrance {
    public static final int UNENCUMBERED = 0;

    private Encumbrance() {
    }

    /** The weight this player carries without any Heavy Load. */
    public static double capacity(Player player) {
        InventoryServerConfig.EncumbranceSettings settings = InventoryServerConfig.get().encumbrance;
        MobEffectInstance strength = player.getEffect(MobEffects.DAMAGE_BOOST);
        int strengthLevels = strength == null ? 0 : strength.getAmplifier() + 1;
        return settings.capacity.get() + strengthLevels * settings.strengthBonus.get();
    }

    /** The Heavy Load level for a carried weight and capacity, 0 to 4. */
    public static int levelFor(double carried, double capacity) {
        List<InventoryServerConfig.EncumbranceSettings.LevelSettings> levels = InventoryServerConfig.get().encumbrance.levels;
        int level = UNENCUMBERED;
        for (int index = 0; index < levels.size(); index++) {
            if (carried > capacity * levels.get(index).at.get()) {
                level = index + 1;
            }
        }
        return level;
    }

    /** This player's Heavy Load level right now. */
    public static int level(Player player) {
        if (!isTracked(player)) {
            return UNENCUMBERED;
        }
        return levelFor(CarriedWeight.of(player), capacity(player));
    }

    /** The settings of a Heavy Load level, or nothing for level 0. */
    public static Optional<InventoryServerConfig.EncumbranceSettings.LevelSettings> settingsOf(int level) {
        List<InventoryServerConfig.EncumbranceSettings.LevelSettings> levels = InventoryServerConfig.get().encumbrance.levels;
        return level <= UNENCUMBERED || level > levels.size() ? Optional.empty() : Optional.of(levels.get(level - 1));
    }

    /** Whether weight matters for this player: encumbrance is on and they're in survival or adventure. */
    public static boolean isTracked(Player player) {
        return InventoryServerConfig.get().encumbrance.isEnabled.get() && !player.isCreative() && !player.isSpectator();
    }
}
