package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingCrewDecisionException;
import org.example.gc03.Model.Player;

/**
 * Decorator that adds crew loss functionality to a card.
 * The decorator can operate in two modes: requiring a specific amount of crew to be lost,
 * or handling special conditions like disease that automatically manage crew loss.
 */
public class LoseCrewDecorator extends CardDecorator {
    /** The amount of crew to lose (negative value) */
    private int crewLoss;
    /** Special condition for automatic crew management (e.g., "DISEASE" of epidemic) */
    private String condition;

    /**
     * Creates a new LoseCrewDecorator with a specific crew loss amount.
     *
     * @param baseCard the card to decorate with crew loss functionality
     * @param crewLoss the amount of crew the player must lose
     */
    public LoseCrewDecorator(Card baseCard, int crewLoss) {
        super(baseCard);
        this.crewLoss = crewLoss;
        this.condition = null;
    }

    /**
     * Creates a new LoseCrewDecorator with a special condition.
     *
     * @param baseCard the card to decorate with crew loss functionality
     * @param condition the special condition that determines how crew is lost (e.g., "DISEASE")
     */
    public LoseCrewDecorator(Card baseCard, String condition) {
        super(baseCard);
        this.crewLoss = 0;
        this.condition = condition;
    }

    /**
     * Uses the card by managing crew loss based on the specified parameters.
     * If a "DISEASE" condition is set, automatically handles disease effects and checks if the player dies.
     * Otherwise, prompts the player to decide which crew members to lose.
     *
     * @param p the player using the card
     * @return true if the card was processed successfully (for disease condition)
     * @throws MissingCrewDecisionException if the player needs to decide which crew members to lose
     */
    @Override
    public boolean use(Player p) throws MissingCrewDecisionException {
        p.getShip().setCrewToLose(-crewLoss);
        if (condition != null && condition.equals("DISEASE")) {
            p.getShip().manageDisease();
            if (p.getShip().getNumHumanCrew() == 0) {
                p.setIsAlive(false);
            }
            return true;
        }
        p.notifyUpdate(new ClientCommandShowInfo("Missing decision", "Declare where to lose crew"));
        throw new MissingCrewDecisionException("Declare where to lose crew", getBaseCard(), p);
    }
}