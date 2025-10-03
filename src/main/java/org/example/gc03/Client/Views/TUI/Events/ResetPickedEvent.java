package org.example.gc03.Client.Views.TUI.Events;

/**
 * Represents a TUI event indicating that the currently picked tile should be reset or cleared.
 * This event is typically dispatched when the player discards a tile, places a tile,
 * or benches a tile, leading to an empty "picked tile" slot in the UI.
 */
public class ResetPickedEvent extends TUIEvent {
    /**
     * Constructs a new {@code ResetPickedEvent}.
     */
    public ResetPickedEvent() {
        // No specific data is needed for this event, as it's a simple signal to reset.
    }
}