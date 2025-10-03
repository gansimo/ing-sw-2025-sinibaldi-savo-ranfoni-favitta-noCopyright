package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Model.Boxes.BoxType;

import java.util.List;

/**
 * Represents a TUI event indicating that the list of available box types
 * for player interaction has been updated. This event is typically dispatched
 * to inform the UI about which types of boxes a player can currently pick up
 * or place on their ship.
 */
public class AvailableBoxesEvent extends TUIEvent {
    /**
     * A list of {@link BoxType} enums, representing the types of boxes
     * that are currently available to the player.
     */
    public List<BoxType> availableBoxes;

    /**
     * Constructs a new {@code AvailableBoxesEvent}.
     *
     * @param availableBoxes A list of currently available {@link BoxType}s.
     */
    public AvailableBoxesEvent(List<BoxType> availableBoxes) {
        this.availableBoxes = availableBoxes;
    }

}