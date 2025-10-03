package org.example.gc03.Client.Views.TUI.Events;

/**
 * Represents a TUI event indicating whether the player is currently allowed to look at a deck of cards.
 * This event can be used to control the visibility or interactivity of deck-related UI elements.
 */
public class LookAtDeckEvent extends TUIEvent {
    /**
     * A boolean flag indicating whether the player has permission to view a deck.
     * {@code true} if allowed to look, {@code false} otherwise.
     */
    public boolean canLook;

    /**
     * Constructs a new {@code LookAtDeckEvent}.
     *
     * @param canLook A boolean value indicating if the player can look at the deck.
     */
    public LookAtDeckEvent(boolean canLook) {
        this.canLook = canLook;
    }
}