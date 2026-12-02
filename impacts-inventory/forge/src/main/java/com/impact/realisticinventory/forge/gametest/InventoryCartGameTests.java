package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.cart.CartEntity;
import com.impact.realisticinventory.cart.CartKind;
import com.impact.realisticinventory.cart.Carts;
import com.impact.realisticinventory.cart.Harnesses;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Optional;

/** Wheelbarrows and the Wagon: their inventories, the stacks their trays show, taking hold of them, and the Harness. */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryCartGameTests {
    private static final String LIB_NAMESPACE = "impactslib";
    private static final String EMPTY_TEMPLATE = "empty";

    private InventoryCartGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void cartsHoldTheirRowsAndShowWhatsInside(GameTestHelper helper) {
        helper.assertTrue(CartKind.WOODEN_WHEELBARROW.rows() == 1 && CartKind.METAL_WHEELBARROW.rows() == 2 && CartKind.WAGON.rows() == 3,
                "A Wooden Wheelbarrow holds a row of 9, a Metal one 18, a Wagon 27");
        CartEntity cart = placeCart(helper, CartKind.WOODEN_WHEELBARROW);
        cart.contents().setItem(0, new ItemStack(Items.COBBLESTONE, 32));
        cart.contents().setItem(3, new ItemStack(Items.OAK_LOG, 5));
        helper.assertTrue(cart.shownStacks().size() == 2 && cart.shownStacks().get(0).is(Items.COBBLESTONE), "The tray shows what's inside");
        cart.discard();
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aPlayerPushesAWheelbarrowAndPullsAWagonSlowly(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        player.setGameMode(GameType.SURVIVAL);
        try {
            player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 2))));
            CartEntity wheelbarrow = placeCart(helper, CartKind.WOODEN_WHEELBARROW);
            wheelbarrow.setPuller(Optional.of(player));
            wheelbarrow.tick();
            Vec3 facing = Vec3.directionFromRotation(0.0F, player.getYRot());
            helper.assertTrue(wheelbarrow.position().subtract(player.position()).dot(facing) > 0.0, "A wheelbarrow rides in front of the player");
            CartEntity wagon = placeCart(helper, CartKind.WAGON);
            wagon.setPuller(Optional.of(player));
            wagon.tickCount = 20;
            wagon.tick();
            helper.assertTrue(wagon.position().subtract(player.position()).dot(facing) < 0.0, "A Wagon rides behind");
            helper.assertTrue(player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "and a player pulling it is slowed");
            wheelbarrow.discard();
            wagon.discard();
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void hittingACartDropsItAndWhatsInside(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        player.setGameMode(GameType.SURVIVAL);
        try {
            CartEntity cart = placeCart(helper, CartKind.METAL_WHEELBARROW);
            cart.contents().setItem(5, new ItemStack(Items.DIAMOND, 3));
            cart.hurt(helper.getLevel().damageSources().playerAttack(player), 1.0F);
            AABB around = cart.getBoundingBox().inflate(2.0);
            boolean droppedCart = !helper.getLevel().getEntitiesOfClass(ItemEntity.class, around,
                    item -> item.getItem().is(Carts.item(CartKind.METAL_WHEELBARROW))).isEmpty();
            boolean droppedContents = !helper.getLevel().getEntitiesOfClass(ItemEntity.class, around, item -> item.getItem().is(Items.DIAMOND)).isEmpty();
            helper.assertTrue(cart.isRemoved() && droppedCart && droppedContents, "A hit cart drops itself and its contents");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aHarnessGoesOnATamedHorse(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            Horse horse = EntityType.HORSE.create(helper.getLevel());
            horse.moveTo(Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 1, 1))));
            helper.getLevel().addFreshEntity(horse);
            ItemStack harness = new ItemStack(Carts.harness());
            harness.interactLivingEntity(player, horse, InteractionHand.MAIN_HAND);
            helper.assertFalse(Harnesses.isHarnessed(horse), "An untamed horse won't take a Harness");
            horse.setTamed(true);
            harness.interactLivingEntity(player, horse, InteractionHand.MAIN_HAND);
            helper.assertTrue(Harnesses.isHarnessed(horse), "A tamed horse wears it");
            horse.discard();
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    private static CartEntity placeCart(GameTestHelper helper, CartKind kind) {
        ServerLevel level = helper.getLevel();
        CartEntity cart = new CartEntity(Carts.entityType(kind), level);
        cart.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 2))));
        level.addFreshEntity(cart);
        return cart;
    }
}
