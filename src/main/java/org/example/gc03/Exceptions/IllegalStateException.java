package org.example.gc03.Exceptions;

/**
 * Exception thrown when an object is in an inappropriate state for the requested operation.
 * This exception is typically used to indicate situations where:
 * <ul>
 *   <li>A method is called on an object that is not yet initialized</li>
 *   <li>An operation is attempted, but it is not permitted, for example a player who tries to
 *   pick a tile when he has already one in his hand</li>
 * </ul>
 */
public class IllegalStateException extends Exception {

    /**
     * Constructs a new IllegalStateException with the specified detail message.
     * The detail message should provide specific information about the
     * illegal state that was encountered.
     *
     * @param message the detail message explaining the illegal state.
     *                The detail message is saved for later retrieval by the
     *                {@link #getMessage()} method.
     */
    public IllegalStateException(String message) {
        super(message);
    }
}