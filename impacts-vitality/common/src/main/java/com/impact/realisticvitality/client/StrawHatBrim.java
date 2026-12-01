package com.impact.realisticvitality.client;

import com.impact.lib.ResourceIds;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.player.Headwear;
import com.impact.realisticvitality.registry.VitalityItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/**
 * The Straw Hat's wide flat brim, drawn around the head of a player wearing one (in the helmet slot or Curios's head
 * slot) on top of the hat's own armor layer, which is its crown. In the head's coordinates the head spans x and z -4 to
 * 4 and y -8 (its top) to 0; the brim rings it at the hat band, 4 pixels out on every side.
 */
public final class StrawHatBrim<T extends Player, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceIds.of(VitalityMod.MOD_ID, "straw_hat_brim"), "main");
    private static final ResourceLocation TEXTURE = ResourceIds.of(VitalityMod.MOD_ID, "textures/entity/straw_hat_brim.png");
    private static final String BRIM = "brim";
    private static final int TEXTURE_WIDTH = 64;
    private static final int TEXTURE_HEIGHT = 32;
    private final ModelPart brim;

    public StrawHatBrim(RenderLayerParent<T, M> parent, EntityModelSet models) {
        super(parent);
        this.brim = models.bakeLayer(LAYER).getChild(BRIM);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild(BRIM, CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -6.0F, -8.0F, 16, 1, 16), PartPose.ZERO);
        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, T player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        boolean isWearingHat = Headwear.find(player, stack -> stack.is(VitalityItems.strawHat())).isPresent();
        if (!isWearingHat || player.isInvisible()) {
            return;
        }
        poseStack.pushPose();
        getParentModel().getHead().translateAndRotate(poseStack);
        brim.render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
