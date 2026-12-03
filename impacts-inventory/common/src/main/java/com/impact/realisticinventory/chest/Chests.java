package com.impact.realisticinventory.chest;

import com.impact.lib.platform.LoaderPlatform;
import com.impact.lib.registry.ModRegistrar;
import com.impact.realisticinventory.InventoryMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * The plain material chests (Stone, Iron, Obsidian and Netherite: 27 slots each, joining into double chests like
 * vanilla's), and the Leather-Lined Chest and Barrel (54 slots each, for food and drink only, {@link LinedStorage}).
 * The wooden chest is vanilla's own. Each material chest is made first and then keyed ({@code lock.KeyedChestKind}).
 */
public final class Chests {
    public static final List<ChestMaterial> PLAIN_MATERIALS = List.of(ChestMaterial.STONE, ChestMaterial.IRON, ChestMaterial.OBSIDIAN, ChestMaterial.NETHERITE);
    public static final String LINED_CHEST_PATH = "leather_lined_chest";
    public static final String LINED_BARREL_PATH = "leather_lined_barrel";
    public static final String LINED_TEXTURE_NAME = "leather_lined";
    private static final String MATERIAL_CHEST_ENTITY_PATH = "material_chest";
    private static final String LINED_MENU_PATH = "leather_lined_storage";
    private static final Map<ChestMaterial, Supplier<MaterialChestBlock>> PLAIN_CHESTS = new EnumMap<>(ChestMaterial.class);
    private static final Map<ChestMaterial, Supplier<BlockItem>> PLAIN_CHEST_ITEMS = new EnumMap<>(ChestMaterial.class);
    private static volatile BiFunction<Block, Item.Properties, BlockItem> chestItemFactory = BlockItem::new;
    private static Supplier<BlockEntityType<MaterialChestBlockEntity>> materialChestBlockEntityType;
    private static Supplier<LinedChestBlock> linedChest;
    private static Supplier<BlockItem> linedChestItem;
    private static Supplier<BlockEntityType<LinedChestBlockEntity>> linedChestBlockEntityType;
    private static Supplier<LinedBarrelBlock> linedBarrel;
    private static Supplier<BlockItem> linedBarrelItem;
    private static Supplier<BlockEntityType<LinedBarrelBlockEntity>> linedBarrelBlockEntityType;
    private static Supplier<MenuType<ChestMenu>> linedMenuType;

    private Chests() {
    }

    /**
     * The loader's chest item, which draws the chest model in hands and slots (Forge's item renderer hook). Set before
     * the registries fill; plain block items otherwise.
     */
    public static void useChestItemFactory(BiFunction<Block, Item.Properties, BlockItem> factory) {
        chestItemFactory = factory;
    }

    /** Called once, during mod construction. */
    public static void register() {
        ModRegistrar registrar = LoaderPlatform.current().registrar(InventoryMod.MOD_ID);
        for (ChestMaterial material : PLAIN_MATERIALS) {
            String path = material.path + "_chest";
            Supplier<MaterialChestBlock> block = registrar.register(Registries.BLOCK, path,
                    () -> new MaterialChestBlock(material, material.path, true, material.blockProperties(), Chests::materialChestBlockEntityType));
            PLAIN_CHESTS.put(material, block);
            PLAIN_CHEST_ITEMS.put(material, registrar.register(Registries.ITEM, path, () -> chestItem(block.get(), material)));
        }
        materialChestBlockEntityType = registrar.register(Registries.BLOCK_ENTITY_TYPE, MATERIAL_CHEST_ENTITY_PATH,
                () -> LoaderPlatform.current().blockEntityType((position, state) -> new MaterialChestBlockEntity(materialChestBlockEntityType(), position, state),
                        PLAIN_MATERIALS.stream().map(Chests::plainChest).toArray(Block[]::new)));
        linedChest = registrar.register(Registries.BLOCK, LINED_CHEST_PATH, () -> new LinedChestBlock(ChestMaterial.WOOD.blockProperties()));
        linedChestItem = registrar.register(Registries.ITEM, LINED_CHEST_PATH, () -> chestItem(linedChest.get(), ChestMaterial.WOOD));
        linedChestBlockEntityType = registrar.register(Registries.BLOCK_ENTITY_TYPE, LINED_CHEST_PATH,
                () -> LoaderPlatform.current().blockEntityType(LinedChestBlockEntity::new, linedChest.get()));
        linedBarrel = registrar.register(Registries.BLOCK, LINED_BARREL_PATH, () -> new LinedBarrelBlock(ChestMaterial.WOOD.blockProperties()));
        linedBarrelItem = registrar.register(Registries.ITEM, LINED_BARREL_PATH, () -> new BlockItem(linedBarrel.get(), new Item.Properties()));
        linedBarrelBlockEntityType = registrar.register(Registries.BLOCK_ENTITY_TYPE, LINED_BARREL_PATH,
                () -> LoaderPlatform.current().blockEntityType(LinedBarrelBlockEntity::new, linedBarrel.get()));
        linedMenuType = registrar.register(Registries.MENU, LINED_MENU_PATH,
                () -> LoaderPlatform.current().menuType((containerId, playerInventory) -> LinedStorage.clientMenu(containerId, playerInventory)));
    }

    /** A chest's item: fire and lava proof for netherite. */
    public static BlockItem chestItem(Block block, ChestMaterial material) {
        Item.Properties properties = new Item.Properties();
        return chestItemFactory.apply(block, material.isFireproof ? properties.fireResistant() : properties);
    }

    public static MaterialChestBlock plainChest(ChestMaterial material) {
        return PLAIN_CHESTS.get(material).get();
    }

    public static BlockItem plainChestItem(ChestMaterial material) {
        return PLAIN_CHEST_ITEMS.get(material).get();
    }

    public static BlockEntityType<MaterialChestBlockEntity> materialChestBlockEntityType() {
        return materialChestBlockEntityType.get();
    }

    public static LinedChestBlock linedChest() {
        return linedChest.get();
    }

    public static LinedBarrelBlock linedBarrel() {
        return linedBarrel.get();
    }

    public static BlockEntityType<LinedChestBlockEntity> linedChestBlockEntityType() {
        return linedChestBlockEntityType.get();
    }

    public static BlockEntityType<LinedBarrelBlockEntity> linedBarrelBlockEntityType() {
        return linedBarrelBlockEntityType.get();
    }

    public static MenuType<ChestMenu> linedMenuType() {
        return linedMenuType.get();
    }

    /** Every block here, for loot tables and tags. */
    public static List<Block> blocks() {
        List<Block> blocks = new ArrayList<>(PLAIN_MATERIALS.stream().<Block>map(Chests::plainChest).toList());
        blocks.add(linedChest());
        blocks.add(linedBarrel());
        return blocks;
    }

    /** The items, for the creative tab. */
    public static List<Item> items() {
        List<Item> items = new ArrayList<>(PLAIN_MATERIALS.stream().<Item>map(Chests::plainChestItem).toList());
        items.add(linedChestItem.get());
        items.add(linedBarrelItem.get());
        return items;
    }
}
