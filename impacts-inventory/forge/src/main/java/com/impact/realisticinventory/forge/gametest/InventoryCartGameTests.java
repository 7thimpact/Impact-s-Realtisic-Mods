package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.cart.CartEntity;
import com.impact.realisticinventory.cart.CartKind;
import com.impact.realisticinventory.cart.CartSlowness;
import com.impact.realisticinventory.cart.Carts;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Optional;

/** Wheelbarrows and the Wagon: their inventories and trays, the controls, the slowdown from their load, and saddled mobs pulling the Wagon. */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryCartGameTests {
    private static final String LIB_NAMESPACE = "impactslib";
    private static final String EMPTY_TEMPLATE = "empty";
    private static final int SLOTS_PER_ROW = 9;
    private static final int WAGON_SLOTS = 54;
    private static final int HITS_TO_BREAK = 3;
    private static final double SPEED_TOLERANCE = 1.0E-4;
    private static final int FULL_STACK = 64;
    private static final int SLOWNESS_REFRESH_TICKS = 20;

    private InventoryCartGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void eachTierAddsARowAndTheTrayShowsWhatsInside(GameTestHelper helper) {
        helper.assertTrue(CartKind.WOODEN_WHEELBARROW.rows() * SLOTS_PER_ROW == 9, "A Wooden Wheelbarrow holds 9");
        helper.assertTrue(CartKind.COPPER_WHEELBARROW.rows() * SLOTS_PER_ROW == 18, "A Copper one 18");
        helper.assertTrue(CartKind.METAL_WHEELBARROW.rows() * SLOTS_PER_ROW == 27, "An Iron one 27");
        helper.assertTrue(CartKind.WAGON.rows() * SLOTS_PER_ROW == WAGON_SLOTS, "A Wooden Wagon 54");
        CartEntity cart = placeCart(helper, CartKind.WOODEN_WHEELBARROW);
        cart.contents().setItem(0, new ItemStack(Items.COBBLESTONE, 32));
        cart.contents().setItem(3, new ItemStack(Items.OAK_LOG, 5));
        helper.assertTrue(cart.shownStacks().size() == 2 && cart.shownStacks().get(0).is(Items.COBBLESTONE), "The tray shows what's inside");
        cart.discard();
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void rightClickWalksWithItAndSneakRightClickOpensIt(GameTestHelper helper) {
        ServerPlayer player = joinInSurvival(helper);
        try {
            CartEntity wheelbarrow = placeCart(helper, CartKind.WOODEN_WHEELBARROW);
            wheelbarrow.interact(player, InteractionHand.MAIN_HAND);
            helper.assertTrue(wheelbarrow.puller().filter(player::equals).isPresent(), "Right-click takes hold of the wheelbarrow");
            wheelbarrow.tick();
            Vec3 facing = Vec3.directionFromRotation(0.0F, player.getYRot());
            helper.assertTrue(wheelbarrow.position().subtract(player.position()).dot(facing) > 0.0, "and it rides in front of the player");
            wheelbarrow.interact(player, InteractionHand.MAIN_HAND);
            helper.assertTrue(wheelbarrow.puller().isEmpty(), "Right-click again lets go");
            player.setShiftKeyDown(true);
            wheelbarrow.interact(player, InteractionHand.MAIN_HAND);
            helper.assertTrue(player.containerMenu instanceof ChestMenu, "Sneak-right-click opens it");
            player.closeContainer();
            wheelbarrow.discard();
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void enoughSneakAttacksBreakACart(GameTestHelper helper) {
        ServerPlayer player = joinInSurvival(helper);
        try {
            CartEntity cart = placeCart(helper, CartKind.METAL_WHEELBARROW);
            cart.contents().setItem(5, new ItemStack(Items.DIAMOND, 3));
            cart.hurt(helper.getLevel().damageSources().playerAttack(player), 1.0F);
            helper.assertFalse(cart.isRemoved(), "A plain hit doesn't break it");
            player.setShiftKeyDown(true);
            for (int hit = 1; hit < HITS_TO_BREAK; hit++) {
                cart.hurt(helper.getLevel().damageSources().playerAttack(player), 1.0F);
            }
            helper.assertFalse(cart.isRemoved(), "Two sneak-attacks aren't enough");
            cart.hurt(helper.getLevel().damageSources().playerAttack(player), 1.0F);
            AABB around = cart.getBoundingBox().inflate(2.0);
            boolean droppedCart = !helper.getLevel().getEntitiesOfClass(ItemEntity.class, around,
                    item -> item.getItem().is(Carts.item(CartKind.METAL_WHEELBARROW))).isEmpty();
            boolean droppedContents = !helper.getLevel().getEntitiesOfClass(ItemEntity.class, around, item -> item.getItem().is(Items.DIAMOND)).isEmpty();
            helper.assertTrue(cart.isRemoved() && droppedCart && droppedContents, "The third breaks it into itself and its contents");
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aLoadSlowsThePusherLessOnBetterWheels(GameTestHelper helper) {
        ServerPlayer player = joinInSurvival(helper);
        try {
            double normalSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
            CartEntity wheelbarrow = placeCart(helper, CartKind.WOODEN_WHEELBARROW);
            wheelbarrow.contents().setItem(0, new ItemStack(Items.COBBLESTONE, FULL_STACK));
            wheelbarrow.setPuller(Optional.of(player));
            wheelbarrow.tick();
            double share = CartSlowness.shareFor(CartKind.WOODEN_WHEELBARROW, CartSlowness.loadOf(wheelbarrow.contents()), player);
            helper.assertTrue(share > 0.0, "A loaded wheelbarrow slows its pusher");
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - normalSpeed * (1.0 - share)) < SPEED_TOLERANCE,
                    "by its load's share");
            double ironShare = CartSlowness.shareFor(CartKind.METAL_WHEELBARROW, CartSlowness.loadOf(wheelbarrow.contents()), player);
            helper.assertTrue(ironShare < share, "The same load slows less in an Iron Wheelbarrow");
            wheelbarrow.setPuller(Optional.empty());
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - normalSpeed) < SPEED_TOLERANCE, "Letting go lifts the slowdown");
            wheelbarrow.discard();
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aWagonHitchesToTheSaddledMobItsRiderRides(GameTestHelper helper) {
        ServerPlayer player = joinInSurvival(helper);
        Pig pig = EntityType.PIG.create(helper.getLevel());
        try {
            pig.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1))));
            helper.getLevel().addFreshEntity(pig);
            double pigSpeed = pig.getAttributeValue(Attributes.MOVEMENT_SPEED);
            CartEntity wagon = placeCart(helper, CartKind.WAGON);
            wagon.contents().setItem(0, new ItemStack(Items.IRON_BLOCK, FULL_STACK));
            player.startRiding(pig, true);
            wagon.interact(player, InteractionHand.MAIN_HAND);
            helper.assertTrue(wagon.puller().filter(player::equals).isPresent(), "An unsaddled pig doesn't pull it: the rider takes hold");
            wagon.interact(player, InteractionHand.MAIN_HAND);
            pig.equipSaddle(null);
            wagon.interact(player, InteractionHand.MAIN_HAND);
            helper.assertTrue(wagon.puller().filter(pig::equals).isPresent(), "A saddled pig pulls the Wagon");
            wagon.tickCount = SLOWNESS_REFRESH_TICKS;
            wagon.tick();
            helper.assertTrue(pig.getAttributeValue(Attributes.MOVEMENT_SPEED) < pigSpeed, "and the load slows the pig");
            wagon.discard();
            helper.assertTrue(Math.abs(pig.getAttributeValue(Attributes.MOVEMENT_SPEED) - pigSpeed) < SPEED_TOLERANCE, "A removed Wagon frees the pig");
        } finally {
            player.stopRiding();
            pig.discard();
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    private static ServerPlayer joinInSurvival(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        player.setGameMode(GameType.SURVIVAL);
        player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 2))));
        return player;
    }

    private static CartEntity placeCart(GameTestHelper helper, CartKind kind) {
        ServerLevel level = helper.getLevel();
        CartEntity cart = new CartEntity(Carts.entityType(kind), level);
        cart.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 2))));
        level.addFreshEntity(cart);
        return cart;
    }
}
