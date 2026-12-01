package com.impact.lib.temperature;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.config.LibServerConfig;
import com.impact.lib.debug.LibLogCategories;
import com.impact.lib.log.ImpactsLog;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Temperatures of containers (chests, barrels, placed packs, other mods' storage): the air where the container stands,
 * never warmer than its coldest coolant (ice, snow, ice cubes). Containers don't tick: when one is opened or closed, its
 * contents catch up with the time that passed since (their temperatures, and every {@link ContainerTimeListener}).
 * A Thermometer attached to a container (sneak-right-click with an item in {@code #impactslib:thermometers}) gives
 * exact readings. Saved per level, by position, so vanilla's containers need nothing added.
 */
public final class ContainerTemperatures extends SavedData {
    private static final String DATA_NAME = ImpactsLib.MOD_ID + "_container_temperatures";
    private static final String ENTRIES_KEY = "containers";
    private static final String POSITION_KEY = "position";
    private static final String LAST_UPDATE_KEY = "lastUpdate";
    private static final String THERMOMETER_KEY = "thermometer";
    private static final ImpactsLog LOG = ImpactsLog.of(ImpactsLib.MOD_ID);
    private static final List<ContainerTimeListener> LISTENERS = new CopyOnWriteArrayList<>();

    private final Map<BlockPos, Entry> entries = new HashMap<>();

    private ContainerTemperatures() {
    }

    /** One container's record: when its contents last caught up, and the Thermometer attached to it, if any. */
    private record Entry(long lastUpdate, Optional<ResourceLocation> thermometer) {
    }

    /** Adds a listener for the time passing in containers. Called during mod construction. */
    public static void addTimeListener(ContainerTimeListener listener) {
        LISTENERS.add(listener);
    }

    public static ContainerTemperatures of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(ContainerTemperatures::load, ContainerTemperatures::new, DATA_NAME);
    }

    /** The container's temperature now: the air at its spot, or its coldest coolant if that's colder. */
    public static double temperatureOf(ServerLevel level, BlockPos position, Container container) {
        double air = Surroundings.airAt(level, position);
        return Math.min(air, Coolants.coldestIn(container).orElse(air));
    }

    /** Catches the container's contents up with the time that passed since they were last looked at. */
    public void catchUp(ServerLevel level, BlockPos position, Container container) {
        catchUpTo(level, position, container, level.getGameTime());
    }

    /** {@link #catchUp} as of a given game time (GameTests use a later time to skip ahead). */
    public void catchUpTo(ServerLevel level, BlockPos position, Container container, long now) {
        Entry entry = entries.get(position);
        if (entry == null) {
            entries.put(position.immutable(), new Entry(now, Optional.empty()));
            setDirty();
            return;
        }
        long elapsed = now - entry.lastUpdate();
        if (elapsed <= 0) {
            return;
        }
        double air = Surroundings.airAt(level, position);
        double containerTemperature = temperatureOf(level, position, container);
        exchangeContents(container, containerTemperature, air, elapsed, now);
        LISTENERS.forEach(listener -> listener.onTimePassed(level, position, container, elapsed, containerTemperature, air));
        entries.put(position.immutable(), new Entry(now, entry.thermometer()));
        setDirty();
        container.setChanged();
        if (ImpactsLog.enabled(ImpactsLib.MOD_ID, LibLogCategories.TEMPERATURE)) {
            LOG.debug(LibLogCategories.TEMPERATURE, "container caught up", "position", position.toShortString(), "ticks", elapsed,
                    "temperature", Math.round(containerTemperature), "air", Math.round(air));
        }
    }

    private static void exchangeContents(Container container, double containerTemperature, double air, long elapsed, long now) {
        boolean isUnlikeTheAir = Math.abs(containerTemperature - air) > LibServerConfig.get().temperature.settleWithin.get();
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            // A coolant keeps the container cold by taking in the air's heat, so it ages (melts) by the air's temperature.
            double surroundings = Coolants.of(stack).isPresent() ? air : containerTemperature;
            ItemStack kept = ItemTemperatures.passTime(stack, surroundings, elapsed, 1.0, now);
            // Foods and drinks that settled in an icy (or hot) container keep its temperature, so they come out still cold.
            if (isUnlikeTheAir && kept.is(ItemTemperatures.TAKES_TEMPERATURE) && ItemTemperatures.get(kept).isEmpty()) {
                ItemTemperatures.set(kept, containerTemperature);
            }
            if (kept != stack) {
                container.setItem(slot, kept);
            }
        }
    }

    /** The Thermometer attached to the container at this spot, if any. */
    public Optional<ResourceLocation> thermometerAt(BlockPos position) {
        Entry entry = entries.get(position);
        return entry == null ? Optional.empty() : entry.thermometer();
    }

    /** Attaches a Thermometer; false if one is already attached. */
    public boolean attachThermometer(ServerLevel level, BlockPos position, ResourceLocation thermometerId) {
        if (thermometerAt(position).isPresent()) {
            return false;
        }
        Entry entry = entries.get(position);
        long lastUpdate = entry == null ? level.getGameTime() : entry.lastUpdate();
        entries.put(position.immutable(), new Entry(lastUpdate, Optional.of(thermometerId)));
        setDirty();
        LOG.debug(LibLogCategories.TEMPERATURE, "thermometer attached", "position", position.toShortString(), "thermometer", thermometerId);
        return true;
    }

    /** The container at this spot is gone: forgets it, and returns the Thermometer that was attached, to drop. */
    public Optional<ItemStack> forget(BlockPos position) {
        Entry entry = entries.remove(position);
        if (entry == null) {
            return Optional.empty();
        }
        setDirty();
        return entry.thermometer().flatMap(ResourceIds::item).map(ItemStack::new);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        entries.forEach((position, entry) -> {
            CompoundTag saved = new CompoundTag();
            saved.put(POSITION_KEY, NbtUtils.writeBlockPos(position));
            saved.putLong(LAST_UPDATE_KEY, entry.lastUpdate());
            entry.thermometer().ifPresent(thermometerId -> saved.putString(THERMOMETER_KEY, thermometerId.toString()));
            list.add(saved);
        });
        tag.put(ENTRIES_KEY, list);
        return tag;
    }

    private static ContainerTemperatures load(CompoundTag tag) {
        ContainerTemperatures temperatures = new ContainerTemperatures();
        ListTag list = tag.getList(ENTRIES_KEY, Tag.TAG_COMPOUND);
        for (int index = 0; index < list.size(); index++) {
            CompoundTag saved = list.getCompound(index);
            Optional<ResourceLocation> thermometer = saved.contains(THERMOMETER_KEY)
                    ? ResourceIds.tryParse(saved.getString(THERMOMETER_KEY)) : Optional.empty();
            temperatures.entries.put(NbtUtils.readBlockPos(saved.getCompound(POSITION_KEY)), new Entry(saved.getLong(LAST_UPDATE_KEY), thermometer));
        }
        return temperatures;
    }
}
