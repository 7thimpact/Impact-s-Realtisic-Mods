package com.impact.realisticinventory.lock;

import com.impact.lib.platform.LoaderPlatform;
import com.impact.lib.registry.ModRegistrar;
import com.impact.realisticinventory.InventoryMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** The Keyed Chests, Keys, Locks and the Iron Punch Cutter: their blocks, items, block entity and menu, and who holds which key. */
public final class Locks {
    // A wooden chest's strength; blast-proof chests take obsidian's.
    private static final float WOODEN_HARDNESS = 2.5F;
    private static final float BLAST_PROOF_HARDNESS = 50.0F;
    private static final float BLAST_PROOF_RESISTANCE = 1200.0F;
    private static final float CUTTER_HARDNESS = 3.5F;
    private static final Map<KeyedChestKind, Supplier<KeyedChestBlock>> KEYED_CHESTS = new EnumMap<>(KeyedChestKind.class);
    private static final Map<KeyedChestKind, Supplier<BlockItem>> KEYED_CHEST_ITEMS = new EnumMap<>(KeyedChestKind.class);
    private static Supplier<BlockEntityType<KeyedChestBlockEntity>> keyedChestBlockEntityType;
    private static Supplier<LockPartItem> key;
    private static Supplier<LockPartItem> lock;
    private static Supplier<PunchCutterBlock> punchCutter;
    private static Supplier<BlockItem> punchCutterItem;
    private static Supplier<MenuType<PunchCutterMenu>> punchCutterMenuType;

    private Locks() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        ModRegistrar registrar = LoaderPlatform.current().registrar(InventoryMod.MOD_ID);
        for (KeyedChestKind kind : KeyedChestKind.values()) {
            Supplier<KeyedChestBlock> block = registrar.register(Registries.BLOCK, kind.path, () -> new KeyedChestBlock(kind, keyedChestProperties(kind)));
            KEYED_CHESTS.put(kind, block);
            KEYED_CHEST_ITEMS.put(kind, registrar.register(Registries.ITEM, kind.path, () -> new BlockItem(block.get(), keyedChestItemProperties(kind))));
        }
        keyedChestBlockEntityType = registrar.register(Registries.BLOCK_ENTITY_TYPE, "keyed_chest",
                () -> LoaderPlatform.current().blockEntityType(KeyedChestBlockEntity::new,
                        Arrays.stream(KeyedChestKind.values()).map(Locks::keyedChest).toArray(Block[]::new)));
        key = registrar.register(Registries.ITEM, "key", () -> new LockPartItem(false));
        lock = registrar.register(Registries.ITEM, "lock", () -> new LockPartItem(true));
        punchCutter = registrar.register(Registries.BLOCK, "iron_punch_cutter", () -> new PunchCutterBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(CUTTER_HARDNESS)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops()
                .noOcclusion()));
        punchCutterItem = registrar.register(Registries.ITEM, "iron_punch_cutter", () -> new BlockItem(punchCutter.get(), new Item.Properties()));
        punchCutterMenuType = registrar.register(Registries.MENU, "iron_punch_cutter",
                () -> LoaderPlatform.current().menuType(PunchCutterMenu::new));
    }

    private static BlockBehaviour.Properties keyedChestProperties(KeyedChestKind kind) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
        return switch (kind) {
            case WOODEN -> properties.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(WOODEN_HARDNESS).sound(SoundType.WOOD)
                    .ignitedByLava();
            case NETHERITE -> properties.mapColor(MapColor.COLOR_BLACK).strength(BLAST_PROOF_HARDNESS, BLAST_PROOF_RESISTANCE)
                    .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
            case OBSIDIAN -> properties.mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(BLAST_PROOF_HARDNESS, BLAST_PROOF_RESISTANCE).requiresCorrectToolForDrops();
        };
    }

    private static Item.Properties keyedChestItemProperties(KeyedChestKind kind) {
        Item.Properties properties = new Item.Properties();
        return kind.isFireproof ? properties.fireResistant() : properties;
    }

    public static KeyedChestBlock keyedChest(KeyedChestKind kind) {
        return KEYED_CHESTS.get(kind).get();
    }

    public static BlockItem keyedChestItem(KeyedChestKind kind) {
        return KEYED_CHEST_ITEMS.get(kind).get();
    }

    public static BlockEntityType<KeyedChestBlockEntity> keyedChestBlockEntityType() {
        return keyedChestBlockEntityType.get();
    }

    public static LockPartItem key() {
        return key.get();
    }

    public static LockPartItem lock() {
        return lock.get();
    }

    public static PunchCutterBlock punchCutter() {
        return punchCutter.get();
    }

    public static MenuType<PunchCutterMenu> punchCutterMenuType() {
        return punchCutterMenuType.get();
    }

    /** Every block and item here, for the creative tab. */
    public static List<Item> items() {
        List<Item> items = new ArrayList<>(Arrays.stream(KeyedChestKind.values()).<Item>map(Locks::keyedChestItem).toList());
        items.add(punchCutterItem.get());
        items.add(key());
        items.add(lock());
        return items;
    }

    public static List<Block> blocks() {
        List<Block> blocks = new ArrayList<>(Arrays.stream(KeyedChestKind.values()).<Block>map(Locks::keyedChest).toList());
        blocks.add(punchCutter());
        return blocks;
    }

    public static boolean isLock(ItemStack stack) {
        return stack.is(lock());
    }

    /** Whether this stack is a Key cut to open this chest's lock. */
    public static boolean isMatchingKey(ItemStack stack, KeyedChestBlockEntity chest) {
        return stack.is(key()) && chest.lock().flatMap(lockCuts -> KeyCuts.of(stack).map(lockCuts::matches)).orElse(false);
    }

    /** Whether the player holds the matching Key in either hand. */
    public static boolean holdsMatchingKey(Player player, KeyedChestBlockEntity chest) {
        return isMatchingKey(player.getMainHandItem(), chest) || isMatchingKey(player.getOffhandItem(), chest);
    }
}
