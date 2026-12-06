package com.impact.realisticfood.forge.gametest;

import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.registry.FoodItems;
import com.impact.realisticfood.spoiling.Freshness;
import com.impact.realisticfood.spoiling.ShelfLives;
import com.impact.realisticfood.spoiling.SpoiledContainer;
import com.impact.realisticfood.spoiling.SpoiledFoodSickness;
import com.impact.realisticfood.spoiling.Spoiling;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Food spoils on its shelf life, slower in the cold, not at all when frozen, faster in the heat, into the right rot. */
@GameTestHolder(FoodMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoodSpoilingGameTests {
    private static final String LIB_NAMESPACE = FoodSkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = FoodSkeletonGameTests.EMPTY_TEMPLATE;
    private static final double AVERAGE = 65.0;
    private static final double FREEZING = 10.0;
    private static final double HOT = 140.0;
    private static final long START = 50_000L;
    private static final double NO_ROUNDING = 0.0;

    private FoodSpoilingGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void foodIsStampedWithItsShelfLifeToTheHour(GameTestHelper helper) {
        ItemStack bread = new ItemStack(Items.BREAD, 3);
        helper.assertTrue(Spoiling.expiresAt(bread).isEmpty(), "New bread hasn't started spoiling");
        ItemTemperatures.passTime(bread, AVERAGE, 20L, 1.0, START + 123);
        long expected = (START + 123 + ShelfLives.ticksFor(bread)) / Spoiling.TICKS_PER_HOUR * Spoiling.TICKS_PER_HOUR;
        helper.assertTrue(Spoiling.expiresAt(bread).orElse(-1) == expected, "Lib's passing time stamps it, to the hour: " + Spoiling.expiresAt(bread));
        helper.assertTrue(ShelfLives.ticksFor(bread) == 6 * ShelfLives.TICKS_PER_DAY, "Bread keeps 6 days");
        helper.assertTrue(ShelfLives.ticksFor(new ItemStack(Items.BEEF)) == 2 * ShelfLives.TICKS_PER_DAY, "Raw beef keeps 2 days");
        helper.assertFalse(Spoiling.spoils(new ItemStack(Items.HONEY_BOTTLE)), "Honey never spoils");
        helper.assertFalse(Spoiling.spoils(new ItemStack(Items.ROTTEN_FLESH)), "Nor does what's already rotten");
        helper.assertFalse(Spoiling.spoils(new ItemStack(Items.STICK)), "Nor anything that isn't food");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void foodSpoilsIntoTheRightRot(GameTestHelper helper) {
        helper.assertTrue(spoiledAtAverage(new ItemStack(Items.BREAD, 3)).is(FoodItems.fixedFood(FixedFood.ROTTEN_FOOD)), "Bread rots into Rotten Food");
        helper.assertTrue(spoiledAtAverage(new ItemStack(Items.BREAD, 3)).getCount() == 3, "all of the stack");
        helper.assertTrue(spoiledAtAverage(new ItemStack(Items.COOKED_BEEF)).is(Items.ROTTEN_FLESH), "Meat rots into Rotten Flesh");
        helper.assertTrue(spoiledAtAverage(new ItemStack(Items.MUSHROOM_STEW)).is(FoodItems.fixedFood(FixedFood.SPOILED_STEW)),
                "A stew rots into a Spoiled Stew, which keeps its bowl");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void spoilingNeverDeletesTheBowl(GameTestHelper helper) {
        // More stews than a Spoiled Stew stacks: other mods' meals stack like this.
        ItemStack rotten = spoiledAtAverage(new ItemStack(Items.MUSHROOM_STEW, 3));
        helper.assertTrue(rotten.is(FoodItems.fixedFood(FixedFood.ROTTEN_FOOD)) && rotten.getCount() == 3, "A big stack of stew rots into Rotten Food");
        helper.assertTrue(SpoiledContainer.keptIn(rotten).is(Items.BOWL), "which remembers its bowls");
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            ItemStack leftover = rotten.finishUsingItem(helper.getLevel(), player);
            helper.assertTrue(leftover.getCount() == 2, "Eating one leaves the rest");
            helper.assertTrue(player.getInventory().countItem(Items.BOWL) == 1, "and gives its bowl back");
            ItemStack last = leftover.copyWithCount(1);
            helper.assertTrue(last.finishUsingItem(helper.getLevel(), player).is(Items.BOWL), "The last one turns into its bowl");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.assertTrue(SpoiledContainer.keptIn(spoiledAtAverage(new ItemStack(Items.BREAD))).isEmpty(), "Bread came in nothing");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void foodWithTheSameFreshnessMayMerge(GameTestHelper helper) {
        ItemStack fresh = new ItemStack(Items.BREAD);
        ItemStack freshAnHourLater = new ItemStack(Items.BREAD);
        Spoiling.setExpiresAt(fresh, START + ShelfLives.ticksFor(fresh));
        Spoiling.setExpiresAt(freshAnHourLater, START + ShelfLives.ticksFor(fresh) + Spoiling.TICKS_PER_HOUR);
        helper.assertTrue(Spoiling.haveSameFreshness(fresh, freshAnHourLater, START), "Two Fresh breads an hour apart may stack");
        helper.assertTrue(Spoiling.haveSameFreshness(fresh, new ItemStack(Items.BREAD), START), "Bread that hasn't started counts as Fresh");
        ItemStack stale = new ItemStack(Items.BREAD);
        Spoiling.setExpiresAt(stale, START + ShelfLives.ticksFor(stale) / 4);
        helper.assertFalse(Spoiling.haveSameFreshness(fresh, stale, START), "Fresh and Stale bread don't");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void coldSlowsSpoilingAndFreezingStopsIt(GameTestHelper helper) {
        Spoiling spoiling = new Spoiling();
        ItemStack frozen = stamped(new ItemStack(Items.BEEF));
        long expires = Spoiling.expiresAt(frozen).orElseThrow();
        long tenDays = 10 * ShelfLives.TICKS_PER_DAY;
        ItemStack kept = spoiling.aged(frozen, FREEZING, tenDays, START + tenDays, NO_ROUNDING);
        helper.assertTrue(kept.is(Items.BEEF), "Frozen beef doesn't spoil in ten days");
        helper.assertTrue(Spoiling.expiresAt(kept).orElseThrow() == expires + tenDays, "its spoiling time moves with the clock");
        ItemStack hot = stamped(new ItemStack(Items.BEEF));
        long oneDay = ShelfLives.TICKS_PER_DAY;
        ItemStack hotKept = spoiling.aged(hot, HOT, oneDay, START + oneDay, NO_ROUNDING);
        helper.assertTrue(hotKept.is(Items.ROTTEN_FLESH), "Hot beef spoils 2.5 times as fast: one day uses up its 2");
        helper.assertTrue(Math.abs(Spoiling.rateAt(40.0) - FoodServerConfig.get().spoiling.coldRate.get()) < 1.0E-9, "Cold food spoils at the cold rate");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void oldFoodLooksAndTastesOld(GameTestHelper helper) {
        ItemStack bread = stamped(new ItemStack(Items.BREAD));
        long shelfLife = ShelfLives.ticksFor(bread);
        long expires = Spoiling.expiresAt(bread).orElseThrow();
        helper.assertTrue(Freshness.of(Spoiling.shareLeft(bread, START).orElseThrow()) == Freshness.FRESH, "New bread is Fresh");
        helper.assertTrue(Freshness.of(Spoiling.shareLeft(bread, expires - shelfLife / 3).orElseThrow()) == Freshness.STALE, "A third left is Stale");
        helper.assertTrue(Freshness.of(Spoiling.shareLeft(bread, expires - shelfLife / 10).orElseThrow()) == Freshness.SPOILING, "A tenth left is Spoiling");
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            ConfigOverrides.withValue(FoodServerConfig.get().spoiling.spoilingSicknessChance, 1.0, () -> {
                ItemStack old = new ItemStack(Items.BREAD);
                Spoiling.setExpiresAt(old, player.level().getGameTime() + shelfLife / 10);
                helper.assertTrue(SpoiledFoodSickness.onEaten(player, old), "Spoiling food can make you sick");
                helper.assertTrue(player.hasEffect(MobEffects.HUNGER), "with Hunger");
            });
            ItemStack fresh = new ItemStack(Items.BREAD);
            Spoiling.setExpiresAt(fresh, player.level().getGameTime() + shelfLife);
            helper.assertFalse(SpoiledFoodSickness.onEaten(player, fresh), "Fresh food never does");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    private static ItemStack stamped(ItemStack food) {
        return new Spoiling().aged(food, AVERAGE, 20L, START, NO_ROUNDING);
    }

    private static ItemStack spoiledAtAverage(ItemStack food) {
        ItemStack stamped = stamped(food);
        long later = Spoiling.expiresAt(stamped).orElseThrow() + 1;
        return new Spoiling().aged(stamped, AVERAGE, later - START, later, NO_ROUNDING);
    }
}
