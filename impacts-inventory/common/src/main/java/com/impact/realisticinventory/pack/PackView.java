package com.impact.realisticinventory.pack;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

/**
 * The pack screen's window: 6 rows of 9 view slots, each showing whichever pack slot its row is scrolled to (or
 * nothing, on a divider row or past a pack's last slot). The menu's slots sit on this, so scrolling just moves which
 * pack slots they show, on the client and the server alike.
 */
public final class PackView implements Container {
    private final List<PackSection> sections;
    private final PackRows rows;
    private int scroll;

    /** Where a view slot points: a pack and its slot. */
    public record Target(PackSection section, int slot) {
    }

    public PackView(List<PackSection> sections, PackRows rows) {
        this.sections = List.copyOf(sections);
        this.rows = rows;
    }

    public int scroll() {
        return scroll;
    }

    public void scrollTo(int row) {
        scroll = Math.max(0, Math.min(rows.maximumScroll(), row));
    }

    /** What the view slot shows now, if anything. */
    public Optional<Target> target(int viewSlot) {
        int viewRow = viewSlot / PackRows.COLUMNS;
        if (viewRow >= rows.visibleRows()) {
            return Optional.empty();
        }
        PackRows.Row row = rows.row(scroll + viewRow);
        if (row.isDivider()) {
            return Optional.empty();
        }
        PackSection section = sections.get(row.section());
        int slot = row.firstSlot().orElseThrow() + viewSlot % PackRows.COLUMNS;
        return slot < section.slotCount() ? Optional.of(new Target(section, slot)) : Optional.empty();
    }

    @Override
    public int getContainerSize() {
        return PackRows.VISIBLE_ROWS * PackRows.COLUMNS;
    }

    @Override
    public boolean isEmpty() {
        return sections.stream().allMatch(section -> section.container().isEmpty());
    }

    @Override
    public ItemStack getItem(int viewSlot) {
        return target(viewSlot).map(target -> target.section().container().getItem(target.slot())).orElse(ItemStack.EMPTY);
    }

    @Override
    public ItemStack removeItem(int viewSlot, int count) {
        return target(viewSlot).map(target -> target.section().container().removeItem(target.slot(), count)).orElse(ItemStack.EMPTY);
    }

    @Override
    public ItemStack removeItemNoUpdate(int viewSlot) {
        return target(viewSlot).map(target -> target.section().container().removeItemNoUpdate(target.slot())).orElse(ItemStack.EMPTY);
    }

    @Override
    public void setItem(int viewSlot, ItemStack stack) {
        target(viewSlot).ifPresent(target -> target.section().container().setItem(target.slot(), stack));
    }

    @Override
    public boolean canPlaceItem(int viewSlot, ItemStack stack) {
        return target(viewSlot).map(target -> target.section().container().canPlaceItem(target.slot(), stack)).orElse(false);
    }

    @Override
    public void setChanged() {
        sections.forEach(section -> section.container().setChanged());
    }

    @Override
    public boolean stillValid(Player player) {
        return sections.stream().allMatch(section -> section.container().stillValid(player));
    }

    @Override
    public void startOpen(Player player) {
        sections.forEach(section -> section.container().startOpen(player));
    }

    @Override
    public void stopOpen(Player player) {
        sections.forEach(section -> section.container().stopOpen(player));
    }

    @Override
    public void clearContent() {
        sections.forEach(section -> section.container().clearContent());
    }
}
