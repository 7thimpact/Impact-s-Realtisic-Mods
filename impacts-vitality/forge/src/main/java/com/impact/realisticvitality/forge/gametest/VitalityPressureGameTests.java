package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirQuality;
import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.air.AirTicks;
import com.impact.realisticvitality.air.Breathing;
import com.impact.realisticvitality.air.BreathingGear;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.registry.VitalityItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.function.Consumer;

/** Air by the work you do, Air Tanks in PSI against their rating, and the risk of pumping one past it. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityPressureGameTests {
    private static final String LIB_NAMESPACE = VitalitySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = VitalitySkeletonGameTests.EMPTY_TEMPLATE;
    private static final double CLOSE = 1.0E-6;

    private VitalityPressureGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void tanksHoldPsiAgainstTheirRating(GameTestHelper helper) {
        ItemStack tank = new ItemStack(VitalityItems.tank(AirTank.AIR_TANK));
        AirTank kind = AirTank.AIR_TANK;
        helper.assertTrue(kind.pressure(tank) == kind.rating(), "A new tank is at its rating: " + kind.pressure(tank));
        ItemStack old = new ItemStack(VitalityItems.tank(AirTank.AIR_TANK));
        old.getOrCreateTag().putInt(VitalityMod.MOD_ID + ":air", kind.ratedTicks() / 2);
        helper.assertTrue(Math.abs(kind.pressure(old) - kind.rating() / 2) <= 1, "An old tank half full of air is half its rating in PSI");
        kind.setPressure(tank, kind.rating() * 10);
        helper.assertTrue(kind.pressure(tank) == kind.maximumPressure(), "Nothing pumps a tank past its maximum");
        helper.assertTrue(kind.isOverRated(tank), "which is over its rating");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void anOverRatedTankCanBurstAndOneLeftAloneLeaksDown(GameTestHelper helper) {
        withPlayer(helper, player -> ConfigOverrides.withValue(VitalityServerConfig.get().breathing.tankBurstChancePerSecond, 1.0, () -> {
            AirTank kind = AirTank.AIR_TANK;
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(VitalityItems.mask(BreathingMask.RESPIRATOR)));
            ItemStack tank = new ItemStack(VitalityItems.tank(AirTank.AIR_TANK));
            kind.setPressure(tank, kind.maximumPressure());
            player.getInventory().add(tank);
            float healthBefore = player.getHealth();
            BreathingGear.tickSecond(player, AirQuality.THIN, true);
            ItemStack carried = player.getInventory().items.stream().filter(stack -> stack.is(VitalityItems.tank(AirTank.AIR_TANK))).findFirst().orElseThrow();
            helper.assertTrue(kind.pressure(carried) == 0, "Breathing from a tank over its rating can burst it, leaving it empty");
            helper.assertTrue(player.getHealth() < healthBefore, "and hurting its wearer");
            kind.setPressure(carried, kind.maximumPressure());
            BreathingGear.tickSecond(player, AirQuality.GOOD, false);
            helper.assertTrue(kind.pressure(carried) < kind.maximumPressure() && kind.pressure(carried) >= kind.rating(),
                    "Left alone, an over-rated tank leaks back toward its rating");
        }));
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void airRunsOutByTheWorkYouDo(GameTestHelper helper) {
        withPlayer(helper, player -> {
            VitalityServerConfig.AirSettings settings = VitalityServerConfig.get().air;
            helper.assertTrue(Math.abs(Breathing.rate(player) - settings.idleBreathing.get()) < CLOSE, "Standing still breathes slowly");
            player.setSprinting(true);
            helper.assertTrue(Math.abs(Breathing.rate(player) - settings.hardBreathing.get()) < CLOSE, "Sprinting breathes hard");
            player.setSprinting(false);
            int lostIdle = 0;
            for (int tick = 0; tick < 10; tick++) {
                lostIdle += AirTicks.underwaterAirLoss(player, 1);
            }
            helper.assertTrue(lostIdle == (int) Math.round(10 * settings.idleBreathing.get()), "Underwater, standing still loses air at the idle rate: " + lostIdle);
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aTankIsOnlyBreathedFromWhenTheAirIsBad(GameTestHelper helper) {
        withPlayer(helper, player -> {
            AirTank kind = AirTank.AIR_TANK;
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(VitalityItems.mask(BreathingMask.RESPIRATOR)));
            player.getInventory().add(new ItemStack(VitalityItems.tank(AirTank.AIR_TANK)));
            helper.assertTrue(BreathingGear.hasTankAir(player), "With a Respirator on, a carried tank has air to give");
            BreathingGear.tickSecond(player, AirQuality.GOOD, false);
            ItemStack carried = player.getInventory().items.stream().filter(stack -> stack.is(VitalityItems.tank(AirTank.AIR_TANK))).findFirst().orElseThrow();
            helper.assertTrue(kind.pressure(carried) == kind.rating(), "Out of water in good air it isn't breathed from");
        });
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
