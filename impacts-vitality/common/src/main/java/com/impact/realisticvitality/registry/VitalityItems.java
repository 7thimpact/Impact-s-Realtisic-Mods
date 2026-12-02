package com.impact.realisticvitality.registry;

import com.impact.lib.ImpactsLib;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.lib.registry.CreativeTabs;
import com.impact.lib.registry.ModRegistrar;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.item.AirTankItem;
import com.impact.realisticvitality.item.BottledAirItem;
import com.impact.realisticvitality.item.BreathingMaskItem;
import com.impact.realisticvitality.item.HandAirPumpItem;
import com.impact.realisticvitality.item.HydrationPackItem;
import com.impact.realisticvitality.item.LooseAirTankItem;
import com.impact.realisticvitality.item.PressureGaugeItem;
import com.impact.realisticvitality.item.RetiredItem;
import com.impact.realisticvitality.item.StrawArmorMaterial;
import com.impact.realisticvitality.item.WaterContainerItem;
import com.impact.realisticvitality.item.RetiredItems;
import com.impact.realisticvitality.thirst.WaterContainer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Vitality's items and its creative tab. */
public final class VitalityItems {
    private static final Map<WaterContainer, Supplier<WaterContainerItem>> CONTAINERS = new EnumMap<>(WaterContainer.class);
    private static final Map<BreathingMask, Supplier<BreathingMaskItem>> MASKS = new EnumMap<>(BreathingMask.class);
    private static final Map<AirTank, Supplier<AirTankItem>> TANKS = new EnumMap<>(AirTank.class);
    private static final Map<String, Supplier<RetiredItem>> RETIRED = new LinkedHashMap<>();
    private static volatile Supplier<ArmorItem> strawHat;
    private static volatile Supplier<HandAirPumpItem> handAirPump;
    private static volatile Supplier<BottledAirItem> bottledAir;
    private static volatile Supplier<LooseAirTankItem> looseAirTank;
    private static volatile Supplier<PressureGaugeItem> pressureGauge;

    private VitalityItems() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        ModRegistrar registrar = LoaderPlatform.current().registrar(VitalityMod.MOD_ID);
        for (WaterContainer container : WaterContainer.values()) {
            CONTAINERS.put(container, registrar.register(Registries.ITEM, container.itemPath, () -> newContainerItem(container)));
        }
        strawHat = registrar.register(Registries.ITEM, "straw_hat", () -> new ArmorItem(StrawArmorMaterial.INSTANCE, ArmorItem.Type.HELMET, new Item.Properties()));
        for (BreathingMask mask : BreathingMask.values()) {
            MASKS.put(mask, registrar.register(Registries.ITEM, mask.itemPath, () -> new BreathingMaskItem(mask, maskProperties(mask))));
        }
        for (AirTank tank : AirTank.values()) {
            TANKS.put(tank, registrar.register(Registries.ITEM, tank.itemPath, () -> new AirTankItem(tank, new Item.Properties())));
        }
        handAirPump = registrar.register(Registries.ITEM, "hand_air_pump", HandAirPumpItem::new);
        bottledAir = registrar.register(Registries.ITEM, "bottled_air", BottledAirItem::new);
        pressureGauge = registrar.register(Registries.ITEM, "pressure_gauge", PressureGaugeItem::new);
        // Registered even without Crafting, so worlds keep it; only Crafting's recipes and hammering make and finish one.
        looseAirTank = registrar.register(Registries.ITEM, "loose_air_tank", LooseAirTankItem::new);
        RetiredItems.all().forEach((path, replacement) -> RETIRED.put(path, registrar.register(Registries.ITEM, path, () -> new RetiredItem(replacement))));
        CreativeTabs.register(VitalityMod.MOD_ID, () -> new ItemStack(container(WaterContainer.TIDEBOUND_CANTEEN)),
                VitalityItems::creativeTabItems);
    }

    public static WaterContainerItem container(WaterContainer container) {
        return CONTAINERS.get(container).get();
    }

    public static ArmorItem strawHat() {
        return strawHat.get();
    }

    public static BreathingMaskItem mask(BreathingMask mask) {
        return MASKS.get(mask).get();
    }

    /** Everything worn on the head: every breathing mask and the Straw Hat (they also fit Curios's head slot). */
    public static List<Item> headwear() {
        List<Item> headwear = new ArrayList<>();
        Arrays.stream(BreathingMask.values()).forEach(mask -> headwear.add(mask(mask)));
        headwear.add(strawHat());
        return headwear;
    }

    public static LooseAirTankItem looseAirTank() {
        return looseAirTank.get();
    }

    public static AirTankItem tank(AirTank tank) {
        return TANKS.get(tank).get();
    }

    public static HandAirPumpItem handAirPump() {
        return handAirPump.get();
    }

    public static BottledAirItem bottledAir() {
        return bottledAir.get();
    }

    public static PressureGaugeItem pressureGauge() {
        return pressureGauge.get();
    }

    public static List<Item> containers() {
        return Arrays.stream(WaterContainer.values()).<Item>map(VitalityItems::container).toList();
    }

    /** Every item Vitality no longer makes, kept so old worlds load. */
    public static List<RetiredItem> retired() {
        return RETIRED.values().stream().map(Supplier::get).toList();
    }

    public static List<Item> creativeTabItems() {
        List<Item> items = new ArrayList<>(containers());
        VitalityBlocks.all().forEach(block -> items.add(block.asItem()));
        items.add(strawHat());
        Arrays.stream(BreathingMask.values()).map(VitalityItems::mask).forEach(items::add);
        items.add(handAirPump());
        items.add(bottledAir());
        items.add(pressureGauge());
        if (ImpactsLib.isLoaded(VitalityMod.CRAFTING_MOD_ID)) {
            items.add(looseAirTank());
        }
        Arrays.stream(AirTank.values()).map(VitalityItems::tank).forEach(items::add);
        return items;
    }

    // The Netherite Rebreather survives fire and lava, like netherite gear.
    private static Item.Properties maskProperties(BreathingMask mask) {
        Item.Properties properties = new Item.Properties();
        return mask == BreathingMask.NETHERITE_REBREATHER ? properties.fireResistant() : properties;
    }

    private static WaterContainerItem newContainerItem(WaterContainer container) {
        return container.isWorn ? new HydrationPackItem() : new WaterContainerItem(container);
    }
}
