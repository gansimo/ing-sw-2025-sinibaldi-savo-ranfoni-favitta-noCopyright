package org.example.gc03.Client.Views.TUI.Events;

/**
 * Represents a TUI event indicating that a game has successfully started.
 * This event is typically dispatched after players have joined a lobby
 * and the game creator has initiated the game session.
 * It provides information about the game's level.
 */
public class GameStartedEvent extends TUIEvent {
    /**
     * The level of the game that has started. This can influence
     * various UI elements or game mechanics displayed in the TUI.
     */
    public int level;

    /**
     * Constructs a new {@code GameStartedEvent}.
     *
     * @param level The level of the game that has just started.
     */
    public GameStartedEvent(int level) {
        this.level = level;
    }
}