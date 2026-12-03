package com.impact.realisticinventory.carry;

import com.impact.realisticinventory.cart.DeckBlock;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/**
 * Carry On, which Inventory requires, seen from Inventory's loader-independent code: players carry placed blocks in
 * their arms. The Forge module supplies the real one during mod construction; {@link #NONE} only stands in before then
 * (and in code that runs without a loader).
 */
public interface CarriedBlockBackend {
    CarriedBlockBackend NONE = new CarriedBlockBackend() {
        @Override
        public Optional<DeckBlock> carriedBlock(Player player) {
            return Optional.empty();
        }

        @Override
        public boolean canStartCarrying(Player player) {
            return false;
        }

        @Override
        public void startCarrying(Player player, DeckBlock block) {
        }

        @Override
        public void stopCarrying(Player player) {
        }
    };

    /** The block the player carries, with whatever its block entity holds. */
    Optional<DeckBlock> carriedBlock(Player player);

    /** Whether the player could take a block into their arms now: both hands empty and carrying nothing. */
    boolean canStartCarrying(Player player);

    void startCarrying(Player player, DeckBlock block);

    void stopCarrying(Player player);
}
