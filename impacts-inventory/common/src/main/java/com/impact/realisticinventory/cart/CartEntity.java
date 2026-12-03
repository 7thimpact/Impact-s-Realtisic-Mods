package com.impact.realisticinventory.cart;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.lang.InventoryTranslations;
import com.impact.realisticinventory.wheelwright.Wheelwright;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A wheelbarrow or wagon: a placed cart with its own inventory. It's built in place: its body is placed, then its wheels
 * are fitted one by one (right-click with the wheel); until then it holds items but can't be moved. Right-click takes hold
 * of a finished cart (or lets go); sneak-right-click opens it; a few hits break it, dropping what's inside, as its item
 * when finished, or as its body and the wheels already fitted. A wheelbarrow rides in front of the player who holds it,
 * turning smoothly after them; the Wagon trails behind them, or behind the saddled mob they ride, on its tongue, so it can
 * be turned to and let go. The wheels turn with the distance rolled. Whoever moves a cart slows
 * with the weight inside ({@link CartSlowness}). The first few stacks inside are synced to clients, so the tray shows them.
 * The Wagon also carries up to eight blocks on its deck ({@link WagonDeck}, {@link DeckLoading}); they and whatever is
 * stored in them count toward its load, and the clients get each block's state so they can draw it.
 */
public final class CartEntity extends Entity {
    public static final int SHOWN_STACKS = 4;
    private static final String DECK_KEY = "Deck";
    private static final int NO_PULLER = -1;
    private static final int SLOWNESS_REFRESH_TICKS = 20;
    private static final int HIT_MEMORY_TICKS = 40;
    private static final double FOLLOW_SHARE = 0.6;
    private static final double GRAVITY = 0.04;
    private static final double FRICTION = 0.5;
    private static final double MENU_REACH_SQUARED = 64.0;
    private static final float WHEELBARROW_TURN_DEGREES_PER_TICK = 18.0F;
    private static final float WAGON_TURN_DEGREES_PER_TICK = 10.0F;
    private static final double PIXELS_PER_BLOCK = 16.0;
    private static final double MINIMUM_ROPE_LENGTH = 0.01;
    private static final String WHEELS_KEY = "Wheels";
    private static final EntityDataAccessor<Integer> PULLER = SynchedEntityData.defineId(CartEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WHEELS = SynchedEntityData.defineId(CartEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<CompoundTag> SHOWN_DECK = SynchedEntityData.defineId(CartEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private static final List<EntityDataAccessor<ItemStack>> SHOWN = List.of(
            SynchedEntityData.defineId(CartEntity.class, EntityDataSerializers.ITEM_STACK),
            SynchedEntityData.defineId(CartEntity.class, EntityDataSerializers.ITEM_STACK),
            SynchedEntityData.defineId(CartEntity.class, EntityDataSerializers.ITEM_STACK),
            SynchedEntityData.defineId(CartEntity.class, EntityDataSerializers.ITEM_STACK));
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);

    private final CartKind kind;
    private int hitsTaken;
    private int lastHitTick;
    private Optional<Entity> slowedMover = Optional.empty();
    private boolean isLoadChanged;
    private float wheelTurnRadians;
    private float previousWheelTurnRadians;
    private final WagonDeck deck = new WagonDeck();
    private final SimpleContainer contents = new SimpleContainer(CartKind.MAXIMUM_SLOTS) {
        @Override
        public boolean stillValid(Player player) {
            return isAlive() && player.distanceToSqr(CartEntity.this) <= MENU_REACH_SQUARED;
        }
    };

    public CartEntity(EntityType<? extends CartEntity> type, Level level) {
        super(type, level);
        this.kind = Carts.kindOf(type);
        contents.addListener(changed -> {
            updateShownStacks();
            isLoadChanged = true;
        });
    }

    public CartKind kind() {
        return kind;
    }

    public Container contents() {
        return contents;
    }

    public int wheelsFitted() {
        return Math.min(kind.wheelCount, entityData.get(WHEELS));
    }

    public void setWheelsFitted(int wheels) {
        entityData.set(WHEELS, Math.max(0, Math.min(kind.wheelCount, wheels)));
    }

    /** All its wheels are on: it can be taken hold of and moved. */
    public boolean isFinished() {
        return wheelsFitted() >= kind.wheelCount;
    }

    /** Client: how far the wheels have turned, in radians, between the last two ticks. */
    public float wheelTurnRadians(float partialTick) {
        return previousWheelTurnRadians + (wheelTurnRadians - previousWheelTurnRadians) * partialTick;
    }

    /** The blocks on the Wagon's deck. On a client they carry no block entity data, only what's needed to draw them. */
    public WagonDeck deck() {
        return deck;
    }

    public void putOnDeck(int spot, DeckBlock block) {
        deck.put(spot, block);
        onDeckChanged();
    }

    public Optional<DeckBlock> takeFromDeck(int spot) {
        Optional<DeckBlock> taken = deck.take(spot);
        onDeckChanged();
        return taken;
    }

    /** Everything this cart carries: its slots, and the blocks on its deck with what's stored in them. */
    public double load() {
        return CartSlowness.loadOf(contents) + deck.weight();
    }

    private void onDeckChanged() {
        isLoadChanged = true;
        CompoundTag shown = new CompoundTag();
        shown.put(DECK_KEY, deck.saveForClients());
        entityData.set(SHOWN_DECK, shown);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> changed) {
        super.onSyncedDataUpdated(changed);
        if (changed.equals(SHOWN_DECK) && level().isClientSide) {
            deck.load(entityData.get(SHOWN_DECK).getList(DECK_KEY, Tag.TAG_COMPOUND), level().holderLookup(Registries.BLOCK));
        }
    }

    /** The stacks the tray shows, first filled slots first. */
    public List<ItemStack> shownStacks() {
        return SHOWN.stream().map(entityData::get).filter(stack -> !stack.isEmpty()).toList();
    }

    public Optional<Entity> puller() {
        int pullerId = entityData.get(PULLER);
        return pullerId == NO_PULLER ? Optional.empty() : Optional.ofNullable(level().getEntity(pullerId));
    }

    public void setPuller(Optional<Entity> puller) {
        slowedMover.ifPresent(CartSlowness::clear);
        slowedMover = Optional.empty();
        entityData.set(PULLER, puller.map(Entity::getId).orElse(NO_PULLER));
        LOG.debug(InventoryLogCategories.CARTS, puller.isPresent() ? "cart taken hold of" : "cart let go", "cart", kind.path,
                "by", puller.map(entity -> entity.getName().getString()).orElse("nobody"));
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(PULLER, NO_PULLER);
        entityData.define(WHEELS, Integer.MAX_VALUE);
        entityData.define(SHOWN_DECK, new CompoundTag());
        SHOWN.forEach(accessor -> entityData.define(accessor, ItemStack.EMPTY));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            turnWheels();
        }
        Optional<Entity> puller = puller();
        if (puller.isPresent() && isTooFarFrom(puller.get())) {
            if (!level().isClientSide) {
                setPuller(Optional.empty());
            }
            puller = Optional.empty();
        }
        if (puller.isPresent()) {
            follow(puller.get());
            return;
        }
        setDeltaMovement(getDeltaMovement().add(0.0, -GRAVITY, 0.0));
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().multiply(FRICTION, 1.0, FRICTION));
    }

