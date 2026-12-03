package com.impact.realisticinventory.advancement;

import com.impact.lib.ResourceIds;
import com.impact.lib.advancement.CountTrigger;
import com.impact.lib.advancement.ImpactsAdvancementBuilder;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.pack.InventoryItems;
import com.impact.realisticinventory.pack.PackKind;
import net.minecraft.advancements.critereon.DamagePredicate;
import net.minecraft.advancements.critereon.EntityEquipmentPredicate;
import net.minecraft.advancements.critereon.EntityHurtPlayerTrigger;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * The "Realistic Inventory" advancement tab: 24 achievements. Goals mark big steps; challenges (Mods.md's "Mythic" ones
 * among them) give 50 XP.
 */
public final class InventoryAdvancements {
    public static final ResourceLocation HANDS_FULL = id("hands_full");
    public static final ResourceLocation QUICK_DRAW = id("quick_draw");
    public static final ResourceLocation SWORD_AND_BOARD = id("sword_and_board");
    public static final ResourceLocation JUGGLER = id("juggler");
    public static final ResourceLocation SECOND_NATURE = id("second_nature");
    public static final ResourceLocation POCKET_SPACE = id("pocket_space");
    public static final ResourceLocation NO_ROOM_AT_ALL = id("no_room_at_all");
    public static final ResourceLocation PACKING_LIGHT = id("packing_light");
    public static final ResourceLocation PACK_MULE = id("pack_mule");
    public static final ResourceLocation HEAVY_LIFTING = id("heavy_lifting");
    public static final ResourceLocation HOME_AWAY_FROM_HOME = id("home_away_from_home");
    public static final ResourceLocation TRAVEL_LIGHT = id("travel_light");
    public static final ResourceLocation INTO_THE_WILD = id("into_the_wild");
    public static final ResourceLocation POCKET_DIMENSION = id("pocket_dimension");
    public static final ResourceLocation AND_SO_IT_BEGINS = id("and_so_it_begins");
    public static final ResourceLocation COMIN_ROUND_THE_MOUNTAIN = id("comin_round_the_mountain");
    public static final ResourceLocation IT_IS_NECESSARY = id("it_is_necessary");
    public static final ResourceLocation ITS_TOO_MUCH = id("its_too_much");
    public static final ResourceLocation NEWTONS_THIRD_LAW = id("newtons_third_law");
    public static final ResourceLocation WE_BROUGHT_OURSELVES = id("we_brought_ourselves");
    public static final ResourceLocation CAPTAIN_GOES_DOWN = id("captain_goes_down");
    public static final ResourceLocation PLEASE_SPEED = id("please_speed");
    public static final ResourceLocation GRAVITY_KNOWS_YOUR_NAME = id("gravity_knows_your_name");
    public static final ResourceLocation YOULL_BREAK_IT = id("youll_break_it");
    public static final int JUGGLER_SWITCHES = 10;
    public static final int SECOND_NATURE_SWITCHES = 1000;
    public static final int COMIN_ROUND_THE_MOUNTAIN_BLOCKS = 100;
    public static final int IT_IS_NECESSARY_BLOCKS = 1000;
    private static final ResourceLocation TAB_BACKGROUND = ResourceIds.of("minecraft", "textures/block/brown_wool.png");

    private InventoryAdvancements() {
    }

