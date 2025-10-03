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
import org.example.gc03.Model.Tiles.DoubleEngine;
import org.example.gc03.utils.Position;

/**
 * Represents the state where a player must make decisions about activating double engines and confirming engine power.
 * 
 * This state is entered when a card effect or game event requires a player to use a double engine or confirm engine power.
 * Only the current player can perform these actions, and the state ensures proper updates and transitions.
 */
public class GameStateEngineDecision extends GameStateDecision {

    /**
     * Constructs a GameStateEngineDecision with references to the game, its data, and the current player making engine decisions.
     * Notifies all players that an engine decision is required.
     *
     * @param game the main game logic
     * @param gd the game data model
     * @param currentPlayer the player making engine decisions
     */
    public GameStateEngineDecision(Game game, GameData gd, Player currentPlayer) {
        super(game, gd, currentPlayer);
        for (Player player : gd.getAllPlayers()) {
            player.notifyUpdate(new ClientCommandUpdateState("ENGINE_DECISION"));
        }
    }

    /**
     * Activates a double engine for the current player, consuming a battery and updating the state.
     *
     * @param playerName the name of the player
     * @param ep the position of the double engine
     * @param bp the position of the battery
     * @throws ResourceNotFoundException if the target is not found
     * @throws org.example.gc03.Exceptions.IllegalStateException if the player is not the current player or the activation is invalid
     */
    public void activateDoubleEngine(String playerName, Position ep, Position bp) throws ResourceNotFoundException, IllegalStateException {
        if(currentPlayer != null) {
            Player p = gd.getPlayerByName(playerName);
            if (currentPlayer.getUsername().equals(playerName)) {

                BatteryComponent b = p.getShip().getBatteryComponents().inverseGet(bp);
                DoubleEngine e = p.getShip().getDoubleEngines().inverseGet(ep);
                if(b != null && e != null) {
                    e.use();
                    b.consumeBattery();
                    int remainingBatteries = p.getShip().getBatteryComponents().inverseGet(bp).getRemainingBatteries();
                    for(Player pl : gd.getAllPlayers()) {
                        pl.notifyUpdate(new ClientCommandUpdateBatteries(bp, remainingBatteries, p.getUsername()));
                    }
                }
            }
        }
    }

    /**
     * Receives the player's confirmation for engine power. Only the current player can confirm.
     * Updates the decision manager and resumes card play.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if the target is not found
     */
    public void receiveEnginePowerDone(String playerName) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(currentPlayer != null) {
            if (!currentPlayer.getUsername().equals(playerName)) {
                p.notifyUpdate(new ClientCommandShowError("Error", "This decision is up to someone else"));
                return;
            }
        }
        if(p.isAlive()) {
            p.getDecisionManager().setEnginePowerDone();

            this.nextState(prevState);
            prevState.resumePlayCard(currentPlayer);
        }
        else{
            p.notifyUpdate(new ClientCommandShowError("Error", "You are out of the race"));
        }

    }
}