    // A wheelbarrow rides at its reach in front of its pusher, turning after them a little each tick; the Wagon trails
    // behind on its tongue, facing whoever pulls it. Either way it slows them with its load.
    private void follow(Entity puller) {
        boolean isHorsePulling = !(puller instanceof Player);
        Vec3 target = kind.isPulled ? trailingSpot(puller, -kind.offset(isHorsePulling)) : pushedSpot(puller);
        Vec3 next = position().add(target.subtract(position()).scale(FOLLOW_SHARE));
        setPos(next.x, target.y, next.z);
        setDeltaMovement(Vec3.ZERO);
        boolean isSlownessDue = slowedMover.isEmpty() || isLoadChanged || tickCount % SLOWNESS_REFRESH_TICKS == 0;
        if (isSlownessDue && !level().isClientSide) {
            CartSlowness.apply(puller, CartSlowness.shareFor(kind, load(), puller));
            slowedMover = Optional.of(puller);
            isLoadChanged = false;
        }
    }

    private Vec3 pushedSpot(Entity pusher) {
        setYRot(Mth.approachDegrees(getYRot(), pusher.getYRot(), WHEELBARROW_TURN_DEGREES_PER_TICK));
        Vec3 facing = Vec3.directionFromRotation(0.0F, getYRot());
        return pusher.position().add(facing.scale(kind.offset(false)));
    }

