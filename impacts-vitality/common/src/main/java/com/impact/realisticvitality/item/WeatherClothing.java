package com.impact.realisticvitality.item;

import net.minecraft.world.item.ArmorItem;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** The eight pieces of weather clothing: the Fur set for the cold and the Linen set (with Sandals) for the heat. */
public enum WeatherClothing {
    FUR_HOOD(ClothingArmorMaterial.FUR, ArmorItem.Type.HELMET),
    FUR_COAT(ClothingArmorMaterial.FUR, ArmorItem.Type.CHESTPLATE),
    FUR_TROUSERS(ClothingArmorMaterial.FUR, ArmorItem.Type.LEGGINGS),
    FUR_BOOTS(ClothingArmorMaterial.FUR, ArmorItem.Type.BOOTS),
    LINEN_WRAP(ClothingArmorMaterial.LINEN, ArmorItem.Type.HELMET),
    LINEN_SHIRT(ClothingArmorMaterial.LINEN, ArmorItem.Type.CHESTPLATE),
    LINEN_TROUSERS(ClothingArmorMaterial.LINEN, ArmorItem.Type.LEGGINGS),
    SANDALS(ClothingArmorMaterial.LINEN, ArmorItem.Type.BOOTS);

    public final ClothingArmorMaterial material;
    public final ArmorItem.Type type;
    public final String itemPath;

    WeatherClothing(ClothingArmorMaterial material, ArmorItem.Type type) {
        this.material = material;
        this.type = type;
        this.itemPath = name().toLowerCase(Locale.ROOT);
    }

    public static List<WeatherClothing> of(ClothingArmorMaterial material) {
        return Arrays.stream(values()).filter(piece -> piece.material == material).toList();
    }
}
