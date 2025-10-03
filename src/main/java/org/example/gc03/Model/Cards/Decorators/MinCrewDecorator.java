package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Player;

/**
 * Decorator that adds minimum crew requirement functionality to a card.
 * The player must have at least the specified number of crew members
 * to successfully use the card. If the requirement is not met, the card fails.
 */
public class MinCrewDecorator extends CardDecorator {
    /** The minimum number of crew members required to use the card */
    private int minCrew;

    /**
     * Creates a new MinCrewDecorator.
     *
     * @param baseCard the card to decorate with minimum crew requirements
     * @param minCrew the minimum number of crew members required to use the card
     */
    public MinCrewDecorator(Card baseCard, int minCrew) {
        super(baseCard);
        this.minCrew = minCrew;
    }

    /**
     * Uses the card by checking if the player has sufficient crew members.
     * <ul>
     *     <li>If the player meets the minimum crew requirement, the base card's functionality is executed.</li>
     *     <li>If the requirement is not met, the card fails without effect.</li>
     * </ul>
     *
     * @param p the player using the card
     * @return true if the player has sufficient crew and the card was used successfully, false otherwise
     * @throws MissingCardDecisionException if the base card requires a decision to be made
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        if (p.getShip().getNumCrew() >= minCrew) {
            super.use(p);
            return true;
        }
        return false;
    }
}