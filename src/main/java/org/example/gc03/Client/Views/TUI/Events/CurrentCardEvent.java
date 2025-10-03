package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientCard;

/**
 * Represents a TUI event indicating that the current active card has changed.
 * This event is typically dispatched when a new card is drawn, revealed, or becomes
 * the focus of player interaction. It carries the details of the new active card.
 */
public class CurrentCardEvent extends TUIEvent {
    /**
     * The {@link ClientCard} object representing the newly active or current card.
     * This object contains all necessary information to display the card in the UI.
     */
    public ClientCard currentCard;

    /**
     * Constructs a new {@code CurrentCardEvent}.
     *
     * @param currentCard The {@link ClientCard} that is now the current active card.
     */
    public CurrentCardEvent(ClientCard currentCard) {
        this.currentCard = currentCard;
    }
}