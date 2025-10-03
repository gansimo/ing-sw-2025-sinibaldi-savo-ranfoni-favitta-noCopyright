package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateBatteries;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateState;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Tiles.BatteryComponent;
import org.example.gc03.Model.Tiles.DoubleCannon;
import org.example.gc03.utils.Position;

/**
 * Represents the state where a player must make decisions about activating double cannons and confirming cannon power.
 * 
 * This state is entered when a card effect or game event requires a player to use a double cannon or confirm cannon power.
 * Only the current player can perform these actions, and the state ensures proper updates and transitions.
 */
public class GameStateCannonDecision extends GameStateDecision {

    /**
     * Constructs a GameStateCannonDecision with references to the game, its data, and the current player making cannon decisions.
     * Notifies all players that a cannon decision is required.
     *
     * @param game the main game logic
     * @param gd the game data model
     * @param currentPlayer the player making cannon decisions
     */
    public GameStateCannonDecision(Game game, GameData gd, Player currentPlayer) {
        super(game, gd, currentPlayer);
        for (Player player : gd.getAllPlayers()) {
            player.notifyUpdate(new ClientCommandUpdateState("CANNON_DECISION"));
        }
    }

    /**
     * Activates a double cannon for the current player, consuming a battery and updating the state.
     *
     * @param playerName the name of the player
     * @param cp the position of the double cannon
     * @param bp the position of the battery
     * @throws ResourceNotFoundException if the target is not found
     * @throws org.example.gc03.Exceptions.IllegalStateException if the player is not the current player or the activation is invalid
     */
    public void activateDoubleCannon(String playerName, Position cp, Position bp) throws ResourceNotFoundException, IllegalStateException {
        Player p = gd.getPlayerByName(playerName);
        if(currentPlayer != null) {
            if (!currentPlayer.getUsername().equals(playerName)) {
                p.notifyUpdate(new ClientCommandShowError("Error", "This decision is up to someone else"));
                return;
            }
        }
        if(p.isAlive()) {
            BatteryComponent b = p.getShip().getBatteryComponents().inverseGet(bp);
            DoubleCannon c = p.getShip().getDoubleCannons().inverseGet(cp);
            if(b != null && c != null) {
                c.use();
                b.consumeBattery();
                int remainingBatteries = p.getShip().getBatteryComponents().inverseGet(bp).getRemainingBatteries();
                for(Player pl : gd.getAllPlayers()) {
                    pl.notifyUpdate(new ClientCommandUpdateBatteries(bp, remainingBatteries, p.getUsername()));
                }
            }
        }
        else{
            p.notifyUpdate(new ClientCommandShowError("Error", "You are out of the race"));
        }
    }

    /**
     * Receives the player's confirmation for cannon power. Only the current player can confirm.
     * Updates the decision manager and resumes card play.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if the target is not found
     */
    public void receiveCannonPowerDone(String playerName) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(currentPlayer != null) {
            if (!currentPlayer.getUsername().equals(playerName)) {
                p.notifyUpdate(new ClientCommandShowError("Error", "This decision is up to someone else"));
                return;
            }
        }
        if(p.isAlive()) {
            p.getDecisionManager().setCannonPowerDone();
            this.nextState(prevState);
            prevState.resumePlayCard(currentPlayer);
        }
        else{
            p.notifyUpdate(new ClientCommandShowError("Error", "You are out of the race"));
        }

    }

}