    /** Every achievement in the tab. Call once items are registered (during data generation). */
    public static List<ImpactsAdvancementBuilder> all() {
        return List.of(
                ImpactsAdvancementBuilder.of(HANDS_FULL, InventoryItems.slingBag()).root(TAB_BACKGROUND)
                        .criterion("switched", SlotSwitchedTrigger.TriggerInstance.anySwitch()),
                ImpactsAdvancementBuilder.of(QUICK_DRAW, Items.IRON_SWORD).parent(HANDS_FULL)
                        .criterion("hit_after_switch", InventoryTriggers.QUICK_DRAW.anyPlayer()),
                ImpactsAdvancementBuilder.of(SWORD_AND_BOARD, Items.SHIELD).parent(HANDS_FULL)
                        .criterion("blocked_with_sword_drawn", blockedWithSwordAndShield()),
                ImpactsAdvancementBuilder.of(JUGGLER, Items.SLIME_BALL).parent(HANDS_FULL)
                        .criterion("ten_quick_switches", SlotSwitchedTrigger.TriggerInstance.recentSwitches(JUGGLER_SWITCHES)),
                ImpactsAdvancementBuilder.of(SECOND_NATURE, Items.CLOCK).parent(JUGGLER).challenge()
                        .criterion("thousand_switches", CountTrigger.TriggerInstance.total(InventoryTriggers.SLOT_SWITCHES_COUNTER, SECOND_NATURE_SWITCHES)),
                ImpactsAdvancementBuilder.of(POCKET_SPACE, Items.LEATHER).parent(HANDS_FULL)
                        .criterion("pockets_filled", InventoryTriggers.POCKETS_FILLED.anyPlayer()),
                ImpactsAdvancementBuilder.of(NO_ROOM_AT_ALL, Items.COBBLESTONE).parent(POCKET_SPACE).hidden()
                        .criterion("pickup_refused", InventoryTriggers.PICKUP_REFUSED.anyPlayer()),
                ImpactsAdvancementBuilder.of(PACKING_LIGHT, InventoryItems.slingBag()).parent(POCKET_SPACE)
                        .criterion("wore_sling_bag", PackWornTrigger.TriggerInstance.wearing(PackKind.SLING_BAG)),
                ImpactsAdvancementBuilder.of(PACK_MULE, InventoryItems.leatherBackpack()).parent(PACKING_LIGHT).anyCriterion()
                        .criterion("wore_leather_backpack", PackWornTrigger.TriggerInstance.wearing(PackKind.LEATHER_BACKPACK))
                        .criterion("wore_wool_backpack", PackWornTrigger.TriggerInstance.wearing(PackKind.WOOL_BACKPACK)),
                ImpactsAdvancementBuilder.of(HEAVY_LIFTING, InventoryItems.pack(PackKind.LEATHER_DUFFLE_BAG)).parent(PACK_MULE).goal().anyCriterion()
                        .criterion("wore_leather_duffle_bag", PackWornTrigger.TriggerInstance.wearing(PackKind.LEATHER_DUFFLE_BAG))
                        .criterion("wore_wool_duffle_bag", PackWornTrigger.TriggerInstance.wearing(PackKind.WOOL_DUFFLE_BAG)),
                ImpactsAdvancementBuilder.of(INTO_THE_WILD, InventoryItems.pack(PackKind.LARGE_BACKPACK)).parent(HEAVY_LIFTING).goal()
                        .criterion("wore_large_backpack", PackWornTrigger.TriggerInstance.wearing(PackKind.LARGE_BACKPACK)),
                ImpactsAdvancementBuilder.of(POCKET_DIMENSION, InventoryItems.pack(PackKind.ENDERPACK)).parent(PACK_MULE).goal()
                        .criterion("wore_enderpack", PackWornTrigger.TriggerInstance.wearing(PackKind.ENDERPACK)),
                ImpactsAdvancementBuilder.of(HOME_AWAY_FROM_HOME, Items.CAMPFIRE).parent(PACKING_LIGHT)
                        .criterion("pack_placed", InventoryTriggers.PACK_PLACED.anyPlayer()),
                ImpactsAdvancementBuilder.of(TRAVEL_LIGHT, Items.FEATHER).parent(HANDS_FULL).challenge()
                        .criterion("entered_nether_light", InventoryTriggers.TRAVEL_LIGHT.anyPlayer()),
                ImpactsAdvancementBuilder.of(AND_SO_IT_BEGINS, Items.IRON_INGOT).parent(POCKET_SPACE)
                        .criterion("became_encumbered", InventoryTriggers.BECAME_ENCUMBERED.anyPlayer()),
                ImpactsAdvancementBuilder.of(COMIN_ROUND_THE_MOUNTAIN, Items.LEATHER_BOOTS).parent(AND_SO_IT_BEGINS)
                        .criterion("walked_encumbered", CountTrigger.TriggerInstance.total(InventoryTriggers.ENCUMBERED_BLOCKS_COUNTER,
                                COMIN_ROUND_THE_MOUNTAIN_BLOCKS)),
                ImpactsAdvancementBuilder.of(IT_IS_NECESSARY, Items.IRON_BOOTS).parent(COMIN_ROUND_THE_MOUNTAIN).challenge()
                        .criterion("walked_over_encumbered", CountTrigger.TriggerInstance.total(InventoryTriggers.OVER_ENCUMBERED_BLOCKS_COUNTER,
                                IT_IS_NECESSARY_BLOCKS)),
                ImpactsAdvancementBuilder.of(GRAVITY_KNOWS_YOUR_NAME, Items.FEATHER).parent(AND_SO_IT_BEGINS)
                        .criterion("survived_heavy_fall", InventoryTriggers.SURVIVED_HEAVY_FALL.anyPlayer()),
                ImpactsAdvancementBuilder.of(YOULL_BREAK_IT, Items.RED_BED).parent(AND_SO_IT_BEGINS)
                        .criterion("slept_encumbered", InventoryTriggers.SLEPT_ENCUMBERED.anyPlayer()),
                ImpactsAdvancementBuilder.of(CAPTAIN_GOES_DOWN, Items.WATER_BUCKET).parent(AND_SO_IT_BEGINS)
                        .criterion("sank", InventoryTriggers.SANK.anyPlayer()),
                ImpactsAdvancementBuilder.of(PLEASE_SPEED, Items.DIAMOND).parent(AND_SO_IT_BEGINS)
                        .criterion("valuables_underground", InventoryTriggers.VALUABLES_UNDERGROUND.anyPlayer()),
                ImpactsAdvancementBuilder.of(ITS_TOO_MUCH, Items.ANVIL).parent(AND_SO_IT_BEGINS)
                        .criterion("hurt_by_load", InventoryTriggers.HURT_BY_LOAD.anyPlayer()),
                ImpactsAdvancementBuilder.of(NEWTONS_THIRD_LAW, Items.DIAMOND_BLOCK).parent(ITS_TOO_MUCH).challenge()
                        .criterion("dropped_valuables", InventoryTriggers.DROPPED_VALUABLES.anyPlayer()),
                ImpactsAdvancementBuilder.of(WE_BROUGHT_OURSELVES, Items.BEDROCK).parent(ITS_TOO_MUCH).challenge()
                        .criterion("deathly_at_bedrock", InventoryTriggers.DEATHLY_AT_BEDROCK.anyPlayer()));
    }

    // Vanilla's hurt-player trigger, for a blocked hit while the main hand holds a sword and the off hand a shield.
    private static EntityHurtPlayerTrigger.TriggerInstance blockedWithSwordAndShield() {
        EntityEquipmentPredicate swordAndShield = EntityEquipmentPredicate.Builder.equipment()
                .mainhand(ItemPredicate.Builder.item().of(ItemTags.SWORDS).build())
                .offhand(ItemPredicate.Builder.item().of(Items.SHIELD).build())
                .build();
        EntityPredicate player = EntityPredicate.Builder.entity().equipment(swordAndShield).build();
        return new EntityHurtPlayerTrigger.TriggerInstance(EntityPredicate.wrap(player), DamagePredicate.Builder.damageInstance().blocked(true).build());
    }

    private static ResourceLocation id(String path) {
        return ResourceIds.of(InventoryMod.MOD_ID, path);
    }
}
