package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;

/**
 * Represents a TUI event indicating that a tile has been rotated.
 * This event can signify either a currently picked (unplaced) tile being rotated,
 * or a tile that is already placed on the ship being rotated.
 */
public class RotateTileEvent extends TUIEvent {
    /**
     * The {@link ClientTile} that has been rotated, representing its new orientation.
     */
    public ClientTile tile;
    /**
     * The row index of the tile on the ship grid, if it is a placed tile.
     * This field is only relevant when {@link #isPlaced} is {@code true}.
     */
    public int row;
    /**
     * The column index of the tile on the ship grid, if it is a placed tile.
     * This field is only relevant when {@link #isPlaced} is {@code true}.
     */
    public int col;
    /**
     * A boolean flag indicating whether the rotated tile is currently placed on the ship
     * ({@code true}) or if it is a temporary, picked tile that has not yet been placed
     * ({@code false}).
     */
    public boolean isPlaced;

    /**
     * Constructs a new {@code RotateTileEvent} for a picked (unplaced) tile.
     * In this case, {@link #isPlaced} is set to {@code false}.
     *
     * @param pickedTile The {@link ClientTile} that has been rotated.
     */
    public RotateTileEvent(ClientTile pickedTile) {
        this.tile = pickedTile;
        this.isPlaced = false;
    }

    /**
     * Constructs a new {@code RotateTileEvent} for a tile that is already placed on the ship.
     * In this case, {@link #isPlaced} is set to {@code true}, and its row and column are provided.
     *
     * @param shipTile The {@link ClientTile} that has been rotated.
     * @param row The row index of the placed tile.
     * @param col The column index of the placed tile.
     */
    public RotateTileEvent(ClientTile shipTile, int row, int col) {
        this.tile = shipTile;
        this.row = row;
        this.col = col;
        this.isPlaced = true;
    }
}