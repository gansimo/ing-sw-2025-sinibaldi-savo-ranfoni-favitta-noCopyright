package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingLoseCargoDecisionException;
import org.example.gc03.Model.Player;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Decorator that adds cargo/battery loss functionality to a card.
 * When used, this decorator requires the player to lose a specified amount of cargo
 * (boxes or batteries) from their ship. If the player has no cargo or batteries to lose,
 * the base card's functionality is executed normally.
 */
public class LoseCargoDecorator extends CardDecorator {
    /** The amount of cargo (boxes or batteries) the player must lose */
    private int cargoLoss;

    /**
     * Creates a new LoseCargoDecorator.
     *
     * @param baseCard the card to decorate with cargo loss functionality
     * @param cargoLoss the amount of cargo (boxes or batteries) the player must lose
     */
    public LoseCargoDecorator(Card baseCard, int cargoLoss) {
        super(baseCard);
        this.cargoLoss = cargoLoss;
    }

    /**
     * Uses the card by checking if the player has cargo or batteries to lose.
     * If the player has items to lose, prompts for a decision about what to lose.
     * If the player has nothing to lose, executes the base card's functionality.
     *
     * @param p the player using the card
     * @return the result of the base card's use if no cargo needs to be lost
     * @throws MissingCardDecisionException if the player has cargo/batteries and needs to decide what to lose
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        List<Box> boxes = new java.util.ArrayList<>(p.getShip().getCargoHolds().defaultKeySet()
                .stream()
                .flatMap(x -> Arrays.stream(x.getBoxes()))
                .toList());
        boxes.addAll(p.getShip().getRestrictedCargoHolds().defaultKeySet()
                .stream()
                .flatMap(x -> Arrays.stream(x.getBoxes()))
                .toList());
        boxes = boxes.stream()
                .filter(Objects::nonNull)
                .toList();

        if (boxes.size() + p.getShip().getTotalBatteries() > 0) {
            p.getShip().setBoxesToLose(cargoLoss);
            p.notifyUpdate(new ClientCommandShowInfo("Missing Decision", "Declare where to lose boxes or batteries"));
            throw new MissingLoseCargoDecisionException("Declare where to lose boxes or batteries", getBaseCard(), p);
        } else {
            return super.use(p);
        }
    }
}