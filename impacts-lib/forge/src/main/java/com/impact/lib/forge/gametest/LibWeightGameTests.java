package com.impact.lib.forge.gametest;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.config.LibServerConfig;
import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.weight.ItemWeight;
import com.impact.lib.weight.ItemWeights;
import com.impact.lib.weight.WeightSource;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** Lib's item weights: crafted items weigh their ingredients, raw items their stack's share, and overrides flow downstream. */
@GameTestHolder(ImpactsLib.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LibWeightGameTests {
    private static final String EMPTY_TEMPLATE = "empty";
    private static final String CRAFTING_MOD_ID = "impactscrafting";
    private static final double CLOSE = 1.0E-6;
    private static final double HEAVIEST_SENSIBLE = 64.0;

    private LibWeightGameTests() {
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void craftedItemsWeighTheirIngredients(GameTestHelper helper) {
        double ingot = weightOf(Items.IRON_INGOT);
        helper.assertTrue(Math.abs(weightOf(Items.RAW_IRON) - ingot) < CLOSE, "Smelting keeps the weight: an ingot weighs its raw iron");
        helper.assertTrue(Math.abs(weightOf(Items.IRON_NUGGET) * 9 - ingot) < CLOSE, "Nine nuggets weigh an ingot");
        // Crafting replaces the bucket's recipe (cast in a clay mold), so the vanilla shape is checked without it.
        if (!ImpactsLib.isLoaded(CRAFTING_MOD_ID)) {
            helper.assertTrue(Math.abs(weightOf(Items.BUCKET) - 3 * ingot) < CLOSE, "A bucket weighs its 3 iron ingots");
        }
        double blockStack = LibServerConfig.get().weights.blockStackWeight.get();
        helper.assertTrue(Math.abs(weightOf(Items.DIRT) - blockStack / 64) < CLOSE, "Raw dirt weighs a 64th of a raw block stack");
        helper.assertTrue(ItemWeights.weightOf(Items.DIRT).orElseThrow().source() == WeightSource.RAW, "and says it's raw");
        helper.assertTrue(Math.abs(ItemWeights.of(new ItemStack(Items.DIRT, 10)) - 10 * blockStack / 64) < CLOSE, "A stack weighs its count");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void metalsWeighFromTheirSmallestFormUp(GameTestHelper helper) {
        double goldNugget = weightOf(Items.GOLD_NUGGET);
        helper.assertTrue(Math.abs(weightOf(Items.GOLD_INGOT) - 9 * goldNugget) < CLOSE, "A gold ingot is 9 nuggets");
        helper.assertTrue(Math.abs(weightOf(Items.GOLD_BLOCK) - 81 * goldNugget) < CLOSE, "A gold block is 81 nuggets: " + weightOf(Items.GOLD_BLOCK));
        helper.assertTrue(weightOf(Items.GOLD_BLOCK) > weightOf(Items.IRON_BLOCK), "Gold is heavier than iron");
        double dirt = weightOf(Items.DIRT);
        for (Item metalBlock : List.of(Items.IRON_BLOCK, Items.GOLD_BLOCK, Items.COPPER_BLOCK)) {
            helper.assertTrue(weightOf(metalBlock) > 10 * dirt, metalBlock + " is far heavier than dirt: " + weightOf(metalBlock));
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void overridesFlowIntoWhatsMadeFromThem(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        try {
            ConfigOverrides.withValue(LibServerConfig.get().weights.overrides, List.of("minecraft:iron_ingot=0.5"), () -> {
                ItemWeights.recompute(server);
                helper.assertTrue(Math.abs(weightOf(Items.IRON_INGOT) - 0.5) < CLOSE, "The override sets the ingot");
                helper.assertTrue(ItemWeights.weightOf(Items.IRON_INGOT).orElseThrow().source() == WeightSource.OVERRIDE, "and says so");
                helper.assertTrue(Math.abs(weightOf(Items.IRON_BLOCK) - 4.5) < CLOSE, "A block of nine follows it: " + weightOf(Items.IRON_BLOCK));
            });
        } finally {
            ItemWeights.recompute(server);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void everyItemHasASensibleWeight(GameTestHelper helper) {
        List<String> odd = ResourceIds.allItems().stream()
                .filter(item -> {
                    double weight = ItemWeights.weightOf(item).map(ItemWeight::weight).orElse(-1.0);
                    return weight <= 0.0 || weight > HEAVIEST_SENSIBLE;
                })
                .map(item -> ResourceIds.itemId(item) + "=" + ItemWeights.weightOf(item).map(ItemWeight::weight).orElse(-1.0))
                .limit(20)
                .toList();
        helper.assertTrue(odd.isEmpty(), "Items weighing nothing or more than " + HEAVIEST_SENSIBLE + ": " + odd);
        helper.succeed();
    }

    private static double weightOf(Item item) {
        return ItemWeights.weightOf(item).orElseThrow().weight();
    }
}
