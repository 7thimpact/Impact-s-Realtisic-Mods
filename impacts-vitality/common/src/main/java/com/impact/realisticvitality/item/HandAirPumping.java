package com.impact.realisticvitality.item;

import com.impact.lib.ResourceIds;
import com.impact.lib.hold.HoldAction;
import com.impact.lib.hold.HoldMotion;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirQuality;
import com.impact.realisticvitality.air.BreathingGear;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Pumping an Air Bladder with the Hand Air Pump: in good air, with the bladder in the off hand, each stroke adds one
 * use, so an empty bladder is full in {@code breathing.handPumpTicks}. Both hands work the pump, like a crank.
 */
public final class HandAirPumping implements HoldAction {
    public static final ResourceLocation ID = ResourceIds.of(VitalityMod.MOD_ID, "hand_air_pumping");
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public int cycleTicks(Player player, ItemStack pump) {
        VitalityServerConfig.BreathingSettings settings = VitalityServerConfig.get().breathing;
        return Math.max(1, settings.handPumpTicks.get() / settings.airBladderUses.get());
    }

    @Override
    public boolean canContinue(Player player, ItemStack pump) {
        ItemStack bladder = player.getOffhandItem();
        boolean isGoodAir = BreathingGear.qualityFor(player) == AirQuality.GOOD;
        return player.getMainHandItem() == pump && bladder.getItem() instanceof AirBladderItem && isGoodAir
                && AirBladderItem.uses(bladder) < VitalityServerConfig.get().breathing.airBladderUses.get();
    }

    @Override
    public boolean completeCycle(ServerPlayer player, ItemStack pump) {
        ItemStack bladder = player.getOffhandItem();
        int uses = AirBladderItem.uses(bladder) + 1;
        AirBladderItem.setUses(bladder, uses);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.4F, 1.8F);
        LOG.debug(VitalityLogCategories.GEAR, "bladder pumped", "player", player.getScoreboardName(), "uses", uses);
        return canContinue(player, pump);
    }

    @Override
    public HoldMotion motion() {
        return HoldMotion.TURN;
    }
}
