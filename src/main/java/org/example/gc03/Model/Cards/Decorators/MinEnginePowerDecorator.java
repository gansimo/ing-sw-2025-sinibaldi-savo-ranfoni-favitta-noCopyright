package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Exceptions.MissingEngineDecisionException;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Player;

/**
 * Decorator that adds minimum engine power requirement functionality to a card.
 * The player must have at least the specified engine power to use the base card successfully.
 * If the requirement is not met, an alternative card is used instead.
 * The player must also complete engine power decisions before the card can be processed.
 */
public class MinEnginePowerDecorator extends CardDecorator {
    /** The minimum engine power required to use the base card */
    private int minEnginePower;
    /** The alternative card to use if the engine power requirement is not met */
    private Card alternativeCard;

    /**
     * Creates a new MinEnginePowerDecorator.
     *
     * @param baseCard the card to decorate with minimum engine power requirements
     * @param alternativeCard the card to use if the engine power requirement is not met
     * @param minEnginePower the minimum engine power required to use the base card
     */
    public MinEnginePowerDecorator(Card baseCard, Card alternativeCard, int minEnginePower) {
        super(baseCard);
        this.alternativeCard = alternativeCard;
        this.minEnginePower = minEnginePower;
    }

    /**
     * Uses the card by first checking if engine power decisions are complete,
     * then comparing the player's engine power to the minimum requirement.
     *
     * <ul>
     *    <li>If the player meets the requirement, the base card is used.</li>
     *    <li>If not, the alternative card is used instead.</li>
     * </ul>
     *
     * @param p the player using the card
     * @return always returns true as either the base card or alternative card will be used
     * @throws MissingCardDecisionException if the player hasn't completed engine power decisions
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        if (!p.getDecisionManager().getEnginePowerDone()) {
            throw new MissingEngineDecisionException("[INFO] Missing declarations about engine power", this, p);
        }

        if (p.getShip().getTotalEnginePower() >= minEnginePower) {
            super.use(p);
        } else {
            alternativeCard.use(p);
        }
        return true;
    }
}