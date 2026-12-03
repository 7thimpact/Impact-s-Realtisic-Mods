package com.impact.realisticinventory.forge.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.impact.lib.ResourceIds;
import com.impact.lib.crafting.ToolCrafting;
import com.impact.lib.forge.datagen.ConditionalRecipes;
import com.impact.lib.forge.datagen.ForeignRecipeBuilder;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.cart.CartKind;
import com.impact.realisticinventory.cart.Carts;
import com.impact.realisticinventory.forge.condition.PacksEnabledCondition;
import com.impact.realisticinventory.lock.KeyedChestKind;
import com.impact.realisticinventory.lock.Locks;
import com.impact.realisticinventory.pack.InventoryItems;
import com.impact.realisticinventory.pack.PackItem;
import com.impact.realisticinventory.pack.PackKind;
import com.impact.realisticinventory.pack.PackRecipes;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.crafting.conditions.ICondition;

import java.util.function.Consumer;

/**
 * Inventory's bag recipes: one set without Crafting installed (leather or wool, string, chests, iron) and one with it
 * (Crafting's parts, sewn with its Bone Needle). Every bag recipe also needs {@code packs.enabled}. Each bag past the
 * Sling Bag is an upgrade that keeps the smaller bag's contents, except the Enderpack, which holds nothing. Crafting's items are named by ID, since Crafting
 * isn't loaded while Inventory generates its data.
 */
final class InventoryRecipes extends RecipeProvider {
    private static final String CRAFTING_MOD_ID = "impactscrafting";
    private static final String COPY_NBT_FROM_FIELD = "copy_nbt_from";
    private static final String WITH_CRAFTING_SUFFIX = "_with_" + CRAFTING_MOD_ID;
    private static final JsonElement LEATHER_PANEL = ForeignRecipeBuilder.item("impactscrafting:leather_panel");
    private static final JsonElement TWINE = ForeignRecipeBuilder.item("impactscrafting:twine");
    private static final JsonElement BONE_NEEDLE = ForeignRecipeBuilder.item("impactscrafting:bone_needle");
    private static final JsonElement CHEST_TOP = ForeignRecipeBuilder.item("impactscrafting:chest_top");
    private static final JsonElement WOODEN_FRAME = ForeignRecipeBuilder.item("impactscrafting:wooden_frame");
    private static final JsonElement IRON_RIVETS = ForeignRecipeBuilder.item("impactscrafting:iron_rivets");
    private static final JsonElement WOOL = ForeignRecipeBuilder.tag("minecraft:wool");

    InventoryRecipes(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> output) {
        buildRecipesAlone(output);
        buildRecipesWithCrafting(output);
        buildCartRecipes(output);
        buildLockRecipes(output);
    }

