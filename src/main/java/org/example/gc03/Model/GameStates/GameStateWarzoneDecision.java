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
import org.example.gc03.Model.Tiles.DoubleEngine;
import org.example.gc03.utils.Position;

public class GameStateWarzoneDecision extends GameStateDecision {

    public GameStateWarzoneDecision(Game game, GameData gd, Player currentPlayer) {
        super(game, gd, currentPlayer);
        for (Player player : gd.getAllPlayers()) {
            player.notifyUpdate(new ClientCommandUpdateState("WARZONE_DECISION"));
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
        if(currentPlayer != null) {
            if (!currentPlayer.getUsername().equals(playerName)) {
                return;
            }
        }
        Player p = gd.getPlayerByName(playerName);
        if(p.isAlive() && !p.getDecisionManager().getCannonPowerDone()) {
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
            if(!p.isAlive()) p.notifyUpdate(new ClientCommandShowError("Error", "You are out of the race"));
            else p.notifyUpdate(new ClientCommandShowError("Error", "You have already declared cannon power"));
        }

    }

    /**
     * Receives the player's confirmation for cannon power.
     * Updates the decision manager and resumes card play.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if the target is not found
     */
    public void receiveCannonPowerDone(String playerName) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(p.isAlive() && !p.getDecisionManager().getCannonPowerDone()) {
            p.getDecisionManager().setCannonPowerDone();
            transition(p);
        }
        else{
            if(!p.isAlive()) p.notifyUpdate(new ClientCommandShowError("Error", "You are out of the race"));
            else p.notifyUpdate(new ClientCommandShowError("Error", "You have already declared cannon power"));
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
            if (!currentPlayer.getUsername().equals(playerName)) {
                return;
            }
        }
        Player p = gd.getPlayerByName(playerName);
        if(p.isAlive() && !p.getDecisionManager().getEnginePowerDone()) {
            BatteryComponent b = p.getShip().getBatteryComponents().inverseGet(bp);
            DoubleEngine e = p.getShip().getDoubleEngines().inverseGet(ep);
            if (b != null && e != null) {
                e.use();
                b.consumeBattery();
                int remainingBatteries = p.getShip().getBatteryComponents().inverseGet(bp).getRemainingBatteries();
                for (Player pl : gd.getAllPlayers()) {
                    pl.notifyUpdate(new ClientCommandUpdateBatteries(bp, remainingBatteries, p.getUsername()));
                }
            }
        }
        else{
            if(!p.isAlive()) p.notifyUpdate(new ClientCommandShowError("Error", "You are out of the race"));
            else p.notifyUpdate(new ClientCommandShowError("Error", "You have already declared engine power"));
        }
    }

    /**
     * Receives the player's confirmation for engine power.
     * Updates the decision manager and resumes card play.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if the target is not found
     */
    public void receiveEnginePowerDone(String playerName) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(p.isAlive() && !p.getDecisionManager().getEnginePowerDone()) {
            p.getDecisionManager().setEnginePowerDone();
            transition(p);
        }
        else{
            if(!p.isAlive()) p.notifyUpdate(new ClientCommandShowError("Error", "You are out of the race"));
            else p.notifyUpdate(new ClientCommandShowError("Error", "You have already declared engine power"));
        }

    }

    /**
     * Handles the transition to the previous game state, in order to resume the last card stopped.
     * This action is performed only if all the players have set the decisions. In fact, otherwise, the decorators set this state again as the current one.
     *
     * @param p player who has set the decisions
     */
    private void transition(Player p) {
        if(p.getDecisionManager().getCannonPowerDone() && p.getDecisionManager().getEnginePowerDone()) {
            this.nextState(prevState);
            prevState.resumePlayCard(currentPlayer);
        }
    }
}
