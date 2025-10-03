package org.example.gc03.Exceptions;

import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.GameStates.GameStateDecision;
import org.example.gc03.Model.GameStates.GameStateEngineDecision;
import org.example.gc03.Model.GameStates.GameStateShieldDecision;
import org.example.gc03.Model.Player;

public class MissingShieldDecisionException extends MissingCardDecisionException {
  /**
   * Constructs a new MissingShieldDecisionException with the specified message, remaining card, and player.
   *
   * @param message the detail message explaining why the card decision is missing
   * @param remainingCard the card that requires a decision from the player
   * @param player the player who needs to make the decision
   */
  public MissingShieldDecisionException(String message, Card remainingCard, Player player) {
    super(message, remainingCard, player);
  }

  /**
   * Creates and returns the next game state to handle the missing card decision.
   * This method generates a GameStateShieldDecision that allows the player to make
   * the required decision.
   *
   * @param game the current game instance
   * @param gd the current game data
   * @return a new GameStateShieldDecision for handling the missing decision
   */
  @Override
  public GameStateDecision getNextState(Game game, GameData gd) {
    return new GameStateShieldDecision(game, gd, getCurrentPlayer());
  }
}
