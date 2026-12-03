package com.impact.realisticfood.registry;

import com.impact.lib.ImpactsLib;
import com.impact.lib.grinding.Grinding;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.lib.registry.CreativeTabs;
import com.impact.lib.registry.ModRegistrar;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.food.BakingIngredient;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.food.FoodBase;
import com.impact.realisticfood.food.FoodPiece;
import com.impact.realisticfood.food.FoodStyle;
import com.impact.realisticfood.ice.GlassBowlItem;
import com.impact.realisticfood.ice.IceBowl;
import com.impact.realisticfood.ice.IceCubeBowlItem;
import com.impact.realisticfood.item.FixedFoodItem;
import com.impact.realisticfood.item.HotPebbleItem;
import com.impact.realisticfood.item.KnifeItem;
import com.impact.realisticfood.item.KnifeMaterial;
import com.impact.realisticfood.item.PieceFoodItem;
import com.impact.realisticfood.item.StyledFoodItem;
import com.impact.realisticfood.slab.CookingSlabs;
import com.impact.realisticfood.spit.Spits;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Food's items: knives, pieces, its own foods and every styled food from the {@link FoodBase} table, plus its creative tab
 * (which also lists Lib's grinder items, since Food ships their recipes).
 */
public final class FoodItems {
    private static final Map<KnifeMaterial, Supplier<KnifeItem>> KNIVES = new EnumMap<>(KnifeMaterial.class);
    private static final Map<FoodPiece, Supplier<Item>> PIECES = new EnumMap<>(FoodPiece.class);
    private static final Map<FixedFood, Supplier<FixedFoodItem>> FIXED_FOODS = new EnumMap<>(FixedFood.class);
    private static final Map<BakingIngredient, Supplier<Item>> BAKING_INGREDIENTS = new EnumMap<>(BakingIngredient.class);
    private static final Map<FoodStyle, Map<FoodBase, Supplier<StyledFoodItem>>> STYLED_FOODS = new EnumMap<>(FoodStyle.class);
    private static Supplier<HotPebbleItem> hotPebble;
    private static Supplier<GlassBowlItem> glassBowl;
    private static Supplier<Item> iceCubes;
    private static final Map<IceBowl, Supplier<Item>> WATER_BOWLS = new EnumMap<>(IceBowl.class);
    private static final Map<IceBowl, Supplier<IceCubeBowlItem>> ICE_BOWLS = new EnumMap<>(IceBowl.class);

    private FoodItems() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        ModRegistrar registrar = LoaderPlatform.current().registrar(FoodMod.MOD_ID);
        for (KnifeMaterial material : KnifeMaterial.values()) {
            KNIVES.put(material, registrar.register(Registries.ITEM, material.itemPath, () -> new KnifeItem(material)));
        }
        for (FoodPiece piece : FoodPiece.values()) {
            PIECES.put(piece, registrar.register(Registries.ITEM, piece.path, () -> newPieceItem(piece)));
        }
        for (BakingIngredient ingredient : BakingIngredient.values()) {
            BAKING_INGREDIENTS.put(ingredient, registrar.register(Registries.ITEM, ingredient.itemPath, () -> new Item(new Item.Properties())));
        }
        for (FixedFood fixedFood : FixedFood.values()) {
            FIXED_FOODS.put(fixedFood, registrar.register(Registries.ITEM, fixedFood.itemPath, () -> new FixedFoodItem(fixedFood)));
        }
        // Registered even without Crafting, so worlds keep their Hot Pebbles; only Crafting's pebbles heat into one.
        hotPebble = registrar.register(Registries.ITEM, "hot_pebble", HotPebbleItem::new);
        glassBowl = registrar.register(Registries.ITEM, "glass_bowl", GlassBowlItem::new);
        iceCubes = registrar.register(Registries.ITEM, "ice_cubes", () -> new Item(new Item.Properties()));
        for (IceBowl bowl : IceBowl.values()) {
            WATER_BOWLS.put(bowl, registrar.register(Registries.ITEM, bowl.waterItemPath, () -> new Item(new Item.Properties().stacksTo(16))));
            ICE_BOWLS.put(bowl, registrar.register(Registries.ITEM, bowl.iceItemPath, () -> new IceCubeBowlItem(bowl)));
        }
        // Styled foods read their base's values when they are built, so they come after the pieces and fixed foods.
        for (FoodStyle style : FoodStyle.values()) {
            Map<FoodBase, Supplier<StyledFoodItem>> styledByBase = new EnumMap<>(FoodBase.class);
            Arrays.stream(FoodBase.values()).filter(base -> base.has(style)).forEach(base ->
                    styledByBase.put(base, registrar.register(Registries.ITEM, style.itemPath(base), () -> new StyledFoodItem(base, style))));
            STYLED_FOODS.put(style, styledByBase);
        }
        CreativeTabs.register(FoodMod.MOD_ID, () -> new ItemStack(knife(KnifeMaterial.FLINT)), FoodItems::creativeTabItems);
    }

    public static KnifeItem knife(KnifeMaterial material) {
        return KNIVES.get(material).get();
    }

    public static List<Item> knives() {
        return KNIVES.values().stream().<Item>map(Supplier::get).toList();
    }

    public static HotPebbleItem hotPebble() {
        return hotPebble.get();
    }

    public static GlassBowlItem glassBowl() {
        return glassBowl.get();
    }

    public static Item iceCubes() {
        return iceCubes.get();
    }

    public static Item waterBowl(IceBowl bowl) {
        return WATER_BOWLS.get(bowl).get();
    }

    public static Item iceBowl(IceBowl bowl) {
        return ICE_BOWLS.get(bowl).get();
    }

    public static Item piece(FoodPiece piece) {
        return PIECES.get(piece).get();
    }

    public static Item bakingIngredient(BakingIngredient ingredient) {
        return BAKING_INGREDIENTS.get(ingredient).get();
    }

    public static Item fixedFood(FixedFood fixedFood) {
        return FIXED_FOODS.get(fixedFood).get();
    }

    /** The base food's version in the style; empty for dried kelp, which has no dried version. */
    public static Optional<Item> styled(FoodBase base, FoodStyle style) {
        return Optional.ofNullable(STYLED_FOODS.get(style).get(base)).map(Supplier::get);
    }

    public static List<Item> styledFoods(FoodStyle style) {
        return STYLED_FOODS.get(style).values().stream().<Item>map(Supplier::get).toList();
    }

    private static Item newPieceItem(FoodPiece piece) {
        return piece.isEdible ? new PieceFoodItem(piece) : new Item(new Item.Properties());
    }

    // Tools first, then Lib's grinder, then each raw piece followed by the piece it cooks into.
    private static List<ItemLike> creativeTabItems() {
        Set<Item> items = new LinkedHashSet<>(knives());
        items.add(Spits.spitItem());
        items.addAll(CookingSlabs.items());
        if (ImpactsLib.isLoaded(FoodMod.CRAFTING_MOD_ID)) {
            items.add(hotPebble());
        }
        items.addAll(Grinding.grinderItems());
        items.add(glassBowl());
        for (IceBowl bowl : IceBowl.values()) {
            items.add(waterBowl(bowl));
            items.add(iceBowl(bowl));
        }
        items.add(iceCubes());
        for (FoodPiece piece : FoodPiece.values()) {
            if (piece.cooks()) {
                items.add(piece(piece));
                items.add(piece(piece.cooked));
            }
        }
        Arrays.stream(FoodPiece.values()).map(FoodItems::piece).forEach(items::add);
        Arrays.stream(BakingIngredient.values()).map(FoodItems::bakingIngredient).forEach(items::add);
        Arrays.stream(FixedFood.values()).map(FoodItems::fixedFood).forEach(items::add);
        for (FoodBase base : FoodBase.values()) {
            Arrays.stream(FoodStyle.values()).map(style -> styled(base, style)).flatMap(Optional::stream).forEach(items::add);
        }
        return List.copyOf(items);
    }
}
