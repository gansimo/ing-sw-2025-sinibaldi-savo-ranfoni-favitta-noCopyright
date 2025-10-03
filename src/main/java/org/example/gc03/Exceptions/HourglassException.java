package org.example.gc03.Exceptions;

/**
 * Exception thrown when an hourglass-related operation fails or encounters an error.
 * This exception is typically used to indicate situations where:
 * <ul>
 *   <li>An hourglass operation is attempted in an invalid state</li>
 *   <li>Hourglass is started before it has finished</li>
 *   <li>Hourglass is started for the third time by a user whose ship is not done</li>
 *   <li>It is tried an action after the finish of the third hourglass</li>
 * </ul>
 */
public class HourglassException extends Exception {

    /**
     * Constructs a new HourglassException with the specified detail message.
     * The detail message should provide specific information about the
     * hourglass-related error that occurred.
     *
     * @param message the detail message explaining the hourglass error.
     *                The detail message is saved for later retrieval by the
     *                {@link #getMessage()} method.
     */
    public HourglassException(String message) {
        super(message);
    }
}