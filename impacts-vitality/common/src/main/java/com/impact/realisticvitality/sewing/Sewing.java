package com.impact.realisticvitality.sewing;

import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.registry.VitalityTags;
import com.impact.realisticvitality.temperature.ArmorLining;
import com.impact.realisticvitality.temperature.Linings;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;

import java.util.Optional;

/**
 * The Sewing Table's rules: armor, a lining material and thread sew that lining in (replacing any other); armor and
 * shears cut its lining out. The anvil and Crafting's Bone Needle stay as other ways to sew one in.
 */
public final class Sewing {
    private Sewing() {
    }

    public static Optional<SewingJob> jobFor(ItemStack armor, ItemStack material, ItemStack thread) {
        if (!Linings.areOn() || !(armor.getItem() instanceof ArmorItem)) {
            return Optional.empty();
        }
        if (material.getItem() instanceof ShearsItem) {
            return cuttingOut(armor);
        }
        return sewingIn(armor, material, thread);
    }

    private static Optional<SewingJob> cuttingOut(ItemStack armor) {
        if (ArmorLining.of(armor).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new SewingJob(ArmorLining.removedFrom(armor), 0, 0, true));
    }

    private static Optional<SewingJob> sewingIn(ItemStack armor, ItemStack material, ItemStack thread) {
        Optional<ArmorLining> lining = ArmorLining.ofMaterial(material);
        if (lining.isEmpty() || ArmorLining.of(armor).equals(lining)) {
            return Optional.empty();
        }
        int materialNeeded = lining.get().materialCount();
        int threadNeeded = VitalityServerConfig.get().insulation.sewingThreadUsed.get();
        boolean hasThread = threadNeeded == 0 || (thread.is(VitalityTags.SEWING_THREAD) && thread.getCount() >= threadNeeded);
        if (material.getCount() < materialNeeded || !hasThread) {
            return Optional.empty();
        }
        return Optional.of(new SewingJob(lining.get().sewnInto(armor), materialNeeded, threadNeeded, false));
    }

    public static boolean isMaterial(ItemStack stack) {
        return stack.getItem() instanceof ShearsItem || ArmorLining.ofMaterial(stack).isPresent();
    }

    public static boolean isThread(ItemStack stack) {
        return stack.is(VitalityTags.SEWING_THREAD);
    }
}
