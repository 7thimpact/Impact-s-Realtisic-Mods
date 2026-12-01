package com.impact.realisticinventory.pack;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;

/** One pack in the pack screen: its name (shown on the divider when two packs are open together) and its own slots. */
public record PackSection(Component name, Container container) {
    public int slotCount() {
        return container.getContainerSize();
    }
}
