package org.example.gc03.Exceptions;

import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.GameStates.GameStateCrewDecision;
import org.example.gc03.Model.GameStates.GameStateDecision;
import org.example.gc03.Model.Player;

/**
 * Exception thrown when a player needs to make a crew-related card decision but the decision is missing or incomplete.
 * This is a specialized version of {@link MissingCardDecisionException} that handles crew-specific decision scenarios.
 *
 * <p>This exception generates a {@link GameStateCrewDecision} when creating the next game state,
 * allowing for crew-specific decision handling logic.</p>
 */
public class MissingCrewDecisionException extends MissingCardDecisionException {

    /**
     * Constructs a new MissingCrewDecisionException with the specified message, remaining card, and player.
     *
     * @param message the detail message explaining why the crew decision is missing
     * @param remainingCard the crew card that requires a decision from the player
     * @param player the player who needs to make the crew decision
     */
    public MissingCrewDecisionException(String message, Card remainingCard, Player player) {
        super(message, remainingCard, player);
    }

    /**
     * Creates and returns the next game state to handle the missing crew decision.
     * This method generates a GameStateCrewDecision that allows the player to make
     * the required crew-specific decision.
     *
     * @param game the current game instance
     * @param gd the current game data
     * @return a new GameStateCrewDecision for handling the missing crew decision
     */
    @Override
    public GameStateDecision getNextState(Game game, GameData gd) {
        return new GameStateCrewDecision(game, gd, getCurrentPlayer());
    }
}