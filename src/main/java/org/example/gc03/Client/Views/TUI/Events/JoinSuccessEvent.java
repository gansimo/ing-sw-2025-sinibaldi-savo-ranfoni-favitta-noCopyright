package org.example.gc03.Client.Views.TUI.Events;

/**
 * Represents a TUI event indicating that the client has successfully joined a game or lobby.
 * This event signals a transition from a pre-game state (e.g., login) to a connected state.
 * It carries no specific data beyond the signal of success.
 */
public class JoinSuccessEvent extends TUIEvent {
    /**
     * Constructs a new {@code JoinSuccessEvent}.
     */
    public JoinSuccessEvent() {
        // No specific data is needed for this event, as it's a simple signal of success.
    }
}