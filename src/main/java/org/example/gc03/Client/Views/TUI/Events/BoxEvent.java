package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;
import org.example.gc03.utils.Position;

/**
 * Represents a TUI event indicating an update to a cargo hold tile on a ship,
 * typically related to the addition, removal, or modification of boxes within it.
 */
public class BoxEvent extends TUIEvent {
    /**
     * The position (coordinates) of the cargo hold tile on the ship grid that has been updated.
     */
    public Position position;
    /**
     * The {@link ClientTile} object representing the cargo hold with its updated box status.
     * This may include details about the contents of the cargo hold.
     */
    public ClientTile cargoHold;

    /**
     * Constructs a new {@code BoxEvent}.
     *
     * @param position The position of the updated cargo hold tile.
     * @param cargoHold The client tile representation of the updated cargo hold.
     */
    public BoxEvent(Position position, ClientTile cargoHold) {
        this.position = position;
        this.cargoHold = cargoHold;
    }
}