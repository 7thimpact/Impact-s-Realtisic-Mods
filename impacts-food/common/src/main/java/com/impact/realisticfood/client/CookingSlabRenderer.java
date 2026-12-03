package com.impact.realisticfood.client;

import com.impact.realisticfood.slab.CookingSlabBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Draws the food on a Cooking Slab: up to 4 items lying flat on its top, one in each quarter, like a campfire's. */
public final class CookingSlabRenderer implements BlockEntityRenderer<CookingSlabBlockEntity> {
    // Just above the half-height top, so the food never flickers into it.
    private static final double TOP_HEIGHT = 0.51;
    private static final double QUARTER_OFFSET = 0.25;
    private static final float FOOD_SCALE = 0.375F;
    private static final float LYING_FLAT_DEGREES = 90.0F;
    private static final float DEGREES_PER_SPOT = 90.0F;
    private static final double[][] SPOT_CENTERS = {
            {-QUARTER_OFFSET, -QUARTER_OFFSET}, {QUARTER_OFFSET, -QUARTER_OFFSET}, {QUARTER_OFFSET, QUARTER_OFFSET}, {-QUARTER_OFFSET, QUARTER_OFFSET}};

    private final ItemRenderer itemRenderer;

    public CookingSlabRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = Minecraft.getInstance().getItemRenderer();
    }

    @Override
    public void render(CookingSlabBlockEntity slab, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        List<ItemStack> food = slab.food();
        int seed = (int) slab.getBlockPos().asLong();
        for (int spot = 0; spot < food.size() && spot < SPOT_CENTERS.length; spot++) {
            ItemStack stack = food.get(spot);
            if (stack.isEmpty()) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(0.5 + SPOT_CENTERS[spot][0], TOP_HEIGHT, 0.5 + SPOT_CENTERS[spot][1]);
            poseStack.mulPose(Axis.YP.rotationDegrees(DEGREES_PER_SPOT * spot));
            poseStack.mulPose(Axis.XP.rotationDegrees(LYING_FLAT_DEGREES));
            poseStack.scale(FOOD_SCALE, FOOD_SCALE, FOOD_SCALE);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, poseStack, buffers, slab.getLevel(), seed + spot);
            poseStack.popPose();
        }
    }
}
