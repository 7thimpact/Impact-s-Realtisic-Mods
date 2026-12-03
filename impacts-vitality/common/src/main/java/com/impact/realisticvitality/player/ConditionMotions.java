package com.impact.realisticvitality.player;

import com.impact.lib.ResourceIds;
import com.impact.lib.hold.HoldMotion;
import com.impact.lib.hold.WorkMotions;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.link.TemperatureLink;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.WaterContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

import java.util.Optional;

/**
 * Tells Impact's Lib which motion this player shows for thirst and temperature. Two sources, because Lib keeps one
 * motion per source and then picks the highest priority: a sip has to outrank a shiver without erasing it.
 */
public final class ConditionMotions {
    private static final ResourceLocation DRINKING_SOURCE = ResourceIds.of(VitalityMod.MOD_ID, "drinking");
    private static final ResourceLocation TEMPERATURE_SOURCE = ResourceIds.of(VitalityMod.MOD_ID, "temperature");

    private ConditionMotions() {
    }

    public static void update(ServerPlayer player, TemperatureLink temperature) {
        if (VitalityExemptions.isExempt(player)) {
            WorkMotions.show(player, DRINKING_SOURCE, Optional.empty());
            WorkMotions.show(player, TEMPERATURE_SOURCE, Optional.empty());
            return;
        }
        WorkMotions.show(player, DRINKING_SOURCE, drinkingMotion(player));
        WorkMotions.show(player, TEMPERATURE_SOURCE, temperatureMotion(temperature.bodyStrain(player)));
    }

    private static Optional<HoldMotion> drinkingMotion(ServerPlayer player) {
        Item hydrationPack = VitalityItems.container(WaterContainer.HYDRATION_PACK);
        if (!player.getCooldowns().isOnCooldown(hydrationPack)) {
            return Optional.empty();
        }
        return Optional.of(HoldMotion.SIP);
    }

    private static Optional<HoldMotion> temperatureMotion(TemperatureLink.BodyStrain bodyStrain) {
        return switch (bodyStrain) {
            case COLD -> Optional.of(HoldMotion.SHIVER);
            case HOT -> Optional.of(HoldMotion.WIPE_BROW);
            case NONE -> Optional.empty();
        };
    }
}
