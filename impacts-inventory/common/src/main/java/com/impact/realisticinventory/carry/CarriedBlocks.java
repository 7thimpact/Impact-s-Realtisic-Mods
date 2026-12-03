package com.impact.realisticinventory.carry;

import com.impact.realisticinventory.cart.DeckBlock;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/**
 * Blocks players carry in their arms with Carry On: they load onto a Wagon's deck, come off it into the player's arms,
 * and weigh what they and their contents weigh toward the player's load. Carry On is required; its Forge code sits
 * behind {@link CarriedBlockBackend} so this module keeps compiling against vanilla alone.
 */
public final class CarriedBlocks {
    private static volatile CarriedBlockBackend backend = CarriedBlockBackend.NONE;

    private CarriedBlocks() {
    }

    /** Called once by the Forge module, during mod construction. */
    public static void useBackend(CarriedBlockBackend carryBackend) {
        backend = carryBackend;
    }

    public static Optional<DeckBlock> carriedBlock(Player player) {
        return backend.carriedBlock(player);
    }

    /** What the carried block and everything stored in it weigh, or 0 when nothing is carried. */
    public static double carriedWeight(Player player) {
        return backend.carriedBlock(player).map(DeckBlock::weight).orElse(0.0);
    }

    public static boolean canStartCarrying(Player player) {
        return backend.canStartCarrying(player);
    }

    public static void startCarrying(Player player, DeckBlock block) {
        backend.startCarrying(player, block);
    }

    public static void stopCarrying(Player player) {
        backend.stopCarrying(player);
    }
}
