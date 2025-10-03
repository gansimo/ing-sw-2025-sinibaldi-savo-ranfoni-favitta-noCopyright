package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;
import org.example.gc03.utils.Position;

/**
 * Represents a TUI event indicating an update related to crew members on a ship's cabin tile.
 * This event is typically dispatched when a crew member (human or alien) is added to,
 * removed from, or changed on a specific cabin tile.
 */
public class CrewEvent extends TUIEvent {
    /**
     * The position (coordinates) of the cabin tile on the ship grid that has been updated.
     */
    public Position position;
    /**
     * The {@link ClientTile} object representing the cabin tile with its updated crew status.
     * This may include details about the type of crew member now occupying the cabin.
     */
    public ClientTile cabin;

    /**
     * Constructs a new {@code CrewEvent}.
     *
     * @param position The position of the updated cabin tile
     * @param cabin The client tile representation of the updated cabin
     */
    public CrewEvent(Position position, ClientTile cabin) {
        this.position = position;
        this.cabin = cabin;
    }
}