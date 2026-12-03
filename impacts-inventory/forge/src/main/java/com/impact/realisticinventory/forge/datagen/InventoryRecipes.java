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
import com.impact.realisticinventory.chest.ChestMaterial;
import com.impact.realisticinventory.chest.Chests;
import com.impact.realisticinventory.lock.KeyedChestKind;
import com.impact.realisticinventory.lock.Locks;
import com.impact.realisticinventory.pack.InventoryItems;
import com.impact.realisticinventory.pack.PackItem;
import com.impact.realisticinventory.pack.PackKind;
import com.impact.realisticinventory.pack.PackRecipes;
import com.impact.realisticinventory.wheelwright.WheelKind;
import com.impact.realisticinventory.wheelwright.Wheelwright;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.crafting.conditions.ICondition;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Inventory's recipes, most in two sets: one without Crafting installed (vanilla materials) and one with it (Crafting's
 * parts). Bags are sewn (with Crafting's Bone Needle), need {@code packs.enabled}, and each one past the Sling Bag is an
 * upgrade that keeps the smaller bag's contents, except the Enderpack, which holds nothing. Wheels and carts are built
 * at the Wheelwright's Bench. Crafting's items are named by ID, since Crafting isn't loaded while Inventory generates its
 * data.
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
    private static final String PUNCH_CUTTER_PATH = "iron_punch_cutter";
    private static final JsonElement PLANKS = ForeignRecipeBuilder.tag("minecraft:planks");
    private static final JsonElement LOGS = ForeignRecipeBuilder.tag("minecraft:logs");
    private static final JsonElement AXES = ForeignRecipeBuilder.tag("minecraft:axes");
    private static final JsonElement IRON_PLATES = ForeignRecipeBuilder.tag("impactscrafting:iron_plates");
    private static final JsonElement IRON_RODS = ForeignRecipeBuilder.tag("impactscrafting:iron_rods");
    private static final JsonElement IRON_HINGE = ForeignRecipeBuilder.item("impactscrafting:iron_hinge");
    private static final JsonElement IRON_CHISEL = ForeignRecipeBuilder.item("impactscrafting:iron_chisel");
    private static final JsonElement WOODEN_PANEL = ForeignRecipeBuilder.item("impactscrafting:wooden_panel");
    private static final JsonElement TRIMMED_PLANKS = ForeignRecipeBuilder.item("impactscrafting:trimmed_planks");
    private static final JsonElement TRIMMED_STICK = ForeignRecipeBuilder.item("impactscrafting:trimmed_stick");
    private static final JsonElement FENCE_POST = ForeignRecipeBuilder.item("impactscrafting:fence_post");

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

    // Each material chest is made first, then keyed: an iron latch and hinges on it (Crafting's plates, rivets and hinge
    // when it's installed). Stone, iron and obsidian go all around a chest; netherite is smithed over an Obsidian Chest.
    // The lined chest and barrel are lined with leather (Crafting's leather panels). The cutter: a piston's press over smooth stone.
    private void buildLockRecipes(Consumer<FinishedRecipe> output) {
        ringAroundChest(output, ChestMaterial.STONE, Items.STONE);
        ringAroundChest(output, ChestMaterial.IRON, Items.IRON_INGOT);
        ringAroundChest(output, ChestMaterial.OBSIDIAN, Items.OBSIDIAN);
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(Chests.plainChest(ChestMaterial.OBSIDIAN)),
                        Ingredient.of(Items.NETHERITE_INGOT), RecipeCategory.DECORATIONS, Chests.plainChestItem(ChestMaterial.NETHERITE))
                .unlocks("has_netherite_ingot", has(Items.NETHERITE_INGOT))
                .save(output, recipeId(ChestMaterial.NETHERITE.path + "_chest"));
        for (KeyedChestKind kind : KeyedChestKind.values()) {
            ItemLike plainChest = kind.material == ChestMaterial.WOOD ? Items.CHEST : Chests.plainChest(kind.material);
            Block keyedChest = Locks.keyedChest(kind);
            ConditionalRecipes.pair(output, CRAFTING_MOD_ID,
                    Shape.of("NIN", "ICI", "NIN").key('N', vanilla(Items.IRON_NUGGET)).key('I', vanilla(Items.IRON_INGOT)).key('C', vanilla(plainChest))
                            .build(RecipeSerializer.SHAPED_RECIPE, keyedChest, kind.path),
                    Shape.of("VHV", "PCP", "VPV").key('V', IRON_RIVETS).key('H', IRON_HINGE).key('P', IRON_PLATES).key('C', vanilla(plainChest))
                            .build(RecipeSerializer.SHAPED_RECIPE, keyedChest, kind.path));
        }
        ConditionalRecipes.pair(output, CRAFTING_MOD_ID,
                Shape.of("LLL", "LCL", "LLL").key('L', vanilla(Items.LEATHER)).key('C', vanilla(Items.CHEST))
                        .build(RecipeSerializer.SHAPED_RECIPE, Chests.linedChest(), Chests.LINED_CHEST_PATH),
                Shape.of(" L ", "LCL", " L ").key('L', LEATHER_PANEL).key('C', vanilla(Items.CHEST))
                        .build(RecipeSerializer.SHAPED_RECIPE, Chests.linedChest(), Chests.LINED_CHEST_PATH));
        ConditionalRecipes.pair(output, CRAFTING_MOD_ID,
                Shape.of("LLL", "LBL", "LLL").key('L', vanilla(Items.LEATHER)).key('B', vanilla(Items.BARREL))
                        .build(RecipeSerializer.SHAPED_RECIPE, Chests.linedBarrel(), Chests.LINED_BARREL_PATH),
                Shape.of(" L ", "LBL", " L ").key('L', LEATHER_PANEL).key('B', vanilla(Items.BARREL))
                        .build(RecipeSerializer.SHAPED_RECIPE, Chests.linedBarrel(), Chests.LINED_BARREL_PATH));
        ConditionalRecipes.pair(output, CRAFTING_MOD_ID,
                Shape.of("IPI", "NIN", "SSS").key('I', vanilla(Items.IRON_INGOT)).key('P', vanilla(Items.PISTON)).key('N', vanilla(Items.IRON_NUGGET))
                        .key('S', vanilla(Items.SMOOTH_STONE))
                        .build(RecipeSerializer.SHAPED_RECIPE, Locks.punchCutter(), PUNCH_CUTTER_PATH),
                Shape.of("RXR", "PCP", "SSS").key('R', IRON_RODS).key('X', vanilla(Items.PISTON)).key('P', IRON_PLATES).key('C', IRON_CHISEL)
                        .key('S', vanilla(Items.SMOOTH_STONE))
                        .build(RecipeSerializer.SHAPED_RECIPE, Locks.punchCutter(), PUNCH_CUTTER_PATH));
    }

    private static void ringAroundChest(Consumer<FinishedRecipe> output, ChestMaterial material, ItemLike ring) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, Chests.plainChest(material))
                .pattern("MMM").pattern("MCM").pattern("MMM")
                .define('M', ring).define('C', Items.CHEST)
                .unlockedBy("has_chest", has(Items.CHEST)).save(output);
    }

    // The bench is hewn with an axe that stays in the grid. Wheels and the carts' bodies are built on the bench: wooden
    // wheels first, rimmed in copper or iron for the better carts. The wheels go onto a placed body (one under a
    // wheelbarrow, four iron-rimmed ones under the Wagon), so the body recipes hold none.
    private void buildCartRecipes(Consumer<FinishedRecipe> output) {
        String benchId = ResourceIds.itemId(Wheelwright.benchItem()).toString();
        FinishedRecipe benchAlone = ForeignRecipeBuilder.of(ToolCrafting.serializer())
                .ingredient(vanilla(Items.CRAFTING_TABLE))
                .ingredient(LOGS, 2)
                .ingredient(PLANKS, 2)
                .ingredient(vanilla(Items.IRON_INGOT), 2)
                .tool(AXES)
                .result(benchId, 1)
                .build(recipeId(Wheelwright.BENCH_PATH));
        FinishedRecipe benchWithCrafting = ForeignRecipeBuilder.of(ToolCrafting.serializer())
                .ingredient(vanilla(Items.CRAFTING_TABLE))
                .ingredient(FENCE_POST, 2)
                .ingredient(WOODEN_PANEL, 2)
                .ingredient(IRON_RODS)
                .ingredient(IRON_RIVETS)
                .tool(AXES)
                .result(benchId, 1)
                .build(recipeId(Wheelwright.BENCH_PATH));
        ConditionalRecipes.pair(output, CRAFTING_MOD_ID, benchAlone, benchWithCrafting);
        JsonElement woodenWheel = vanilla(Wheelwright.wheel(WheelKind.WOODEN));
        JsonElement copperWheel = vanilla(Wheelwright.wheel(WheelKind.COPPER_RIMMED));
        JsonElement ironWheel = vanilla(Wheelwright.wheel(WheelKind.IRON_RIMMED));
        JsonElement sticks = vanilla(Items.STICK);
        pairAtBench(output, Wheelwright.wheel(WheelKind.WOODEN), WheelKind.WOODEN.path,
                Shape.of("PSP", "SLS", "PSP").key('P', PLANKS).key('S', sticks).key('L', LOGS),
                Shape.of("TST", "SFS", "TST").key('T', TRIMMED_PLANKS).key('S', TRIMMED_STICK).key('F', FENCE_POST));
        output.accept(Shape.of(" C ", "CWC", " C ").key('C', vanilla(Items.COPPER_INGOT)).key('W', woodenWheel)
                .build(Wheelwright.serializer(), Wheelwright.wheel(WheelKind.COPPER_RIMMED), WheelKind.COPPER_RIMMED.path));
        pairAtBench(output, Wheelwright.wheel(WheelKind.IRON_RIMMED), WheelKind.IRON_RIMMED.path,
                Shape.of("NIN", "IWI", "NIN").key('N', vanilla(Items.IRON_NUGGET)).key('I', vanilla(Items.IRON_INGOT)).key('W', woodenWheel),
                Shape.of("VRV", "RWR", "VRV").key('V', IRON_RIVETS).key('R', IRON_RODS).key('W', woodenWheel));
        pairAtBench(output, Carts.body(CartKind.WOODEN_WHEELBARROW), CartKind.WOODEN_WHEELBARROW.bodyPath(),
                Shape.of("P P", "PPP", "S S").key('P', PLANKS).key('S', sticks),
                Shape.of("P P", "PPP", "S S").key('P', WOODEN_PANEL).key('S', TRIMMED_STICK));
        output.accept(Shape.of("C C", "CCC", "S S").key('C', vanilla(Items.COPPER_INGOT)).key('S', sticks)
                .build(Wheelwright.serializer(), Carts.body(CartKind.COPPER_WHEELBARROW), CartKind.COPPER_WHEELBARROW.bodyPath()));
        pairAtBench(output, Carts.body(CartKind.METAL_WHEELBARROW), CartKind.METAL_WHEELBARROW.bodyPath(),
                Shape.of("I I", "III", "S S").key('I', vanilla(Items.IRON_INGOT)).key('S', sticks),
                Shape.of("P P", "PVP", "R R").key('P', IRON_PLATES).key('V', IRON_RIVETS).key('R', IRON_RODS));
        pairAtBench(output, Carts.body(CartKind.WAGON), CartKind.WAGON.bodyPath(),
                Shape.of(" C ", "PIP", "L L").key('C', vanilla(Items.CHEST)).key('P', PLANKS).key('I', vanilla(Items.IRON_INGOT)).key('L', LOGS),
                Shape.of(" C ", "FRF", "P P").key('C', vanilla(Items.CHEST)).key('F', WOODEN_FRAME).key('R', IRON_RODS).key('P', WOODEN_PANEL));
    }

    // A bench recipe without Crafting under its own ID, and one of Crafting's parts under <id>_with_impactscrafting.
    private static void pairAtBench(Consumer<FinishedRecipe> output, ItemLike result, String path, Shape shapeAlone, Shape shapeWithCrafting) {
        ConditionalRecipes.pair(output, CRAFTING_MOD_ID, shapeAlone.build(Wheelwright.serializer(), result, path),
                shapeWithCrafting.build(Wheelwright.serializer(), result, path));
    }

    // An ingredient of an item loaded here (vanilla's or Inventory's own).
    private static JsonElement vanilla(ItemLike item) {
        return ForeignRecipeBuilder.ingredient(Ingredient.of(item));
    }

    private static ResourceLocation recipeId(String path) {
        return ResourceIds.of(InventoryMod.MOD_ID, path);
    }

    /** A shaped pattern and its keys, written as a recipe of any shaped type (vanilla's, or the Wheelwright's Bench's). */
    private record Shape(List<String> pattern, Map<Character, JsonElement> keys) {
        static Shape of(String... rows) {
            return new Shape(List.of(rows), new LinkedHashMap<>());
        }

        Shape key(char symbol, JsonElement ingredient) {
            keys.put(symbol, ingredient);
            return this;
        }

        FinishedRecipe build(RecipeSerializer<?> serializer, ItemLike result, String path) {
            ForeignRecipeBuilder builder = ForeignRecipeBuilder.of(serializer);
            pattern.forEach(builder::pattern);
            keys.forEach(builder::key);
            return builder.result(ResourceIds.itemId(result.asItem()).toString(), 1).build(recipeId(path));
        }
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
