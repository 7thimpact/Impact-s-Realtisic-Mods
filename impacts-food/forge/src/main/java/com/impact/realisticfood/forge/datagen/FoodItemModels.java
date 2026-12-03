package com.impact.realisticfood.forge.datagen;

import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.food.BakingIngredient;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.food.FoodBase;
import com.impact.realisticfood.food.FoodPiece;
import com.impact.realisticfood.food.FoodStyle;
import com.impact.realisticfood.food.StyledTextures;
import com.impact.realisticfood.ice.IceBowl;
import com.impact.realisticfood.item.KnifeMaterial;
import com.impact.realisticfood.registry.FoodItems;
import com.impact.realisticfood.slab.CookingSlabKind;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

/**
 * Item models: knives are held like tools, food is a flat item, and each styled food has two layers, its base food's
 * texture and an overlay sprite the client makes from the style's shared overlay.
 */
final class FoodItemModels extends ItemModelProvider {
    private static final String GENERATED_ITEM_PARENT = "item/generated";
    private static final String HANDHELD_ITEM_PARENT = "item/handheld";
    private static final String SPIT = "spit";
    private static final String HOT_PEBBLE = "hot_pebble";

    FoodItemModels(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, FoodMod.MOD_ID, existingFiles);
    }

    @Override
    protected void registerModels() {
        for (KnifeMaterial material : KnifeMaterial.values()) {
            flatItem(material.itemPath, HANDHELD_ITEM_PARENT);
        }
        flatItem(SPIT, HANDHELD_ITEM_PARENT);
        flatItem(HOT_PEBBLE, GENERATED_ITEM_PARENT);
        basicItem(FoodItems.glassBowl());
        basicItem(FoodItems.iceCubes());
        for (IceBowl bowl : IceBowl.values()) {
            basicItem(FoodItems.waterBowl(bowl));
            basicItem(FoodItems.iceBowl(bowl));
        }
        for (FoodPiece piece : FoodPiece.values()) {
            flatItem(piece.path, GENERATED_ITEM_PARENT);
        }
        for (BakingIngredient ingredient : BakingIngredient.values()) {
            flatItem(ingredient.itemPath, GENERATED_ITEM_PARENT);
        }
        for (FixedFood fixedFood : FixedFood.values()) {
            fixedFoodItem(fixedFood);
        }
        for (CookingSlabKind kind : CookingSlabKind.values()) {
            // The block model comes from the block state provider, which may run after this one.
            getBuilder(kind.path).parent(new ModelFile.UncheckedModelFile(modLoc("block/" + kind.path)));
        }
        for (FoodBase base : FoodBase.values()) {
            for (FoodStyle style : FoodStyle.values()) {
                if (base.has(style)) {
                    styledItem(base, style);
                }
            }
        }
    }

    private void styledItem(FoodBase base, FoodStyle style) {
        ResourceLocation overlay = StyledTextures.overlaySprite(base, style);
        // The client builds this sprite as the atlas loads; there is no file for the existing-file check to find.
        existingFileHelper.trackGenerated(overlay, TEXTURE);
        withExistingParent(style.itemPath(base), mcLoc(GENERATED_ITEM_PARENT))
                .texture("layer0", StyledTextures.baseTexture(base))
                .texture("layer1", overlay);
    }

    private void fixedFoodItem(FixedFood food) {
        if (food.defaults.cookedLookOf().isEmpty()) {
            flatItem(food.itemPath, GENERATED_ITEM_PARENT);
            return;
        }
        ResourceLocation overlay = StyledTextures.cookedLookSprite(food);
        existingFileHelper.trackGenerated(overlay, TEXTURE);
        withExistingParent(food.itemPath, mcLoc(GENERATED_ITEM_PARENT))
                .texture("layer0", StyledTextures.vanillaLookTexture(food))
                .texture("layer1", overlay);
    }

    private void flatItem(String path, String parent) {
        withExistingParent(path, mcLoc(parent)).texture("layer0", modLoc(ITEM_FOLDER + "/" + path));
    }
}
