package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;


/**
 * An event representing the destruction of a number of tiles in the TUI.
 * <p>
 * This event can be dispatched to notify that a certain number
 * of tiles have been destroyed.
 * </p>
 *
 */
public class DestroyedTilesEvent extends TUIEvent {

    /**
     * The number of tiles that have been destroyed.
     */
    public int numOfDestroyedTiles;

    /**
     * Constructs a new {@code DestroyedTilesEvent}.
     *
     * @param numOfDestroyedTiles the number of tiles that have been destroyed
     */
    public DestroyedTilesEvent(int numOfDestroyedTiles) {
        this.numOfDestroyedTiles = numOfDestroyedTiles;
    }
}
