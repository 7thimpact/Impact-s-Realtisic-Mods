package com.impact.realisticfood.forge.datagen;

import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.bucket.CampfireBucketBlock;
import com.impact.realisticfood.bucket.CampfireBuckets;
import com.impact.realisticfood.slab.CookingSlabBlock;
import com.impact.realisticfood.slab.CookingSlabKind;
import com.impact.realisticfood.slab.CookingSlabs;
import com.impact.realisticfood.slab.SlabWear;
import com.impact.realisticfood.stoneboiling.StoneBoilingPotBlock;
import com.impact.realisticfood.stoneboiling.StoneBoilingPots;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.Arrays;

/**
 * Block states: the campfire bucket and the stone-boiling pot, with water or empty (their models are hand-written: the
 * campfire bucket's reaches into the campfire below), and each Cooking Slab at its four stages of wear.
 */
final class FoodBlockStates extends BlockStateProvider {
    private static final String CAMPFIRE_BUCKET_MODEL = "block/campfire_bucket";
    private static final String STONE_BOILING_POT_MODEL = "block/stone_boiling_pot";
    private static final String EMPTY_SUFFIX = "_empty";
    private static final String COOKING_SLAB_TEMPLATE = "block/cooking_slab_template";
    private static final String CRACKS_TEXTURE = "block/cooking_slab_cracks_";
    private static final String WEAR_SUFFIX = "_wear_";
    private static final String CUTOUT = "cutout";

    FoodBlockStates(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, FoodMod.MOD_ID, existingFiles);
    }

    @Override
    protected void registerStatesAndModels() {
        getVariantBuilder(CampfireBuckets.block()).forAllStates(state -> {
            String model = state.getValue(CampfireBucketBlock.HAS_WATER) ? CAMPFIRE_BUCKET_MODEL : CAMPFIRE_BUCKET_MODEL + EMPTY_SUFFIX;
            return ConfiguredModel.builder().modelFile(models().getExistingFile(modLoc(model))).build();
        });
        getVariantBuilder(StoneBoilingPots.block()).forAllStates(state -> {
            String model = state.getValue(StoneBoilingPotBlock.HAS_WATER) ? STONE_BOILING_POT_MODEL : STONE_BOILING_POT_MODEL + EMPTY_SUFFIX;
            return ConfiguredModel.builder().modelFile(models().getExistingFile(modLoc(model))).build();
        });
        Arrays.stream(CookingSlabKind.values()).forEach(this::cookingSlab);
    }

    // Like new, the slab is vanilla's slab shape in its stone; worn, the hand-written template adds a cracked layer.
    private void cookingSlab(CookingSlabKind kind) {
        ResourceLocation top = mcLoc("block/" + kind.topTexture);
        ResourceLocation side = mcLoc("block/" + kind.sideTexture);
        ModelFile likeNew = models().slab(kind.path, side, top, top);
        getVariantBuilder(CookingSlabs.block(kind)).forAllStates(state -> {
            int wear = state.getValue(CookingSlabBlock.WEAR);
            ModelFile model = wear == SlabWear.LIKE_NEW ? likeNew : models().withExistingParent(kind.path + WEAR_SUFFIX + wear, modLoc(COOKING_SLAB_TEMPLATE))
                    .texture("bottom", top).texture("top", top).texture("side", side)
                    .texture("cracks", modLoc(CRACKS_TEXTURE + wear)).renderType(CUTOUT);
            return ConfiguredModel.builder().modelFile(model).build();
        });
    }
}
