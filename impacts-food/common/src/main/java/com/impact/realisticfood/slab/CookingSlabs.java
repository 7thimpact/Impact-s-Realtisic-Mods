package com.impact.realisticfood.slab;

import com.impact.lib.item.ImpactsItems;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.lib.registry.ModRegistrar;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.advancement.FoodAchievements;
import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.debug.FoodLogCategories;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.registry.FoodItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The Cooking Slabs: their blocks, items and block entity, using one (putting food down, taking it off, repairing),
 * burning whatever stands on a hot one, and the explosion of one that wears out. The explosion never breaks blocks,
 * hurts whoever is close, and turns the food on the slab into Burnt Scraps.
 */
public final class CookingSlabs {
    private static final ImpactsLog LOG = ImpactsLog.of(FoodMod.MOD_ID);
    // As strong as the blocks they're made of: smooth stone, and a block of iron.
    private static final float STONE_HARDNESS = 2.0F;
    private static final float IRON_HARDNESS = 5.0F;
    private static final float BLAST_RESISTANCE = 6.0F;
    private static final double CENTER = 0.5;
    private static final Map<CookingSlabKind, Supplier<CookingSlabBlock>> BLOCKS = new EnumMap<>(CookingSlabKind.class);
    private static final Map<CookingSlabKind, Supplier<CookingSlabItem>> ITEMS = new EnumMap<>(CookingSlabKind.class);
    private static Supplier<BlockEntityType<CookingSlabBlockEntity>> blockEntityType;

