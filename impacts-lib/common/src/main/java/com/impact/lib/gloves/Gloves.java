package com.impact.lib.gloves;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.config.LibServerConfig;
import com.impact.lib.debug.LibLogCategories;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.lib.registry.ModRegistrar;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.lib.temperature.TemperatureWord;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Gloves, and what working without them costs once another Impact mod is installed (Lib alone adds no gameplay):
 * every few wood blocks broken with an empty hand leave a splinter, rough tools (stone and wooden hammers, grinding
 * sticks) can splinter the hands on a blow, breaking or picking from thorny blocks pricks, and a Hot item in the off hand
 * burns. Worn gloves take each of
 * these instead, losing one use.
 */
public final class Gloves {
    public static final TagKey<Item> GLOVES = TagKey.create(Registries.ITEM, ResourceIds.of(ImpactsLib.MOD_ID, "gloves"));
    public static final TagKey<Item> ROUGH_TOOLS = TagKey.create(Registries.ITEM, ResourceIds.of(ImpactsLib.MOD_ID, "rough_tools"));
    public static final TagKey<Block> SPLINTERING_BLOCKS = TagKey.create(Registries.BLOCK, ResourceIds.of(ImpactsLib.MOD_ID, "splintering_blocks"));
    public static final TagKey<Block> THORNY_BLOCKS = TagKey.create(Registries.BLOCK, ResourceIds.of(ImpactsLib.MOD_ID, "thorny_blocks"));
    public static final ResourceKey<DamageType> SPLINTER = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceIds.of(ImpactsLib.MOD_ID, "splinter"));
    public static final ResourceKey<DamageType> THORNS = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceIds.of(ImpactsLib.MOD_ID, "hand_thorns"));
    public static final ResourceKey<DamageType> BURN = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceIds.of(ImpactsLib.MOD_ID, "hand_burn"));
    private static final ImpactsLog LOG = ImpactsLog.of(ImpactsLib.MOD_ID);
    private static final int REGISTERED_DURABILITY = 1;
    private static final Map<UUID, Integer> WOOD_BROKEN_BAREHANDED = new ConcurrentHashMap<>();
    private static volatile GloveSlotBackend backend = player -> ItemStack.EMPTY;
    private static Supplier<GloveItem> leatherGloves;
    private static Supplier<GloveItem> workGloves;

    private Gloves() {
    }

    /** Registers the gloves. Called once, during Lib's mod construction. */
    public static void register() {
        ModRegistrar registrar = LoaderPlatform.current().registrar(ImpactsLib.MOD_ID);
        leatherGloves = registrar.register(Registries.ITEM, "leather_gloves", () -> new GloveItem(new Item.Properties().durability(REGISTERED_DURABILITY),
                () -> LibServerConfig.get().gloves.leatherGlovesDurability.get()));
        workGloves = registrar.register(Registries.ITEM, "work_gloves", () -> new GloveItem(new Item.Properties().durability(REGISTERED_DURABILITY),
                () -> LibServerConfig.get().gloves.workGlovesDurability.get()));
    }

    /** Lib's Forge module: gloves are worn in Curios's hands slot. */
    public static void useSlotBackend(GloveSlotBackend slotBackend) {
        backend = slotBackend;
    }

    public static GloveItem leatherGloves() {
        return leatherGloves.get();
    }

    public static GloveItem workGloves() {
        return workGloves.get();
    }

    public static List<Item> items() {
        return List.of(leatherGloves(), workGloves());
    }

    /** The gloves the player wears, or an empty stack. */
    public static ItemStack wornGloves(Player player) {
        return backend.wornGloves(player);
    }

    /** A block was broken: an empty hand on wood counts toward a splinter, and thorny blocks prick at once. */
    public static void onBlockBroken(ServerPlayer player, BlockState state) {
        if (!isHurtingHands(player) || !player.getMainHandItem().isEmpty()) {
            return;
        }
        if (state.is(THORNY_BLOCKS)) {
            hurtOrWearGloves(player, THORNS, LibServerConfig.get().gloves.thornDamage.get(), "thorny block");
            return;
        }
        if (!state.is(SPLINTERING_BLOCKS)) {
            return;
        }
        int broken = WOOD_BROKEN_BAREHANDED.merge(player.getUUID(), 1, Integer::sum);
        if (broken >= LibServerConfig.get().gloves.woodBlocksPerSplinter.get()) {
            WOOD_BROKEN_BAREHANDED.put(player.getUUID(), 0);
            hurtOrWearGloves(player, SPLINTER, LibServerConfig.get().gloves.splinterDamage.get(), "bare-handed wood");
        }
    }

    /** Picking from a thorny block (a sweet berry bush) by hand. */
    public static void onThornyBlockPicked(ServerPlayer player) {
        if (isHurtingHands(player)) {
            hurtOrWearGloves(player, THORNS, LibServerConfig.get().gloves.thornDamage.get(), "thorny block");
        }
    }

    /** A hold-to-use blow (hammering, grinding, knapping): a rough tool in either hand can splinter bare hands. */
    public static void onHoldActionBlow(ServerPlayer player) {
        boolean isUsingRoughTool = player.getMainHandItem().is(ROUGH_TOOLS) || player.getOffhandItem().is(ROUGH_TOOLS);
        if (!isHurtingHands(player) || !isUsingRoughTool) {
            return;
        }
        if (player.getRandom().nextDouble() < LibServerConfig.get().gloves.roughToolSplinterChance.get()) {
            hurtOrWearGloves(player, SPLINTER, LibServerConfig.get().gloves.splinterDamage.get(), "rough tool");
        }
    }

    /** Every tick: an item that reads Hot (a Hot Pebble) in the off hand burns a bare hand every so often. */
    public static void onPlayerTick(ServerPlayer player) {
        LibServerConfig.GloveSettings settings = LibServerConfig.get().gloves;
        if (player.tickCount % settings.hotItemBurnIntervalTicks.get() != 0 || !isHurtingHands(player)) {
            return;
        }
        OptionalInt offHandFahrenheit = ItemTemperatures.get(player.getOffhandItem());
        if (offHandFahrenheit.isPresent() && TemperatureWord.of(offHandFahrenheit.getAsInt()) == TemperatureWord.HOT) {
            hurtOrWearGloves(player, BURN, settings.hotItemBurnDamage.get(), "hot item");
        }
    }

    /** Forgets a player who left. */
    public static void forget(Player player) {
        WOOD_BROKEN_BAREHANDED.remove(player.getUUID());
    }

    private static boolean isHurtingHands(ServerPlayer player) {
        boolean hasOtherImpactMod = !ImpactsLib.registeredImpactMods().isEmpty();
        return hasOtherImpactMod && LibServerConfig.get().gloves.isEnabled.get() && !player.getAbilities().instabuild && !player.isSpectator();
    }

    private static void hurtOrWearGloves(ServerPlayer player, ResourceKey<DamageType> damageType, double damage, String cause) {
        ItemStack gloves = wornGloves(player);
        String playerName = player.getGameProfile().getName();
        if (!gloves.isEmpty()) {
            gloves.hurtAndBreak(1, player, wearer -> wearer.broadcastBreakEvent(EquipmentSlot.MAINHAND));
            LOG.debug(LibLogCategories.GLOVES, "gloves took it", "player", playerName, "cause", cause, "gloves", ResourceIds.itemId(gloves.getItem()));
            return;
        }
        DamageSource source = new DamageSource(player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(damageType));
        player.hurt(source, (float) damage);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH, SoundSource.PLAYERS, 0.6F, 1.2F);
        LOG.debug(LibLogCategories.GLOVES, "hands hurt", "player", playerName, "cause", cause, "damage", damage);
    }
}
