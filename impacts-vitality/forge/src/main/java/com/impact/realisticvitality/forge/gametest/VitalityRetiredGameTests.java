package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.ResourceIds;
import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.item.RetiredItem;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.WaterGrades;
import com.impact.realisticvitality.thirst.WaterPurity;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Optional;

/** Items Vitality 3.0 retired stay registered and turn into their replacements once carried. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityRetiredGameTests {
    private static final int CARRIED_COUNT = 2;
    private static final int FIRST_SLOT = 0;

    private VitalityRetiredGameTests() {
    }

    @GameTest(templateNamespace = VitalitySkeletonGameTests.LIB_NAMESPACE, template = VitalitySkeletonGameTests.EMPTY_TEMPLATE)
    public static void everyRetiredItemTurnsIntoItsReplacement(GameTestHelper helper) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            for (RetiredItem retired : VitalityItems.retired()) {
                player.getInventory().clearContent();
                ItemStack carried = new ItemStack(retired, CARRIED_COUNT);
                player.getInventory().setItem(FIRST_SLOT, carried);
                retired.inventoryTick(carried, helper.getLevel(), player, FIRST_SLOT, false);
                Item replacement = retired.replacement().getItem();
                int replacedCount = player.getInventory().countItem(replacement);
                helper.assertTrue(replacedCount == CARRIED_COUNT && player.getInventory().countItem(retired) == 0,
                        ResourceIds.itemId(retired) + " turns into 2 " + ResourceIds.itemId(replacement) + ", got " + replacedCount);
                player.getInventory().items.forEach(slotStack -> helper.assertTrue(slotStack.getCount() <= slotStack.getMaxStackSize(),
                        "No stack is bigger than it may be: " + slotStack));
            }
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = VitalitySkeletonGameTests.LIB_NAMESPACE, template = VitalitySkeletonGameTests.EMPTY_TEMPLATE)
    public static void oldBottlesKeepTheirGrade(GameTestHelper helper) {
        RetiredItem filthy = VitalityItems.retired().stream().filter(item -> ResourceIds.itemId(item).getPath().equals("filthy_water")).findFirst().orElseThrow();
        helper.assertTrue(WaterGrades.of(filthy.replacement()).equals(Optional.of(WaterPurity.FILTHY)), "An old Filthy Water bottle becomes Filthy water");
        helper.succeed();
    }
}
