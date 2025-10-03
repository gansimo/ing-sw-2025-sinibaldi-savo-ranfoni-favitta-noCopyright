package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Exceptions.MissingLoadCargoDecisionException;
import org.example.gc03.Model.Player;

import java.util.List;

/**
 * Decorator that adds cargo gaining functionality to a card.
 * When used, this decorator makes available boxes for the player to load onto their ship
 * and requires a decision about where to place the new boxes.
 */
public class GainCargoDecorator extends CardDecorator {
    /** The list of boxes that will be made available to gain */
    private List<Box> gainedBoxes;

    /**
     * Creates a new GainCargoDecorator.
     *
     * @param baseCard the card to decorate with cargo gaining functionality
     * @param gainedBoxes the list of boxes that will be made available to gain
     */
    public GainCargoDecorator(Card baseCard, List<Box> gainedBoxes) {
        super(baseCard);
        this.gainedBoxes = gainedBoxes;
    }

    /**
     * Uses the card by making the gained boxes available to the player's ship
     * and prompting for a decision about where to place them.
     *
     * @param p the player using the card
     * @return never returns normally, always throws an exception to handle the decision
     * @throws MissingCardDecisionException always thrown to indicate that a decision
     *         is required about where to place the new boxes
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        p.getShip().setAvailableBoxes(gainedBoxes);
        p.notifyUpdate(new ClientCommandShowInfo("Missing Decision", "Declare where to put new boxes"));
        throw new MissingLoadCargoDecisionException("[INFO] Declare where to gain boxes", getBaseCard(), p);
    }
}