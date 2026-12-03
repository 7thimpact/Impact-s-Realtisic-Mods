package com.impact.realisticinventory.forge.client;

import com.impact.lib.ResourceIds;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.chest.MaterialChestBlock;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;

/**
 * Vanilla's chest renderer (model, lid and opening animation) with Inventory's chest textures: each chest block names its
 * texture, {@code impactsinventory:entity/chest/<name>}, with {@code _left} and {@code _right} for the halves of a double
 * chest. Vanilla's chest atlas picks up every texture under {@code textures/entity/chest/}, Inventory's included.
 */
public final class MaterialChestRenderer<T extends ChestBlockEntity> extends ChestRenderer<T> {
    private static final String TEXTURE_FOLDER = "entity/chest/";

    public MaterialChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Material getMaterial(T chest, ChestType type) {
        if (!(chest.getBlockState().getBlock() instanceof MaterialChestBlock block)) {
            return super.getMaterial(chest, type);
        }
        String suffix = switch (type) {
            case SINGLE -> "";
            case LEFT -> "_left";
            case RIGHT -> "_right";
        };
        return new Material(Sheets.CHEST_SHEET, ResourceIds.of(InventoryMod.MOD_ID, TEXTURE_FOLDER + block.textureName() + suffix));
    }
}
