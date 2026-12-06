package com.impact.realisticvitality.forge.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.moddiscovery.ModFileInfo;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Thirst mixins apply only for the edition that is actually in use. Version 2 wins when both jars are installed, so
 * its water grading hook runs (when {@link ThirstSamplingTarget} finds its target unchanged) and version 1's drink hook
 * does not.
 */
public final class VitalityMixinPlugin implements IMixinConfigPlugin {
    private static final String THIRST_WAS_TAKEN_MOD_ID = "thirst";
    private static final String THIRST_WAS_TAKEN_2_MOD_ID = "thirstwastaken2";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        boolean hasSecondEdition = isLoaded(THIRST_WAS_TAKEN_2_MOD_ID);
        if (mixinClassName.endsWith("ThirstSamplingMixin")) {
            return hasSecondEdition && ThirstSamplingTarget.problem().isEmpty();
        }
        if (mixinClassName.endsWith("ThirstWasTakenDrinkMixin")) {
            return isLoaded(THIRST_WAS_TAKEN_MOD_ID) && !hasSecondEdition;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    private static boolean isLoaded(String modId) {
        LoadingModList loadedMods = LoadingModList.get();
        if (loadedMods == null) {
            return false;
        }
        ModFileInfo modFile = loadedMods.getModFileById(modId);
        return modFile != null;
    }
}
