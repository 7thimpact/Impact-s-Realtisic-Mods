package com.impact.lib.gloves;

import com.impact.lib.item.ConfiguredDurabilityItem;
import com.impact.lib.lang.LibTranslations;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.IntSupplier;

/** Gloves, worn in Curios's hands slot: they take the splinters and thorns bare hands would, one use each. */
public class GloveItem extends Item implements ConfiguredDurabilityItem {
    private final IntSupplier durability;

    /** Register with a durability above 0 in the properties; the configured one is what counts. */
    public GloveItem(Properties properties, IntSupplier durability) {
        super(properties);
        this.durability = durability;
    }

    @Override
    public int configuredMaxDamage() {
        return durability.getAsInt();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(LibTranslations.GLOVES_TOOLTIP).withStyle(ChatFormatting.GRAY));
    }
}
