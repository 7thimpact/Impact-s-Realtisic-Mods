package com.impact.realisticinventory.client;

import com.impact.realisticinventory.cart.CartEntity;
import com.impact.realisticinventory.cart.CartKind;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Draws a cart and, in its tray or bed, the first few stacks inside it. */
public final class CartRenderer extends EntityRenderer<CartEntity> {
    private static final float PIXEL = 1.0F / 16.0F;
    private static final float ITEM_SCALE = 0.6F;
    private static final float ITEM_SPREAD = 0.22F;
    private static final float WHEELBARROW_ITEMS_HEIGHT = 7.5F * PIXEL;
    private static final float WAGON_ITEMS_HEIGHT = 10.0F * PIXEL;
    private static final float WAGON_ITEM_SPREAD = 0.45F;

    private final CartKind kind;
    private final ModelPart model;
    private final ItemRenderer itemRenderer;

    public CartRenderer(EntityRendererProvider.Context context, CartKind kind) {
        super(context);
        this.kind = kind;
        this.model = context.bakeLayer(CartModels.layerFor(kind));
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(CartEntity cart, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        model.render(poseStack, buffers.getBuffer(RenderType.entityCutout(getTextureLocation(cart))), light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        renderContents(cart, poseStack, buffers, light);
        poseStack.popPose();
        super.render(cart, yaw, partialTick, poseStack, buffers, light);
    }

    // Up to four stacks in a 2 by 2 square on the tray floor or the wagon's bed.
    private void renderContents(CartEntity cart, PoseStack poseStack, MultiBufferSource buffers, int light) {
        List<ItemStack> shown = cart.shownStacks();
        boolean isWagon = kind == CartKind.WAGON;
        float spread = isWagon ? WAGON_ITEM_SPREAD : ITEM_SPREAD;
        for (int index = 0; index < shown.size(); index++) {
            float x = (index % 2 == 0 ? -1 : 1) * spread;
            float z = (index < 2 ? -1 : 1) * spread;
            poseStack.pushPose();
            poseStack.translate(x, isWagon ? WAGON_ITEMS_HEIGHT : WHEELBARROW_ITEMS_HEIGHT, z);
            poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
            itemRenderer.renderStatic(shown.get(index), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, poseStack, buffers, cart.level(),
                    cart.getId() + index);
            poseStack.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(CartEntity cart) {
        return CartModels.textureFor(kind);
    }
}
