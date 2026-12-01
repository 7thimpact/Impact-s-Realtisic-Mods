package com.impact.realisticvitality.client;

import com.impact.realisticvitality.thirst.DrinkValue;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

/**
 * A food's or drink's thirst as a row of water drops, shown under AppleSkin's food icons when AppleSkin is installed
 * (instead of the thirst text, which stays off for immersion).
 */
public record WaterDropsTooltip(DrinkValue value) implements TooltipComponent {
}
