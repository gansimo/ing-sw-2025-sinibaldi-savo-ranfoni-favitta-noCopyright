package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;

/**
 * Represents a TUI event indicating an update to a player's position on the main game board.
 * This event is typically dispatched when a player moves from one board position to another,
 * prompting the UI to visually reflect this change.
 */
public class BoardUpdateEvent extends TUIEvent {
    /**
     * The new position (index) of the player on the game board.
     */
    public int position;
    /**
     * The name of the player whose board position has been updated.
     */
    public String playerName;

    /**
     * Constructs a new {@code BoardUpdateEvent}.
     *
     * @param pos The new position of the player on the board.
     * @param playerName The name of the player who moved.
     */
    public BoardUpdateEvent(int pos, String playerName) {
        this.position = pos;
        this.playerName = playerName;
    }
}