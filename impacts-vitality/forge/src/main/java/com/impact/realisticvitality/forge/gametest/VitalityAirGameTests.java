package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.ResourceIds;
import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.air.TankAir;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.item.HandAirPumping;
import com.impact.realisticvitality.link.AirLink;
import com.impact.realisticvitality.link.VitalityLinks;
import com.impact.realisticvitality.registry.VitalityItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.function.Consumer;

/** Air Tanks on top of Thin Air: PSI against a rating, the masks that take a hose, breathing from a tank, and the Hand Air Pump. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityAirGameTests {
    private static final String LIB_NAMESPACE = VitalitySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = VitalitySkeletonGameTests.EMPTY_TEMPLATE;
    private static final double GOOD_AIR_HEIGHT = 100.0;

    private VitalityAirGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void tanksHoldPsiAgainstTheirRating(GameTestHelper helper) {
        AirTank kind = AirTank.AIR_TANK;
        ItemStack tank = new ItemStack(VitalityItems.tank(kind));
        helper.assertTrue(kind.pressure(tank) == kind.rating(), "A new tank is at its rating: " + kind.pressure(tank));
        kind.setPressure(tank, kind.rating() * 10);
        helper.assertTrue(kind.pressure(tank) == kind.maximumPressure(), "Nothing pumps a tank past its maximum");
        helper.assertTrue(kind.isOverRated(tank), "which is over its rating");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void rebreathersAndThinAirsRespiratorTakeAHose(GameTestHelper helper) {
        helper.assertTrue(TankAir.takesHose(new ItemStack(VitalityItems.mask(BreathingMask.REBREATHER))), "A Rebreather takes a hose");
        helper.assertTrue(TankAir.takesHose(new ItemStack(VitalityItems.mask(BreathingMask.NETHERITE_REBREATHER))), "So does the Netherite one");
        helper.assertFalse(TankAir.takesHose(new ItemStack(VitalityItems.mask(BreathingMask.CLOTH_MASK))), "A Cloth Mask doesn't");
        Item respirator = ResourceIds.item(TankAir.THIN_AIR_RESPIRATOR).orElseThrow();
        helper.assertTrue(TankAir.takesHose(new ItemStack(respirator)), "Thin Air's Respirator does");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aTankSuppliesAirOnlyWithAHoseMask(GameTestHelper helper) {
        withPlayer(helper, player -> {
            player.getInventory().add(new ItemStack(VitalityItems.tank(AirTank.AIR_TANK)));
            helper.assertFalse(TankAir.supplyAir(player), "Without a mask a carried tank gives no air");
            Item respirator = ResourceIds.item(TankAir.THIN_AIR_RESPIRATOR).orElseThrow();
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(respirator));
            helper.assertTrue(TankAir.supplyAir(player), "With Thin Air's Respirator on, it does");
            helper.assertTrue(TankAir.isBreathingFromTank(player), "and the player is breathing from it");
            AirTank kind = AirTank.AIR_TANK;
            TankAir.breatheSecond(player);
            ItemStack carried = carriedTank(player);
            helper.assertTrue(kind.pressure(carried) < kind.rating(), "A second of breathing takes PSI: " + kind.pressure(carried));
            kind.setPressure(carried, 0);
            helper.assertFalse(TankAir.supplyAir(player), "An empty tank gives no air");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aTankWaitsBeforeRefillingAndRefillsSlowly(GameTestHelper helper) {
        withPlayer(helper, player -> {
            AirTank kind = AirTank.AIR_TANK;
            player.getInventory().add(new ItemStack(VitalityItems.tank(kind)));
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ResourceIds.item(TankAir.THIN_AIR_RESPIRATOR).orElseThrow()));
            // Thin Air's default overworld air is yellow below y 0, where GameTests run: rest in its green band instead.
            player.moveTo(player.getX(), GOOD_AIR_HEIGHT, player.getZ());
            helper.assertTrue(VitalityLinks.air().qualityAt(player.level(), player.getEyePosition()) == AirLink.Quality.GREEN, "The player rests in good air");
            int halfFull = kind.rating() / 2;
            kind.setPressure(carriedTank(player), halfFull);
            helper.assertTrue(TankAir.supplyAir(player), "The player breathes from the tank");
            TankAir.restSecond(player);
            helper.assertTrue(kind.pressure(carriedTank(player)) == halfFull, "Right after a breath, good air doesn't refill the tank");
            TankAir.forget(player);
            TankAir.restSecond(player);
            int refilled = kind.pressure(carriedTank(player)) - halfFull;
            double psiUsedPerSecond = kind.psiPerSecond();
            helper.assertTrue(refilled > 0 && refilled < psiUsedPerSecond,
                    "Rested, a second of good air refills less than a second of walking uses: " + refilled + " against " + psiUsedPerSecond);
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aRebreatherMakesATankLastLonger(GameTestHelper helper) {
        withPlayer(helper, player -> {
            AirTank kind = AirTank.AIR_TANK;
            player.getInventory().add(new ItemStack(VitalityItems.tank(kind)));
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ResourceIds.item(TankAir.THIN_AIR_RESPIRATOR).orElseThrow()));
            TankAir.breatheSecond(player);
            int usedWithRespirator = kind.rating() - kind.pressure(carriedTank(player));
            kind.setPressure(carriedTank(player), kind.rating());
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(VitalityItems.mask(BreathingMask.REBREATHER)));
            TankAir.breatheSecond(player);
            int usedWithRebreather = kind.rating() - kind.pressure(carriedTank(player));
            helper.assertTrue(usedWithRebreather < usedWithRespirator, "A Rebreather uses less PSI: " + usedWithRebreather + " against " + usedWithRespirator);
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void anOverRatedTankCanBurst(GameTestHelper helper) {
        withPlayer(helper, player -> ConfigOverrides.withValue(VitalityServerConfig.get().breathing.tankBurstChancePerSecond, 1.0, () -> {
            AirTank kind = AirTank.AIR_TANK;
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(VitalityItems.mask(BreathingMask.REBREATHER)));
            ItemStack tank = new ItemStack(VitalityItems.tank(kind));
            kind.setPressure(tank, kind.maximumPressure());
            player.getInventory().add(tank);
            float healthBefore = player.getHealth();
            TankAir.breatheSecond(player);
            helper.assertTrue(kind.pressure(carriedTank(player)) == 0, "Breathing from a tank over its rating can burst it, leaving it empty");
            helper.assertTrue(player.getHealth() < healthBefore, "and hurting its wearer");
        }));
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void theHandPumpFillsATankUpToItsRating(GameTestHelper helper) {
        withPlayer(helper, player -> {
            AirTank kind = AirTank.AIR_TANK;
            ItemStack pump = new ItemStack(VitalityItems.handAirPump());
            ItemStack tank = new ItemStack(VitalityItems.tank(kind));
            kind.setPressure(tank, 0);
            player.setItemInHand(InteractionHand.MAIN_HAND, pump);
            player.setItemInHand(InteractionHand.OFF_HAND, tank);
            HandAirPumping pumping = new HandAirPumping();
            pumping.completeCycle(player, pump);
            int afterOneStroke = kind.pressure(player.getOffhandItem());
            helper.assertTrue(afterOneStroke > 0 && afterOneStroke < kind.rating(), "One stroke adds some PSI: " + afterOneStroke);
            for (int stroke = 0; stroke < 100; stroke++) {
                pumping.completeCycle(player, pump);
            }
            helper.assertTrue(kind.pressure(player.getOffhandItem()) == kind.rating(), "Pumping stops at the rating");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void thePressureGaugeReadsTheFullestTank(GameTestHelper helper) {
        withPlayer(helper, player -> {
            AirTank kind = AirTank.AIR_TANK;
            helper.assertTrue(TankAir.fullestTank(player).isEmpty(), "No tank, no reading");
            ItemStack low = new ItemStack(VitalityItems.tank(kind));
            kind.setPressure(low, 100);
            player.getInventory().add(low);
            player.getInventory().add(new ItemStack(VitalityItems.tank(AirTank.SHULKER_AIR_TANK)));
            TankAir.TankReading reading = TankAir.fullestTank(player).orElseThrow();
            helper.assertTrue(reading.pressure() == AirTank.SHULKER_AIR_TANK.rating(), "The fullest tank is read: " + reading.pressure());
        });
    }

    private static ItemStack carriedTank(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> stack.getItem() == VitalityItems.tank(AirTank.AIR_TANK)).findFirst().orElseThrow();
    }

    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> test) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        player.setGameMode(GameType.SURVIVAL);
        MockPlayers.endSpawnProtection(player);
        try {
            test.accept(player);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }
}
