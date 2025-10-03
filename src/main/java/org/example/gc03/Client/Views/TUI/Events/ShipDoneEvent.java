package org.example.gc03.Client.Views.TUI.Events;

/**
 * Represents a TUI event indicating that a player's ship building phase is complete.
 * This event typically signifies that the player has confirmed their ship's final design.
 * It may carry information such as the game level, which could influence subsequent UI behavior.
 */
public class ShipDoneEvent extends TUIEvent {
    /**
     * The game level at which the ship was completed.
     */
    public int level;

    /**
     * Constructs a new {@code ShipDoneEvent}.
     *
     * @param level The game level for which the ship building is done.
     */
    public ShipDoneEvent(int level) {
        this.level = level;
    }
}