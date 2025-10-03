package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;

/**
 * Represents a TUI event indicating that a new tile has been picked by the player.
 * This event typically carries the details of the newly picked tile,
 * which can then be displayed in the UI (e.g., in a designated "picked tile" area).
 */
public class PickedTileEvent extends TUIEvent {
    /**
     * The {@link ClientTile} that has been picked. This object contains
     * all necessary information about the tile to display it in the UI.
     */
    public ClientTile pickedTile;

    /**
     * Constructs a new {@code PickedTileEvent}.
     *
     * @param pickedTile The {@link ClientTile} that was picked.
     */
    public PickedTileEvent(ClientTile pickedTile) {
        this.pickedTile = pickedTile;
    }
}