package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;
import org.example.gc03.utils.Position;

/**
 * Represents a TUI event related to the credits.
 * This event is typically dispatched when the player gain some credits.
 */
public class CreditsEvent extends TUIEvent {

    /**
     * The number of credits to gain.
    */
    public int credits;

    /**
     * Constructs a new {@code CreditsEvent}.
     *
     * @param credits the number of credits to add
     */
    public CreditsEvent(int credits) {
        this.credits = credits;
    }
}