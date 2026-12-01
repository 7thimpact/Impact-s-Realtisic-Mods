package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirQuality;
import com.impact.realisticvitality.air.BreathingGear;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.air.MaskFilters;
import com.impact.realisticvitality.item.BreathingMaskItem;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.BottledWater;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.function.Consumer;

/** Masks: Rebreathers scrub smoke with their own durability, and the Cloth Mask's water decides whether it's clean or dirty. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityMaskGameTests {
    private static final String LIB_NAMESPACE = VitalitySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = VitalitySkeletonGameTests.EMPTY_TEMPLATE;

    private VitalityMaskGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void rebreathersScrubSmokeWithTheirOwnDurability(GameTestHelper helper) {
        withPlayer(helper, player -> {
            ItemStack rebreather = new ItemStack(VitalityItems.mask(BreathingMask.REBREATHER));
            player.setItemSlot(EquipmentSlot.HEAD, rebreather);
            helper.assertTrue(BreathingGear.blocksSmoke(player), "A Rebreather blocks smoke without any filter");
            BreathingGear.tickSecond(player, AirQuality.SMOKY, true);
            helper.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).getDamageValue() == 1, "and wears 1 durability per second of smoke");
            ItemStack worn = player.getItemBySlot(EquipmentSlot.HEAD);
            worn.setDamageValue(worn.getMaxDamage() - 2);
            BreathingGear.tickSecond(player, AirQuality.SMOKY, true);
            helper.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).is(VitalityItems.mask(BreathingMask.REBREATHER)), "It never breaks");
            helper.assertFalse(BreathingGear.blocksSmoke(player), "but at its last point it stops scrubbing");
            ItemStack withOldFilter = new ItemStack(VitalityItems.mask(BreathingMask.REBREATHER));
            MaskFilters.setFilter(withOldFilter, new ItemStack(VitalityItems.charcoalFilter()));
            player.setItemSlot(EquipmentSlot.HEAD, withOldFilter);
            BreathingGear.tickSecond(player, AirQuality.GOOD, false);
            helper.assertTrue(MaskFilters.filterIn(player.getItemBySlot(EquipmentSlot.HEAD)).isEmpty(), "A filter left in an old Rebreather comes out");
            helper.assertTrue(player.getInventory().countItem(VitalityItems.charcoalFilter()) == 1, "back to the player");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void theClothMasksWaterKeepsItCleanOrMakesItDirty(GameTestHelper helper) {
        withPlayer(helper, player -> {
            ItemStack mask = new ItemStack(VitalityItems.mask(BreathingMask.CLOTH_MASK));
            player.setItemInHand(InteractionHand.MAIN_HAND, mask);
            player.setItemInHand(InteractionHand.OFF_HAND, VitalityItems.bottle(BottledWater.UNCLEAN));
            mask.use(player.level(), player, InteractionHand.MAIN_HAND);
            helper.assertTrue(BreathingMaskItem.dampTicks(player.getMainHandItem()) > 0, "An off-hand bottle dampens the mask");
            helper.assertTrue(BreathingMaskItem.isDirty(player.getMainHandItem()), "Unclean water makes it dirty");
            helper.assertTrue(player.getOffhandItem().is(Items.GLASS_BOTTLE), "and the bottle is emptied");
            player.setItemInHand(InteractionHand.OFF_HAND, VitalityItems.bottle(BottledWater.DECENT));
            player.getMainHandItem().use(player.level(), player, InteractionHand.MAIN_HAND);
            helper.assertFalse(BreathingMaskItem.isDirty(player.getMainHandItem()), "Decent water washes it clean");
        });
    }

    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> test) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        player.setGameMode(GameType.SURVIVAL);
        try {
            test.accept(player);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }
}
