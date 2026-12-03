package com.impact.realisticinventory.cart;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.IntPredicate;

/**
 * Where the Wagon's 4×2 block deck sits: four rows along the bed and two columns across it, each spot holding one
 * half-size block. Positions are in the wagon's own frame (x across, z along, y up from where it stands), the frame
 * its renderer draws in after turning by {@code 180 - yaw}, so the entity and the renderer agree on which spot is which.
 */
public final class DeckSpots {
    public static final int ROWS = 4;
    public static final int COLUMNS = 2;
    public static final int SPOT_COUNT = ROWS * COLUMNS;
    /** A deck block is drawn at half size, so the whole deck fits on the bed. */
    public static final double SPOT_SIZE = 0.5;
    /** The top of the wagon's bed: its model's bed board ends 9 pixels up. */
    public static final double BED_TOP = 9.0 / 16.0;
    private static final double HALF_TURN_DEGREES = 180.0;
    private static final double CENTER_COLUMN = (COLUMNS - 1) / 2.0;
    private static final double CENTER_ROW = (ROWS - 1) / 2.0;

    private DeckSpots() {
    }

    /** The spot's lower corner in the wagon's frame; the renderer draws the block from here. */
    public static Vec3 corner(int spot) {
        Vec3 center = center(spot);
        return new Vec3(center.x - SPOT_SIZE / 2.0, BED_TOP, center.z - SPOT_SIZE / 2.0);
    }

    /** A point in the world, relative to the wagon's position, turned into the wagon's frame. */
    public static Vec3 toWagonFrame(Vec3 offsetFromWagon, float wagonYaw) {
        return offsetFromWagon.yRot((float) -Math.toRadians(HALF_TURN_DEGREES - wagonYaw));
    }

    /**
     * The spot the player's line of sight meets first among the spots that pass the filter, or empty when it misses
     * all of them (the wagon's hitbox is shorter than its bed, so the front and back rows can be out of reach).
     */
    public static OptionalInt aimedSpot(Vec3 eye, Vec3 sightEnd, Vec3 wagonPosition, float wagonYaw, IntPredicate isWanted) {
        Vec3 localEye = toWagonFrame(eye.subtract(wagonPosition), wagonYaw);
        Vec3 localEnd = toWagonFrame(sightEnd.subtract(wagonPosition), wagonYaw);
        OptionalInt nearestSpot = OptionalInt.empty();
        double nearestDistance = Double.MAX_VALUE;
        for (int spot = 0; spot < SPOT_COUNT; spot++) {
            Optional<Vec3> hit = isWanted.test(spot) ? box(spot).clip(localEye, localEnd) : Optional.empty();
            if (hit.isPresent() && hit.get().distanceToSqr(localEye) < nearestDistance) {
                nearestDistance = hit.get().distanceToSqr(localEye);
                nearestSpot = OptionalInt.of(spot);
            }
        }
        return nearestSpot;
    }

    private static Vec3 center(int spot) {
        int row = spot / COLUMNS;
        int column = spot % COLUMNS;
        return new Vec3((column - CENTER_COLUMN) * SPOT_SIZE, BED_TOP, (row - CENTER_ROW) * SPOT_SIZE);
    }

    private static AABB box(int spot) {
        Vec3 corner = corner(spot);
        return new AABB(corner, corner.add(SPOT_SIZE, SPOT_SIZE, SPOT_SIZE));
    }
}
