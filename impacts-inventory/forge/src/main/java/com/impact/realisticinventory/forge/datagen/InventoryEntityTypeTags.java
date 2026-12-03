package com.impact.realisticinventory.forge.datagen;

import com.impact.lib.ResourceIds;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.cart.CartKind;
import com.impact.realisticinventory.cart.Carts;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * Carry On picks entities up on an empty-handed sneak-right-click, which is how a cart opens; its blacklist keeps the
 * carts out of its arms. The tag is only data, so it does nothing when Carry On isn't installed.
 */
final class InventoryEntityTypeTags extends EntityTypeTagsProvider {
    private static final TagKey<EntityType<?>> CARRY_ON_BLACKLIST = TagKey.create(Registries.ENTITY_TYPE, ResourceIds.of("carryon", "entity_blacklist"));

    InventoryEntityTypeTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFiles) {
        super(output, lookupProvider, InventoryMod.MOD_ID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        for (CartKind kind : CartKind.values()) {
            tag(CARRY_ON_BLACKLIST).add(Carts.entityType(kind));
        }
    }
}
