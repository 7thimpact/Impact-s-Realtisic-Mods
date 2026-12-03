package com.impact.realisticfood.slab;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Cooking Slab: a half-height block that sears food while lava, fire or a lit campfire is right below it. Its
 * {@code heated} state shows smoke and burns whatever stands on it (without setting it alight); its {@code wear}
 * state shows how worn it is. Using it puts food down, takes food off (empty hand) or repairs it.
 */
// Vanilla's block methods are deprecated for callers (use the state's), not for blocks that override them.
@SuppressWarnings("deprecation")
public final class CookingSlabBlock extends BaseEntityBlock {
    public static final BooleanProperty HEATED = BooleanProperty.create("heated");
    public static final IntegerProperty WEAR = IntegerProperty.create("wear", SlabWear.LIKE_NEW, SlabWear.MOST_WORN);
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
    private static final float SMOKE_CHANCE = 0.3F;
    private static final double SMOKE_HEIGHT = 0.55;

    private final CookingSlabKind kind;

    public CookingSlabBlock(CookingSlabKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(HEATED, false).setValue(WEAR, SlabWear.LIKE_NEW));
    }

    public CookingSlabKind kind() {
        return kind;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HEATED, WEAR);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new CookingSlabBlockEntity(position, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, CookingSlabs.blockEntityType(), CookingSlabBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos position, Player player, InteractionHand hand, BlockHitResult hit) {
        return CookingSlabs.use(level, position, player, hand);
    }

    @Override
    public void stepOn(Level level, BlockPos position, BlockState state, Entity entity) {
        if (state.getValue(HEATED) && entity instanceof LivingEntity living) {
            CookingSlabs.burn(level, living);
        }
        super.stepOn(level, position, state, entity);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos position, RandomSource random) {
        if (!state.getValue(HEATED) || random.nextFloat() > SMOKE_CHANCE) {
            return;
        }
        level.addParticle(ParticleTypes.SMOKE, position.getX() + random.nextDouble(), position.getY() + SMOKE_HEIGHT,
                position.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
    }

    // The food on a broken slab drops with it; the slab itself drops through its loot table, keeping its wear.
    @Override
    public void onRemove(BlockState state, Level level, BlockPos position, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(position) instanceof CookingSlabBlockEntity slab) {
            slab.takeAllFood().forEach(food -> Containers.dropItemStack(level, position.getX(), position.getY(), position.getZ(), food));
        }
        super.onRemove(state, level, position, newState, isMoving);
    }
}
