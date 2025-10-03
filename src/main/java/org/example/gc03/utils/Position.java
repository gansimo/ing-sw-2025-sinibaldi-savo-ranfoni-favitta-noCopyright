package org.example.gc03.utils;

import java.io.Serializable;
import java.lang.foreign.SegmentAllocator;

/**
 * Represents a 2D coordinate position with x and y components.
 * This class implements {@link Serializable} to support object serialization.
 *
 * <p>Position objects are immutable once created, as they only provide
 * getter methods for accessing coordinates.</p>
 *
 * <p>The class properly implements {@link #equals(Object)} and {@link #hashCode()}
 * to support correct behavior in collections and comparisons.</p>
 *
 */
public class Position implements Serializable {

    /**
     * Constructs a new Position with the specified x and y coordinates.
     *
     * @param x the x-coordinate of the position
     * @param y the y-coordinate of the position
     */
    public Position(int x, int y){
        this.x = x;
        this.y = y;
    }

    /** The x-coordinate of this position. */
    private int x;

    /** The y-coordinate of this position. */
    private int y;

    /**
     * Returns the x-coordinate of this position.
     *
     * @return the x-coordinate
     */
    public int getX(){
        return x;
    }

    /**
     * Returns the y-coordinate of this position.
     *
     * @return the y-coordinate
     */
    public int getY(){
        return y;
    }

    /**
     * Indicates whether some other object is "equal to" this one.
     * Two Position objects are considered equal if they have the same
     * x and y coordinates.
     *
     * @param p the reference object with which to compare
     * @return {@code true} if this object is the same as the p argument;
     *         {@code false} otherwise
     */
    @Override
    public boolean equals(Object p){
        if(p == null) return false;
        if(p instanceof Position){
            Position p2 = (Position)p;
            return x == p2.x && y == p2.y;
        }
        return false;
    }

    /**
     * Returns a hash code value for this position.
     * The hash code is computed using both x and y coordinates
     * to ensure proper distribution in hash-based collections.
     *
     * @return a hash code value for this position
     */
    @Override
    public int hashCode() {
        return 31 * x + y;
    }

    /**
     * Returns a string representation of this position.
     * The string representation consists of the x and y coordinates
     * enclosed in parentheses and separated by a comma and space.
     *
     * @return a string representation of this position in the format "(x, y)"
     */
    @Override
    public String toString(){
        return "(" + x + ", " + y + ")";
    }
}