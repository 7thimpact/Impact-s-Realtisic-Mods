package com.impact.realisticinventory.forge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.Map;

/** Draws a chest item as its chest, closed, the way vanilla draws its own chest items: through the block entity's renderer. */
public final class ChestItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static ChestItemRenderer instance;
    private final Map<Block, BlockEntity> shownChests = new HashMap<>();

    private ChestItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static ChestItemRenderer instance() {
        if (instance == null) {
            instance = new ChestItemRenderer();
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        if (!(stack.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof EntityBlock entityBlock)) {
            return;
        }
        BlockEntity shown = shownChests.computeIfAbsent(item.getBlock(),
                block -> entityBlock.newBlockEntity(BlockPos.ZERO, block.defaultBlockState()));
        if (shown != null) {
            Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(shown, poseStack, buffers, light, overlay);
        }
    }
}
