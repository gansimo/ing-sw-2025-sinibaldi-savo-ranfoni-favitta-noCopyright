package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Client.ClientCommands.ClientCommandGainCredits;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Player;

/**
 * Decorator that adds credit gaining functionality to a card.
 * When used, this decorator grants the specified amount of credits to the player
 * and then executes the base card's functionality.
 */
public class GainCreditsDecorator extends CardDecorator {
    /** The amount of credits to grant to the player */
    private int credits;

    /**
     * Creates a new GainCreditsDecorator.
     *
     * @param baseCard the card to decorate with credit gaining functionality
     * @param credits the amount of credits to grant to the player
     */
    public GainCreditsDecorator(Card baseCard, int credits) {
        super(baseCard);
        this.credits = credits;
    }

    /**
     * Uses the card by granting credits to the player and then executing the base card's functionality.
     *
     * @param p the player using the card
     * @return true if the card was used successfully
     * @throws MissingCardDecisionException if the base card requires a decision to be made
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        p.gainCredits(credits);
        p.notifyUpdate(new ClientCommandGainCredits(credits));
        super.use(p);
        return true;
    }
}