    private CookingSlabs() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        ModRegistrar registrar = LoaderPlatform.current().registrar(FoodMod.MOD_ID);
        for (CookingSlabKind kind : CookingSlabKind.values()) {
            Supplier<CookingSlabBlock> block = registrar.register(Registries.BLOCK, kind.path, () -> new CookingSlabBlock(kind, propertiesOf(kind)));
            BLOCKS.put(kind, block);
            ITEMS.put(kind, registrar.register(Registries.ITEM, kind.path, () -> new CookingSlabItem(block.get())));
        }
        blockEntityType = registrar.register(Registries.BLOCK_ENTITY_TYPE, "cooking_slab",
                () -> LoaderPlatform.current().blockEntityType(CookingSlabBlockEntity::new, blocks().toArray(Block[]::new)));
        SearingRecipes.register();
    }

    public static CookingSlabBlock block(CookingSlabKind kind) {
        return BLOCKS.get(kind).get();
    }

    public static CookingSlabItem item(CookingSlabKind kind) {
        return ITEMS.get(kind).get();
    }

    public static List<Block> blocks() {
        return Arrays.stream(CookingSlabKind.values()).<Block>map(CookingSlabs::block).toList();
    }

    public static List<Item> items() {
        return Arrays.stream(CookingSlabKind.values()).<Item>map(CookingSlabs::item).toList();
    }

    public static BlockEntityType<CookingSlabBlockEntity> blockEntityType() {
        return blockEntityType.get();
    }

    /**
     * Repairs a worn slab with its repair item, takes food off with an empty hand (one piece, or everything while
     * sneaking), or puts down food the slab can cook.
     */
    public static InteractionResult use(Level level, BlockPos position, Player player, InteractionHand hand) {
        if (!FoodFeature.COOKING_SLABS.isOn() || !(level.getBlockEntity(position) instanceof CookingSlabBlockEntity slab)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.is(slab.kind().repairItem()) && slab.wear() > 0) {
            return repair(level, position, player, held, slab);
        }
        if (held.isEmpty()) {
            return takeFood(level, position, player, slab);
        }
        if (SearingRecipes.find(level, held).isEmpty()) {
            return InteractionResult.PASS;
        }
        return placeFood(level, position, player, held, slab);
    }

    private static InteractionResult repair(Level level, BlockPos position, Player player, ItemStack held, CookingSlabBlockEntity slab) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        slab.repair(slab.kind().repairPerItem());
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        level.playSound(null, position, slab.kind().isIron() ? SoundEvents.ANVIL_USE : SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        LOG.debug(FoodLogCategories.COOKING_SLABS, "repaired", "pos", position, "durability", slab.durabilityLeft());
        return InteractionResult.CONSUME;
    }

    private static InteractionResult takeFood(Level level, BlockPos position, Player player, CookingSlabBlockEntity slab) {
        if (slab.food().stream().allMatch(ItemStack::isEmpty)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        List<ItemStack> taken = player.isShiftKeyDown() ? slab.takeAllFood() : List.of(slab.takeFood());
        taken.forEach(food -> ImpactsItems.giveOrDrop(player, food));
        level.playSound(null, position, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 1.0F);
        LOG.debug(FoodLogCategories.COOKING_SLABS, "food taken", "pos", position, "count", taken.size(), "all", player.isShiftKeyDown());
        return InteractionResult.CONSUME;
    }

    private static InteractionResult placeFood(Level level, BlockPos position, Player player, ItemStack held, CookingSlabBlockEntity slab) {
        if (slab.food().stream().noneMatch(ItemStack::isEmpty)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack placed = player.getAbilities().instabuild ? held.copy() : held;
        slab.placeFood(placed);
        level.playSound(null, position, SoundEvents.GENERIC_BURN, SoundSource.BLOCKS, 0.5F, 1.5F);
        return InteractionResult.CONSUME;
    }

    /** A hot slab burns whatever stands on it, without setting it alight. */
    public static void burn(Level level, LivingEntity standing) {
        if (level.isClientSide || standing.fireImmune()) {
            return;
        }
        standing.hurt(level.damageSources().inFire(), FoodServerConfig.get().cookingSlabs.contactDamage.get().floatValue());
    }

    /** A worn-out slab blows up: the slab is gone, its food is Burnt Scraps, and nearby players are hurt. */
    public static void explode(ServerLevel level, BlockPos position, CookingSlabBlockEntity slab) {
        CookingSlabKind kind = slab.kind();
        int foodCount = slab.takeAllFood().stream().mapToInt(ItemStack::getCount).sum();
        level.removeBlock(position, false);
        float power = FoodServerConfig.get().cookingSlabs.explosionPower.get().floatValue();
        Explosion explosion = level.explode(null, position.getX() + CENTER, position.getY() + CENTER, position.getZ() + CENTER, power,
                Level.ExplosionInteraction.NONE);
        List<ServerPlayer> caught = explosion.getHitPlayers().keySet().stream()
                .filter(ServerPlayer.class::isInstance).map(ServerPlayer.class::cast).toList();
        caught.forEach(player -> FoodAchievements.onCaughtInSlabExplosion(player, kind.isIron()));
        ItemStack burntScraps = new ItemStack(FoodItems.fixedFood(FixedFood.BURNT_FOOD), foodCount);
        if (foodCount > 0) {
            FoodAchievements.onFoodMadeNear(level, position, burntScraps);
            Containers.dropItemStack(level, position.getX(), position.getY(), position.getZ(), burntScraps);
        }
        LOG.debug(FoodLogCategories.COOKING_SLABS, "exploded", "pos", position, "kind", kind.path, "burntFood", foodCount,
                "caught", caught.stream().map(player -> player.getGameProfile().getName()).toList());
    }

    private static BlockBehaviour.Properties propertiesOf(CookingSlabKind kind) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().requiresCorrectToolForDrops().noOcclusion();
        if (kind.isIron()) {
            return properties.mapColor(MapColor.METAL).strength(IRON_HARDNESS, BLAST_RESISTANCE).sound(SoundType.METAL);
        }
        return properties.mapColor(MapColor.STONE).strength(STONE_HARDNESS, BLAST_RESISTANCE).sound(SoundType.STONE);
    }
}
