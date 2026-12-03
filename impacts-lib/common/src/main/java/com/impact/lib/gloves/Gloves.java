package com.impact.lib.gloves;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.config.LibServerConfig;
import com.impact.lib.debug.LibLogCategories;
import com.impact.lib.item.ImpactsItems;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
 * sticks) can splinter the hands on a blow, and breaking or picking from thorny blocks pricks. Worn gloves make each of
 * these less likely ({@code gloves.glovedHurtChance}), losing a use each time; Work Gloves, the second stage, also give
 * a little Haste.
 * <p>
 * A Hot item burns the hand that holds it, gloves or not, unless the other hand holds tongs ({@code #impactslib:tongs},
 * such as Salty's Realistic Forging's). Items in {@code #impactslib:hot_items} (a molten mold) are always Hot; items in
 * {@code #impactslib:cool_handled} (a Hot Pebble) have a cool side the main hand holds them by. A Hot item burns at
 * fire's pace ({@code gloves.hotItemBurnIntervalTicks}, 10 ticks), and the off hand drops it into the inventory
 * (through Give or drop), tongs or not.
 * <p>
 * Worn gloves also count as a tool for breaking by hand: {@link #restoresHandBreakingSpeed} tells a mod that slows
 * bare-handed breaking (Crafting) to give back vanilla speed.
 */
public final class Gloves {
    public static final TagKey<Item> GLOVES = TagKey.create(Registries.ITEM, ResourceIds.of(ImpactsLib.MOD_ID, "gloves"));
    public static final TagKey<Item> ROUGH_TOOLS = TagKey.create(Registries.ITEM, ResourceIds.of(ImpactsLib.MOD_ID, "rough_tools"));
    public static final TagKey<Block> SPLINTERING_BLOCKS = TagKey.create(Registries.BLOCK, ResourceIds.of(ImpactsLib.MOD_ID, "splintering_blocks"));
    public static final TagKey<Item> TONGS = TagKey.create(Registries.ITEM, ResourceIds.of(ImpactsLib.MOD_ID, "tongs"));
    public static final TagKey<Item> HOT_ITEMS = TagKey.create(Registries.ITEM, ResourceIds.of(ImpactsLib.MOD_ID, "hot_items"));
    public static final TagKey<Item> COOL_HANDLED = TagKey.create(Registries.ITEM, ResourceIds.of(ImpactsLib.MOD_ID, "cool_handled"));
    public static final TagKey<Block> THORNY_BLOCKS = TagKey.create(Registries.BLOCK, ResourceIds.of(ImpactsLib.MOD_ID, "thorny_blocks"));
    public static final ResourceKey<DamageType> SPLINTER = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceIds.of(ImpactsLib.MOD_ID, "splinter"));
    public static final ResourceKey<DamageType> THORNS = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceIds.of(ImpactsLib.MOD_ID, "hand_thorns"));
    public static final ResourceKey<DamageType> BURN = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceIds.of(ImpactsLib.MOD_ID, "hand_burn"));
    private static final ImpactsLog LOG = ImpactsLog.of(ImpactsLib.MOD_ID);
    private static final int REGISTERED_DURABILITY = 1;
    private static final int HASTE_REFRESH_TICKS = 40;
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

    /**
     * Whether breaking a block by hand goes at vanilla speed for this player because they wear gloves. Lib itself
     * doesn't slow breaking; a mod that does (Crafting's bare-hand speed) asks this.
     */
    public static boolean restoresHandBreakingSpeed(Player player) {
        return !wornGloves(player).isEmpty();
    }

    /**
     * Every tick: worn gloves keep up their Haste, the off hand lets go of a Hot item, and a Hot item held without
     * tongs burns every so often.
     */
    public static void onPlayerTick(ServerPlayer player) {
        LibServerConfig.GloveSettings settings = LibServerConfig.get().gloves;
        boolean wearsWorkGloves = wornGloves(player).is(workGloves());
        if (player.tickCount % HASTE_REFRESH_TICKS == 0 && isHurtingHands(player) && wearsWorkGloves && settings.isGloveHasteOn.get()) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, HASTE_REFRESH_TICKS * 2, 0, true, false, true));
        }
        if (settings.isOffHandRefusingHotItems.get() && isHurtingHands(player)) {
            moveHotItemOutOfOffHand(player);
        }
        if (player.tickCount % settings.hotItemBurnIntervalTicks.get() != 0 || !isHurtingHands(player)) {
            return;
        }
        boolean burnsMainHand = burns(player.getMainHandItem(), true) && !player.getOffhandItem().is(TONGS);
        boolean burnsOffHand = burns(player.getOffhandItem(), false) && !player.getMainHandItem().is(TONGS);
        if (burnsMainHand || burnsOffHand) {
            burn(player, settings.hotItemBurnDamage.get());
        }
    }

    /** Whether a held item burns its hand: Hot by its temperature or by its tag, unless the main hand holds it by its cool side. */
    public static boolean burns(ItemStack held, boolean isMainHand) {
        if (held.isEmpty() || isMainHand && held.is(COOL_HANDLED)) {
            return false;
        }
        OptionalInt fahrenheit = ItemTemperatures.get(held);
        return held.is(HOT_ITEMS) || fahrenheit.isPresent() && TemperatureWord.of(fahrenheit.getAsInt()) == TemperatureWord.HOT;
    }

    /** Whether the off hand has to let go of what it holds: any Hot item, tongs or not. */
    public static boolean isTooHotForOffHand(Player player) {
        return burns(player.getOffhandItem(), false);
    }

    // Into the main inventory (never back into the off hand), or onto the ground when it's full.
    private static void moveHotItemOutOfOffHand(ServerPlayer player) {
        if (!isTooHotForOffHand(player)) {
            return;
        }
        ItemStack hot = player.getOffhandItem();
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        LOG.debug(LibLogCategories.GLOVES, "hot item left off hand", "player", player.getGameProfile().getName(), "item", ResourceIds.itemId(hot.getItem()),
                "count", hot.getCount());
        ImpactsItems.giveOrDrop(player, hot);
    }

    /** Forgets a player who left. */
    public static void forget(Player player) {
        WOOD_BROKEN_BAREHANDED.remove(player.getUUID());
    }

    private static boolean isHurtingHands(ServerPlayer player) {
        boolean hasOtherImpactMod = !ImpactsLib.registeredImpactMods().isEmpty();
        return hasOtherImpactMod && LibServerConfig.get().gloves.isEnabled.get() && !player.getAbilities().instabuild && !player.isSpectator();
    }

    // Gloves wear a use and make the hurt less likely; bare hands always take it.
    private static void hurtOrWearGloves(ServerPlayer player, ResourceKey<DamageType> damageType, double damage, String cause) {
        ItemStack gloves = wornGloves(player);
        String playerName = player.getGameProfile().getName();
        if (!gloves.isEmpty()) {
            gloves.hurtAndBreak(1, player, wearer -> wearer.broadcastBreakEvent(EquipmentSlot.MAINHAND));
            boolean isSpared = player.getRandom().nextDouble() >= LibServerConfig.get().gloves.glovedHurtChance.get();
            LOG.debug(LibLogCategories.GLOVES, "gloves worn", "player", playerName, "cause", cause, "gloves", ResourceIds.itemId(gloves.getItem()),
                    "spared", isSpared);
            if (isSpared) {
                return;
            }
        }
        hurtHands(player, damageType, damage, cause);
    }

    private static void burn(ServerPlayer player, double damage) {
        hurtHands(player, BURN, damage, "hot item");
    }

    private static void hurtHands(ServerPlayer player, ResourceKey<DamageType> damageType, double damage, String cause) {
        String playerName = player.getGameProfile().getName();
        DamageSource source = new DamageSource(player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(damageType));
        player.hurt(source, (float) damage);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH, SoundSource.PLAYERS, 0.6F, 1.2F);
        LOG.debug(LibLogCategories.GLOVES, "hands hurt", "player", playerName, "cause", cause, "damage", damage);
    }
}
