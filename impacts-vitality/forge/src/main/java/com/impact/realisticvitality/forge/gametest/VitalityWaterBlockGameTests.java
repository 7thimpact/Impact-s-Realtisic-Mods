package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.registry.VitalityBlocks;
import com.impact.realisticvitality.thirst.WaterGrades;
import com.impact.realisticvitality.thirst.WaterPurity;
import com.impact.realisticvitality.thirst.block.RainBarrelBlock;
import com.impact.realisticvitality.thirst.block.RainBarrelBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Optional;
import java.util.function.Consumer;

/** Vitality milestone 3, part 3: the Rain Barrel collects rain, the Water Filter and Copper Still purify water. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityWaterBlockGameTests {
    private static final String LIB_NAMESPACE = VitalitySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = VitalitySkeletonGameTests.EMPTY_TEMPLATE;

    private VitalityWaterBlockGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void rainBarrelCollectsADrinkPerMinuteOfRain(GameTestHelper helper) {
        BlockPos position = helper.absolutePos(BlockPos.ZERO);
        helper.getLevel().setBlockAndUpdate(position, VitalityBlocks.rainBarrel().defaultBlockState());
        RainBarrelBlockEntity barrel = (RainBarrelBlockEntity) helper.getLevel().getBlockEntity(position);
        int ticksPerDrink = VitalityServerConfig.get().waterBlocks.rainBarrelTicksPerDrink.get();
        for (int tick = 0; tick < ticksPerDrink; tick++) {
            barrel.collectRain(true);
        }
        helper.assertTrue(barrel.tank().drinks() == 1 && barrel.tank().purity() == WaterPurity.DECENT, "A minute of rain gives 1 drink of decent water");
        helper.assertTrue(helper.getLevel().getBlockState(position).getValue(RainBarrelBlock.FILL) == 1, "The barrel shows some water");
        for (int tick = 0; tick < ticksPerDrink; tick++) {
            barrel.collectRain(false);
        }
        helper.assertTrue(barrel.tank().drinks() == 1, "Without rain it collects nothing");
        withPlayer(helper, player -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
            useBlock(helper, player, position);
            helper.assertTrue(WaterGrades.of(player.getMainHandItem()).equals(Optional.of(WaterPurity.DECENT)), "A bottle fills with decent rainwater");
            helper.assertTrue(barrel.tank().isEmpty(), "and empties the barrel");
        });
    }

    private static void useBlock(GameTestHelper helper, ServerPlayer player, BlockPos position) {
        helper.getLevel().getBlockState(position).use(helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(position), Direction.UP, position, false));
    }

    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> test) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            test.accept(player);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }
}
