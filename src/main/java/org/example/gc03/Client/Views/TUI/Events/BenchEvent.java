package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;

/**
 * Represents a TUI event indicating an update to a tile in the player's bench.
 * This event is typically dispatched when a tile is added to, removed from, or
 * otherwise updated within a specific bench slot.
 */
public class BenchEvent extends TUIEvent {
    /**
     * The {@link ClientTile} that is involved in the bench update.
     * If this is {@code null}, it might indicate that the tile at the given {@link #index}
     * has been removed or cleared from the bench.
     */
    public ClientTile tile;
    /**
     * The index of the bench slot that has been updated.
     */
    public int index;

    /**
     * Constructs a new {@code BenchEvent}.
     *
     * @param tile The tile involved in the bench update (can be {@code null} for removal).
     * @param index The index of the bench slot that was updated.
     */
    public BenchEvent(ClientTile tile, int index) {
        this.tile = tile;
        this.index = index;
    }
}