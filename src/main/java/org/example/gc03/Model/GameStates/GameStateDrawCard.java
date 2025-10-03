package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;

import java.util.ArrayList;

/**
 * Represents the state where the drawn card is shown to players before it is played.
 * 
 * This state gives players time to view and understand the card's effects before proceeding.
 * Only the current leader (currentPlayer) can confirm and proceed to play the card, after which
 * the game transitions back to the card play state. If another player tries to proceed, they are shown an error.
 */
public class GameStateDrawCard extends GameState{
    /**
     * The previous card play state to return to after the card is viewed.
     */
    private GameStatePlayCard prevState;
    /**
     * The player who is currently the leader and allowed to proceed.
     */
    private Player currentPlayer;

    /**
     * Constructs a GameStateDrawCard with references to the game, its data, the previous state, and the current player.
     *
     * @param game the main game logic
     * @param gd the game data model
     * @param prevState the previous card play state
     * @param currentPlayer the player who is the leader for this card
     */
    public GameStateDrawCard(Game game, GameData gd, GameStatePlayCard prevState, Player currentPlayer) {
        super(game, gd);
        this.prevState = prevState;
        this.currentPlayer = currentPlayer;
    }

    /**
     * Allows the current leader to proceed to play the drawn card. If another player tries, shows an error.
     *
     * @param senderName the name of the player attempting to proceed
     * @throws ResourceNotFoundException if the player is not found
     */
    public void playDrawnCard(String senderName) throws ResourceNotFoundException {
        if(gd.getPlayerByName(senderName).equals(currentPlayer)) {
            this.nextState(prevState);
            prevState.playCard();
        }
        else {
            gd.getPlayerByName(senderName).notifyUpdate(new ClientCommandShowError("Draw error","You are not the leader!"));
        }
    }
}
