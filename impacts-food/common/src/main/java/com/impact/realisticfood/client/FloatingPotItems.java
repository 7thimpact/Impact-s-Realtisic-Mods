package com.impact.realisticfood.client;

import com.impact.realisticfood.boiling.ClientBoilingPots;
import com.impact.realisticfood.config.FoodClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

/**
 * Small copies of what's in each pot the server reported, lying flat on the water like campfire food, set around the
 * middle, bobbing and turning slowly.
 */
public final class FloatingPotItems {
    private static final float ITEM_SCALE = 0.3F;
    private static final double RING_RADIUS = 0.18;
    private static final double LIFT_ABOVE_WATER = 0.02;
    private static final double BOB_HEIGHT = 0.015;
    private static final double BOB_SPEED = 0.12;
    private static final float TURN_DEGREES_PER_TICK = 1.5F;
    private static final float FLAT = 90.0F;

    private FloatingPotItems() {
    }

    /** Draws every pot's floating items, with the pose stack at the camera (as level rendering stages give it). */
    public static void render(PoseStack poseStack, Vec3 camera, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || !FoodClientConfig.get().boiling.areFloatingItemsShown.get()) {
            return;
        }
        double time = level.getGameTime() + partialTick;
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        for (Map.Entry<BlockPos, ClientBoilingPots.PotView> pot : ClientBoilingPots.activePots(level.getGameTime()).entrySet()) {
            int light = LevelRenderer.getLightColor(level, pot.getKey());
            renderPot(poseStack, buffers, camera, pot.getValue(), time, light, level);
        }
        buffers.endBatch();
    }

    private static void renderPot(PoseStack poseStack, MultiBufferSource buffers, Vec3 camera, ClientBoilingPots.PotView pot, double time,
                                  int light, ClientLevel level) {
        List<ItemStack> items = pot.floatingItems();
        for (int index = 0; index < items.size(); index++) {
            double angle = 2.0 * Math.PI * index / items.size();
            double radius = items.size() == 1 ? 0.0 : RING_RADIUS;
            double bob = Math.sin(time * BOB_SPEED + index * 1.7) * BOB_HEIGHT;
            Vec3 surface = pot.surfaceCenter();
            poseStack.pushPose();
            poseStack.translate(surface.x - camera.x + Math.cos(angle) * radius, surface.y - camera.y + LIFT_ABOVE_WATER + bob,
                    surface.z - camera.z + Math.sin(angle) * radius);
            poseStack.mulPose(Axis.YP.rotationDegrees((float) (time * TURN_DEGREES_PER_TICK) + index * 45.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(FLAT));
            poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
            Minecraft.getInstance().getItemRenderer().renderStatic(items.get(index), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                    poseStack, buffers, level, index);
            poseStack.popPose();
        }
    }
}
