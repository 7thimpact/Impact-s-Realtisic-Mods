package com.impact.realisticinventory.cart;

import com.impact.realisticinventory.lang.InventoryTranslations;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** A cart's item: used on the top of a block, it places the cart there, facing the way the player faces. */
public final class CartItem extends Item {
    private final CartKind kind;

    public CartItem(CartKind kind) {
        super(new Item.Properties().stacksTo(1));
        this.kind = kind;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockPos above = context.getClickedPos().relative(context.getClickedFace());
        CartEntity cart = new CartEntity(Carts.entityType(kind), level);
        float yaw = context.getPlayer() == null ? 0.0F : context.getPlayer().getYRot();
        cart.moveTo(above.getX() + 0.5, above.getY(), above.getZ() + 0.5, yaw, 0.0F);
        if (!level.noCollision(cart, cart.getBoundingBox())) {
            return InteractionResult.FAIL;
        }
        level.addFreshEntity(cart);
        level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, above);
        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(InventoryTranslations.CART_TOOLTIP).withStyle(ChatFormatting.GRAY));
        if (kind.hasDeck()) {
            tooltip.add(Component.translatable(InventoryTranslations.WAGON_DECK_TOOLTIP).withStyle(ChatFormatting.GRAY));
        }
    }
}
