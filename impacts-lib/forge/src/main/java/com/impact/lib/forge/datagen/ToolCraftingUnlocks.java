package com.impact.lib.forge.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.impact.lib.ResourceIds;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The recipe-book unlock advancement of a tool-crafting recipe, written like vanilla's recipe advancements: the recipe
 * is its reward, and it's earned by holding any of the recipe's items (or by the criteria the recipe names).
 */
final class ToolCraftingUnlocks {
    private static final String ADVANCEMENT_FOLDER = "recipes/tool_crafting/";
    private static final String HAS_THE_RECIPE = "has_the_recipe";
    private static final String HAS_ITEM_PREFIX = "has_item_";

    private ToolCraftingUnlocks() {
    }

    static ResourceLocation advancementId(ResourceLocation recipeId) {
        return ResourceIds.of(recipeId.getNamespace(), ADVANCEMENT_FOLDER + recipeId.getPath());
    }

    static JsonObject advancementJson(ResourceLocation recipeId, Map<String, CriterionTriggerInstance> namedCriteria, List<Ingredient> heldItems) {
        JsonObject criteria = new JsonObject();
        criteria.add(HAS_THE_RECIPE, recipeUnlocked(recipeId));
        if (namedCriteria.isEmpty()) {
            addHoldingCriteria(criteria, heldItems);
        } else {
            namedCriteria.forEach((name, criterion) -> criteria.add(name, criterionJson(criterion)));
        }
        JsonArray anyCriterion = new JsonArray();
        criteria.keySet().forEach(anyCriterion::add);
        JsonArray requirements = new JsonArray();
        requirements.add(anyCriterion);
        JsonObject rewards = new JsonObject();
        JsonArray recipes = new JsonArray();
        recipes.add(recipeId.toString());
        rewards.add("recipes", recipes);
        JsonObject advancement = new JsonObject();
        advancement.addProperty("parent", "minecraft:recipes/root");
        advancement.add("criteria", criteria);
        advancement.add("requirements", requirements);
        advancement.add("rewards", rewards);
        advancement.addProperty("sends_telemetry_event", false);
        return advancement;
    }

    private static JsonObject recipeUnlocked(ResourceLocation recipeId) {
        JsonObject conditions = new JsonObject();
        conditions.addProperty("recipe", recipeId.toString());
        return trigger("minecraft:recipe_unlocked", conditions);
    }

    private static JsonObject criterionJson(CriterionTriggerInstance criterion) {
        return trigger(criterion.getCriterion().toString(), criterion.serializeToJson(SerializationContext.INSTANCE));
    }

    // One inventory_changed criterion per distinct item predicate; a custom ingredient (Forge's NBT ingredients) is skipped.
    private static void addHoldingCriteria(JsonObject criteria, List<Ingredient> heldItems) {
        List<JsonObject> predicates = new ArrayList<>();
        heldItems.stream().map(Ingredient::toJson).forEach(ingredientJson -> addItemPredicates(ingredientJson, predicates));
        for (JsonObject predicate : predicates.stream().distinct().toList()) {
            JsonArray items = new JsonArray();
            items.add(predicate);
            JsonObject conditions = new JsonObject();
            conditions.add("items", items);
            criteria.add(HAS_ITEM_PREFIX + criteria.size(), trigger("minecraft:inventory_changed", conditions));
        }
    }

    private static void addItemPredicates(JsonElement ingredientJson, List<JsonObject> predicates) {
        if (ingredientJson.isJsonArray()) {
            ingredientJson.getAsJsonArray().forEach(choice -> addItemPredicates(choice, predicates));
            return;
        }
        JsonObject choice = ingredientJson.getAsJsonObject();
        JsonObject predicate = new JsonObject();
        if (choice.has("item")) {
            JsonArray items = new JsonArray();
            items.add(choice.get("item"));
            predicate.add("items", items);
            predicates.add(predicate);
        } else if (choice.has("tag")) {
            predicate.add("tag", choice.get("tag"));
            predicates.add(predicate);
        }
    }

    private static JsonObject trigger(String triggerId, JsonObject conditions) {
        JsonObject criterion = new JsonObject();
        criterion.addProperty("trigger", triggerId);
        criterion.add("conditions", conditions);
        return criterion;
    }
}
