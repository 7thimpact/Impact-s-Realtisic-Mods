package com.impact.realisticinventory.cart;

import com.impact.lib.platform.LoaderPlatform;
import com.impact.lib.registry.ModRegistrar;
import com.impact.realisticinventory.InventoryMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** The carts' entity types, their items (finished carts and bodies), and the retired Harness. */
public final class Carts {
    private static final float WHEELBARROW_WIDTH = 0.9F;
    private static final float WHEELBARROW_HEIGHT = 0.7F;
    private static final float WAGON_WIDTH = 1.6F;
    private static final float WAGON_HEIGHT = 1.0F;
    private static final int TRACKING_RANGE_CHUNKS = 10;
    private static final Map<CartKind, Supplier<EntityType<CartEntity>>> ENTITY_TYPES = new EnumMap<>(CartKind.class);
    private static final Map<CartKind, Supplier<CartItem>> ITEMS = new EnumMap<>(CartKind.class);
    private static final Map<CartKind, Supplier<CartItem>> BODIES = new EnumMap<>(CartKind.class);
    private static volatile Supplier<HarnessItem> harness;

    private Carts() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        ModRegistrar registrar = LoaderPlatform.current().registrar(InventoryMod.MOD_ID);
        for (CartKind kind : CartKind.values()) {
            ENTITY_TYPES.put(kind, registrar.register(Registries.ENTITY_TYPE, kind.path, () -> newEntityType(kind)));
            ITEMS.put(kind, registrar.register(Registries.ITEM, kind.path, () -> new CartItem(kind, false)));
            BODIES.put(kind, registrar.register(Registries.ITEM, kind.bodyPath(), () -> new CartItem(kind, true)));
        }
        harness = registrar.register(Registries.ITEM, "harness", HarnessItem::new);
    }

    public static EntityType<CartEntity> entityType(CartKind kind) {
        return ENTITY_TYPES.get(kind).get();
    }

    public static CartItem item(CartKind kind) {
        return ITEMS.get(kind).get();
    }

    /** A cart's body: placed, it waits for its wheels. */
    public static CartItem body(CartKind kind) {
        return BODIES.get(kind).get();
    }

    public static List<Item> bodies() {
        return Arrays.stream(CartKind.values()).<Item>map(Carts::body).toList();
    }

    public static HarnessItem harness() {
        return harness.get();
    }

    /** The finished carts' items: a finished cart breaks back into one, which places it whole. */
    public static List<Item> items() {
        return Arrays.stream(CartKind.values()).<Item>map(Carts::item).toList();
    }

    static CartKind kindOf(EntityType<?> type) {
        return Arrays.stream(CartKind.values()).filter(kind -> ENTITY_TYPES.get(kind).get() == type).findFirst().orElse(CartKind.WOODEN_WHEELBARROW);
    }

    private static EntityType<CartEntity> newEntityType(CartKind kind) {
        boolean isWagon = kind == CartKind.WAGON;
        return EntityType.Builder.<CartEntity>of(CartEntity::new, MobCategory.MISC)
                .sized(isWagon ? WAGON_WIDTH : WHEELBARROW_WIDTH, isWagon ? WAGON_HEIGHT : WHEELBARROW_HEIGHT)
                .clientTrackingRange(TRACKING_RANGE_CHUNKS)
                .build(InventoryMod.MOD_ID + ":" + kind.path);
    }
}
