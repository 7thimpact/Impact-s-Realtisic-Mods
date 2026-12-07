package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.forge.mixin.ThirstSamplingTarget;
import com.impact.realisticvitality.link.ThirstLink;
import com.impact.realisticvitality.link.VitalityLinks;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.ContainerContents;
import com.impact.realisticvitality.thirst.Drinking;
import com.impact.realisticvitality.thirst.WaterContainer;
import com.impact.realisticvitality.thirst.WaterContainers;
import com.impact.realisticvitality.thirst.WaterGrades;
import com.impact.realisticvitality.thirst.WaterPurity;
import com.impact.realisticvitality.thirst.WaterSources;
import com.thirstwastaken2.api.ThirstApi;
import com.thirstwastaken2.purity.WaterQuality;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Consumer;

/**
 * Vitality's grades are Thirst Was Taken 2's: how they map, the ground lowering its own grading (through the real
 * {@code WaterPurity.sampleAt}, so the hook is checked too), cauldrons keeping their grade in Vitality's containers, and
 * what drinking does.
 */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityWaterGradeGameTests {
    private static final String LIB_NAMESPACE = VitalitySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = VitalitySkeletonGameTests.EMPTY_TEMPLATE;
    private static final ThirstLink.DrinkPoints BOTTLE_POINTS = new ThirstLink.DrinkPoints(6, 8);
    private static final List<Direction> TOUCHED_SIDES = List.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
    private static final float LOOKING_STRAIGHT_DOWN = 90.0F;
    private static final int OPEN_AIR_ABOVE_WATER = 3;

    private VitalityWaterGradeGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void everyGradeSurvivesABottle(GameTestHelper helper) {
        for (WaterPurity grade : WaterPurity.values()) {
            ItemStack bottle = WaterGrades.bottle(grade);
            helper.assertTrue(WaterGrades.of(bottle).equals(Optional.of(grade)), grade.serializedName + " water reads back as itself, got " + WaterGrades.of(bottle));
        }
        helper.assertTrue(VitalityLinks.thirst().isSaltWater(WaterGrades.bottle(WaterPurity.SALT)), "Salt water is Thirst Was Taken 2's salt water");
        helper.assertTrue(VitalityLinks.thirst().purity(WaterGrades.bottle(WaterPurity.DIRTY)) == 0, "Dirty water is its Dirty water");
        helper.assertTrue(VitalityLinks.thirst().purity(WaterGrades.bottle(WaterPurity.UNCLEAN)) == 1, "Unclean water is its Murky water");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void gradesMapOntoThirstWasTaken2Qualities(GameTestHelper helper) {
        helper.assertTrue(WaterGrades.fromThirstPurity(0) == WaterPurity.DIRTY, "Its Dirty is Dirty");
        helper.assertTrue(WaterGrades.fromThirstPurity(1) == WaterPurity.UNCLEAN, "Its Murky is Unclean");
        helper.assertTrue(WaterGrades.fromThirstPurity(2) == WaterPurity.CLEAN, "Its Clean is Clean");
        helper.assertTrue(WaterGrades.fromThirstPurity(3) == WaterPurity.PURIFIED, "Its Pure is Pure");
        helper.assertTrue(WaterGrades.fromSample(ThirstLink.SALT_WATER) == WaterPurity.SALT, "Its sea water is Salt");
        helper.assertTrue(WaterPurity.bySerializedName("filthy").equals(Optional.of(WaterPurity.DIRTY)), "Retired Filthy reads as Dirty");
        helper.assertTrue(WaterPurity.bySerializedName("decent").equals(Optional.of(WaterPurity.CLEAN)), "Retired Decent reads as Clean");
        helper.assertTrue(WaterPurity.PURIFIED.lowered(2) == WaterPurity.UNCLEAN && WaterPurity.UNCLEAN.lowered(2) == WaterPurity.DIRTY,
                "Lowering stops at Dirty");
        helper.assertTrue(WaterPurity.SALT.lowered(1) == WaterPurity.SALT && WaterPurity.SALT.boiled() == WaterPurity.SALT, "Salt water has no grade to change");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void thirstWasTaken2GradesWaterOnDirtLower(GameTestHelper helper) {
        helper.assertTrue(ThirstSamplingTarget.problem().isEmpty(), "The hook into Thirst Was Taken 2's grading applies: " + ThirstSamplingTarget.problem());
        ServerLevel level = helper.getLevel();
        BlockPos onStone = placeWater(level, helper.absolutePos(new BlockPos(1, 2, 1)), List.of());
        BlockPos onDirt = placeWater(level, helper.absolutePos(new BlockPos(4, 2, 1)), List.of(Direction.DOWN));
        BlockPos amongDirt = placeWater(level, helper.absolutePos(new BlockPos(1, 2, 4)), TOUCHED_SIDES);
        Optional<Integer> clear = freshPurity(level, onStone);
        if (clear.isEmpty()) {
            // The test world put the structure in an ocean or beach biome: sea water has no grade to lower.
            helper.succeed();
            return;
        }
        int expectedOnDirt = Math.max(0, clear.get() - 1);
        int expectedAmongDirt = Math.max(0, clear.get() - 2);
        helper.assertTrue(freshPurity(level, onDirt).equals(Optional.of(expectedOnDirt)),
                "Water on dirt is a grade worse than on stone (" + clear.get() + "), got " + freshPurity(level, onDirt));
        helper.assertTrue(freshPurity(level, amongDirt).equals(Optional.of(expectedAmongDirt)),
                "Water surrounded by dirt is two grades worse, got " + freshPurity(level, amongDirt));
        helper.assertTrue(WaterSources.purityAt(level, amongDirt) == WaterGrades.fromThirstPurity(expectedAmongDirt),
                "Vitality's containers take the same grade");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aGlassBottleFilledThroughThirstWasTaken2IsSoiled(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos water = placeWater(level, helper.absolutePos(new BlockPos(4, 2, 4)), TOUCHED_SIDES);
        // GameTests run deep in a normal world, where generated lava can sit above the structure: open the bottle's way down.
        for (int height = 1; height <= OPEN_AIR_ABOVE_WATER; height++) {
            level.setBlockAndUpdate(water.above(height), Blocks.AIR.defaultBlockState());
        }
        OptionalInt sampled = VitalityLinks.thirst().sampleAt(level, water);
        helper.assertTrue(sampled.isPresent(), "Thirst Was Taken 2 grades the water");
        WaterPurity expected = WaterGrades.fromSample(sampled.getAsInt());
        withPlayer(helper, player -> {
            player.moveTo(water.getX() + 0.5, water.getY() + 1.0, water.getZ() + 0.5, 0.0F, LOOKING_STRAIGHT_DOWN);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
            // Item.use returns the filled bottle; only the game's click handling puts it in the hand.
            ItemStack filledBottle = player.getMainHandItem().use(level, player, InteractionHand.MAIN_HAND).getObject();
            Optional<WaterPurity> filled = WaterGrades.of(filledBottle);
            helper.assertTrue(filled.equals(Optional.of(expected)), "A bottle takes the soiled grade " + expected.serializedName + ", got " + filled);
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void cauldronsKeepTheirGradeInVitalityContainers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos saltCauldron = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos pureCauldron = helper.absolutePos(new BlockPos(3, 1, 1));
        BlockState salty = placeCauldron(level, saltCauldron, WaterQuality.SALT);
        BlockState pure = placeCauldron(level, pureCauldron, WaterQuality.fresh(3));
        withPlayer(helper, player -> {
            helper.assertTrue(fillCup(level, player, salty, saltCauldron) == WaterPurity.SALT, "Sea water poured into a cauldron stays salty in a Wooden Cup");
            helper.assertTrue(fillCup(level, player, pure, pureCauldron) == WaterPurity.PURIFIED, "Pure cauldron water stays Pure");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void dirtyWaterCanBeThrownUp(GameTestHelper helper) {
        withPlayer(helper, player -> ConfigOverrides.withValue(VitalityServerConfig.get().purity.vomitChances, List.of("dirty=1"), () -> {
            int foodBefore = player.getFoodData().getFoodLevel();
            Optional<ThirstLink.DrinkPoints> dirty = Drinking.onWaterDrunk(player, WaterGrades.bottle(WaterPurity.DIRTY), BOTTLE_POINTS);
            helper.assertTrue(dirty.isEmpty(), "Throwing up loses the drink");
            helper.assertTrue(player.getFoodData().getFoodLevel() < foodBefore, "and some hunger");
            Optional<ThirstLink.DrinkPoints> clean = Drinking.onWaterDrunk(player, WaterGrades.bottle(WaterPurity.CLEAN), BOTTLE_POINTS);
            helper.assertTrue(clean.equals(Optional.of(BOTTLE_POINTS)), "Clean water is left as Thirst Was Taken 2 gives it");
        }));
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void saltWaterFromAContainerQuenchesNothing(GameTestHelper helper) {
        withPlayer(helper, player -> {
            int thirstBefore = ThirstApi.thirst(player);
            Drinking.drinkWater(player, WaterPurity.SALT, "test");
            helper.assertTrue(ThirstApi.thirst(player) <= thirstBefore, "Salt water gives no thirst, got " + thirstBefore + " to " + ThirstApi.thirst(player));
        });
    }

    // Water with dirt on the listed sides (below and the four around it) and stone on the rest, open to the sky.
    private static BlockPos placeWater(ServerLevel level, BlockPos water, List<Direction> dirtSides) {
        TOUCHED_SIDES.forEach(side -> level.setBlockAndUpdate(water.relative(side), groundBlock(dirtSides.contains(side)).defaultBlockState()));
        level.setBlockAndUpdate(water, Blocks.WATER.defaultBlockState());
        return water;
    }

    private static Block groundBlock(boolean isDirt) {
        return isDirt ? Blocks.DIRT : Blocks.STONE;
    }

    // Thirst Was Taken 2's purity for the water, or nothing for sea water.
    private static Optional<Integer> freshPurity(ServerLevel level, BlockPos water) {
        WaterQuality quality = com.thirstwastaken2.purity.WaterPurity.sampleAt(level, water);
        return quality instanceof WaterQuality.Fresh fresh ? Optional.of(fresh.purity()) : Optional.empty();
    }

    private static BlockState placeCauldron(ServerLevel level, BlockPos position, WaterQuality quality) {
        BlockState cauldron = Blocks.WATER_CAULDRON.defaultBlockState()
                .setValue(LayeredCauldronBlock.LEVEL, 3)
                .setValue(com.thirstwastaken2.purity.WaterPurity.BLOCK_PURITY, com.thirstwastaken2.purity.WaterPurity.storedValue(quality));
        level.setBlockAndUpdate(position, cauldron);
        return cauldron;
    }

    private static WaterPurity fillCup(ServerLevel level, ServerPlayer player, BlockState cauldron, BlockPos position) {
        ItemStack cup = new ItemStack(VitalityItems.container(WaterContainer.WOODEN_CUP));
        player.setItemInHand(InteractionHand.MAIN_HAND, cup);
        WaterContainers.fillFromCauldron(cauldron, level, position, player, InteractionHand.MAIN_HAND, cup);
        return ContainerContents.read(cup).purity();
    }

    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> test) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        player.setGameMode(GameType.SURVIVAL);
        try {
            test.accept(player);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }
}
