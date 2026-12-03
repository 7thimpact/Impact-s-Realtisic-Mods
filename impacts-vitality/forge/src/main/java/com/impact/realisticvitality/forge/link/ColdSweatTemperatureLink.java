package com.impact.realisticvitality.forge.link;

import com.impact.realisticvitality.link.TemperatureLink;
import com.momosoftworks.coldsweat.api.util.Temperature;
import net.minecraft.world.entity.player.Player;

/**
 * Vitality's link to Cold Sweat, through {@link Temperature#get}. Freezing and overheating are the same body
 * temperatures at which Cold Sweat's own hurt tick deals cold or hot damage. One reading cannot be both.
 */
public final class ColdSweatTemperatureLink implements TemperatureLink {
    /** Cold Sweat deals cold damage at this body temperature and below. */
    private static final double FREEZING_BODY_TEMPERATURE = -100.0;
    /** Cold Sweat deals hot damage at this body temperature and above. */
    private static final double OVERHEATING_BODY_TEMPERATURE = 100.0;

    @Override
    public BodyStrain bodyStrain(Player player) {
        double bodyTemperature = Temperature.get(player, Temperature.Trait.BODY);
        if (bodyTemperature <= FREEZING_BODY_TEMPERATURE) {
            return BodyStrain.COLD;
        }
        if (bodyTemperature >= OVERHEATING_BODY_TEMPERATURE) {
            return BodyStrain.HOT;
        }
        return BodyStrain.NONE;
    }
}
