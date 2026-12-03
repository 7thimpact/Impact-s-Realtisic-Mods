package com.impact.realisticinventory.client;

import com.impact.lib.ResourceIds;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.cart.CartKind;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * The carts' models, in pixels with the cart's front toward -Z: a wheelbarrow is a tray over one front wheel with two
 * handles and two legs at the back; the Wagon is a bed with low sides on four wheels and a tongue in front. Each model
 * uses one plain texture, so every box takes its corner of it. Each wheel is its own part, turning on its axle.
 */
public final class CartModels {
    private static final String MAIN_LAYER = "main";
    private static final int TEXTURE_SIZE = 128;
    /** The wheel parts, in the order they're fitted: a wheelbarrow's one, then the Wagon's front left, front right, back left and back right. */
    public static final List<String> WHEEL_PARTS = List.of("wheel_front_left", "wheel_front_right", "wheel_back_left", "wheel_back_right");

    private CartModels() {
    }

    public static ModelLayerLocation layerFor(CartKind kind) {
        return new ModelLayerLocation(ResourceIds.of(InventoryMod.MOD_ID, kind.path), MAIN_LAYER);
    }

    public static ResourceLocation textureFor(CartKind kind) {
        return ResourceIds.of(InventoryMod.MOD_ID, "textures/entity/" + kind.path + ".png");
    }

    public static LayerDefinition definitionFor(CartKind kind) {
        return kind == CartKind.WAGON ? wagon() : wheelbarrow();
    }

    private static LayerDefinition wheelbarrow() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("tray_floor", box(-6.0F, -7.0F, -6.0F, 12, 1, 12), PartPose.ZERO);
        root.addOrReplaceChild("tray_left", box(-7.0F, -11.0F, -7.0F, 1, 5, 14), PartPose.ZERO);
        root.addOrReplaceChild("tray_right", box(6.0F, -11.0F, -7.0F, 1, 5, 14), PartPose.ZERO);
        root.addOrReplaceChild("tray_front", box(-6.0F, -11.0F, -7.0F, 12, 5, 1), PartPose.ZERO);
        root.addOrReplaceChild("tray_back", box(-6.0F, -11.0F, 6.0F, 12, 5, 1), PartPose.ZERO);
        root.addOrReplaceChild(WHEEL_PARTS.get(0), box(-1.0F, -3.0F, -3.0F, 2, 6, 6), PartPose.offset(0.0F, -3.0F, -8.0F));
        root.addOrReplaceChild("handle_left", box(-6.0F, -8.0F, 6.0F, 1, 1, 12), PartPose.ZERO);
        root.addOrReplaceChild("handle_right", box(5.0F, -8.0F, 6.0F, 1, 1, 12), PartPose.ZERO);
        root.addOrReplaceChild("leg_left", box(-6.0F, -6.0F, 4.0F, 1, 6, 1), PartPose.ZERO);
        root.addOrReplaceChild("leg_right", box(5.0F, -6.0F, 4.0F, 1, 6, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    private static LayerDefinition wagon() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("bed", box(-12.0F, -9.0F, -16.0F, 24, 2, 32), PartPose.ZERO);
        root.addOrReplaceChild("side_left", box(-13.0F, -14.0F, -16.0F, 1, 7, 32), PartPose.ZERO);
        root.addOrReplaceChild("side_right", box(12.0F, -14.0F, -16.0F, 1, 7, 32), PartPose.ZERO);
        root.addOrReplaceChild("front", box(-12.0F, -14.0F, -17.0F, 24, 5, 1), PartPose.ZERO);
        root.addOrReplaceChild("back", box(-12.0F, -14.0F, 16.0F, 24, 5, 1), PartPose.ZERO);
        root.addOrReplaceChild(WHEEL_PARTS.get(0), box(-15.0F, -5.0F, -5.0F, 2, 10, 10), PartPose.offset(0.0F, -5.0F, -10.0F));
        root.addOrReplaceChild(WHEEL_PARTS.get(1), box(13.0F, -5.0F, -5.0F, 2, 10, 10), PartPose.offset(0.0F, -5.0F, -10.0F));
        root.addOrReplaceChild(WHEEL_PARTS.get(2), box(-15.0F, -5.0F, -5.0F, 2, 10, 10), PartPose.offset(0.0F, -5.0F, 10.0F));
        root.addOrReplaceChild(WHEEL_PARTS.get(3), box(13.0F, -5.0F, -5.0F, 2, 10, 10), PartPose.offset(0.0F, -5.0F, 10.0F));
        root.addOrReplaceChild("tongue", box(-1.0F, -8.0F, -32.0F, 2, 2, 16), PartPose.ZERO);
        return LayerDefinition.create(mesh, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    private static CubeListBuilder box(float x, float y, float z, int width, int height, int depth) {
        return CubeListBuilder.create().texOffs(0, 0).addBox(x, y, z, width, height, depth);
    }
}
