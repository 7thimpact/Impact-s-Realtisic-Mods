package com.impact.realisticinventory.client;

import com.impact.realisticinventory.cart.CartEntity;
import com.impact.realisticinventory.cart.CartKind;
import com.impact.realisticinventory.cart.DeckSpots;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Draws a cart (with the wheels fitted so far, turning as it rolls) and, in its tray or bed, the first few stacks inside it; a Wagon with blocks on its deck shows those blocks instead. */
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
    private final BlockRenderDispatcher blockRenderer;

    public CartRenderer(EntityRendererProvider.Context context, CartKind kind) {
        super(context);
        this.kind = kind;
        this.model = context.bakeLayer(CartModels.layerFor(kind));
        this.itemRenderer = context.getItemRenderer();
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(CartEntity cart, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseWheels(cart, partialTick);
        model.render(poseStack, buffers.getBuffer(RenderType.entityCutout(getTextureLocation(cart))), light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        if (cart.deck().isEmpty()) {
            renderContents(cart, poseStack, buffers, light);
        } else {
            renderDeck(cart, poseStack, buffers, light);
        }
        poseStack.popPose();
        super.render(cart, yaw, partialTick, poseStack, buffers, light);
    }

    // Only the wheels already fitted show, each turned as far as the cart has rolled.
    private void poseWheels(CartEntity cart, float partialTick) {
        float turn = cart.wheelTurnRadians(partialTick);
        for (int wheel = 0; wheel < kind.wheelCount; wheel++) {
            ModelPart part = model.getChild(CartModels.WHEEL_PARTS.get(wheel));
            part.visible = wheel < cart.wheelsFitted();
            part.xRot = turn;
        }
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

    // Each block at half size on its spot; DeckSpots shares this frame with the entity, so aiming picks the block drawn.
    // Forge deprecates this renderSingleBlock for its model-data version; vanilla's is the one loader-independent code can call.
    @SuppressWarnings("deprecation")
    private void renderDeck(CartEntity cart, PoseStack poseStack, MultiBufferSource buffers, int light) {
        for (int spot = 0; spot < DeckSpots.SPOT_COUNT; spot++) {
            int drawnSpot = spot;
            cart.deck().at(spot).ifPresent(block -> {
                Vec3 corner = DeckSpots.corner(drawnSpot);
                poseStack.pushPose();
                poseStack.translate(corner.x, corner.y, corner.z);
                poseStack.scale((float) DeckSpots.SPOT_SIZE, (float) DeckSpots.SPOT_SIZE, (float) DeckSpots.SPOT_SIZE);
                blockRenderer.renderSingleBlock(block.state(), poseStack, buffers, light, OverlayTexture.NO_OVERLAY);
                poseStack.popPose();
            });
        }
    }

    @Override
    public ResourceLocation getTextureLocation(CartEntity cart) {
        return CartModels.textureFor(kind);
    }
}
