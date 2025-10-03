package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;

/**
 * Represents a TUI event indicating that a tile has been added to a specific position on a ship.
 * This event is typically dispatched to update the visual representation of a ship's grid,
 * showing the newly placed tile or signaling that a tile at the given coordinates has been removed.
 */
public class AddedTileEvent extends TUIEvent {
    /**
     * The row index on the ship grid where the tile has been added or updated.
     */
    public int row;
    /**
     * The column index on the ship grid where the tile has been added or updated.
     */
    public int col;
    /**
     * The {@link ClientTile} that has been added. If this is {@code null},
     * it signifies that the tile at the given {@link #row} and {@link #col}
     * has been removed or cleared from the ship grid.
     */
    public ClientTile addedTile;

    /**
     * Constructs a new {@code AddedTileEvent}.
     *
     * @param row The row index where the tile was added/updated.
     * @param col The column index where the tile was added/updated.
     * @param addedTile The tile that was added (can be {@code null} if a tile was removed).
     */
    public AddedTileEvent(int row, int col, ClientTile addedTile) {
        this.row = row;
        this.col = col;
        this.addedTile = addedTile;
    }
}