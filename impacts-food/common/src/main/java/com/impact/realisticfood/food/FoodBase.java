package com.impact.realisticfood.food;

import com.impact.lib.ResourceIds;
import com.impact.realisticfood.registry.FoodItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * The spec's FoodVariants table: every base food, its raw form, and the names of its styled versions (roasted, baked,
 * seared, dried and boiled). A single loop registers every styled item from it. Bread's raw form, Loaf Dough, arrives
 * with baking (and its doughs follow their own table).
 */
public enum FoodBase {
    BREAD("bread", () -> Items.BREAD, null, StyleNames.of("Bread").dried("Dry Bread"), BoilTime.BREAD),
    COOKED_BEEF("cooked_beef", () -> Items.COOKED_BEEF, () -> Items.BEEF, StyleNames.of("Beef").dried("Beef Jerky"), BoilTime.MEAT),
    COOKED_PORKCHOP("cooked_porkchop", () -> Items.COOKED_PORKCHOP, () -> Items.PORKCHOP, StyleNames.of("Pork").dried("Pork Jerky"), BoilTime.MEAT),
    COOKED_MUTTON("cooked_mutton", () -> Items.COOKED_MUTTON, () -> Items.MUTTON, StyleNames.of("Mutton").dried("Mutton Jerky"), BoilTime.MEAT),
    COOKED_CHICKEN("cooked_chicken", () -> Items.COOKED_CHICKEN, () -> Items.CHICKEN, StyleNames.of("Chicken").dried("Chicken Jerky"), BoilTime.MEAT),
    COOKED_RABBIT("cooked_rabbit", () -> Items.COOKED_RABBIT, () -> Items.RABBIT, StyleNames.of("Rabbit").dried("Rabbit Jerky"), BoilTime.MEAT),
    COOKED_COD("cooked_cod", () -> Items.COOKED_COD, () -> Items.COD, StyleNames.of("Cod").boiled("Poached Cod"), BoilTime.MEAT),
    COOKED_SALMON("cooked_salmon", () -> Items.COOKED_SALMON, () -> Items.SALMON, StyleNames.of("Salmon").boiled("Poached Salmon"), BoilTime.MEAT),
    COOKED_TROPICAL_FISH("cooked_tropical_fish", () -> FoodItems.fixedFood(FixedFood.COOKED_TROPICAL_FISH), () -> Items.TROPICAL_FISH,
            StyleNames.of("Tropical Fish").boiled("Poached Tropical Fish"), BoilTime.MEAT),
    COOKED_ROTTEN_FLESH("cooked_rotten_flesh", () -> FoodItems.fixedFood(FixedFood.COOKED_ROTTEN_FLESH), () -> Items.ROTTEN_FLESH,
            StyleNames.of("Rotten Flesh").dried("Rotten Jerky"), BoilTime.MEAT),
    COOKED_PUFFERFISH("cooked_pufferfish", () -> FoodItems.fixedFood(FixedFood.COOKED_PUFFERFISH), () -> Items.PUFFERFISH,
            StyleNames.of("Pufferfish").boiled("Poached Pufferfish"), BoilTime.MEAT),
    BAKED_POISONOUS_POTATO("baked_poisonous_potato", () -> FoodItems.fixedFood(FixedFood.BAKED_POISONOUS_POTATO), () -> Items.POISONOUS_POTATO,
            StyleNames.of("Poisonous Potato").baked("Twice-Baked Poisonous Potato"), BoilTime.OTHER),
    COOKED_SPIDER_EYE("cooked_spider_eye", () -> FoodItems.fixedFood(FixedFood.COOKED_SPIDER_EYE), () -> Items.SPIDER_EYE,
            StyleNames.of("Spider Eye"), BoilTime.MEAT),
    COOKED_BEEF_CUT(FoodPiece.COOKED_BEEF_CUT, FoodPiece.RAW_BEEF_CUT, StyleNames.of("Beef Fillet").dried("Beef Jerky Strip"), BoilTime.MEAT),
    COOKED_PORK_CUT(FoodPiece.COOKED_PORK_CUT, FoodPiece.RAW_PORK_CUT, StyleNames.of("Pork Fillet").dried("Pork Jerky Strip"), BoilTime.MEAT),
    COOKED_MUTTON_CUT(FoodPiece.COOKED_MUTTON_CUT, FoodPiece.RAW_MUTTON_CUT, StyleNames.of("Mutton Fillet").dried("Mutton Jerky Strip"), BoilTime.MEAT),
    COOKED_CHICKEN_PIECE(FoodPiece.COOKED_CHICKEN_PIECE, FoodPiece.RAW_CHICKEN_PIECE, StyleNames.of("Chicken Fillet").dried("Chicken Jerky Strip"),
            BoilTime.MEAT),
    COOKED_RABBIT_PIECE(FoodPiece.COOKED_RABBIT_PIECE, FoodPiece.RAW_RABBIT_PIECE, StyleNames.of("Rabbit Fillet").dried("Rabbit Jerky Strip"),
            BoilTime.MEAT),
    COOKED_COD_FILLET(FoodPiece.COOKED_COD_FILLET, FoodPiece.RAW_COD_FILLET, StyleNames.of("Cod Fillet").boiled("Poached Cod Fillet"), BoilTime.MEAT),
    COOKED_SALMON_FILLET(FoodPiece.COOKED_SALMON_FILLET, FoodPiece.RAW_SALMON_FILLET, StyleNames.of("Salmon Fillet").boiled("Poached Salmon Fillet"),
            BoilTime.MEAT),
    BAKED_POTATO("baked_potato", () -> Items.BAKED_POTATO, () -> Items.POTATO, StyleNames.of("Potato").dried("Potato Crisps").baked("Twice-Baked Potato"),
            BoilTime.OTHER),
    FRIED_POTATO_SLICES(FoodPiece.FRIED_POTATO_SLICES, FoodPiece.POTATO_SLICES, StyleNames.of("Potato Slices").dried("Potato Chips"), BoilTime.OTHER),
    CARROT("carrot", () -> Items.CARROT, null, StyleNames.of("Carrot"), BoilTime.OTHER),
    CARROT_SLICES(FoodPiece.CARROT_SLICES, null, StyleNames.of("Carrot Slices"), BoilTime.OTHER),
    BEETROOT("beetroot", () -> Items.BEETROOT, null, StyleNames.of("Beetroot"), BoilTime.OTHER),
    APPLE("apple", () -> Items.APPLE, null, StyleNames.of("Apple").boiled("Stewed Apple"), BoilTime.OTHER),
    MELON_SLICE("melon_slice", () -> Items.MELON_SLICE, null, StyleNames.of("Melon").boiled("Stewed Melon"), BoilTime.OTHER),
    SWEET_BERRIES("sweet_berries", () -> Items.SWEET_BERRIES, null, StyleNames.of("Berries").boiled("Stewed Berries"), BoilTime.OTHER),
    GLOW_BERRIES("glow_berries", () -> Items.GLOW_BERRIES, null, StyleNames.of("Glow Berries").boiled("Stewed Glow Berries"), BoilTime.OTHER),
    // Dried kelp is already dried: more heat burns it instead.
    DRIED_KELP("dried_kelp", () -> Items.DRIED_KELP, () -> Items.KELP, StyleNames.of("Kelp").withoutDried(), BoilTime.OTHER),
    COOKIE("cookie", () -> Items.COOKIE, null, StyleNames.of("Cookie").dried("Crunchy Cookie").boiled("Soggy Cookie"), BoilTime.OTHER),
    PUMPKIN_PIE("pumpkin_pie", () -> Items.PUMPKIN_PIE, null, StyleNames.of("Pumpkin Pie").dried("Crusty Pumpkin Pie").boiled("Soggy Pumpkin Pie"),
            BoilTime.OTHER);

