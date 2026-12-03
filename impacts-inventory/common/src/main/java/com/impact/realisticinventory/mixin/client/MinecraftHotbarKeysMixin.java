package com.impact.realisticinventory.mixin.client;

import com.impact.realisticinventory.inventory.InventoryLayout;
import com.impact.realisticinventory.inventory.InventoryLocks;
import com.impact.realisticinventory.network.InventoryNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * While the locks apply, the hotbar number keys 1 to 4 swap the main hand with that pocket ({@code PocketSwap}): the
 * hand dips out of sight at once and the server swaps the items a moment later. Keys 5 to 9 do nothing. Their presses
 * are used up before vanilla reads them, which leaves other mods' mixins on vanilla's key handling free to apply, and keys
 * bound to other mods' key mappings unaffected.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftHotbarKeysMixin {
    @Shadow
    public LocalPlayer player;

    @Shadow
    @Final
    public Options options;

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void impactsinventory$ignoreHotbarKeys(CallbackInfo callback) {
        if (player == null || !InventoryLocks.isActiveFor(player)) {
            return;
        }
        for (int keyIndex = 0; keyIndex < options.keyHotbarSlots.length; keyIndex++) {
            KeyMapping hotbarKey = options.keyHotbarSlots[keyIndex];
            boolean isPocketKey = keyIndex < InventoryLayout.POCKET_COUNT;
            while (hotbarKey.consumeClick()) {
                if (isPocketKey) {
                    startPocketSwap(keyIndex);
                }
            }
        }
    }

    private void startPocketSwap(int pocket) {
        InventoryNetwork.requestPocketSwap(pocket);
        Minecraft.getInstance().gameRenderer.itemInHandRenderer.itemUsed(InteractionHand.MAIN_HAND);
    }
}
