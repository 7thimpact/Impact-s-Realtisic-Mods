package com.impact.lib.forge;

import com.impact.lib.gloves.Gloves;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Forge's events for gloves: bare-handed wood and thorns, and the gloves in the Tools tab. */
final class LibGloveEvents {
    private static final int RIPE_BERRY_AGE = 2;

    private LibGloveEvents() {
    }

    static void register(IEventBus modEventBus) {
        modEventBus.addListener(LibGloveEvents::onBuildCreativeTab);
        MinecraftForge.EVENT_BUS.addListener(LibGloveEvents::onBlockBroken);
        MinecraftForge.EVENT_BUS.addListener(LibGloveEvents::onRightClickBlock);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            Gloves.items().forEach(event::accept);
        }
    }

    private static void onBlockBroken(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player) {
            Gloves.onBlockBroken(player, event.getState());
        }
    }

    // Picking ripe sweet berries by hand pricks (vanilla picks them on right-click with any item but bone meal).
    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        boolean isMainHandClick = event.getHand() == InteractionHand.MAIN_HAND;
        if (!(event.getEntity() instanceof ServerPlayer player) || !isMainHandClick || !player.getMainHandItem().isEmpty()) {
            return;
        }
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (state.getBlock() instanceof SweetBerryBushBlock && state.is(Gloves.THORNY_BLOCKS) && state.getValue(SweetBerryBushBlock.AGE) >= RIPE_BERRY_AGE) {
            Gloves.onThornyBlockPicked(player);
        }
    }
}