    /** The base item's ID path, which every styled ID ends with ({@code toasted_cooked_beef}). */
    public final String path;
    private final Supplier<Item> baseItem;
    private final Supplier<Item> rawItem;
    private final StyleNames names;
    public final BoilTime boilTime;
    // Food's own raw pieces aren't registered yet when cooking times are, so their path is kept apart from the item.
    private final String rawPiecePath;

    FoodBase(String path, Supplier<Item> baseItem, Supplier<Item> rawItem, StyleNames names, BoilTime boilTime) {
        this.path = path;
        this.baseItem = baseItem;
        this.rawItem = rawItem;
        this.names = names;
        this.boilTime = boilTime;
        this.rawPiecePath = null;
    }

    FoodBase(FoodPiece base, FoodPiece raw, StyleNames names, BoilTime boilTime) {
        this.path = base.path;
        this.baseItem = () -> FoodItems.piece(base);
        this.rawItem = raw == null ? null : () -> FoodItems.piece(raw);
        this.names = names;
        this.boilTime = boilTime;
        this.rawPiecePath = raw == null ? null : raw.path;
    }

    public Item baseItem() {
        return baseItem.get();
    }

    /** The raw form, which cooks into the base food and boils straight into its boiled version. */
    public Optional<Item> rawItem() {
        return rawItem == null ? Optional.empty() : Optional.of(rawItem.get());
    }

    /** The raw form's ID path, safe to read before Food's items are registered (vanilla's always are). */
    public Optional<String> rawPath() {
        if (rawPiecePath != null) {
            return Optional.of(rawPiecePath);
        }
        return rawItem().map(raw -> ResourceIds.itemId(raw).getPath());
    }

    /** Whether this base has a version in the style (dried kelp has no dried version). */
    public boolean has(FoodStyle style) {
        return name(style).isPresent();
    }

    public Optional<String> name(FoodStyle style) {
        return names.of(style);
    }

    /** Boil times from the spec: raw meat and fish 300 ticks, bread 100, everything else 200 (and cooked food 200). */
    public enum BoilTime {
        MEAT(300),
        BREAD(100),
        OTHER(200);

        private static final int COOKED_FOOD_BOIL_TICKS = 200;

        public final int rawBoilTicks;

        BoilTime(int rawBoilTicks) {
            this.rawBoilTicks = rawBoilTicks;
        }

        /** Boiling food that is already cooked: bread is quick, everything else takes 200 ticks. */
        public int cookedBoilTicks() {
            return this == BREAD ? rawBoilTicks : COOKED_FOOD_BOIL_TICKS;
        }
    }
}
