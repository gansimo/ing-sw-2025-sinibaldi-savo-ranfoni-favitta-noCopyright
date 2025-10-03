package org.example.gc03.Model;

/**
 * Enum representing the orientation of a tile or a direction.
 * <p>
 * Orientations are used to define the position of tile sides (e.g., for junctions).
 * The order follows a clockwise rotation: TOP → RIGHT → BOTTOM → LEFT.
 */
public enum Orientation {
    TOP,
    RIGHT,
    BOTTOM,
    LEFT;

    /**
     * Returns the orientation obtained by rotating 90 degrees counterclockwise.
     *
     * @return the new orientation after a left (counterclockwise) rotation
     */
    public Orientation rotateLeft() {
         return values()[(ordinal() + 1) % 4];
    }

    /**
     * Returns the orientation obtained by rotating 90 degrees clockwise.
     *
     * @return the new orientation after a right (clockwise) rotation
     */
    public Orientation rotateRight() {return values()[(ordinal() + 3) % 4];}


}
