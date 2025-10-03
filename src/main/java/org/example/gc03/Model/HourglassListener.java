package org.example.gc03.Model;

/**
 * Listener interface for receiving notifications when the hourglass timer expires.
 *
 * <p>This interface defines the contract for objects that need to be notified
 * when the game's hourglass timer reaches its final expiration. The listener
 * is typically implemented by game state classes that need to transition to
 * the next phase when time runs out.
 *
 * <p>Usage pattern:
 * <ol>
 *   <li>GameStateShipBuilding implements this interface</li>
 *   <li>State registers itself as listener via {@code Hourglass.setListener()}</li>
 *   <li>When hourglass expires on its third usage, {@code onTimerExpired()} is called</li>
 * </ol>
 *
 * <p>Note: The listener is only triggered when the hourglass is used for the third
 * and final time. Earlier expirations do not trigger this callback as players
 * can still restart the timer.
 * @see Hourglass#setListener(HourglassListener)
 * @see Hourglass#startHourglass()
 */
public interface HourglassListener {

    /**
     * Called when the hourglass timer expires on its final usage.
     *
     * <p>This method is invoked automatically by the {@link Hourglass} when
     * the timer reaches zero on its third and final usage. Implementing classes
     * should use this callback to:
     * <ul>
     *   <li>Transition to the next game state</li>
     *   <li>End the current game phase</li>
     *   <li>Trigger end-of-time game logic</li>
     *   <li>Notify players of time expiration</li>
     * </ul>
     *
     */
    void onTimerExpired();
}