package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.ResourceIds;
import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.lib.weight.ItemWeights;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.encumbrance.CarriedWeight;
import com.impact.realisticinventory.encumbrance.Encumbrance;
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
import net.minecraft.server.level.ServerPlayer;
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
import java.util.Map;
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

    private InventoryEncumbranceGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void packsWeighTheirKindAndTheirContents(GameTestHelper helper) {
        helper.assertTrue(Math.abs(PackWeights.weightOf(new ItemStack(InventoryItems.backpack())) - 1.5) < CLOSE, "An empty Backpack weighs 1.5");
        helper.assertTrue(PackWeights.weightOf(new ItemStack(InventoryItems.framePack())) == 0.0, "The Frame Pack's frame carries itself");
        helper.assertTrue(PackWeights.weightOf(new ItemStack(InventoryItems.pack(PackKind.ENDER_PACK))) == 0.0, "The Ender Pack weighs nothing");
        helper.assertTrue(PackWeights.ownWeight(PackKind.NETHERITE_PACK) > PackWeights.ownWeight(PackKind.EXPEDITION_PACK)
                && PackWeights.ownWeight(PackKind.EXPEDITION_PACK) > PackWeights.ownWeight(PackKind.EXPLORERS_PACK), "Roomier packs weigh more");
        ItemStack backpack = packWith(InventoryItems.backpack(), new ItemStack(Items.COBBLESTONE, 64));
        double cobblestone = ItemWeights.of(new ItemStack(Items.COBBLESTONE, 64));
        helper.assertTrue(cobblestone > 0.0, "Cobblestone weighs something");
        helper.assertTrue(Math.abs(PackWeights.weightOf(backpack) - (1.5 + cobblestone * 0.95)) < CLOSE, "A full Backpack weighs itself and 95% of what's inside");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void heavyLoadsGoUpWithWeight(GameTestHelper helper) {
        helper.assertTrue(Encumbrance.levelFor(20.0, 25.0) == 0, "Under the capacity: no Heavy Load");
        helper.assertTrue(Encumbrance.levelFor(26.0, 25.0) == 1, "Just over it: level 1");
        helper.assertTrue(Encumbrance.levelFor(32.0, 25.0) == 2, "Past 1.25 times: level 2");
        helper.assertTrue(Encumbrance.levelFor(40.0, 25.0) == 3, "Past 1.5 times: level 3");
        helper.assertTrue(Encumbrance.levelFor(51.0, 25.0) == 4, "Past twice: level 4");
        withPlayer(helper, player -> ConfigOverrides.withValue(InventoryServerConfig.get().encumbrance.capacity, 0.1, () -> {
            double normalSpeed = player.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
            player.getInventory().setItem(InventoryLayout.FIRST_POCKET_INDEX, new ItemStack(Items.COBBLESTONE, 64));
            helper.assertTrue(CarriedWeight.of(player) > 0.2, "The pockets' cobblestone is carried: " + CarriedWeight.of(player));
            helper.assertTrue(Encumbrance.level(player) == 4, "Far past a tiny capacity: level 4");
            PackEffects.tick(player);
            double slowed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
            helper.assertTrue(Math.abs(slowed - normalSpeed * 0.3) < SPEED_TOLERANCE, "Level 4 walks 70% slower: " + slowed);
            helper.assertTrue(PackEffects.jumpShare(player) == 0.0, "and can't jump");
            player.setGameMode(GameType.CREATIVE);
            helper.assertTrue(Encumbrance.level(player) == 0, "Creative players are never encumbered");
            PackEffects.tick(player);
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - normalSpeed) < SPEED_TOLERANCE, "and walk at full speed");
        }));
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void packsPastTheFramePackSlowWalking(GameTestHelper helper) {
        withPlayer(helper, player -> {
            double normalSpeed = player.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
            for (PackKind kind : new PackKind[] {PackKind.SATCHEL, PackKind.BACKPACK, PackKind.FRAME_PACK, PackKind.ENDER_PACK}) {
                WornSlots.set(player, WornOn.BACK, new ItemStack(InventoryItems.pack(kind)));
                PackEffects.tick(player);
                helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - normalSpeed) < SPEED_TOLERANCE, kind + " doesn't slow walking");
            }
            WornSlots.set(player, WornOn.BACK, new ItemStack(InventoryItems.pack(PackKind.NETHERITE_PACK)));
            PackEffects.tick(player);
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - normalSpeed * 0.9) < SPEED_TOLERANCE, "The Netherite Pack slows walking 10%");
            ItemStack feathered = new ItemStack(InventoryItems.pack(PackKind.NETHERITE_PACK));
            enchant(feathered, Map.of(PackEnchantments.Kind.FEATHERING, 1));
            WornSlots.set(player, WornOn.BACK, feathered);
            PackEffects.tick(player);
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - normalSpeed * 0.95) < SPEED_TOLERANCE, "Feathering I halves it");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void packEnchantmentsLightenThePack(GameTestHelper helper) {
        ItemStack floating = packWith(InventoryItems.backpack(), new ItemStack(Items.COBBLESTONE, 64));
        double fullWeight = PackWeights.weightOf(floating);
        enchant(floating, Map.of(PackEnchantments.Kind.FLOATING_BAG, 5));
        helper.assertTrue(Math.abs(PackEnchantments.contentsShare(floating) - 0.25) < CLOSE, "Floating Bag V leaves a quarter of the contents' weight");
        helper.assertTrue(PackWeights.weightOf(floating) < fullWeight, "so the pack weighs less");
        ItemStack pulling = new ItemStack(InventoryItems.backpack());
        enchant(pulling, Map.of(PackEnchantments.Kind.PULL_UPS, 5));
        helper.assertTrue(PackEnchantments.contentsShare(pulling) > PackEnchantments.contentsShare(floating), "Pull Ups lightens less than Floating Bag");
        ItemStack weightless = packWith(InventoryItems.backpack(), new ItemStack(Items.COBBLESTONE, 64));
        enchant(weightless, Map.of(PackEnchantments.Kind.FEATHERING, 2, PackEnchantments.Kind.PULL_UPS, 5));
        helper.assertTrue(PackEnchantments.isWeightless(weightless) && PackWeights.weightOf(weightless) == 0.0, "Feathering II with Pull Ups V weighs nothing at all");
        Enchantment floatingBag = enchantment(PackEnchantments.Kind.FLOATING_BAG);
        Enchantment pullUps = enchantment(PackEnchantments.Kind.PULL_UPS);
        helper.assertFalse(floatingBag.isCompatibleWith(pullUps), "Floating Bag and Pull Ups exclude each other");
        helper.assertTrue(floatingBag.isCompatibleWith(enchantment(PackEnchantments.Kind.FEATHERING)), "Feathering goes with either");
        helper.assertTrue(floatingBag.canEnchant(new ItemStack(InventoryItems.satchel())), "Packs take them");
        helper.assertFalse(floatingBag.canEnchant(new ItemStack(InventoryItems.pack(PackKind.ENDER_PACK))), "but not the Ender Pack");
        helper.assertFalse(floatingBag.canEnchant(new ItemStack(Items.DIAMOND_SWORD)), "and nothing else");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void pullUpsSoftensFalls(GameTestHelper helper) {
        withPlayer(helper, player -> {
            helper.assertTrue(PackEffects.fallDamageFactor(player) == 1.0F, "Without a pack, falls hurt as usual");
            ItemStack pack = new ItemStack(InventoryItems.backpack());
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
        ItemStack floatingBag = new ItemStack(InventoryItems.backpack());
        enchant(floatingBag, Map.of(PackEnchantments.Kind.FLOATING_BAG, 3));
        ItemEntity sinking = dropAt(helper, plainWater, new ItemStack(InventoryItems.backpack()));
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
