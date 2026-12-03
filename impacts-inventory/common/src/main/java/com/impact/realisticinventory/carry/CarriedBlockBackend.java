package com.impact.realisticinventory.carry;

import com.impact.realisticinventory.cart.DeckBlock;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/**
 * A mod that lets players carry placed blocks in their arms (Carry On), seen from Inventory. Its Forge module supplies
 * the real one when that mod is installed; {@link #NONE} stands in otherwise.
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
