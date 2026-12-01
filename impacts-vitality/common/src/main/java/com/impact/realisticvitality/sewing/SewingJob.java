package com.impact.realisticvitality.sewing;

import net.minecraft.world.item.ItemStack;

/**
 * What the Sewing Table would make from its slots, and what making it takes: lining material and thread are used up,
 * and shears (cutting a lining out) wear by one point.
 */
public record SewingJob(ItemStack result, int materialUsed, int threadUsed, boolean wearsShears) {
}
