package com.impact.realisticvitality.forge.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.moddiscovery.ModFileInfo;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Whether Thirst Was Taken 2 still has the method Vitality's water grading hook ({@code ThirstSamplingMixin}) injects
 * into, as Vitality knows it: {@code static WaterQuality WaterPurity.sampleAt(Level, BlockPos)}. That class is outside
 * Thirst Was Taken 2's API, so an update may change it. Read from the mod's jar without loading anything, so the mixin
 * plugin can ask before any of its classes load, and the mod can report the answer when it starts.
 */
public final class ThirstSamplingTarget {
    private static final String THIRST_WAS_TAKEN_2_MOD_ID = "thirstwastaken2";
    private static final String TARGET_CLASS_FILE = "com/thirstwastaken2/purity/WaterPurity.class";
    private static final String TARGET_METHOD = "sampleAt";
    private static final String TARGET_DESCRIPTOR =
            "(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lcom/thirstwastaken2/purity/WaterQuality;";

    private static volatile Optional<String> problem;

    private ThirstSamplingTarget() {
    }

    /** Why the hook can't apply, or nothing when it can. Worked out once. */
    public static Optional<String> problem() {
        Optional<String> known = problem;
        if (known != null) {
            return known;
        }
        Optional<String> found = findProblem();
        problem = found;
        return found;
    }

    private static Optional<String> findProblem() {
        LoadingModList loadedMods = LoadingModList.get();
        ModFileInfo modFile = loadedMods == null ? null : loadedMods.getModFileById(THIRST_WAS_TAKEN_2_MOD_ID);
        if (modFile == null) {
            return Optional.of("Thirst Was Taken 2 is not installed");
        }
        Path classFile = modFile.getFile().findResource(TARGET_CLASS_FILE);
        if (!Files.exists(classFile)) {
            return Optional.of("WaterPurity is missing from Thirst Was Taken 2");
        }
        try (InputStream input = Files.newInputStream(classFile)) {
            ClassNode targetClass = new ClassNode();
            new ClassReader(input).accept(targetClass, ClassReader.SKIP_CODE);
            boolean hasTarget = targetClass.methods.stream().anyMatch(ThirstSamplingTarget::isTarget);
            return hasTarget ? Optional.empty() : Optional.of("WaterPurity.sampleAt(Level, BlockPos) changed in Thirst Was Taken 2");
        } catch (IOException unreadable) {
            return Optional.of("WaterPurity could not be read: " + unreadable.getMessage());
        }
    }

    private static boolean isTarget(MethodNode method) {
        boolean isStatic = (method.access & Opcodes.ACC_STATIC) != 0;
        return isStatic && method.name.equals(TARGET_METHOD) && method.desc.equals(TARGET_DESCRIPTOR);
    }
}
