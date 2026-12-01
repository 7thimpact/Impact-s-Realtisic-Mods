package com.impact.realisticinventory.pack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The pack screen's rows, top to bottom, 9 slots wide like a chest: each pack's slots in order, the back pack first.
 * When two packs are open together, each starts with a divider row naming it. The screen shows a window of these rows
 * and scrolls through the rest.
 */
public final class PackRows {
    public static final int COLUMNS = 9;
    public static final int VISIBLE_ROWS = 6;

    private final List<Row> rows;

    /** One row: a pack's divider, or up to 9 of its slots from {@code firstSlot}. */
    public record Row(int section, Optional<Integer> firstSlot) {
        public boolean isDivider() {
            return firstSlot.isEmpty();
        }
    }

    public PackRows(List<Integer> sectionSlotCounts) {
        this.rows = plan(sectionSlotCounts);
    }

    private static List<Row> plan(List<Integer> sectionSlotCounts) {
        boolean hasDividers = sectionSlotCounts.size() > 1;
        List<Row> planned = new ArrayList<>();
        for (int section = 0; section < sectionSlotCounts.size(); section++) {
            if (hasDividers) {
                planned.add(new Row(section, Optional.empty()));
            }
            for (int firstSlot = 0; firstSlot < sectionSlotCounts.get(section); firstSlot += COLUMNS) {
                planned.add(new Row(section, Optional.of(firstSlot)));
            }
        }
        return List.copyOf(planned);
    }

    public int rowCount() {
        return rows.size();
    }

    /** Rows on screen at once: all of them, up to 6. */
    public int visibleRows() {
        return Math.min(VISIBLE_ROWS, rows.size());
    }

    /** How far the window can scroll, in rows. */
    public int maximumScroll() {
        return rows.size() - visibleRows();
    }

    public boolean isScrollable() {
        return maximumScroll() > 0;
    }

    public Row row(int index) {
        return rows.get(index);
    }
}
