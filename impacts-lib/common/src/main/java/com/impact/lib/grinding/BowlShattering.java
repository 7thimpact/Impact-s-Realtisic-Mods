package com.impact.lib.grinding;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.advancement.LibTriggers;
import com.impact.lib.config.LibServerConfig;
import com.impact.lib.debug.LibLogCategories;
import com.impact.lib.log.ImpactsLog;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A grinding stick worked against a glass bowl in the other hand: the glass shatters and cuts. Rock go glass, glass go kaboom. */
public final class BowlShattering {
    public static final TagKey<Item> FRAGILE_BOWLS = TagKey.create(Registries.ITEM, ResourceIds.of(ImpactsLib.MOD_ID, "fragile_bowls"));
    public static final ResourceKey<DamageType> SHATTERED_BOWL = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceIds.of(ImpactsLib.MOD_ID, "shattered_bowl"));
    private static final int GLASS_PARTICLES = 16;
    private static final ImpactsLog LOG = ImpactsLog.of(ImpactsLib.MOD_ID);

    private BowlShattering() {
    }

    /** Whether the other hand holds a glass bowl the stick would shatter. */
    public static boolean wouldShatter(Player player, InteractionHand stickHand) {
        return player.getItemInHand(otherHand(stickHand)).is(FRAGILE_BOWLS);
    }

    /** Shatters the bowl in the other hand: gone, with a crash, a shower of glass, a cut and the achievement's trigger. */
    public static void shatter(Level level, Player player, InteractionHand stickHand) {
        ItemStack bowl = player.getItemInHand(otherHand(stickHand));
        level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        serverPlayer.serverLevel().sendParticles(new ItemParticleOption(ParticleTypes.ITEM, bowl.copy()), player.getX(), player.getEyeY() - 0.4,
                player.getZ(), GLASS_PARTICLES, 0.2, 0.2, 0.2, 0.08);
        String bowlId = ResourceIds.itemId(bowl.getItem()).toString();
        bowl.shrink(1);
        DamageSource cut = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SHATTERED_BOWL));
        player.hurt(cut, LibServerConfig.get().grinder.shatterDamage.get().floatValue());
        LibTriggers.BOWL_SHATTERED.trigger(serverPlayer);
        LOG.debug(LibLogCategories.GRINDER, "bowl shattered", "player", serverPlayer.getScoreboardName(), "bowl", bowlId);
    }

    private static InteractionHand otherHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }
}
