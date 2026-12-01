package com.impact.realisticvitality.forge.client.compat;

import com.impact.realisticvitality.client.ClientVitality;
import com.impact.realisticvitality.client.ClientWaterDropsTooltip;
import com.impact.realisticvitality.client.ThirstHud;
import com.impact.realisticvitality.client.WaterDropsTooltip;
import com.impact.realisticvitality.config.VitalityNeed;
import com.impact.realisticvitality.thirst.DrinkValues;
import com.mojang.datafixers.util.Either;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;

import java.util.List;
import java.util.Locale;

/**
 * With AppleSkin installed, Vitality shows thirst its way: water drops under AppleSkin's food icons on tooltips, and the
 * thirst row flashing what a held drink would restore. Uses only Forge's events and Vitality's own art, so nothing of
 * AppleSkin's is loaded or needed.
 */
public final class AppleSkinCompat {
    public static final String APPLESKIN_MOD_ID = "appleskin";
    private static final String APPLESKIN_PACKAGE = "squeek.appleskin";

    private AppleSkinCompat() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(AppleSkinCompat::onRegisterTooltipComponents);
        if (!ModList.get().isLoaded(APPLESKIN_MOD_ID)) {
            return;
        }
        ThirstHud.showDrinkPreview(true);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, AppleSkinCompat::onGatherTooltip);
    }

    private static void onRegisterTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(WaterDropsTooltip.class, ClientWaterDropsTooltip::new);
    }

    // After AppleSkin added its food icons (this runs late), the drops go right under them.
    private static void onGatherTooltip(RenderTooltipEvent.GatherComponents event) {
        if (!ClientVitality.isNeedOn(VitalityNeed.THIRST)) {
            return;
        }
        DrinkValues.of(event.getItemStack()).filter(value -> value.thirst() != 0).ifPresent(value -> {
            List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
            elements.add(indexAfterAppleSkin(elements), Either.right(new WaterDropsTooltip(value)));
        });
    }

    private static int indexAfterAppleSkin(List<Either<FormattedText, TooltipComponent>> elements) {
        for (int index = elements.size() - 1; index >= 0; index--) {
            boolean isAppleSkins = elements.get(index).right()
                    .map(component -> component.getClass().getName().toLowerCase(Locale.ROOT).startsWith(APPLESKIN_PACKAGE))
                    .orElse(false);
            if (isAppleSkins) {
                return index + 1;
            }
        }
        return Math.min(1, elements.size());
    }
}
