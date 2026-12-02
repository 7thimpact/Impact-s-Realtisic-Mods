package com.impact.realisticvitality.item;

import com.impact.lib.ResourceIds;
import com.impact.lib.hold.HoldAction;
import com.impact.lib.hold.HoldMotion;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.link.AirLink;
import com.impact.realisticvitality.link.VitalityLinks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Pumping an Air Tank with the Hand Air Pump: in good air, with the tank in the off hand, each stroke adds PSI, so an
 * empty tank reaches its rating in {@code breathing.handPumpTicks}. Never past the rating: only a compressor does that.
 * Both hands work the pump, like a crank.
 */
public final class HandAirPumping implements HoldAction {
    public static final ResourceLocation ID = ResourceIds.of(VitalityMod.MOD_ID, "hand_air_pumping");
    private static final int STROKE_TICKS = 10;
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public int cycleTicks(Player player, ItemStack pump) {
        return STROKE_TICKS;
    }

    @Override
    public boolean canContinue(Player player, ItemStack pump) {
        ItemStack tank = player.getOffhandItem();
        if (player.getMainHandItem() != pump || !(tank.getItem() instanceof AirTankItem tankItem)) {
            return false;
        }
        boolean isGoodAir = VitalityLinks.air().qualityAt(player.level(), player.getEyePosition()) == AirLink.Quality.GREEN;
        return isGoodAir && !player.isUnderWater() && tankItem.tank.pressure(tank) < tankItem.tank.rating();
    }

    @Override
    public boolean completeCycle(ServerPlayer player, ItemStack pump) {
        ItemStack tank = player.getOffhandItem();
        AirTank kind = ((AirTankItem) tank.getItem()).tank;
        int strokesToFill = Math.max(1, VitalityServerConfig.get().breathing.handPumpTicks.get() / STROKE_TICKS);
        int pressure = Math.min(kind.rating(), kind.pressure(tank) + Math.max(1, kind.rating() / strokesToFill));
        kind.setPressure(tank, pressure);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.4F, 1.8F);
        LOG.debug(VitalityLogCategories.GEAR, "tank pumped", "player", player.getScoreboardName(), "tank", kind.itemPath, "psi", pressure);
        return canContinue(player, pump);
    }

    @Override
    public HoldMotion motion() {
        return HoldMotion.TURN;
    }
}
