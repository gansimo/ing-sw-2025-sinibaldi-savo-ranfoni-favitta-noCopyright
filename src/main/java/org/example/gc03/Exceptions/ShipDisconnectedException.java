package org.example.gc03.Exceptions;

import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.GameStates.GameStateCrewDecision;
import org.example.gc03.Model.GameStates.GameStateDecision;
import org.example.gc03.Model.GameStates.GameStateFixShip;
import org.example.gc03.Model.Player;

/**
 * Exception thrown when a ship becomes disconnected and requires a player decision to fix it.
 * This is a specialized version of {@link MissingCardDecisionException} that handles ship disconnection scenarios.
 *
 * <p>This exception generates a {@link GameStateFixShip} when creating the next game state,
 * allowing the player to attempt to repair the disconnected ship. This exception is thrown in two main cases:</p>
 *
 * <ul>
 *     <li>The ship is constructed in a bad way, so after the ShipBuilding, before starting playing cards it
 *     is required to fix all the ships of the players</li>
 *     <li>After a meteorite attack the ship turns to be disconnected</li>
 * </ul>
 */
public class ShipDisconnectedException extends MissingCardDecisionException{

    /**
     * Constructs a new ShipDisconnectedException with the specified message, remaining card, and player.
     *
     * @param message the detail message explaining the ship disconnection
     * @param remainingCard the card that caused or is related to the ship disconnection
     * @param player the player who needs to fix the disconnected ship
     */
    public ShipDisconnectedException(String message, Card remainingCard, Player player) {
        super(message, remainingCard, player);
    }

    /**
     * Creates and returns the next game state to handle the ship disconnection.
     * This method generates a GameStateFixShip that allows the player to attempt
     * to repair the disconnected ship.
     *
     * @param game the current game instance
     * @param gd the current game data
     * @return a new GameStateFixShip for handling the ship repair decision
     */
    @Override
    public GameStateDecision getNextState(Game game, GameData gd) {
        return new GameStateFixShip(game, gd, getCurrentPlayer());
    }
}