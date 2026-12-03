package com.impact.realisticinventory.forge.datagen;

import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.cart.Carts;
import com.impact.realisticinventory.lock.KeyedChestKind;
import com.impact.realisticinventory.lock.Locks;
import com.impact.realisticinventory.pack.PackKind;
import com.impact.realisticinventory.pack.RetiredPack;
import com.impact.realisticinventory.wheelwright.WheelKind;
import com.impact.realisticinventory.wheelwright.Wheelwright;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.Arrays;

/** Item models: each bag (and each retired pack) is a flat item with a dyed leather layer and an undyed layer for buckles and the frame; carts and the old Harness are flat items. */
final class InventoryItemModels extends ItemModelProvider {
    private static final String GENERATED_ITEM_PARENT = "item/generated";
    private static final String OVERLAY_SUFFIX = "_overlay";

    InventoryItemModels(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, InventoryMod.MOD_ID, existingFiles);
    }

    @Override
    protected void registerModels() {
        for (PackKind kind : PackKind.values()) {
            layeredItem(kind.itemPath(), kind.look().textureName());
        }
        // Old packs keep their old pictures for the moment before they convert.
        for (RetiredPack retired : RetiredPack.values()) {
            layeredItem(retired.itemPath(), retired.itemPath());
        }
        Carts.items().forEach(this::basicItem);
        basicItem(Carts.harness());
        basicItem(Locks.key());
        basicItem(Locks.lock());
        for (KeyedChestKind kind : KeyedChestKind.values()) {
            blockItem(kind.path);
        }
        blockItem("iron_punch_cutter");
        blockItem(Wheelwright.BENCH_PATH);
        Arrays.stream(WheelKind.values()).map(Wheelwright::wheel).forEach(this::basicItem);
    }

    // The block models come from the block state provider, which may run after this one, so they're named unchecked.
    private void blockItem(String path) {
        getBuilder(path).parent(new ModelFile.UncheckedModelFile(modLoc("block/" + path)));
    }

    private void layeredItem(String itemPath, String textureName) {
        withExistingParent(itemPath, mcLoc(GENERATED_ITEM_PARENT))
                .texture("layer0", modLoc(ITEM_FOLDER + "/" + textureName))
                .texture("layer1", modLoc(ITEM_FOLDER + "/" + textureName + OVERLAY_SUFFIX));
    }
}
