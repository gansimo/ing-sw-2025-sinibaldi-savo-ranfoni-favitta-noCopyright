package org.example.gc03.utils;

/**
 * A generic container class that holds a pair of values of potentially different types.
 * This class is useful for returning two values from a method, grouping related data,
 * or representing key-value pairs.
 *
 * <p>The Pair class is mutable, allowing both left and right values to be modified
 * after construction through setter methods.</p>
 *
 * <p>Both left and right values can be null, and the class handles null values
 * properly in its {@link #equals(Object)} and {@link #hashCode()} implementations.</p>
 *
 * @param <L> the type of the left value
 * @param <R> the type of the right value
 *
 */
public class Pair<L, R> {

    /** The left value of this pair. */
    private L left;

    /** The right value of this pair. */
    private R right;

    /**
     * Constructs a new Pair with the specified left and right values.
     *
     * @param left the left value of the pair (can be null)
     * @param right the right value of the pair (can be null)
     */
    public Pair(L left, R right) {
        this.left = left;
        this.right = right;
    }

    /**
     * Returns the left value of this pair.
     *
     * @return the left value, which may be null
     */
    public L getLeft() {
        return left;
    }

    /**
     * Returns the right value of this pair.
     *
     * @return the right value, which may be null
     */
    public R getRight() {
        return right;
    }

    /**
     * Sets the left value of this pair.
     *
     * @param left the new left value (can be null)
     */
    public void setLeft(L left) {
        this.left = left;
    }

    /**
     * Sets the right value of this pair.
     *
     * @param right the new right value (can be null)
     */
    public void setRight(R right) {
        this.right = right;
    }

    /**
     * Indicates whether some other object is "equal to" this one.
     * Two Pair objects are considered equal if their left values are equal
     * and their right values are equal. Null values are handled properly.
     *
     * @param obj the reference object with which to compare
     * @return {@code true} if this object is the same as the obj argument;
     *         {@code false} otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Pair<?, ?> pair = (Pair<?, ?>) obj;

        if (left != null ? !left.equals(pair.left) : pair.left != null) return false;
        return right != null ? right.equals(pair.right) : pair.right == null;
    }

    /**
     * Returns a hash code value for this pair.
     * The hash code is computed using both left and right values,
     * properly handling null values to ensure consistent behavior
     * in hash-based collections.
     *
     * @return a hash code value for this pair
     */
    @Override
    public int hashCode() {
        int result = left != null ? left.hashCode() : 0;
        result = 31 * result + (right != null ? right.hashCode() : 0);
        return result;
    }
}