    // On a rope's length from the puller, on the side the cart already is: it follows their path rather than their gaze.
    private Vec3 trailingSpot(Entity puller, double gap) {
        Vec3 fromPuller = position().subtract(puller.position()).multiply(1.0, 0.0, 1.0);
        if (fromPuller.length() < MINIMUM_ROPE_LENGTH) {
            fromPuller = Vec3.directionFromRotation(0.0F, puller.getYRot()).scale(-1.0);
        }
        Vec3 towardPuller = fromPuller.normalize().scale(-1.0);
        float facingYaw = (float) (Mth.atan2(towardPuller.z, towardPuller.x) * Mth.RAD_TO_DEG) - 90.0F;
        setYRot(Mth.approachDegrees(getYRot(), facingYaw, WAGON_TURN_DEGREES_PER_TICK));
        return puller.position().add(fromPuller.normalize().scale(gap));
    }

    // The wheels roll with the distance moved along the cart's facing: forward turns them one way, backing up the other.
    private void turnWheels() {
        previousWheelTurnRadians = wheelTurnRadians;
        Vec3 moved = new Vec3(getX() - xo, 0.0, getZ() - zo);
        double along = moved.dot(Vec3.directionFromRotation(0.0F, getYRot()));
        wheelTurnRadians += (float) (along * PIXELS_PER_BLOCK / kind.wheelRadiusPixels);
    }

