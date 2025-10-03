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
import org.example.gc03.Model.Tiles.ShieldGenerator;
import org.example.gc03.utils.Position;

/**
 * Represents the state where a player must make decisions about activating shield generators and confirming shield use.
 * 
 * This state is entered when a card effect or game event requires a player to use a shield generator or confirm shield use.
 * Only the current player can perform these actions, and the state ensures proper updates and transitions.
 */
public class GameStateShieldDecision extends GameStateDecision{

    /**
     * Constructs a GameStateShieldDecision with references to the game, its data, and the current player making shield decisions.
     * Notifies all players that a shield decision is required.
     *
     * @param game the main game logic
     * @param gd the game data model
     * @param currentPlayer the player making shield decisions
     */
    public GameStateShieldDecision(Game game, GameData gd, Player currentPlayer) {
        super(game, gd, currentPlayer);
        for (Player player : gd.getAllPlayers()) {
            player.notifyUpdate(new ClientCommandUpdateState("SHIELD_DECISION"));
        }
    }

    /**
     * Activates a shield generator for the current player, consuming a battery and updating the state.
     *
     * @param playerName the name of the player
     * @param sp the position of the shield generator
     * @param bp the position of the battery
     * @throws ResourceNotFoundException if the target is not found
     * @throws org.example.gc03.Exceptions.IllegalStateException if the player is not the current player or the activation is invalid
     */
    public void activateShield(String playerName, Position sp, Position bp) throws ResourceNotFoundException, IllegalStateException {
        if(currentPlayer != null) {
            if (!currentPlayer.getUsername().equals(playerName)) {
                return;
            }
        }
        Player p = gd.getPlayerByName(playerName);
        if(p.isAlive()) {
            BatteryComponent b = p.getShip().getBatteryComponents().inverseGet(bp);
            ShieldGenerator s =  p.getShip().getShieldGenerators().inverseGet(sp);
            if(s != null && b != null) {
                s.use();
                b.consumeBattery();
                int remainingBatteries = p.getShip().getBatteryComponents().inverseGet(bp).getRemainingBatteries();
                for(Player pl : gd.getAllPlayers()) {
                    pl.notifyUpdate(new ClientCommandUpdateBatteries(bp, remainingBatteries, p.getUsername()));
                }
            }
        }
    }

    /**
     * Receives the player's confirmation for shield. Only the current player can confirm.
     * Updates the decision manager and resumes card play.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if the target is not found
     */
    public void receiveShieldDone(String playerName) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(currentPlayer != null) {
            if (!currentPlayer.getUsername().equals(playerName)) {
                p.notifyUpdate(new ClientCommandShowError("Error", "This decision is up to someone else"));
                return;
            }
        }
        if(p.isAlive()) {
            p.getDecisionManager().setShieldDone();

            this.nextState(prevState);
            prevState.resumePlayCard(currentPlayer);
        }
        else{
            p.notifyUpdate(new ClientCommandShowError("Error", "You are out of the race"));
        }
    }
}
