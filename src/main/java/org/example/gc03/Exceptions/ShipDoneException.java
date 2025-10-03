package org.example.gc03.Exceptions;

/**
 * Exception thrown when a ship has completed its operations or reached a terminal state.
 * This exception is typically used to indicate situations where:
 * <ul>
 *   <li>The ship construction is finished but the player tries to do some actions referred to shipBuilding phase </li>
 * </ul>
 */
public class ShipDoneException extends Exception {

    /**
     * Constructs a new ShipDoneException with the specified detail message.
     * The detail message should provide specific information about what
     * ship operation or state has been completed.
     *
     * @param message the detail message explaining what ship operation is done.
     *                The detail message is saved for later retrieval by the
     *                {@link #getMessage()} method.
     */
    public ShipDoneException(String message) {
        super(message);
    }
}