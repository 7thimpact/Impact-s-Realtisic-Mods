package com.impact.realisticinventory.chest;

import net.minecraft.world.Container;

/** A container that holds only food and drink ({@link LinedStorage#accepts}); every slot over it refuses the rest. */
public interface LinedStorageContainer extends Container {
}