    /** A cart being moved places itself on clients; the server's position updates would only drag it back a step. */
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean isTeleport) {
        if (puller().isEmpty()) {
            super.lerpTo(x, y, z, yaw, pitch, steps, isTeleport);
        }
    }

    private boolean isTooFarFrom(Entity puller) {
        double letGo = InventoryServerConfig.get().carts.letGoDistance.get();
        return !puller.isAlive() || puller.level() != level() || puller.distanceToSqr(this) > letGo * letGo;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!isFinished() && player.getItemInHand(hand).is(Wheelwright.wheel(kind.wheel))) {
            return fitWheel(player, player.getItemInHand(hand));
        }
        boolean isLoadingDeck = kind.hasDeck() && isFinished() && hand == InteractionHand.MAIN_HAND && !player.isSecondaryUseActive()
                && InventoryServerConfig.get().carts.isDeckOn.get();
        if (isLoadingDeck && DeckLoading.load(this, player)) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!player.isSecondaryUseActive()) {
            return isFinished() ? toggleHold(player) : sayWheelsMissing(player);
        }
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        int rows = kind.rows();
        player.openMenu(new SimpleMenuProvider((containerId, playerInventory, opener) ->
                new ChestMenu(menuTypeFor(rows), containerId, playerInventory, contents, rows), getDisplayName()));
        return InteractionResult.CONSUME;
    }

    private InteractionResult fitWheel(Player player, ItemStack wheel) {
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        setWheelsFitted(wheelsFitted() + 1);
        if (!player.getAbilities().instabuild) {
            wheel.shrink(1);
        }
        playSound(SoundEvents.WOOD_PLACE, 1.0F, 1.0F);
        LOG.debug(InventoryLogCategories.CARTS, "wheel fitted", "cart", kind.path, "wheels", wheelsFitted(), "of", kind.wheelCount,
                "by", player.getScoreboardName());
        return InteractionResult.CONSUME;
    }

    private InteractionResult sayWheelsMissing(Player player) {
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        Component wheel = Component.translatable(kind.wheel.descriptionId());
        player.displayClientMessage(Component.translatable(InventoryTranslations.CART_NEEDS_WHEELS, kind.wheelCount - wheelsFitted(), wheel), true);
        return InteractionResult.CONSUME;
    }

    // A rider on a saddled mob hitches the Wagon to it; anyone else takes hold of the cart themselves.
    private InteractionResult toggleHold(Player player) {
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (puller().isPresent()) {
            setPuller(Optional.empty());
            return InteractionResult.CONSUME;
        }
        Entity mount = player.getVehicle();
        boolean hitchesToMount = kind.isPulled && mount instanceof Saddleable saddleable && saddleable.isSaddled();
        setPuller(Optional.of(hitchesToMount ? mount : player));
        return InteractionResult.CONSUME;
    }

    /**
     * Hits break it: a few within a couple of seconds (one in creative). Hitting the Wagon without sneaking takes a block
     * off its deck first, while it carries any.
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || !(source.getEntity() instanceof Player player)) {
            return false;
        }
        boolean isUnloadingDeck = kind.hasDeck() && !player.isShiftKeyDown() && !deck.isEmpty();
        if (isUnloadingDeck) {
            return DeckLoading.takeOff(this, player);
        }
        boolean isNewRound = tickCount - lastHitTick > HIT_MEMORY_TICKS;
        hitsTaken = isNewRound ? 1 : hitsTaken + 1;
        lastHitTick = tickCount;
        int hitsToBreak = InventoryServerConfig.get().carts.hitsToBreak.get();
        playSound(SoundEvents.WOOD_HIT, 1.0F, 1.0F);
        if (hitsTaken < hitsToBreak && !player.getAbilities().instabuild) {
            LOG.debug(InventoryLogCategories.CARTS, "cart hit", "cart", kind.path, "hits", hitsTaken, "of", hitsToBreak);
            return true;
        }
        breakApart(player);
        return true;
    }

    // A finished cart comes back as its item; an unfinished one as its body and the wheels already on it.
    private void breakApart(Player player) {
        if (!player.getAbilities().instabuild) {
            dropCartItems();
        }
        for (int slot = 0; slot < contents.getContainerSize(); slot++) {
            ItemStack stack = contents.removeItemNoUpdate(slot);
            if (!stack.isEmpty()) {
                spawnAtLocation(stack);
            }
        }
        deck.takeAll().forEach(block -> spawnAtLocation(block.asItem()));
        LOG.debug(InventoryLogCategories.CARTS, "cart broken", "cart", kind.path, "wheels", wheelsFitted(), "by", player.getScoreboardName());
        discard();
    }

    private void dropCartItems() {
        if (isFinished()) {
            spawnAtLocation(new ItemStack(Carts.item(kind)));
            return;
        }
        spawnAtLocation(new ItemStack(Carts.body(kind)));
        if (wheelsFitted() > 0) {
            spawnAtLocation(new ItemStack(Wheelwright.wheel(kind.wheel), wheelsFitted()));
        }
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public void remove(RemovalReason reason) {
        slowedMover.ifPresent(CartSlowness::clear);
        slowedMover = Optional.empty();
        super.remove(reason);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable(Carts.item(kind).getDescriptionId());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        NonNullList<ItemStack> saved = NonNullList.withSize(CartKind.MAXIMUM_SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, saved);
        for (int slot = 0; slot < saved.size(); slot++) {
            contents.setItem(slot, saved.get(slot));
        }
        deck.load(tag.getList(DECK_KEY, Tag.TAG_COMPOUND), level().holderLookup(Registries.BLOCK));
        onDeckChanged();
        // Carts saved before they were built in place have every wheel.
        setWheelsFitted(tag.contains(WHEELS_KEY, Tag.TAG_INT) ? tag.getInt(WHEELS_KEY) : kind.wheelCount);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        NonNullList<ItemStack> saved = NonNullList.withSize(CartKind.MAXIMUM_SLOTS, ItemStack.EMPTY);
        for (int slot = 0; slot < saved.size(); slot++) {
            saved.set(slot, contents.getItem(slot));
        }
        ContainerHelper.saveAllItems(tag, saved);
        if (!deck.isEmpty()) {
            tag.put(DECK_KEY, deck.save());
        }
        tag.putInt(WHEELS_KEY, wheelsFitted());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }

    private void updateShownStacks() {
        if (level().isClientSide) {
            return;
        }
        List<ItemStack> filled = new ArrayList<>();
        for (int slot = 0; slot < contents.getContainerSize() && filled.size() < SHOWN_STACKS; slot++) {
            if (!contents.getItem(slot).isEmpty()) {
                filled.add(contents.getItem(slot).copyWithCount(1));
            }
        }
        for (int shown = 0; shown < SHOWN_STACKS; shown++) {
            entityData.set(SHOWN.get(shown), shown < filled.size() ? filled.get(shown) : ItemStack.EMPTY);
        }
    }

    private static MenuType<ChestMenu> menuTypeFor(int rows) {
        return switch (rows) {
            case 1 -> MenuType.GENERIC_9x1;
            case 2 -> MenuType.GENERIC_9x2;
            case 3 -> MenuType.GENERIC_9x3;
            case 4 -> MenuType.GENERIC_9x4;
            case 5 -> MenuType.GENERIC_9x5;
            default -> MenuType.GENERIC_9x6;
        };
    }
}
