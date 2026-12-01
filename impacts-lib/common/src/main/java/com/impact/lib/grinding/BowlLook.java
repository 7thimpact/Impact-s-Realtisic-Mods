package com.impact.lib.grinding;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Locale;

/**
 * How a loaded grinder bowl looks, by its first item: grain, seeds, sugar cane, flowers, bone, or a generic ground heap
 * for anything else. The client reads it as the {@code impactslib:contents} item property, which picks the bowl model.
 */
public enum BowlLook {
    EMPTY,
    GRAIN,
    SEEDS,
    SUGAR_CANE,
    FLOWERS,
    BONE,
    GROUND;

    public static final ResourceLocation PROPERTY = ResourceIds.of(ImpactsLib.MOD_ID, "contents");
    private static final TagKey<Item> SEEDS_TAG = TagKey.create(Registries.ITEM, ResourceIds.of("forge", "seeds"));
    private static final TagKey<Item> GRAIN_TAG = TagKey.create(Registries.ITEM, ResourceIds.of("forge", "crops/wheat"));
    /** Property values sit between whole steps of this, so model overrides match each look exactly. */
    private static final float STEP = 0.1F;

    public static BowlLook of(ItemStack bowl) {
        List<ItemStack> contents = BowlContents.read(bowl);
        return contents.isEmpty() ? EMPTY : ofContent(contents.get(0));
    }

    private static BowlLook ofContent(ItemStack content) {
        if (content.is(Items.WHEAT) || content.is(GRAIN_TAG)) {
            return GRAIN;
        }
        if (content.is(SEEDS_TAG) || content.is(Items.WHEAT_SEEDS)) {
            return SEEDS;
        }
        if (content.is(Items.SUGAR_CANE)) {
            return SUGAR_CANE;
        }
        if (content.is(ItemTags.FLOWERS)) {
            return FLOWERS;
        }
        if (content.is(Items.BONE)) {
            return BONE;
        }
        return GROUND;
    }

    /** The item property's value for this look. */
    public float propertyValue() {
        return ordinal() * STEP;
    }

    /** The model and overlay sprite suffix, such as {@code _sugar_cane}. */
    public String suffix() {
        return "_" + name().toLowerCase(Locale.ROOT);
    }
}
