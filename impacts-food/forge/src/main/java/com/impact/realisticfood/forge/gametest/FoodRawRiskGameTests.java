package com.impact.realisticfood.forge.gametest;

import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodCommonConfig;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.food.FoodBase;
import com.impact.realisticfood.food.FoodPiece;
import com.impact.realisticfood.food.FoodStyle;
import com.impact.realisticfood.raw.RawFoodRisk;
import com.impact.realisticfood.registry.FoodItems;
import com.impact.realisticfood.registry.FoodTags;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Mods.md's raw food: dangerously raw food gives Hunger and Nausea, then two of Poison, Weakness and Slowness; always
 * unsafe food does the same however it's cooked; raw fish is safe. Applied through Forge's finished-eating event.
 */
@GameTestHolder(FoodMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoodRawRiskGameTests {
    private static final int SPEC_HUNGER_TICKS = 300;
    private static final int RANDOM_EFFECT_COUNT = 2;
    private static final List<MobEffect> RANDOM_EFFECTS = List.of(MobEffects.POISON, MobEffects.WEAKNESS, MobEffects.MOVEMENT_SLOWDOWN);

    private FoodRawRiskGameTests() {
    }

    @GameTest(templateNamespace = FoodSkeletonGameTests.LIB_NAMESPACE, template = FoodSkeletonGameTests.EMPTY_TEMPLATE)
    public static void dangerouslyRawFoodMakesYouSick(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            helper.assertTrue(RawFoodRisk.onEaten(player, new ItemStack(Items.BEEF)), "Raw beef always makes you sick by default");
            MobEffectInstance hunger = player.getEffect(MobEffects.HUNGER);
            helper.assertTrue(hunger != null && hunger.getDuration() == SPEC_HUNGER_TICKS, "Hunger lasts 15 seconds");
            helper.assertTrue(player.hasEffect(MobEffects.CONFUSION), "Nausea comes with it");
            long randomEffects = RANDOM_EFFECTS.stream().filter(player::hasEffect).count();
            helper.assertTrue(randomEffects == RANDOM_EFFECT_COUNT, "Two of Poison, Weakness and Slowness, picked at random");
            player.removeAllEffects();
            helper.assertFalse(RawFoodRisk.onEaten(player, new ItemStack(Items.COOKED_BEEF)), "Cooked beef is safe");
            helper.assertFalse(RawFoodRisk.onEaten(player, new ItemStack(Items.SALMON)), "Raw salmon is safe raw");
            helper.assertTrue(RawFoodRisk.onEaten(player, new ItemStack(Items.CHICKEN)), "Raw chicken is dangerously raw");
            helper.assertTrue(RawFoodRisk.onEaten(player, new ItemStack(FoodItems.fixedFood(FixedFood.COOKED_PUFFERFISH))),
                    "Pufferfish can't be made safe by cooking");
            ConfigOverrides.withValue(FoodServerConfig.get().rawFood.overrides, List.of("minecraft:beef=0"), () ->
                    helper.assertFalse(RawFoodRisk.onEaten(player, new ItemStack(Items.BEEF)), "A per-food override of 0 makes beef safe"));
            ConfigOverrides.withValue(FoodCommonConfig.get().rawFood.isOn, false, () ->
                    helper.assertFalse(RawFoodRisk.onEaten(player, new ItemStack(Items.BEEF)), "rawFood.enabled false turns the risk off"));
            player.removeAllEffects();
            ItemStack rawCut = new ItemStack(FoodItems.piece(FoodPiece.RAW_BEEF_CUT));
            ForgeEventFactory.onItemUseFinish(player, rawCut, 0, ItemStack.EMPTY);
            helper.assertTrue(player.hasEffect(MobEffects.CONFUSION), "Forge's finished-eating event applies the risk (here to a raw fillet)");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.assertTrue(new ItemStack(FoodItems.piece(FoodPiece.RAW_CHICKEN_PIECE)).is(FoodTags.DANGEROUSLY_RAW), "Raw chicken fillets are dangerously raw");
        helper.assertFalse(new ItemStack(FoodItems.piece(FoodPiece.RAW_COD_FILLET)).is(FoodTags.DANGEROUSLY_RAW), "Raw fish fillets are safe");
        helper.assertTrue(new ItemStack(FoodItems.styled(FoodBase.COOKED_SPIDER_EYE, FoodStyle.SEARED).orElseThrow()).is(FoodTags.ALWAYS_UNSAFE),
                "A Seared Spider Eye is still unsafe");
        helper.succeed();
    }
}
