package com.impact.realisticfood.forge.datagen;

import com.impact.lib.ResourceIds;
import com.impact.lib.gloves.Gloves;
import com.impact.lib.grinding.BowlShattering;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.food.BakingIngredient;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.food.FoodBase;
import com.impact.realisticfood.food.FoodPiece;
import com.impact.realisticfood.food.FoodStyle;
import com.impact.realisticfood.ice.IceBowl;
import com.impact.realisticfood.registry.FoodItems;
import com.impact.realisticfood.registry.FoodTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

/**
 * Food's item tags (knives, meat cuts, fish fillets, the three styles, styled and finished foods, soups and bowls), and its
 * items in vanilla's and the shared Forge tags.
 */
final class FoodItemTags extends ItemTagsProvider {
    private static final String FORGE_NAMESPACE = "forge";
    private static final List<FoodBase> UNSAFE_BASES = List.of(FoodBase.COOKED_PUFFERFISH, FoodBase.BAKED_POISONOUS_POTATO, FoodBase.COOKED_ROTTEN_FLESH,
            FoodBase.COOKED_SPIDER_EYE);
    // Not in Forge itself, but the names other mods (Farmer's Delight, Create) use.
    private static final TagKey<Item> FORGE_KNIVES = forgeTag("tools/knives");
    private static final TagKey<Item> FORGE_FLOUR = forgeTag("flour");
    private static final TagKey<Item> FORGE_WHEAT_FLOUR = forgeTag("flour/wheat");
    private static final TagKey<Item> FORGE_DOUGH = forgeTag("dough");
    private static final TagKey<Item> FORGE_WHEAT_DOUGH = forgeTag("dough/wheat");

    FoodItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFiles) {
        super(output, lookupProvider, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()), FoodMod.MOD_ID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        // A Hot Pebble has a cool side: the main hand holds it by that.
        tag(Gloves.COOL_HANDLED).add(FoodItems.hotPebble());
        // A grinding stick shatters glass bowls, full or empty.
        tag(BowlShattering.FRAGILE_BOWLS).add(FoodItems.glassBowl(), IceBowl.GLASS.waterBowl(), IceBowl.GLASS.iceBowl());
        tag(FoodTags.KNIVES).add(FoodItems.knives().toArray(Item[]::new));
        tag(FoodTags.MEAT_CUTS).add(piecesWhere(FoodPiece::isMeatCut));
        tag(FoodTags.FISH_FILLETS).add(piecesWhere(FoodPiece::isFishFillet));
        for (FoodStyle style : FoodStyle.values()) {
            tag(FoodTags.styledFoods(style)).add(FoodItems.styledFoods(style).toArray(Item[]::new));
        }
        Arrays.stream(FoodStyle.values()).forEach(style -> tag(FoodTags.STYLED_FOODS).addTag(FoodTags.styledFoods(style)));
        tag(FoodTags.FINISHED_FOODS).addTag(FoodTags.STYLED_FOODS)
                .add(fixedFoods(FixedFood.FRIED_EGG, FixedFood.BOILED_EGG, FixedFood.DOUGH_BUN, FixedFood.FLATBREAD, FixedFood.DUMPLING,
                        FixedFood.BURNT_FOOD, FixedFood.MUSH));
        tag(FoodTags.SOUPS).add(fixedFoods(FixedFood.BONE_BROTH, FixedFood.HEARTY_STEW, FixedFood.FISH_SOUP, FixedFood.PORRIDGE, FixedFood.WATERY_SOUP));
        tag(FoodTags.BOWLS).add(Items.BOWL);
        tag(FoodTags.RAW_RISKY).add(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON)
                .add(piecesWhere(FoodPiece::isRawRisky));
        unsafeFoodTags();
        spoilingTags();
        sharedTags();
    }

    // Mods.md's raw food lists: raw meat makes you sick until cooked; pufferfish, poisonous potatoes, rotten flesh and
    // spider eyes make you sick however they're cooked. Raw cod, salmon and tropical fish are safe raw.
    private void unsafeFoodTags() {
        tag(FoodTags.DANGEROUSLY_RAW).add(Items.BEEF, Items.CHICKEN, Items.MUTTON, Items.PORKCHOP, Items.RABBIT)
                .add(piecesWhere(FoodPiece::isDangerouslyRaw))
                .add(Items.PUFFERFISH, Items.POISONOUS_POTATO, Items.ROTTEN_FLESH, Items.SPIDER_EYE);
        IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> alwaysUnsafe = tag(FoodTags.ALWAYS_UNSAFE).add(Items.PUFFERFISH, Items.POISONOUS_POTATO, Items.ROTTEN_FLESH,
                Items.SPIDER_EYE);
        for (FoodBase base : UNSAFE_BASES) {
            alwaysUnsafe.add(base.baseItem());
            Arrays.stream(FoodStyle.values()).map(style -> FoodItems.styled(base, style)).flatMap(Optional::stream).forEach(alwaysUnsafe::add);
        }
    }

    // What spoils into what. Everything edible spoils unless it's in never_spoils; spoils stays empty for other mods to add to.
    private void spoilingTags() {
        Set<Item> meat = Set.of(Items.BEEF, Items.COOKED_BEEF, Items.PORKCHOP, Items.COOKED_PORKCHOP, Items.MUTTON, Items.COOKED_MUTTON,
                Items.CHICKEN, Items.COOKED_CHICKEN, Items.RABBIT, Items.COOKED_RABBIT, Items.COD, Items.COOKED_COD, Items.SALMON,
                Items.COOKED_SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH);
        tag(FoodTags.SPOILS);
        tag(FoodTags.NEVER_SPOILS).add(Items.HONEY_BOTTLE, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.GOLDEN_CARROT,
                Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.POISONOUS_POTATO)
                .add(fixedFoods(FixedFood.ROTTEN_FOOD, FixedFood.SPOILED_STEW, FixedFood.BURNT_FOOD));
        tag(FoodTags.SPOILS_TO_ROTTEN_FLESH).add(meat.stream().sorted(Comparator.comparing(item -> ResourceIds.itemId(item).toString()))
                        .toArray(Item[]::new))
                .add(fixedFoods(FixedFood.COOKED_TROPICAL_FISH, FixedFood.COOKED_ROTTEN_FLESH))
                .add(piecesWhere(piece -> meat.contains(piece.wholeItem)));
        tag(FoodTags.SPOILS_IN_BOWL).add(Items.MUSHROOM_STEW, Items.RABBIT_STEW, Items.BEETROOT_SOUP, Items.SUSPICIOUS_STEW).addTag(FoodTags.SOUPS);
        // Lib's tag for things that keep a cold or hot container's temperature when taken out: every food that spoils.
        tag(ItemTemperatures.TAKES_TEMPERATURE).add(edibleItems()).add(Arrays.stream(IceBowl.values()).map(IceBowl::waterBowl).toArray(Item[]::new));
        tag(FoodTags.MELTS).add(FoodItems.iceCubes()).add(Arrays.stream(IceBowl.values()).map(IceBowl::iceBowl).toArray(Item[]::new));
    }

    // Vanilla's and Food's edible items, as registered when data is generated.
    private static Item[] edibleItems() {
        return ForgeRegistries.ITEMS.getValues().stream()
                .filter(Item::isEdible)
                .filter(item -> List.of("minecraft", FoodMod.MOD_ID).contains(ResourceIds.itemId(item).getNamespace()))
                .sorted(Comparator.comparing(item -> ResourceIds.itemId(item).toString()))
                .toArray(Item[]::new);
    }

    // Vanilla's tags and the tags mods share, so vanilla mobs and other mods treat Food's items like the ones they come from:
    // fillets feed dolphins as fish do, piglins want pork cuts, and other mods' knife and flour recipes take Food's.
    private void sharedTags() {
        tag(ItemTags.FISHES).addTag(FoodTags.FISH_FILLETS)
                .add(FoodItems.piece(FoodPiece.COOKED_COD_FILLET), FoodItems.piece(FoodPiece.COOKED_SALMON_FILLET));
        tag(ItemTags.PIGLIN_FOOD).add(FoodItems.piece(FoodPiece.RAW_PORK_CUT), FoodItems.piece(FoodPiece.COOKED_PORK_CUT));
        tag(ItemTags.TOOLS).addTag(FoodTags.KNIVES);
        tag(FORGE_KNIVES).addTag(FoodTags.KNIVES);
        tag(Tags.Items.TOOLS).addTag(FORGE_KNIVES);
        tag(FORGE_WHEAT_FLOUR).add(FoodItems.bakingIngredient(BakingIngredient.FLOUR));
        tag(FORGE_FLOUR).addTag(FORGE_WHEAT_FLOUR);
        tag(FORGE_WHEAT_DOUGH).add(FoodItems.bakingIngredient(BakingIngredient.DOUGH));
        tag(FORGE_DOUGH).addTag(FORGE_WHEAT_DOUGH);
    }

    private static TagKey<Item> forgeTag(String path) {
        return TagKey.create(Registries.ITEM, ResourceIds.of(FORGE_NAMESPACE, path));
    }

    private static Item[] fixedFoods(FixedFood... foods) {
        return Arrays.stream(foods).map(FoodItems::fixedFood).toArray(Item[]::new);
    }

    private static Item[] piecesWhere(Predicate<FoodPiece> filter) {
        return Arrays.stream(FoodPiece.values()).filter(filter).map(FoodItems::piece).toArray(Item[]::new);
    }
}
