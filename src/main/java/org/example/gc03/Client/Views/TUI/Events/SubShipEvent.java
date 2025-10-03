package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.utils.Position;

import java.util.List;

/**
 * Represents a TUI event indicating that sub-ships have been formed or identified.
 * This event typically carries a list of positions representing the "radices"
 * or central points/starting points of these newly formed sub-ships.
 * This might be used to visually highlight these positions for player interaction.
 */
public class SubShipEvent extends TUIEvent {
    /**
     * A list of {@link Position} objects, where each position represents a radix
     * or a key point of a sub-ship.
     */
    public List<Position> radices;

    /**
     * Constructs a new {@code SubShipEvent}.
     *
     * @param radices A list of positions representing the radices of sub-ships.
     */
    public SubShipEvent(List<Position> radices) {
        this.radices = radices;
    }
}