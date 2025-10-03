package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;

import java.util.List;

/**
 * Generic base class for game states that require a player decision.
 * 
 * This class extends GameState and holds references to the current player who must make a decision
 * and the previous card play state to return to after the decision is handled. Specific decision states
 * (such as cargo, crew, or ship fixing) extend this class to implement their own logic.
 */
public class GameStateDecision extends GameState {
    /**
     * The player currently required to make a decision in this state.
     */
    protected Player currentPlayer;
    /**
     * The previous card play state to return to after the decision is handled.
     */
    protected GameStatePlayCard prevState;

    /**
     *  The list of the players that decided to abandon the race but that have to finish the current card
     */
    protected List<Player> playersToKill;

    /**
     * Constructs a GameStateDecision with references to the game, its data, and the current player making a decision.
     *
     * @param game the main game logic
     * @param gd the game data model
     * @param currentPlayer the player making a decision
     */
    public GameStateDecision(Game game, GameData gd, Player currentPlayer) {
        super(game, gd);
        this.currentPlayer = currentPlayer;
    }

    /**
     * Sets the previous card play state to return to after the decision is handled.
     *
     * @param prevState the previous card play state
     */
    public void setPrevState(GameStatePlayCard prevState) {this.prevState = prevState;}

    public void setPlayersToKill(List<Player> playersToKill) {
        this.playersToKill = playersToKill;
    }

    /**
     * Marks the specified player to be eliminated after the card is played.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if the player is not found
     */
    public void abandon(String playerName) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(playersToKill != null) {
            playersToKill.add(p);
            p.notifyUpdate(new ClientCommandShowInfo("Mission abort received!", "... but first you have to complete the current card!\nThe other truckers won't let you run away so easily!"));
        }
    }

}
