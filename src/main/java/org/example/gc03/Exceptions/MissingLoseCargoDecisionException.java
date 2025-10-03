package org.example.gc03.Exceptions;

import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.GameStates.GameStateCrewDecision;
import org.example.gc03.Model.GameStates.GameStateDecision;
import org.example.gc03.Model.GameStates.GameStateLoseCargo;
import org.example.gc03.Model.Player;

/**
 * Exception thrown when a player needs to make a cargo loss decision but the decision is missing or incomplete.
 * This is a specialized version of {@link MissingCardDecisionException} that handles cargo loss decision scenarios.
 *
 * <p>This exception generates a {@link GameStateLoseCargo} when creating the next game state,
 * allowing for cargo loss-specific decision handling logic.</p>
 */
public class MissingLoseCargoDecisionException extends MissingCardDecisionException {

    /**
     * Constructs a new MissingLoseCargoDecisionException with the specified message, card, and player.
     *
     * @param message the detail message explaining why the cargo loss decision is missing
     * @param card the card that requires a cargo loss decision from the player
     * @param player the player who needs to make the cargo loss decision
     */
    public MissingLoseCargoDecisionException(String message, Card card, Player player) {
        super(message, card, player);
    }

    /**
     * Creates and returns the next game state to handle the missing cargo loss decision.
     * This method generates a GameStateLoseCargo that allows the player to make
     * the required cargo loss decision.
     *
     * @param game the current game instance
     * @param gd the current game data
     * @return a new GameStateLoseCargo for handling the missing cargo loss decision
     */
    @Override
    public GameStateDecision getNextState(Game game, GameData gd) {
        return new GameStateLoseCargo(game, gd, getCurrentPlayer());
    }
}