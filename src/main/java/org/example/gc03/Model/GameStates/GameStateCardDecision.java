package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateBatteries;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateState;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Tiles.BatteryComponent;
import org.example.gc03.Model.Tiles.DoubleCannon;
import org.example.gc03.Model.Tiles.DoubleEngine;
import org.example.gc03.Model.Tiles.ShieldGenerator;
import org.example.gc03.utils.Position;

import java.util.List;

/**
 * Represents the state responsible for collecting and handling player decisions required by certain cards.
 * 
 * This state is entered when a card effect requires a player to make a decision (e.g., choosing a planet
 * or accepting a reward). It ensures only the correct player can make the decision, updates the game state accordingly,
 * and resumes card play after the decision is made.
 */
public class GameStateCardDecision extends GameStateDecision {

    /**
     * Constructs a GameStateCardDecision with references to the game, its data, and the current player required to make a decision.
     * Notifies all players that a decision is required.
     *
     * @param game the main game logic
     * @param gd the game data model
     * @param currentPlayer the player required to make a decision
     */
    public GameStateCardDecision(Game game, GameData gd, Player currentPlayer) {
        super(game, gd, currentPlayer);
        for (Player player : gd.getAllPlayers()) {
            player.notifyUpdate(new ClientCommandUpdateState("DECISION"));
        }
    }

    /**
     * Receives the player's decision for planet index. Only the current player can make this decision.
     * Updates the decision manager and resumes card play.
     *
     * @param playerName the name of the player
     * @param dec the decision index
     * @throws ResourceNotFoundException if the target is not found
     * @throws InvalidArgumentException if the player is not the current player or the decision is invalid
     */
    public void receivePlanetIndexDecision(String playerName, int dec) throws ResourceNotFoundException, InvalidArgumentException {
        if(currentPlayer != null) {
            Player p = gd.getPlayerByName(playerName);
            if (currentPlayer.getUsername().equals(playerName)) { //checks if the player who has decided is the right one
                p.getDecisionManager().setPlanetIndex(dec);

                this.nextState(prevState);
                prevState.resumePlayCard(currentPlayer);
            } else {
                p.notifyUpdate(new ClientCommandShowError("Error", "This decision is up to someone else"));
            }
        }
    }

    /**
     * Receives the player's decision to accept or decline a reward. Only the current player can decide.
     * Updates the decision manager and resumes card play.
     *
     * @param playerName the name of the player
     * @param accepted true if the reward is accepted
     * @throws ResourceNotFoundException if the target is not found
     */
    public void setGainReward(String playerName, boolean accepted) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(currentPlayer != null) {
            if (!currentPlayer.getUsername().equals(playerName)) {
                p.notifyUpdate(new ClientCommandShowError("Error", "This decision is up to someone else"));
                return;
            }
        }
        p.getDecisionManager().setGainReward(accepted);
        this.nextState(prevState);
        prevState.resumePlayCard(currentPlayer);
    }

    /**
     * Displays the current state of the game board.
     */
    public void displayBoard() {
        gd.displayBoard();
    }

    /**
     * Displays the ship for the specified player.
     *
     * @param playerName the name of the player
     * @throws InvalidArgumentException if the player is invalid
     * @throws ResourceNotFoundException if the target is not found
     */
    public void displayShip(String playerName) throws InvalidArgumentException, ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        p.getShip().displayShip();
    }

}
