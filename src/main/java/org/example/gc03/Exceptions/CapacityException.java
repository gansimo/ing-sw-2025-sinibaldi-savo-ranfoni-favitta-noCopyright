package org.example.gc03.Exceptions;

/**
 * Exception thrown when a capacity-related constraint is violated.
 * This exception is typically used to indicate situations where:
 * <ul>
 *   <li>A container has reached its maximum capacity</li>
 *   <li>An operation would exceed the allowed capacity limit</li>
 * </ul>
 *
 *
 */
public class CapacityException extends Exception {

    /**
     * Constructs a new CapacityException with the specified detail message.
     * The detail message should provide specific information about the
     * capacity constraint that was violated.
     *
     * @param message the detail message explaining the capacity violation.
     *                The detail message is saved for later retrieval by the
     *                {@link #getMessage()} method.
     */
    public CapacityException(String message) {
        super(message);
    }
}