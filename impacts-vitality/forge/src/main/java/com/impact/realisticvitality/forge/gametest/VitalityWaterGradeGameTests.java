package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.link.ThirstLink;
import com.impact.realisticvitality.link.VitalityLinks;
import com.impact.realisticvitality.thirst.Drinking;
import com.impact.realisticvitality.thirst.SootyWater;
import com.impact.realisticvitality.thirst.WaterGrades;
import com.impact.realisticvitality.thirst.WaterPurity;
import com.thirstwastaken2.purity.WaterQuality;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Vitality's seven grades on Thirst Was Taken 2's water: how they map, the Filthy and Decent marks, and what drinking them does. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityWaterGradeGameTests {
    private static final String LIB_NAMESPACE = VitalitySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = VitalitySkeletonGameTests.EMPTY_TEMPLATE;
    private static final ThirstLink.DrinkPoints BOTTLE_POINTS = new ThirstLink.DrinkPoints(6, 8);

    private VitalityWaterGradeGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void everyGradeSurvivesABottle(GameTestHelper helper) {
        for (WaterPurity grade : WaterPurity.values()) {
            ItemStack bottle = WaterGrades.bottle(grade);
            helper.assertTrue(WaterGrades.of(bottle).equals(Optional.of(grade)), grade.serializedName + " water reads back as itself, got " + WaterGrades.of(bottle));
        }
        helper.assertTrue(VitalityLinks.thirst().isSaltWater(WaterGrades.bottle(WaterPurity.SALT)), "Salt water is Thirst Was Taken 2's salt water");
        helper.assertTrue(VitalityLinks.thirst().purity(WaterGrades.bottle(WaterPurity.FILTHY)) == 0, "Filthy water is its dirty water");
        helper.assertTrue(VitalityLinks.thirst().purity(WaterGrades.bottle(WaterPurity.DECENT)) == 2, "Decent water is its clean water");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aMarkCountsOnlyWhileThePurityMatches(GameTestHelper helper) {
        ItemStack filthy = WaterGrades.bottle(WaterPurity.FILTHY);
        com.thirstwastaken2.purity.WaterPurity.setQuality(filthy, WaterQuality.fresh(2));
        helper.assertTrue(WaterGrades.of(filthy).equals(Optional.of(WaterPurity.CLEAN)), "Filthy water boiled clean by Thirst Was Taken 2 is Clean");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void waterTakenAmongSootIsDirtyOrFilthy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos filthySource = helper.absolutePos(new BlockPos(1, 1, 1));
        surroundWithDirt(level, filthySource, List.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST));
        BlockPos dirtySource = helper.absolutePos(new BlockPos(4, 1, 1));
        surroundWithDirt(level, dirtySource, List.of(Direction.DOWN));
        ItemStack filthy = fillFrom(level, filthySource, WaterPurity.UNCLEAN);
        helper.assertTrue(WaterGrades.of(filthy).equals(Optional.of(WaterPurity.FILTHY)), "Murky water taken among dirt is Filthy, got " + WaterGrades.of(filthy));
        helper.assertTrue(VitalityLinks.thirst().purity(filthy) == 0, "which is Thirst Was Taken 2's Dirty water");
        ItemStack dirty = fillFrom(level, dirtySource, WaterPurity.CLEAN);
        helper.assertTrue(WaterGrades.of(dirty).equals(Optional.of(WaterPurity.DIRTY)), "Clean water taken by a little dirt is Dirty, got " + WaterGrades.of(dirty));
        helper.assertTrue(VitalityLinks.thirst().purity(dirty) == 1, "which is Thirst Was Taken 2's Murky water, marked");
        ItemStack unsampled = WaterGrades.bottle(WaterPurity.UNCLEAN);
        SootyWater.gradeBySource(unsampled);
        helper.assertTrue(WaterGrades.of(unsampled).equals(Optional.of(WaterPurity.UNCLEAN)), "Without a sampled source it stays Unclean");
        ItemStack pure = fillFrom(level, filthySource, WaterPurity.PURIFIED);
        helper.assertTrue(WaterGrades.of(pure).equals(Optional.of(WaterPurity.PURIFIED)), "Pure water is left alone");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void gradesMapOntoThirstWasTaken2Qualities(GameTestHelper helper) {
        helper.assertTrue(WaterGrades.fromThirstPurity(0) == WaterPurity.FILTHY, "Its Dirty is Filthy");
        helper.assertTrue(WaterGrades.fromThirstPurity(1) == WaterPurity.UNCLEAN, "Its Murky is Unclean");
        helper.assertTrue(WaterGrades.thirstPurity(WaterPurity.DIRTY) == 1, "Dirty is marked Murky water");
        helper.assertTrue(WaterGrades.fromThirstPurity(2) == WaterPurity.CLEAN, "Its Clean is Clean");
        helper.assertTrue(WaterGrades.fromThirstPurity(3) == WaterPurity.PURIFIED, "Its Pure is Pure");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void decentWaterQuenchesLess(GameTestHelper helper) {
        withPlayer(helper, player -> {
            ThirstLink.DrinkPoints decent = Drinking.onWaterDrunk(player, WaterGrades.bottle(WaterPurity.DECENT), BOTTLE_POINTS).orElseThrow();
            helper.assertTrue(decent.thirst() == BOTTLE_POINTS.thirst(), "Decent water gives the same thirst");
            helper.assertTrue(decent.quenched() == 6, "but three-quarters of the quenching, got " + decent.quenched());
            ThirstLink.DrinkPoints clean = Drinking.onWaterDrunk(player, WaterGrades.bottle(WaterPurity.CLEAN), BOTTLE_POINTS).orElseThrow();
            helper.assertTrue(clean.equals(BOTTLE_POINTS), "Clean water is left as Thirst Was Taken 2 gives it");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void filthyWaterCanBeThrownUp(GameTestHelper helper) {
        withPlayer(helper, player -> ConfigOverrides.withValue(VitalityServerConfig.get().purity.vomitChances, List.of("filthy=1"), () -> {
            int foodBefore = player.getFoodData().getFoodLevel();
            Optional<ThirstLink.DrinkPoints> filthy = Drinking.onWaterDrunk(player, WaterGrades.bottle(WaterPurity.FILTHY), BOTTLE_POINTS);
            helper.assertTrue(filthy.isEmpty(), "Throwing up loses the drink");
            helper.assertTrue(player.getFoodData().getFoodLevel() < foodBefore, "and some hunger");
            Optional<ThirstLink.DrinkPoints> dirty = Drinking.onWaterDrunk(player, WaterGrades.bottle(WaterPurity.DIRTY), BOTTLE_POINTS);
            helper.assertTrue(dirty.isPresent(), "Dirty water's chance is its own (0 here)");
        }));
    }

    private static void surroundWithDirt(ServerLevel level, BlockPos water, List<Direction> sides) {
        sides.forEach(side -> level.setBlockAndUpdate(water.relative(side), Blocks.DIRT.defaultBlockState()));
        level.setBlockAndUpdate(water, Blocks.WATER.defaultBlockState());
    }

    // As Thirst Was Taken 2 fills a bottle: it samples the block, then stamps the bottle with the quality it found.
    private static ItemStack fillFrom(ServerLevel level, BlockPos water, WaterPurity stampedGrade) {
        SootyWater.rememberSource(level, new BlockHitResult(Vec3.atCenterOf(water), Direction.UP, water, false));
        ItemStack filled = WaterGrades.bottle(stampedGrade);
        SootyWater.gradeBySource(filled);
        return filled;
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
