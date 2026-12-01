package com.impact.realisticvitality.item;

import com.impact.realisticvitality.VitalityMod;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Clothing for the weather: Fur for the cold and Linen for the heat. Both protect like leather; what they're for is
 * warmth and cooling, which come from their tags ({@code impactsvitality:very_warm_armor} and {@code very_cooling_armor}).
 */
public enum ClothingArmorMaterial implements ArmorMaterial {
    FUR("fur", () -> Ingredient.of(Items.RABBIT_HIDE)),
    LINEN("linen", () -> Ingredient.of(Items.WHEAT));

    /** As durable as leather armor: vanilla's base durability per piece, times leather's 5. */
    private static final int DURABILITY_MULTIPLIER = 5;
    private static final Map<ArmorItem.Type, Integer> BASE_DURABILITY = Map.of(ArmorItem.Type.HELMET, 11, ArmorItem.Type.CHESTPLATE, 16,
            ArmorItem.Type.LEGGINGS, 15, ArmorItem.Type.BOOTS, 13);
    private static final int ENCHANTABILITY = 15;
    /** Leather armor's protection. */
    private static final Map<ArmorItem.Type, Integer> DEFENSE = Map.of(ArmorItem.Type.HELMET, 1, ArmorItem.Type.CHESTPLATE, 3,
            ArmorItem.Type.LEGGINGS, 2, ArmorItem.Type.BOOTS, 1);

    private final String path;
    private final Supplier<Ingredient> repairIngredient;

    ClothingArmorMaterial(String path, Supplier<Ingredient> repairIngredient) {
        this.path = path;
        this.repairIngredient = repairIngredient;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return BASE_DURABILITY.get(type) * DURABILITY_MULTIPLIER;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return DEFENSE.get(type);
    }

    @Override
    public int getEnchantmentValue() {
        return ENCHANTABILITY;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return repairIngredient.get();
    }

    /** Its worn textures are {@code impactsvitality:textures/models/armor/<path>_layer_1.png} and {@code _layer_2.png}. */
    @Override
    public String getName() {
        return VitalityMod.MOD_ID + ":" + path;
    }

    @Override
    public float getToughness() {
        return 0.0F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.0F;
    }
}
