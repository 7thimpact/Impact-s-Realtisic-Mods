package com.impact.realisticinventory.wheelwright;

import com.impact.lib.ResourceIds;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.lib.registry.ModRegistrar;
import com.impact.realisticinventory.InventoryMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The Wheelwright's Bench, the wheels made on it, and its recipe type {@code impactsinventory:wheelwright}: the carts
 * and their wheels are built there instead of at a crafting table.
 */
public final class Wheelwright {
    public static final ResourceLocation RECIPE_TYPE_ID = ResourceIds.of(InventoryMod.MOD_ID, "wheelwright");
    public static final String BENCH_PATH = "wheelwrights_bench";
    // A crafting table's strength.
    private static final float BENCH_HARDNESS = 2.5F;
    private static final Map<WheelKind, Supplier<Item>> WHEELS = new EnumMap<>(WheelKind.class);
    private static Supplier<WheelwrightBenchBlock> bench;
    private static Supplier<BlockItem> benchItem;
    private static Supplier<MenuType<WheelwrightMenu>> menuType;
    private static Supplier<RecipeType<WheelwrightRecipe>> recipeType;
    private static Supplier<WheelwrightRecipe.Serializer> serializer;

    private Wheelwright() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        ModRegistrar registrar = LoaderPlatform.current().registrar(InventoryMod.MOD_ID);
        bench = registrar.register(Registries.BLOCK, BENCH_PATH, () -> new WheelwrightBenchBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .instrument(NoteBlockInstrument.BASS)
                .strength(BENCH_HARDNESS)
                .sound(SoundType.WOOD)
                .ignitedByLava()));
        benchItem = registrar.register(Registries.ITEM, BENCH_PATH, () -> new BlockItem(bench.get(), new Item.Properties()));
        for (WheelKind kind : WheelKind.values()) {
            WHEELS.put(kind, registrar.register(Registries.ITEM, kind.path, () -> new Item(new Item.Properties())));
        }
        menuType = registrar.register(Registries.MENU, BENCH_PATH, () -> LoaderPlatform.current().menuType(WheelwrightMenu::new));
        recipeType = registrar.register(Registries.RECIPE_TYPE, RECIPE_TYPE_ID.getPath(), Wheelwright::newRecipeType);
        serializer = registrar.register(Registries.RECIPE_SERIALIZER, RECIPE_TYPE_ID.getPath(), WheelwrightRecipe.Serializer::new);
    }

    public static WheelwrightBenchBlock bench() {
        return bench.get();
    }

    public static BlockItem benchItem() {
        return benchItem.get();
    }

    public static Item wheel(WheelKind kind) {
        return WHEELS.get(kind).get();
    }

    public static MenuType<WheelwrightMenu> menuType() {
        return menuType.get();
    }

    public static RecipeType<WheelwrightRecipe> recipeType() {
        return recipeType.get();
    }

    public static WheelwrightRecipe.Serializer serializer() {
        return serializer.get();
    }

    /** The bench and the wheels, for the creative tab. */
    public static List<Item> items() {
        List<Item> items = new ArrayList<>(List.of(benchItem()));
        Arrays.stream(WheelKind.values()).map(Wheelwright::wheel).forEach(items::add);
        return items;
    }

    // Forge's RecipeType.simple isn't available to loader-independent code; vanilla's own types are this simple.
    private static RecipeType<WheelwrightRecipe> newRecipeType() {
        return new RecipeType<>() {
            @Override
            public String toString() {
                return RECIPE_TYPE_ID.toString();
            }
        };
    }
}
