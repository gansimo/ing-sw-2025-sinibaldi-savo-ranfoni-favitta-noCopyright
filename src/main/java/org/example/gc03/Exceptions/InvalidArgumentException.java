package org.example.gc03.Exceptions;

/**
 * Exception thrown when an invalid argument is passed to a method.
 * This exception is typically used to indicate situations where:
 * <ul>
 *   <li>A parameter value is outside the acceptable range or bounds, for example
 *   it has been chosen the same username of another player</li>
 *   <li>A parameter has an invalid format or structure</li>
 * </ul>
 */
public class InvalidArgumentException extends Exception {

    /**
     * Constructs a new InvalidArgumentException with the specified detail message.
     * The detail message should provide specific information about which
     * argument was invalid and why.
     *
     * @param message the detail message explaining the invalid argument.
     *                The detail message is saved for later retrieval by the
     *                {@link #getMessage()} method.
     */
    public InvalidArgumentException(String message) {
        super(message);
    }
}