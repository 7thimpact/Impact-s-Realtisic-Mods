package com.impact.lib.forge.compat.curios;

import com.impact.lib.gloves.GloveSlotBackend;
import com.impact.lib.gloves.Gloves;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

/** Gloves are worn in Curios's hands slot (Lib's data gives every player one). */
public final class CuriosGloveSlot implements GloveSlotBackend {
    public static final String HANDS_SLOT_TYPE = "hands";

    @Override
    public ItemStack wornGloves(Player player) {
        return CuriosApi.getCuriosInventory(player).resolve()
                .flatMap(curios -> curios.findFirstCurio(stack -> stack.is(Gloves.GLOVES)))
                .map(SlotResult::stack)
                .orElse(ItemStack.EMPTY);
    }
}