    // The same with or without Crafting: an iron latch on a chest, then netherite or obsidian over it, and the cutter's iron press on smooth stone.
    private void buildLockRecipes(Consumer<FinishedRecipe> output) {
        Block woodenChest = Locks.keyedChest(KeyedChestKind.WOODEN);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, woodenChest)
                .requires(Items.CHEST).requires(Items.IRON_INGOT)
                .unlockedBy("has_chest", has(Items.CHEST)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, Locks.keyedChest(KeyedChestKind.NETHERITE))
                .requires(woodenChest).requires(Items.NETHERITE_INGOT)
                .unlockedBy("has_netherite_ingot", has(Items.NETHERITE_INGOT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, Locks.keyedChest(KeyedChestKind.OBSIDIAN))
                .pattern(" O ").pattern("OKO").pattern(" O ")
                .define('O', Items.OBSIDIAN).define('K', woodenChest)
                .unlockedBy("has_obsidian", has(Items.OBSIDIAN)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, Locks.punchCutter())
                .pattern(" I ").pattern("III").pattern("SSS")
                .define('I', Items.IRON_INGOT).define('S', Items.SMOOTH_STONE)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT)).save(output);
    }

    // The same with or without Crafting: wood, copper or iron trays on a wheel, and a chest on a wheeled bed.
    private void buildCartRecipes(Consumer<FinishedRecipe> output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, Carts.item(CartKind.WOODEN_WHEELBARROW))
                .pattern("P P").pattern("PPP").pattern("SLS")
                .define('P', ItemTags.PLANKS).define('S', Items.STICK).define('L', ItemTags.LOGS)
                .unlockedBy("has_planks", has(ItemTags.PLANKS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, Carts.item(CartKind.COPPER_WHEELBARROW))
                .pattern("C C").pattern("CCC").pattern("SLS")
                .define('C', Items.COPPER_INGOT).define('S', Items.STICK).define('L', ItemTags.LOGS)
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, Carts.item(CartKind.METAL_WHEELBARROW))
                .pattern("I I").pattern("III").pattern("SLS")
                .define('I', Items.IRON_INGOT).define('S', Items.STICK).define('L', ItemTags.LOGS)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, Carts.item(CartKind.WAGON))
                .pattern("PCP").pattern("PPP").pattern("L L")
                .define('P', ItemTags.PLANKS).define('C', Items.CHEST).define('L', ItemTags.LOGS)
                .unlockedBy("has_chest", has(Items.CHEST)).save(output);
    }

    private void buildRecipesAlone(Consumer<FinishedRecipe> output) {
        ICondition[] aloneConditions = {PacksEnabledCondition.INSTANCE, ConditionalRecipes.modNotLoaded(CRAFTING_MOD_ID)};
        Consumer<FinishedRecipe> conditionalOutput = recipe -> output.accept(ConditionalRecipes.withConditions(recipe, aloneConditions));
        Consumer<FinishedRecipe> upgradeOutput = recipe -> conditionalOutput.accept(new PackUpgradeType(recipe));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, pack(PackKind.SLING_BAG))
                .pattern("S S")
                .pattern("LLL")
                .define('S', Items.STRING)
                .define('L', Items.LEATHER)
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(conditionalOutput);
        backpackAlone(PackKind.LEATHER_BACKPACK, Ingredient.of(Items.LEATHER), upgradeOutput);
        backpackAlone(PackKind.WOOL_BACKPACK, Ingredient.of(ItemTags.WOOL), upgradeOutput);
        duffleBagAlone(PackKind.LEATHER_DUFFLE_BAG, PackKind.LEATHER_BACKPACK, Ingredient.of(Items.LEATHER), upgradeOutput);
        duffleBagAlone(PackKind.WOOL_DUFFLE_BAG, PackKind.WOOL_BACKPACK, Ingredient.of(ItemTags.WOOL), upgradeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, pack(PackKind.LARGE_BACKPACK))
                .pattern("LCL")
                .pattern("IPI")
                .pattern("LLL")
                .define('L', Items.LEATHER)
                .define('C', Items.CHEST)
                .define('I', Items.IRON_INGOT)
                .define('P', eitherDuffleBag())
                .unlockedBy("has_leather_duffle_bag", has(pack(PackKind.LEATHER_DUFFLE_BAG)))
                .save(upgradeOutput);
        // Not an upgrade: the Enderpack holds nothing, so no bag (and none of its contents) goes into it.
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, pack(PackKind.ENDERPACK))
                .pattern("SLS")
                .pattern("LEL")
                .define('S', Items.SHULKER_SHELL)
                .define('L', Items.LEATHER)
                .define('E', Items.ENDER_CHEST)
                .unlockedBy("has_shulker_shell", has(Items.SHULKER_SHELL))
                .save(conditionalOutput);
    }

    // A backpack is a sling bag with a chest's room sewn in.
    private void backpackAlone(PackKind backpack, Ingredient material, Consumer<FinishedRecipe> upgradeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, pack(backpack))
                .pattern("MCM")
                .pattern("MPM")
                .define('M', material)
                .define('C', Items.CHEST)
                .define('P', pack(PackKind.SLING_BAG))
                .unlockedBy("has_sling_bag", has(pack(PackKind.SLING_BAG)))
                .save(upgradeOutput);
    }

    private void duffleBagAlone(PackKind duffleBag, PackKind backpack, Ingredient material, Consumer<FinishedRecipe> upgradeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, pack(duffleBag))
                .pattern("S S")
                .pattern("MPM")
                .pattern("MMM")
                .define('S', Items.STRING)
                .define('M', material)
                .define('P', pack(backpack))
                .unlockedBy("has_" + backpack.itemPath(), has(pack(backpack)))
                .save(upgradeOutput);
    }

    private static Ingredient eitherDuffleBag() {
        return Ingredient.of(pack(PackKind.LEATHER_DUFFLE_BAG), pack(PackKind.WOOL_DUFFLE_BAG));
    }

    private static PackItem pack(PackKind kind) {
        return InventoryItems.pack(kind);
    }

    // Iron Rivets are stone-tier parts, so Crafting asks for the Makeshift Stone Table on its own.
    private void buildRecipesWithCrafting(Consumer<FinishedRecipe> output) {
        ICondition[] craftingConditions = {PacksEnabledCondition.INSTANCE, ConditionalRecipes.modLoaded(CRAFTING_MOD_ID)};
        Consumer<FinishedRecipe> conditionalOutput = recipe -> output.accept(ConditionalRecipes.withConditions(recipe, craftingConditions));
        JsonElement slingBag = ForeignRecipeBuilder.ingredient(Ingredient.of(pack(PackKind.SLING_BAG)));
        // The sling bag's second Twine is its strap; without it the recipe would be Crafting's leather boots.
        ForeignRecipeBuilder.of(ToolCrafting.serializer())
                .ingredient(LEATHER_PANEL, 2)
                .ingredient(TWINE, 2)
                .tool(BONE_NEEDLE)
                .result(ResourceIds.itemId(pack(PackKind.SLING_BAG)).toString(), 1)
                .save(conditionalOutput, craftingRecipeId("sling_bag"));
        backpackWithCrafting(PackKind.LEATHER_BACKPACK, LEATHER_PANEL, slingBag, conditionalOutput);
        backpackWithCrafting(PackKind.WOOL_BACKPACK, WOOL, slingBag, conditionalOutput);
        duffleBagWithCrafting(PackKind.LEATHER_DUFFLE_BAG, PackKind.LEATHER_BACKPACK, LEATHER_PANEL, conditionalOutput);
        duffleBagWithCrafting(PackKind.WOOL_DUFFLE_BAG, PackKind.WOOL_BACKPACK, WOOL, conditionalOutput);
        JsonElement duffleBag = ForeignRecipeBuilder.ingredient(eitherDuffleBag());
        ForeignRecipeBuilder.of(ToolCrafting.serializer())
                .ingredient(duffleBag)
                .ingredient(WOODEN_FRAME)
                .ingredient(CHEST_TOP)
                .ingredient(IRON_RIVETS)
                .ingredient(LEATHER_PANEL, 2)
                .ingredient(TWINE)
                .tool(BONE_NEEDLE)
                .result(ResourceIds.itemId(pack(PackKind.LARGE_BACKPACK)).toString(), 1)
                .field(COPY_NBT_FROM_FIELD, duffleBag)
                .save(conditionalOutput, craftingRecipeId("large_backpack"));
        ForeignRecipeBuilder.of(ToolCrafting.serializer())
                .ingredient(ForeignRecipeBuilder.ingredient(Ingredient.of(Items.ENDER_CHEST)))
                .ingredient(ForeignRecipeBuilder.ingredient(Ingredient.of(Items.SHULKER_SHELL)), 2)
                .ingredient(LEATHER_PANEL, 2)
                .ingredient(TWINE)
                .tool(BONE_NEEDLE)
                .result(ResourceIds.itemId(pack(PackKind.ENDERPACK)).toString(), 1)
                .save(conditionalOutput, craftingRecipeId("enderpack"));
    }

    private void backpackWithCrafting(PackKind backpack, JsonElement material, JsonElement slingBag, Consumer<FinishedRecipe> conditionalOutput) {
        ForeignRecipeBuilder.of(ToolCrafting.serializer())
                .ingredient(slingBag)
                .ingredient(material, 2)
                .ingredient(CHEST_TOP)
                .ingredient(TWINE)
                .tool(BONE_NEEDLE)
                .result(ResourceIds.itemId(pack(backpack)).toString(), 1)
                .field(COPY_NBT_FROM_FIELD, slingBag)
                .save(conditionalOutput, craftingRecipeId(backpack.itemPath()));
    }

    private void duffleBagWithCrafting(PackKind duffleBag, PackKind backpack, JsonElement material, Consumer<FinishedRecipe> conditionalOutput) {
        JsonElement smallerBag = ForeignRecipeBuilder.ingredient(Ingredient.of(pack(backpack)));
        ForeignRecipeBuilder.of(ToolCrafting.serializer())
                .ingredient(smallerBag)
                .ingredient(material, 3)
                .ingredient(TWINE, 2)
                .tool(BONE_NEEDLE)
                .result(ResourceIds.itemId(pack(duffleBag)).toString(), 1)
                .field(COPY_NBT_FROM_FIELD, smallerBag)
                .save(conditionalOutput, craftingRecipeId(duffleBag.itemPath()));
    }

    // Named like ConditionalRecipes.pair's recipes: satchel_with_impactscrafting.
    private static ResourceLocation craftingRecipeId(String packName) {
        return ResourceIds.of(InventoryMod.MOD_ID, packName + WITH_CRAFTING_SUFFIX);
    }

    /** A shaped recipe written as Inventory's pack upgrade, which copies the old pack's NBT into the new one. */
    private record PackUpgradeType(FinishedRecipe shapedRecipe) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            shapedRecipe.serializeRecipeData(json);
        }

        @Override
        public ResourceLocation getId() {
            return shapedRecipe.getId();
        }

        @Override
        public RecipeSerializer<?> getType() {
            return PackRecipes.packUpgradeSerializer();
        }

        @Override
        public JsonObject serializeAdvancement() {
            return shapedRecipe.serializeAdvancement();
        }

        @Override
        public ResourceLocation getAdvancementId() {
            return shapedRecipe.getAdvancementId();
        }
    }
}
