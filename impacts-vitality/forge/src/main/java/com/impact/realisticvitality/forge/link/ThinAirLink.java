package com.impact.realisticvitality.forge.link;

import com.impact.realisticvitality.link.AirLink;
import fuzs.thinair.api.v1.AirQualityHelper;
import fuzs.thinair.api.v1.AirQualityLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Vitality's link to Thin Air, through its API ({@code AirQualityHelper}). */
public final class ThinAirLink implements AirLink {
    @Override
    public Quality qualityAt(Level level, Vec3 position) {
        AirQualityLevel quality = AirQualityHelper.INSTANCE.getAirQualityAtLocation(level, position);
        return switch (quality) {
            case GREEN -> Quality.GREEN;
            case BLUE -> Quality.BLUE;
            case YELLOW -> Quality.YELLOW;
            case RED -> Quality.RED;
        };
    }

    @Override
    public boolean isSensitive(LivingEntity entity) {
        return AirQualityHelper.INSTANCE.isSensitiveToAirQuality(entity);
    }
}
