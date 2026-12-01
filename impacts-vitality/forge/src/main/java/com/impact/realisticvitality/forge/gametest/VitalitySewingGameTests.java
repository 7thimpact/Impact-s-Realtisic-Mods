package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.gametest.MockPlayers;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.item.WeatherClothing;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.sewing.SewingTableMenu;
import com.impact.realisticvitality.temperature.ArmorLining;
import com.impact.realisticvitality.temperature.Insulation;
import com.impact.realisticvitality.temperature.Insulations;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Optional;

/** Weather clothing insulates strongly, and the Sewing Table sews linings in with thread and cuts them out with shears. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalitySewingGameTests {
    private static final String LIB_NAMESPACE = VitalitySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = VitalitySkeletonGameTests.EMPTY_TEMPLATE;
    private static final double CLOSE = 1.0E-6;

    private VitalitySewingGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void furWarmsAndLinenCoolsMoreThanLeatherAndChainmail(GameTestHelper helper) {
        VitalityServerConfig.InsulationSettings settings = VitalityServerConfig.get().insulation;
        Insulation coat = Insulations.ofArmorPiece(new ItemStack(VitalityItems.clothing(WeatherClothing.FUR_COAT)));
        Insulation hood = Insulations.ofArmorPiece(new ItemStack(VitalityItems.clothing(WeatherClothing.FUR_HOOD)));
        Insulation shirt = Insulations.ofArmorPiece(new ItemStack(VitalityItems.clothing(WeatherClothing.LINEN_SHIRT)));
        Insulation sandals = Insulations.ofArmorPiece(new ItemStack(VitalityItems.clothing(WeatherClothing.SANDALS)));
        helper.assertTrue(Math.abs(coat.warmth() - settings.veryWarmArmorChestWarmth.get()) < CLOSE, "The Fur Coat is very warm: " + coat);
        helper.assertTrue(Math.abs(hood.warmth() - settings.veryWarmArmorWarmth.get()) < CLOSE, "and so is the Fur Hood: " + hood);
        helper.assertTrue(coat.warmth() > Insulations.ofArmorPiece(new ItemStack(Items.LEATHER_CHESTPLATE)).warmth(), "warmer than leather");
        helper.assertTrue(Math.abs(shirt.cooling() - settings.veryCoolingArmorChestCooling.get()) < CLOSE, "The Linen Shirt is very cooling: " + shirt);
        helper.assertTrue(Math.abs(sandals.cooling() - settings.veryCoolingArmorCooling.get()) < CLOSE, "and so are Sandals: " + sandals);
        helper.assertTrue(shirt.cooling() > Insulations.ofArmorPiece(new ItemStack(Items.CHAINMAIL_CHESTPLATE)).cooling(), "cooler than chainmail");
        helper.assertTrue(VitalityItems.headwear().contains(VitalityItems.clothing(WeatherClothing.FUR_HOOD))
                && VitalityItems.headwear().contains(VitalityItems.clothing(WeatherClothing.LINEN_WRAP)), "The hood and wrap are headwear (Curios's head slot)");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void theSewingTableSewsALiningInWithThread(GameTestHelper helper) {
        withMenu(helper, (player, menu) -> {
            menu.getSlot(SewingTableMenu.ARMOR_SLOT).set(new ItemStack(Items.IRON_CHESTPLATE));
            menu.getSlot(SewingTableMenu.MATERIAL_SLOT).set(new ItemStack(Items.WHITE_WOOL, 5));
            helper.assertTrue(menu.getSlot(SewingTableMenu.RESULT_SLOT).getItem().isEmpty(), "Without thread nothing is sewn");
            menu.getSlot(SewingTableMenu.THREAD_SLOT).set(new ItemStack(Items.STRING, 2));
            Slot result = menu.getSlot(SewingTableMenu.RESULT_SLOT);
            helper.assertTrue(ArmorLining.of(result.getItem()).equals(Optional.of(ArmorLining.WOOL)), "With thread the wool lining is sewn in");
            ItemStack taken = result.remove(1);
            result.onTake(player, taken);
            int woolLeft = 5 - ArmorLining.WOOL.materialCount();
            helper.assertTrue(menu.getSlot(SewingTableMenu.MATERIAL_SLOT).getItem().getCount() == woolLeft, "The lining's wool is used up");
            int threadLeft = 2 - VitalityServerConfig.get().insulation.sewingThreadUsed.get();
            helper.assertTrue(menu.getSlot(SewingTableMenu.THREAD_SLOT).getItem().getCount() == threadLeft, "and its thread");
            helper.assertTrue(menu.getSlot(SewingTableMenu.ARMOR_SLOT).getItem().isEmpty(), "and the armor moved to the result");
            helper.assertTrue(taken.is(Items.IRON_CHESTPLATE), "The chestplate came out");
            helper.assertTrue(Insulations.ofArmorPiece(taken).warmth() > Insulations.ofArmorPiece(new ItemStack(Items.IRON_CHESTPLATE)).warmth(),
                    "warmer than before");
        });
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void shearsCutALiningOut(GameTestHelper helper) {
        withMenu(helper, (player, menu) -> {
            ItemStack lined = ArmorLining.FUR.sewnInto(new ItemStack(Items.LEATHER_BOOTS));
            lined.setHoverName(Component.literal("Trusty"));
            menu.getSlot(SewingTableMenu.ARMOR_SLOT).set(lined);
            menu.getSlot(SewingTableMenu.MATERIAL_SLOT).set(new ItemStack(Items.SHEARS));
            Slot result = menu.getSlot(SewingTableMenu.RESULT_SLOT);
            helper.assertTrue(ArmorLining.of(result.getItem()).isEmpty(), "Shears cut the lining out");
            helper.assertTrue(result.getItem().getHoverName().getString().equals("Trusty"), "keeping the rest of the armor");
            ItemStack taken = result.remove(1);
            result.onTake(player, taken);
            helper.assertTrue(menu.getSlot(SewingTableMenu.MATERIAL_SLOT).getItem().getDamageValue() == 1, "and the shears wear");
            menu.getSlot(SewingTableMenu.ARMOR_SLOT).set(new ItemStack(Items.LEATHER_BOOTS));
            helper.assertTrue(menu.getSlot(SewingTableMenu.RESULT_SLOT).getItem().isEmpty(), "Unlined armor has nothing to cut out");
        });
    }

    private static void withMenu(GameTestHelper helper, MenuTest test) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        try {
            SewingTableMenu menu = new SewingTableMenu(0, player.getInventory());
            test.run(player, menu);
        } finally {
            MockPlayers.leaveWorld(player);
        }
        helper.succeed();
    }

    @FunctionalInterface
    private interface MenuTest {
        void run(ServerPlayer player, SewingTableMenu menu);
    }
}
