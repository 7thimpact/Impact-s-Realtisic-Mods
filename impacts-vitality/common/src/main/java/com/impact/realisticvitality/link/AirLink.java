package com.impact.realisticvitality.link;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What Vitality needs from Thin Air, which owns air quality. The loader module implements it with Thin Air's API. */
public interface AirLink {
    /** Thin Air's four air qualities, best first. */
    enum Quality {
        /** Breathable, refills air. */
        GREEN,
        /** Breathable, but air doesn't refill. */
        BLUE,
        /** Air runs out without breathing equipment. */
        YELLOW,
        /** Air runs out without heavy breathing equipment. */
        RED;

        public boolean isBreathable() {
            return this == GREEN || this == BLUE;
        }
    }

    Quality qualityAt(Level level, Vec3 position);

    /** Whether Thin Air's air applies to this entity at all (not creative, not immune). */
    boolean isSensitive(LivingEntity entity);
}
