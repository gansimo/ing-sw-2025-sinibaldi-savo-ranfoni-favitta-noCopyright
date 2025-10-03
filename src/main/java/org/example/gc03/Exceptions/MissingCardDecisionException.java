package org.example.gc03.Exceptions;

import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.GameStates.GameStateCardDecision;
import org.example.gc03.Model.GameStates.GameStateDecision;
import org.example.gc03.Model.Player;

/**
 * Exception thrown when a player needs to make a card decision but the decision is missing or incomplete.
 * This exception captures the context needed to resume the game by providing information about
 * the remaining card and the player who needs to make the decision.
 *
 * The MissingDecision-Exception are the key exception on which are based the cards and their working
 *
 * <p>This exception includes helper methods to access the game context and generate the appropriate
 * next game state for handling the missing decision.</p>
 */
public class MissingCardDecisionException extends Exception {
    /** The card that requires a decision from the player. */
    private final Card remainingCard;

    /** The player who needs to make the card decision. */
    private final Player player;

    /**
     * Constructs a new MissingCardDecisionException with the specified message, remaining card, and player.
     *
     * @param message the detail message explaining why the card decision is missing
     * @param remainingCard the card that requires a decision from the player
     * @param player the player who needs to make the decision
     */
    public MissingCardDecisionException(String message, Card remainingCard, Player player) {
        super(message);
        this.remainingCard = remainingCard;
        this.player = player;
    }

    /**
     * Returns the card that requires a decision from the player.
     *
     * @return the remaining card that needs a decision
     */
    public Card getRemainingCard() {
        return remainingCard;
    }

    /**
     * Returns the player who needs to make the card decision.
     *
     * @return the current player who must make a decision
     */
    public Player getCurrentPlayer() {
        return player;
    }

    /**
     * Creates and returns the next game state to handle the missing card decision.
     * This method generates a GameStateCardDecision that allows the player to make
     * the required decision.
     *
     * @param game the current game instance
     * @param gd the current game data
     * @return a new GameStateCardDecision for handling the missing decision
     */
    public GameStateDecision getNextState(Game game, GameData gd) {
        return new GameStateCardDecision(game, gd, player);
    }
}