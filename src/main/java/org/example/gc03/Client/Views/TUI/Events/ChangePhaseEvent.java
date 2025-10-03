package org.example.gc03.Client.Views.TUI.Events;

/**
 * Represents a TUI event indicating a change in the current game phase.
 * This event is typically dispatched to signal transitions between major
 * stages of the game (e.g., from ship building to card playing, or to board interaction).
 * UI components can listen to this event to update their state or switch scenes accordingly.
 */
public class ChangePhaseEvent extends TUIEvent {
    /**
     * A string representing the new game phase.
     * Examples might include "SHIP", "CARD", "BOARD", "CREW", etc.
     */
    public String phase;

    /**
     * Constructs a new {@code ChangePhaseEvent}.
     *
     * @param phase A string indicating the new game phase.
     */
    public ChangePhaseEvent(String phase){
        this.phase = phase;
    }
}