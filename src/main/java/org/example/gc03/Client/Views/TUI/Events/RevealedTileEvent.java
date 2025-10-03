package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;

/**
 * Represents a TUI event indicating that a tile has been revealed.
 * This event is typically used to update a display area showing newly revealed tiles,
 * or to signal the removal of a specific revealed tile from the display.
 */
public class RevealedTileEvent extends TUIEvent {
    /**
     * The {@link ClientTile} that has been revealed. If this is {@code null},
     * it signifies that a tile at the given {@link #index} should be removed
     * from the revealed tiles display.
     */
    public ClientTile revealedTile;
    /**
     * The index associated with the revealed tile. This index might refer to its
     * position within a list of revealed tiles maintained by the client model.
     * It is used to identify which tile to update or remove.
     */
    public int index;

    /**
     * Constructs a new {@code RevealedTileEvent}.
     *
     * @param revealed The {@link ClientTile} that has been revealed. Can be {@code null} to indicate removal.
     * @param index The index of the revealed tile within the collection.
     */
    public RevealedTileEvent(ClientTile revealed, int index) {
        this.index = index;
        this.revealedTile = revealed;
    }
}