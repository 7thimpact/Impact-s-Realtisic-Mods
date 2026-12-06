package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.ResourceIds;
import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.lib.weight.ItemWeights;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.encumbrance.CarriedWeight;
import com.impact.realisticinventory.encumbrance.DeathlyLoad;
import com.impact.realisticinventory.encumbrance.Encumbrance;
import com.impact.realisticinventory.encumbrance.EncumbranceState;
import com.impact.realisticinventory.encumbrance.PackWeights;
import com.impact.realisticinventory.inventory.InventoryLayout;
import com.impact.realisticinventory.pack.InventoryItems;
import com.impact.realisticinventory.pack.PackContents;
import com.impact.realisticinventory.pack.PackEffects;
import com.impact.realisticinventory.pack.PackEnchantments;
import com.impact.realisticinventory.pack.PackKind;
import com.impact.realisticinventory.pack.WornOn;
import com.impact.realisticinventory.pack.WornSlots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/** Weight and Heavy Loads: what packs weigh and slow, the levels, and the pack enchantments that lighten them. */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryEncumbranceGameTests {
    private static final String LIB_NAMESPACE = InventorySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = InventorySkeletonGameTests.EMPTY_TEMPLATE;
    private static final double CLOSE = 1.0E-6;
    private static final double SPEED_TOLERANCE = 1.0E-4;
    private static final int TICKS_TO_WATCH = 30;
    private static final int TICKS_PER_SECOND = 20;
    private static final String TOOL_BELT_MOD_ID = "toolbelt";
    private static final int FOLD_SECONDS = 40;

    private InventoryEncumbranceGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void packsWeighTheirKindAndTheirContents(GameTestHelper helper) {
        helper.assertTrue(Math.abs(PackWeights.weightOf(new ItemStack(InventoryItems.leatherBackpack())) - 1.5) < CLOSE, "An empty Leather Backpack weighs 1.5");
        helper.assertTrue(Math.abs(PackWeights.weightOf(new ItemStack(InventoryItems.slingBag())) - 0.5) < CLOSE, "A Sling Bag weighs 0.5");
        helper.assertTrue(PackWeights.weightOf(new ItemStack(InventoryItems.pack(PackKind.ENDERPACK))) == 0.0, "The Enderpack weighs nothing");
        helper.assertTrue(PackWeights.ownWeight(PackKind.LARGE_BACKPACK) > PackWeights.ownWeight(PackKind.LEATHER_DUFFLE_BAG)
                && PackWeights.ownWeight(PackKind.LEATHER_DUFFLE_BAG) > PackWeights.ownWeight(PackKind.LEATHER_BACKPACK), "Roomier bags weigh more");
        ItemStack backpack = packWith(InventoryItems.leatherBackpack(), new ItemStack(Items.COBBLESTONE, 64));
        double cobblestone = ItemWeights.of(new ItemStack(Items.COBBLESTONE, 64));
        helper.assertTrue(cobblestone > 0.0, "Cobblestone weighs something");
        helper.assertTrue(Math.abs(PackWeights.weightOf(backpack) - (1.5 + cobblestone * 0.95)) < CLOSE, "A full Backpack weighs itself and 95% of what's inside");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void theFourStatesGoUpWithWeight(GameTestHelper helper) {
        helper.assertTrue(Encumbrance.stateFor(20.0, 25.0) == EncumbranceState.NONE, "Under the capacity: not encumbered");
        helper.assertTrue(Encumbrance.stateFor(25.0, 25.0) == EncumbranceState.NONE, "Exactly at the capacity: still not encumbered");
        helper.assertTrue(Encumbrance.stateFor(26.0, 25.0) == EncumbranceState.ENCUMBERED, "Past the capacity: encumbered");
        helper.assertTrue(Encumbrance.stateFor(38.0, 25.0) == EncumbranceState.OVER_ENCUMBERED, "Past 1.5 times: over-encumbered");
        helper.assertTrue(Encumbrance.stateFor(51.0, 25.0) == EncumbranceState.DEATHLY_ENCUMBERED, "Past twice: deathly-encumbered");
        withPlayer(helper, player -> ConfigOverrides.withValue(InventoryServerConfig.get().encumbrance.capacity, 0.1, () -> {
            double normalSpeed = player.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
            player.getInventory().setItem(InventoryLayout.FIRST_POCKET_INDEX, new ItemStack(Items.COBBLESTONE, 64));
            helper.assertTrue(CarriedWeight.of(player) > 0.2, "The pockets' cobblestone is carried: " + CarriedWeight.of(player));
            helper.assertTrue(Encumbrance.state(player) == EncumbranceState.DEATHLY_ENCUMBERED, "Far past a tiny capacity: deathly-encumbered");
            PackEffects.tick(player);
            double slowed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
            helper.assertTrue(Math.abs(slowed - normalSpeed * 0.4) < SPEED_TOLERANCE, "Deathly walks 60% slower: " + slowed);
            helper.assertTrue(PackEffects.jumpShare(player) < 0.5, "and barely jumps");
            helper.assertTrue(Math.abs(PackEffects.fallDamageFactor(player) - 2.0F) < CLOSE, "and falls hurt twice as much");
            helper.assertTrue(Math.abs(PackEffects.exhaustionFactor(player) - 2.4F) < CLOSE, "and hunger drains 2.4 times as fast");
            player.setGameMode(GameType.CREATIVE);
            helper.assertTrue(Encumbrance.state(player) == EncumbranceState.NONE, "Creative players are never encumbered");
            PackEffects.tick(player);
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - normalSpeed) < SPEED_TOLERANCE, "and walk at full speed");
        }));
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aDeathlyLoadHurtsDownToHalfAHeartThenFolds(GameTestHelper helper) {
        withPlayer(helper, player -> ConfigOverrides.withValue(InventoryServerConfig.get().encumbrance.capacity, 0.1, () -> {
            player.getInventory().setItem(InventoryLayout.FIRST_POCKET_INDEX, new ItemStack(Items.COBBLESTONE, 64));
            player.setHealth(3.0F);
            boolean wasHurt = tickDeathlyLoad(player, TICKS_PER_SECOND);
            helper.assertTrue(wasHurt && Math.abs(player.getHealth() - 2.0F) < CLOSE, "A second deathly-encumbered costs 1 health: " + player.getHealth());
            tickDeathlyLoad(player, TICKS_PER_SECOND * 3);
            helper.assertTrue(Math.abs(player.getHealth() - 1.0F) < CLOSE && player.isAlive(), "The load stops at the last health: " + player.getHealth());
            tickDeathlyLoad(player, TICKS_PER_SECOND * FOLD_SECONDS);
            helper.assertFalse(player.isAlive(), "After 40 seconds on the last health, the player folds under pressure");
        }));
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void onlyTheLargeBackpackSlowsWalking(GameTestHelper helper) {
        withPlayer(helper, player -> {
            double normalSpeed = player.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
            for (PackKind kind : new PackKind[] {PackKind.SLING_BAG, PackKind.LEATHER_BACKPACK, PackKind.LEATHER_DUFFLE_BAG, PackKind.ENDERPACK}) {
                WornSlots.set(player, WornOn.BACK, new ItemStack(InventoryItems.pack(kind)));
                PackEffects.tick(player);
                helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - normalSpeed) < SPEED_TOLERANCE, kind + " doesn't slow walking");
            }
            WornSlots.set(player, WornOn.BACK, new ItemStack(InventoryItems.pack(PackKind.LARGE_BACKPACK)));
            PackEffects.tick(player);
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - normalSpeed * 0.95) < SPEED_TOLERANCE, "The Large Backpack slows walking 5%");
            ItemStack feathered = new ItemStack(InventoryItems.pack(PackKind.LARGE_BACKPACK));
            enchant(feathered, Map.of(PackEnchantments.Kind.FEATHERING, 1));
            WornSlots.set(player, WornOn.BACK, feathered);
            PackEffects.tick(player);
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - normalSpeed * 0.975) < SPEED_TOLERANCE, "Feathering I halves it");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void otherModsContainersWeighWhatsInside(GameTestHelper helper) {
        ItemStack cobblestone = new ItemStack(Items.COBBLESTONE, 64);
        ItemStack shulkerBox = new ItemStack(Items.SHULKER_BOX);
        CompoundTag blockEntity = new CompoundTag();
        ContainerHelper.saveAllItems(blockEntity, NonNullList.of(ItemStack.EMPTY, cobblestone.copy()));
        shulkerBox.getOrCreateTag().put("BlockEntityTag", blockEntity);
        double emptyBox = ItemWeights.of(new ItemStack(Items.SHULKER_BOX));
        helper.assertTrue(Math.abs(PackWeights.weightOf(shulkerBox) - (emptyBox + ItemWeights.of(cobblestone))) < CLOSE,
                "A filled shulker box weighs itself and what's inside");
        Optional<Item> toolBelt = ResourceIds.item(ResourceIds.of(TOOL_BELT_MOD_ID, "belt"));
        toolBelt.ifPresent(belt -> {
            ItemStack filledBelt = new ItemStack(belt);
            ContainerHelper.saveAllItems(filledBelt.getOrCreateTag(), NonNullList.of(ItemStack.EMPTY, new ItemStack(Items.IRON_PICKAXE)));
            helper.assertTrue(PackWeights.weightOf(filledBelt) > PackWeights.weightOf(new ItemStack(belt)), "A Tool Belt weighs its tools too");
        });
        ItemStack modBackpack = new ItemStack(Items.STICK);
        CompoundTag itemHandler = new CompoundTag();
        ContainerHelper.saveAllItems(itemHandler, NonNullList.of(ItemStack.EMPTY, cobblestone.copy()));
        modBackpack.getOrCreateTag().put("Inventory", itemHandler);
        helper.assertTrue(Math.abs(PackWeights.weightOf(modBackpack) - (ItemWeights.of(new ItemStack(Items.STICK)) + ItemWeights.of(cobblestone))) < CLOSE,
                "Contents saved under a mod's own key (Traveler's Backpack's Inventory) weigh too");
        helper.assertTrue(Math.abs(PackWeights.weightOf(modBackpack) - (ItemWeights.of(new ItemStack(Items.STICK)) + ItemWeights.of(cobblestone))) < CLOSE,
                "and weigh the same when read again from the cache");
        ConfigOverrides.withValue(InventoryServerConfig.get().encumbrance.sealedContainerWeights, List.of("minecraft:barrel=7"), () ->
                helper.assertTrue(Math.abs(PackWeights.weightOf(new ItemStack(Items.BARREL)) - ItemWeights.of(new ItemStack(Items.BARREL)) - 7.0) < CLOSE,
                        "A container whose contents live outside the item weighs its sealed weight on top"));
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void packEnchantmentsLightenThePack(GameTestHelper helper) {
        ItemStack floating = packWith(InventoryItems.leatherBackpack(), new ItemStack(Items.COBBLESTONE, 64));
        double fullWeight = PackWeights.weightOf(floating);
        enchant(floating, Map.of(PackEnchantments.Kind.FLOATING_BAG, 5));
        helper.assertTrue(Math.abs(PackEnchantments.contentsShare(floating) - 0.25) < CLOSE, "Floating Bag V leaves a quarter of the contents' weight");
        helper.assertTrue(PackWeights.weightOf(floating) < fullWeight, "so the pack weighs less");
        ItemStack pulling = new ItemStack(InventoryItems.leatherBackpack());
        enchant(pulling, Map.of(PackEnchantments.Kind.PULL_UPS, 5));
        helper.assertTrue(PackEnchantments.contentsShare(pulling) > PackEnchantments.contentsShare(floating), "Pull Ups lightens less than Floating Bag");
        ItemStack weightless = packWith(InventoryItems.leatherBackpack(), new ItemStack(Items.COBBLESTONE, 64));
        enchant(weightless, Map.of(PackEnchantments.Kind.FEATHERING, 2, PackEnchantments.Kind.PULL_UPS, 5));
        helper.assertTrue(PackEnchantments.isWeightless(weightless) && PackWeights.weightOf(weightless) == 0.0, "Feathering II with Pull Ups V weighs nothing at all");
        Enchantment floatingBag = enchantment(PackEnchantments.Kind.FLOATING_BAG);
        Enchantment pullUps = enchantment(PackEnchantments.Kind.PULL_UPS);
        helper.assertFalse(floatingBag.isCompatibleWith(pullUps), "Floating Bag and Pull Ups exclude each other");
        helper.assertTrue(floatingBag.isCompatibleWith(enchantment(PackEnchantments.Kind.FEATHERING)), "Feathering goes with either");
        helper.assertTrue(floatingBag.canEnchant(new ItemStack(InventoryItems.slingBag())), "Packs take them");
        helper.assertFalse(floatingBag.canEnchant(new ItemStack(InventoryItems.pack(PackKind.ENDERPACK))), "but not the Enderpack");
        helper.assertFalse(floatingBag.canEnchant(new ItemStack(Items.DIAMOND_SWORD)), "and nothing else");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void pullUpsSoftensFalls(GameTestHelper helper) {
        withPlayer(helper, player -> {
            helper.assertTrue(PackEffects.fallDamageFactor(player) == 1.0F, "Without a pack, falls hurt as usual");
            ItemStack pack = new ItemStack(InventoryItems.leatherBackpack());
            enchant(pack, Map.of(PackEnchantments.Kind.PULL_UPS, 1));
            WornSlots.set(player, WornOn.BACK, pack);
            helper.assertTrue(Math.abs(PackEffects.fallDamageFactor(player) - 0.85F) < CLOSE, "Pull Ups I takes 15% off");
            enchant(pack, Map.of(PackEnchantments.Kind.PULL_UPS, 3));
            helper.assertTrue(Math.abs(PackEffects.fallDamageFactor(player) - 0.6F) < CLOSE, "Pull Ups III takes 40% off");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE, timeoutTicks = 100)
    public static void droppedPacksSinkUnlessTheyFloat(GameTestHelper helper) {
        BlockPos plainWater = new BlockPos(0, 1, 0);
        BlockPos floatingWater = new BlockPos(2, 1, 2);
        for (BlockPos water : new BlockPos[] {plainWater, floatingWater}) {
            helper.setBlock(water, Blocks.WATER);
            helper.setBlock(water.above(), Blocks.WATER);
        }
        ItemStack floatingBag = new ItemStack(InventoryItems.leatherBackpack());
        enchant(floatingBag, Map.of(PackEnchantments.Kind.FLOATING_BAG, 3));
        ItemEntity sinking = dropAt(helper, plainWater, new ItemStack(InventoryItems.leatherBackpack()));
        ItemEntity floating = dropAt(helper, floatingWater, floatingBag);
        double startY = sinking.getY();
        helper.runAfterDelay(TICKS_TO_WATCH, () -> {
            helper.assertTrue(sinking.getY() <= startY + CLOSE, "A plain pack sinks: " + (sinking.getY() - startY));
            helper.assertTrue(floating.getY() > startY + 0.1, "A Floating Bag III pack rises like other items: " + (floating.getY() - startY));
            sinking.discard();
            floating.discard();
            helper.succeed();
        });
    }

    private static ItemEntity dropAt(GameTestHelper helper, BlockPos relative, ItemStack stack) {
        Vec3 spot = Vec3.atBottomCenterOf(helper.absolutePos(relative)).add(0.0, 0.1, 0.0);
        ItemEntity item = new ItemEntity(helper.getLevel(), spot.x, spot.y, spot.z, stack, 0.0, 0.0, 0.0);
        item.setPickUpDelay(Integer.MAX_VALUE);
        helper.getLevel().addFreshEntity(item);
        return item;
    }

    private static ItemStack packWith(Item packItem, ItemStack contents) {
        ItemStack pack = new ItemStack(packItem);
        NonNullList<ItemStack> slots = NonNullList.withSize(9, ItemStack.EMPTY);
        slots.set(0, contents);
        PackContents.write(pack, slots);
        return pack;
    }

    private static void enchant(ItemStack pack, Map<PackEnchantments.Kind, Integer> levels) {
        Map<Enchantment, Integer> enchantments = new HashMap<>();
        levels.forEach((kind, level) -> enchantments.put(enchantment(kind), level));
        EnchantmentHelper.setEnchantments(enchantments, pack);
    }

    private static Enchantment enchantment(PackEnchantments.Kind kind) {
        return ForgeRegistries.ENCHANTMENTS.getValue(ResourceIds.of(InventoryMod.MOD_ID, kind.path()));
    }

    private static boolean tickDeathlyLoad(ServerPlayer player, int ticks) {
        boolean wasHurt = false;
        for (int tick = 0; tick < ticks && player.isAlive(); tick++) {
            // Damage immunity would hide the next second's hurt; a real second lets it wear off.
            player.invulnerableTime = 0;
            wasHurt |= DeathlyLoad.tick(player);
        }
        return wasHurt;
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void glidingSinksFasterTheFurtherPastTheLimitAndNobodySleepsEncumbered(GameTestHelper helper) {
        withPlayer(helper, player -> ConfigOverrides.withValue(InventoryServerConfig.get().encumbrance.capacity, 0.1, () -> {
            helper.assertFalse(Encumbrance.isTooHeavyToSleep(player), "Carrying nothing, you can sleep");
            helper.assertTrue(glideSinking(player) < CLOSE, "and gliding sinks no faster");
            player.getInventory().setItem(InventoryLayout.FIRST_POCKET_INDEX, new ItemStack(Items.COBBLESTONE, 8));
            helper.assertTrue(Encumbrance.isTooHeavyToSleep(player), "Encumbered, you can't sleep");
            double lightSinking = glideSinking(player);
            player.getInventory().setItem(InventoryLayout.FIRST_POCKET_INDEX, new ItemStack(Items.COBBLESTONE, 64));
            double heavySinking = glideSinking(player);
            helper.assertTrue(lightSinking > 0.0 && heavySinking > lightSinking,
                    "Gliding sinks faster past the limit, and faster still further past it: " + lightSinking + " then " + heavySinking);
            helper.assertTrue(Math.abs(heavySinking / lightSinking - (CarriedWeight.of(player) - 0.1) / (lightWeight(player) - 0.1)) < 1.0E-3,
                    "in proportion to the weight past the limit, with no steps between states");
        }));
    }

    // How much faster than vanilla one tick of gliding sinks with this load.
    private static double glideSinking(ServerPlayer player) {
        player.setDeltaMovement(Vec3.ZERO);
        player.startFallFlying();
        PackEffects.tickMovement(player);
        player.stopFallFlying();
        return -player.getDeltaMovement().y;
    }

    private static double lightWeight(ServerPlayer player) {
        return CarriedWeight.of(player) * 8.0 / 64.0;
    }

    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> test) {
        ServerPlayer player = InventoryTestPlayers.joinInSurvival(helper);
        try {
            test.accept(player);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }
}
