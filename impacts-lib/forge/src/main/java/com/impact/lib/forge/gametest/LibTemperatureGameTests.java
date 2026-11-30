package com.impact.lib.forge.gametest;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.temperature.ContainerTemperatures;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.lib.temperature.Surroundings;
import com.impact.lib.temperature.TemperatureUnit;
import com.impact.lib.temperature.TemperatureWord;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Optional;
import java.util.OptionalInt;

/** Lib's item and container temperatures: the five words, items moving toward their surroundings, containers catching up, coolants and attached Thermometers. */
@GameTestHolder(ImpactsLib.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LibTemperatureGameTests {
    private static final String EMPTY_TEMPLATE = "empty";
    private static final long ONE_HOUR_TICKS = 72000L;

    private LibTemperatureGameTests() {
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void temperaturesReadAsFiveWords(GameTestHelper helper) {
        helper.assertTrue(TemperatureWord.of(20.0) == TemperatureWord.FREEZING, "20°F is Freezing");
        helper.assertTrue(TemperatureWord.of(40.0) == TemperatureWord.COLD, "40°F is Cold");
        helper.assertTrue(TemperatureWord.of(65.0) == TemperatureWord.AVERAGE, "65°F is Average");
        helper.assertTrue(TemperatureWord.of(95.0) == TemperatureWord.WARM, "95°F is Warm");
        helper.assertTrue(TemperatureWord.of(160.0) == TemperatureWord.HOT, "160°F is Hot");
        helper.assertTrue(TemperatureUnit.CELSIUS.format(212.0).equals("100°C"), "212°F reads 100°C");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void hotItemsCoolTowardTheirSurroundings(GameTestHelper helper) {
        ItemStack bread = new ItemStack(Items.BREAD);
        ItemTemperatures.set(bread, 150.0);
        double rounding = ItemTemperatures.roundingFor(1L);
        ItemTemperatures.exchange(bread, 60.0, 20L * 240, 1.0, rounding);
        int afterOneSpan = ItemTemperatures.get(bread).orElseThrow();
        helper.assertTrue(Math.abs(afterOneSpan - (60.0 + 90.0 / Math.E)) <= 1.0, "After itemCoolingSeconds, a third of the gap is left: " + afterOneSpan);
        ItemTemperatures.exchange(bread, 60.0, ONE_HOUR_TICKS, 1.0, rounding);
        helper.assertTrue(ItemTemperatures.get(bread).isEmpty(), "Once it reaches its surroundings it loses its own temperature");
        helper.assertTrue(bread.getTag() == null, "and the stack is plain bread again, so it stacks with any bread");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void equalStacksStayStackable(GameTestHelper helper) {
        ItemStack first = new ItemStack(Items.COOKED_BEEF);
        ItemStack second = new ItemStack(Items.COOKED_BEEF);
        ItemTemperatures.set(first, 140.0);
        ItemTemperatures.set(second, 140.0);
        for (long gameTime = 0; gameTime < 50; gameTime++) {
            double rounding = ItemTemperatures.roundingFor(gameTime);
            ItemTemperatures.exchange(first, 65.0, 20L, 1.0, rounding);
            ItemTemperatures.exchange(second, 65.0, 20L, 1.0, rounding);
        }
        OptionalInt temperature = ItemTemperatures.get(first);
        helper.assertTrue(temperature.isPresent() && temperature.getAsInt() < 140, "Small steps still add up: " + temperature);
        helper.assertTrue(ItemStack.isSameItemSameTags(first, second), "Two equal stacks change together and still stack");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void containersCatchUpAndCoolantsChillThem(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos chestPosition = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(chestPosition, Blocks.CHEST.defaultBlockState());
        ChestBlockEntity chest = (ChestBlockEntity) level.getBlockEntity(chestPosition);
        ContainerTemperatures temperatures = ContainerTemperatures.of(level);
        // The test world keeps its saved data between runs, and a run skips its clock ahead: start this spot afresh.
        temperatures.forget(chestPosition);
        double air = Surroundings.airAt(level, chestPosition);
        helper.assertTrue(ContainerTemperatures.temperatureOf(level, chestPosition, chest) == air, "An empty chest is at the air's temperature");
        chest.setItem(1, new ItemStack(Items.ICE));
        helper.assertTrue(ContainerTemperatures.temperatureOf(level, chestPosition, chest) <= Math.min(air, 28.0), "Ice keeps it at 28°F or colder");
        ItemStack hotStone = new ItemStack(Items.STONE);
        ItemTemperatures.set(hotStone, 160.0);
        chest.setItem(0, hotStone);
        temperatures.catchUp(level, chestPosition, chest);
        helper.assertTrue(ItemTemperatures.get(chest.getItem(0)).orElseThrow() == 160, "The first look only starts the clock");
        temperatures.catchUpTo(level, chestPosition, chest, level.getGameTime() + ONE_HOUR_TICKS);
        helper.assertTrue(ItemTemperatures.get(chest.getItem(0)).isEmpty(), "An hour later the stone is at the chest's temperature (stone isn't in #impactslib:takes_temperature, so it's plain stone again)");
        helper.succeed();
    }

    @GameTest(template = EMPTY_TEMPLATE)
    public static void attachedThermometersComeBackWhenTheContainerGoes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos chestPosition = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(chestPosition, Blocks.CHEST.defaultBlockState());
        ContainerTemperatures temperatures = ContainerTemperatures.of(level);
        temperatures.forget(chestPosition);
        helper.assertTrue(temperatures.attachThermometer(level, chestPosition, ResourceIds.itemId(Items.CLOCK)), "A Thermometer attaches");
        helper.assertFalse(temperatures.attachThermometer(level, chestPosition, ResourceIds.itemId(Items.CLOCK)), "Only one per container");
        Optional<ItemStack> returned = temperatures.forget(chestPosition);
        helper.assertTrue(returned.isPresent() && returned.get().is(Items.CLOCK), "Breaking the container gives the Thermometer back");
        helper.assertTrue(temperatures.thermometerAt(chestPosition).isEmpty(), "and forgets it");
        helper.succeed();
    }
}
