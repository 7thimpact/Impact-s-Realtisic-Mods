package com.impact.realisticvitality.advancement;

import com.impact.lib.ResourceIds;
import com.impact.lib.advancement.ImpactsAdvancementBuilder;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.WaterContainer;
import net.minecraft.advancements.critereon.ChangeDimensionTrigger;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;

/**
 * The "Realistic Vitality" advancement tab: two branches, water and air. Goals mark big steps; challenges give 50 XP.
 */
public final class VitalityAdvancements {
    public static final ResourceLocation STAY_HYDRATED = id("stay_hydrated");
    public static final ResourceLocation SOMETHING_IN_THE_WATER = id("something_in_the_water");
    public static final ResourceLocation WORTH_ITS_SALT = id("worth_its_salt");
    public static final ResourceLocation CLEAN_LIVING = id("clean_living");
    public static final ResourceLocation SKIN_IN_THE_GAME = id("skin_in_the_game");
    public static final ResourceLocation WELL_WATERED = id("well_watered");
    public static final ResourceLocation HAT_TRICK = id("hat_trick");
    public static final ResourceLocation BREATHTAKING = id("breathtaking");
    public static final ResourceLocation MASKED_UP = id("masked_up");
    public static final ResourceLocation IT_FEELS_LIKE_NOTHING = id("it_feels_like_nothing");
    public static final ResourceLocation INTO_THIN_AIR = id("into_thin_air");
    private static final ResourceLocation TAB_BACKGROUND = ResourceIds.of("minecraft", "textures/block/packed_ice.png");

    private VitalityAdvancements() {
    }

    /** Every achievement in the tab. Call once items are registered (during data generation). */
    public static List<ImpactsAdvancementBuilder> all() {
        return List.of(
                ImpactsAdvancementBuilder.of(STAY_HYDRATED, container(WaterContainer.WOODEN_CUP)).root(TAB_BACKGROUND)
                        .criterion("drank_water", drank(Map.of("water", VitalityTriggers.TRUE))),
                ImpactsAdvancementBuilder.of(SOMETHING_IN_THE_WATER, Items.ROTTEN_FLESH).parent(STAY_HYDRATED).hidden()
                        .criterion("threw_up", drank(Map.of("threw_up", VitalityTriggers.TRUE))),
                ImpactsAdvancementBuilder.of(WORTH_ITS_SALT, Items.KELP).parent(STAY_HYDRATED).hidden()
                        .criterion("drank_salt_water", drank(Map.of("purity", "salt"))),
                ImpactsAdvancementBuilder.of(CLEAN_LIVING, container(WaterContainer.TIDEBOUND_CANTEEN)).parent(STAY_HYDRATED)
                        .criterion("drank_purified_water", drank(Map.of("purity", "purified"))),
                ImpactsAdvancementBuilder.of(SKIN_IN_THE_GAME, container(WaterContainer.HYDRATION_PACK)).parent(CLEAN_LIVING)
                        .criterion("has_hydration_pack", InventoryChangeTrigger.TriggerInstance.hasItems(container(WaterContainer.HYDRATION_PACK))),
                ImpactsAdvancementBuilder.of(WELL_WATERED, Items.WATER_BUCKET).parent(SKIN_IN_THE_GAME).challenge()
                        .criterion("drank_often", VitalityTriggers.WELL_WATERED.anyPlayer()),
                ImpactsAdvancementBuilder.of(HAT_TRICK, VitalityItems.strawHat()).parent(STAY_HYDRATED)
                        .criterion("straw_hat_at_noon", gearUsed("straw_hat_in_desert_noon", ContextAwarePredicate.ANY)),
                ImpactsAdvancementBuilder.of(BREATHTAKING, VitalityItems.tank(AirTank.AIR_TANK)).parent(STAY_HYDRATED)
                        .criterion("breathed_from_a_tank", gearUsed("air_tank", ContextAwarePredicate.ANY)),
                ImpactsAdvancementBuilder.of(MASKED_UP, mask(BreathingMask.REBREATHER)).parent(BREATHTAKING).goal()
                        .criterion("tank_in_the_nether", gearUsed("air_tank", inDimension(Level.NETHER))),
                ImpactsAdvancementBuilder.of(IT_FEELS_LIKE_NOTHING, Items.END_STONE).parent(BREATHTAKING)
                        .criterion("entered_the_end", ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(Level.END)),
                ImpactsAdvancementBuilder.of(INTO_THIN_AIR, VitalityItems.tank(AirTank.SHULKER_AIR_TANK)).parent(IT_FEELS_LIKE_NOTHING).challenge()
                        .criterion("tank_in_the_end", gearUsed("air_tank", inDimension(Level.END))));
    }

    private static FactTrigger.TriggerInstance drank(Map<String, String> facts) {
        return VitalityTriggers.DRANK.needing(facts);
    }

    private static FactTrigger.TriggerInstance gearUsed(String gear, ContextAwarePredicate player) {
        return VitalityTriggers.GEAR_USED.needing(player, Map.of("gear", gear));
    }

    private static ContextAwarePredicate inDimension(ResourceKey<Level> dimension) {
        return located(LocationPredicate.Builder.location().setDimension(dimension));
    }

    private static ContextAwarePredicate located(LocationPredicate.Builder location) {
        return EntityPredicate.wrap(EntityPredicate.Builder.entity().located(location.build()).build());
    }

    private static Item container(WaterContainer container) {
        return VitalityItems.container(container);
    }

    private static Item mask(BreathingMask mask) {
        return VitalityItems.mask(mask);
    }

    private static ResourceLocation id(String path) {
        return ResourceIds.of(VitalityMod.MOD_ID, path);
    }
}
