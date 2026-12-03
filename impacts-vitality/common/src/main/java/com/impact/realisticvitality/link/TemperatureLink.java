package com.impact.realisticvitality.link;

import net.minecraft.world.entity.player.Player;

/**
 * What Vitality needs from Cold Sweat, which owns body temperature. The loader module implements it. One body
 * temperature cannot be cold and hot at once, so {@link BodyStrain#NONE} is the comfortable state and the default.
 */
public interface TemperatureLink {
    enum BodyStrain {
        NONE,
        COLD,
        HOT
    }

    BodyStrain bodyStrain(Player player);
}
