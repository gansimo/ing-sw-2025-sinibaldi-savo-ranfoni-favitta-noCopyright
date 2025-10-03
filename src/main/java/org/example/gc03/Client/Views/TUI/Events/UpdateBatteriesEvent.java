package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;
import org.example.gc03.utils.Position;

/**
 * Represents a TUI event indicating that a battery component on a ship
 * has been updated. This event typically carries information about the
 * position of the updated component and its new state or properties.
 */
public class UpdateBatteriesEvent extends TUIEvent {
    /**
     * The position (coordinates) of the updated battery component on the ship.
     */
    public Position position;
    /**
     * The {@link ClientTile} object representing the battery component with its updated state.
     */
    public ClientTile batteryComponent;

    /**
     * Constructs a new {@code UpdateBatteriesEvent}.
     *
     * @param position The position of the updated battery component.
     * @param batteryComponent The client tile representation of the updated battery component.
     */
    public UpdateBatteriesEvent(Position position, ClientTile batteryComponent) {
        this.position = position;
        this.batteryComponent = batteryComponent;
    }
}