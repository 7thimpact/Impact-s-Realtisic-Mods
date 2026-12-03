package com.impact.realisticvitality.link;

import java.util.Locale;

/**
 * Which Thirst Was Taken is in use. Version 2 wins when both are installed: Vitality's grades were built on its
 * purity and salt water, and talking to both would drink twice.
 */
public final class ThirstEdition {
    public enum Edition {
        FIRST,
        SECOND
    }

    private static volatile Edition selected = Edition.SECOND;

    private ThirstEdition() {
    }

    public static void select(Edition edition) {
        selected = edition;
    }

    public static boolean isFirst() {
        return selected == Edition.FIRST;
    }

    public static String selectedName() {
        return selected.name().toLowerCase(Locale.ROOT);
    }
}
