package org.example.gc03.Exceptions;

import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.GameStates.GameStateCrewDecision;
import org.example.gc03.Model.GameStates.GameStateDecision;
import org.example.gc03.Model.GameStates.GameStateLoadCargo;
import org.example.gc03.Model.Player;

/**
 * Exception thrown when a player needs to make a cargo loading decision but the decision is missing or incomplete.
 * This is a specialized version of {@link MissingCardDecisionException} that handles cargo loading decision scenarios.
 *
 * <p>This exception generates a {@link GameStateLoadCargo} when creating the next game state,
 * allowing for cargo loading-specific decision handling logic.</p>
 */
public class MissingLoadCargoDecisionException extends MissingCardDecisionException {

    /**
     * Constructs a new MissingLoadCargoDecisionException with the specified message, remaining card, and player.
     *
     * @param message the detail message explaining why the cargo loading decision is missing
     * @param remainingCard the card that requires a cargo loading decision from the player
     * @param p the player who needs to make the cargo loading decision
     */
    public MissingLoadCargoDecisionException(String message, Card remainingCard, Player p) {
        super(message, remainingCard, p);
    }

    /**
     * Creates and returns the next game state to handle the missing cargo loading decision.
     * This method generates a GameStateLoadCargo that allows the player to make
     * the required cargo loading decision.
     *
     * @param game the current game instance
     * @param gd the current game data
     * @return a new GameStateLoadCargo for handling the missing cargo loading decision
     */
    @Override
    public GameStateDecision getNextState(Game game, GameData gd) {
        return new GameStateLoadCargo(game, gd, getCurrentPlayer());
    }
}