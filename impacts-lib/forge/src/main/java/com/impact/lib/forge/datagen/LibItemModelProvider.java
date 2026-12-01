package com.impact.lib.forge.datagen;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.gloves.Gloves;
import com.impact.lib.grinding.BowlLook;
import com.impact.lib.grinding.Grinding;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

/**
 * Item models for Lib's shared items: the grinder bowls are flat items with a model per kind of contents, the grinding
 * sticks are held like tools.
 */
final class LibItemModelProvider extends ItemModelProvider {
    private static final String FLAT_ITEM_PARENT = "item/generated";
    private static final String HELD_TOOL_PARENT = "item/handheld";

    LibItemModelProvider(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, ImpactsLib.MOD_ID, existingFiles);
    }

    @Override
    protected void registerModels() {
        bowl(Grinding.woodenBowl());
        bowl(Grinding.stoneBowl());
        flatItem(Grinding.woodenStick(), HELD_TOOL_PARENT);
        flatItem(Grinding.stoneStick(), HELD_TOOL_PARENT);
        flatItem(Gloves.leatherGloves(), FLAT_ITEM_PARENT);
        flatItem(Gloves.workGloves(), FLAT_ITEM_PARENT);
    }

    // An empty bowl, with an override per look: the bowl, then what it holds heaped on top (a sprite shared by both bowls).
    private void bowl(Item bowl) {
        String path = ResourceIds.itemId(bowl).getPath();
        ItemModelBuilder emptyModel = withExistingParent(path, mcLoc(FLAT_ITEM_PARENT)).texture("layer0", modLoc(ITEM_FOLDER + "/" + path));
        for (BowlLook look : BowlLook.values()) {
            if (look == BowlLook.EMPTY) {
                continue;
            }
            ItemModelBuilder lookModel = withExistingParent(path + look.suffix(), mcLoc(FLAT_ITEM_PARENT))
                    .texture("layer0", modLoc(ITEM_FOLDER + "/" + path))
                    .texture("layer1", modLoc(ITEM_FOLDER + "/grinder_bowl_contents" + look.suffix()));
            emptyModel.override().predicate(BowlLook.PROPERTY, look.propertyValue()).model(lookModel).end();
        }
    }

    private void flatItem(Item item, String parent) {
        String path = ResourceIds.itemId(item).getPath();
        withExistingParent(path, mcLoc(parent)).texture("layer0", modLoc(ITEM_FOLDER + "/" + path));
    }
}
