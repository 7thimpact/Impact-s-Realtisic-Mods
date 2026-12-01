package com.impact.lib.temperature;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.item.ImpactsItems;
import com.impact.lib.lang.LibTranslations;
import com.impact.lib.mixin.CompoundContainerAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.LinkedHashMap;
import java.util.Map;

/** What the loader's events call for container temperatures: opening and closing menus, attaching Thermometers, breaking containers. */
public final class ContainerTemperatureHooks {
    /** Items that attach to containers for exact readings, and read held items' temperatures from the off hand. Vitality's Thermometer is one. */
    public static final TagKey<Item> THERMOMETERS = TagKey.create(Registries.ITEM, ResourceIds.of(ImpactsLib.MOD_ID, "thermometers"));

    /** While a container stays open, its contents catch up this often, so a cold chest's food visibly keeps longer than a warm one's. */
    private static final int OPEN_CATCH_UP_TICKS = 100;

    private ContainerTemperatureHooks() {
    }

    /** Every player tick: the containers behind an open menu catch up every few seconds. */
    public static void onPlayerTick(ServerPlayer player) {
        AbstractContainerMenu menu = player.containerMenu;
        if (menu == player.inventoryMenu || player.tickCount % OPEN_CATCH_UP_TICKS != 0) {
            return;
        }
        ServerLevel level = player.serverLevel();
        ContainerTemperatures temperatures = ContainerTemperatures.of(level);
        blockContainersIn(player, menu).forEach((position, container) -> temperatures.catchUp(level, position, container));
    }

    /** A player opened a menu: the containers behind it catch up, and the player's client learns the temperature. */
    public static void onMenuOpened(ServerPlayer player, AbstractContainerMenu menu) {
        Map<BlockPos, Container> containers = blockContainersIn(player, menu);
        if (containers.isEmpty()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        ContainerTemperatures temperatures = ContainerTemperatures.of(level);
        containers.forEach((position, container) -> temperatures.catchUp(level, position, container));
        Map.Entry<BlockPos, Container> first = containers.entrySet().iterator().next();
        TemperatureReadings.sendScreenReading(player, menu.containerId, level, first.getKey(), first.getValue());
    }

    /** A player closed a menu: what was put in starts counting from now. */
    public static void onMenuClosed(ServerPlayer player, AbstractContainerMenu menu) {
        ServerLevel level = player.serverLevel();
        ContainerTemperatures temperatures = ContainerTemperatures.of(level);
        blockContainersIn(player, menu).forEach((position, container) -> temperatures.catchUp(level, position, container));
    }

    /**
     * A player sneak-right-clicked a block with a Thermometer: attaches it to the container there. Returns true when
     * the click was used (attached, or refused because one is already attached).
     */
    public static boolean tryAttachThermometer(ServerPlayer player, BlockPos position, ItemStack held) {
        if (!held.is(THERMOMETERS) || !player.isShiftKeyDown()) {
            return false;
        }
        ServerLevel level = player.serverLevel();
        BlockEntity blockEntity = level.getBlockEntity(position);
        if (!(blockEntity instanceof Container container)) {
            return false;
        }
        ContainerTemperatures temperatures = ContainerTemperatures.of(level);
        temperatures.catchUp(level, position, container);
        if (!temperatures.attachThermometer(level, position, ResourceIds.itemId(held.getItem()))) {
            player.displayClientMessage(Component.translatable(LibTranslations.THERMOMETER_ALREADY_ATTACHED), true);
            return true;
        }
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        player.displayClientMessage(Component.translatable(LibTranslations.THERMOMETER_ATTACHED), true);
        return true;
    }

    /** A container was broken: its record goes, and an attached Thermometer drops. */
    public static void onBlockBroken(ServerLevel level, BlockPos position) {
        ContainerTemperatures.of(level).forget(position).ifPresent(thermometer -> ImpactsItems.dropAt(level, position, thermometer));
    }

    // The block containers whose slots this menu shows (both halves of a double chest), by position, never the player's own inventory.
    private static Map<BlockPos, Container> blockContainersIn(ServerPlayer player, AbstractContainerMenu menu) {
        Map<BlockPos, Container> containers = new LinkedHashMap<>();
        for (Slot slot : menu.slots) {
            addBlockContainer(player, slot.container, containers);
        }
        return containers;
    }

    private static void addBlockContainer(ServerPlayer player, Container container, Map<BlockPos, Container> containers) {
        if (container instanceof CompoundContainer doubleChest) {
            CompoundContainerAccessor halves = (CompoundContainerAccessor) doubleChest;
            addBlockContainer(player, halves.impactslib$firstHalf(), containers);
            addBlockContainer(player, halves.impactslib$secondHalf(), containers);
            return;
        }
        if (container instanceof BlockEntity blockEntity && blockEntity.getLevel() == player.level()) {
            containers.putIfAbsent(blockEntity.getBlockPos(), container);
        }
    }
}
