package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.*;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.*;
import org.example.gc03.Model.Tiles.Cabin;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the state immediately after ship building, where players must ensure their ships are valid.
 * 
 * In this state, the game checks for invalid ship configurations, such as incompatible junctions or disconnected islands.
 * Players can remove tiles or choose a valid sub-ship to fix their ships. When all ships are valid, the game transitions
 * to the next phase (either card play or crew setup, depending on the game level and ship contents).
 */
public class GameStateCheckShips extends GameState{

    /**
     * Constructs a GameStateCheckShips with references to the game and its data.
     *
     * @param game the main game logic
     * @param gd   the game data model
     */
    public GameStateCheckShips(Game game, GameData gd) {
        super(game, gd);
    }

    /**
     * Checks all ships for validity. If any are invalid, notifies players to fix their ships.
     * If all are valid, transitions to the next state (card play or crew setup).
     */
    public void check(){
        boolean allValid = checkShips();
        if(!allValid) {
            for (Player player : gd.getAllPlayers()) {
                player.notifyUpdate(new ClientCommandShowInfo("Ship Fix", "It seems that the ships aren't well built... Let's fix them!"));
            }
        }
    }

    /**
     * Checks if all ships are well built. Notifies players of their sub-ships and updates ship state.
     * If all ships are valid, transitions to the next state. Otherwise, allows further fixing.
     *
     * @return true if all ships are valid, false otherwise
     */
    public boolean checkShips(){
        boolean allValid = true;
        for(Player p : gd.getAllPlayers()) {
            allValid = p.getShip().isShipWellBuilt() && allValid;
            p.notifyUpdate(new ClientCommandUpdateSubShips(p.getShip().getSubShipRadix(), p.getUsername()));
        }
        if(allValid) {
            int totalValidAlienCabins = 0;
            for(Player p : gd.getAllPlayers()) {
                List<Position> cabinPositions = p.getShip().getCabins().getInverseMap();
                List<Position> batteriesPositions = p.getShip().getBatteryComponents().getInverseMap();
                for(Player toSend : gd.getAllPlayers()) {
                    for (Position cabinPosition : cabinPositions) {
                        toSend.notifyUpdate(new ClientCommandUpdateHumans(cabinPosition, 2, p.getUsername()));
                    }
                    for (Position batteriesPosition : batteriesPositions) {
                        toSend.notifyUpdate(new ClientCommandUpdateBatteries(batteriesPosition, p.getShip().getBatteryComponents().inverseGet(batteriesPosition).getRemainingBatteries(), p.getUsername()));
                    }
                }
                for (Cabin c : p.getShip().getCabins().getDefaultMap()) {
                    if (p.getShip().isRightLifeSupportSystemAround(c, AlienType.PURPLE) || p.getShip().isRightLifeSupportSystemAround(c, AlienType.YELLOW)) {
                        totalValidAlienCabins++;
                    }
                }
            }
            if(gd.getLevel() == 0 || totalValidAlienCabins == 0) {
                for(Player player: gd.getAllPlayers()){
                    if(player.getShip().getNumCrew() == 0){
                        player.setIsAlive(false);
                        gd.update(player);
                    }
                    player.notifyUpdate(new ClientCommandShowInfo("Checking ships", "The ships are all well built! Let's play the cards!"));
                    player.notifyUpdate(new ClientCommandUpdateState("CARD"));
                }
                GameStatePlayCard s = new GameStatePlayCard(game, gd);
                this.nextState(s);
                s.drawCard();
            }
            else{
                for(Player player: gd.getAllPlayers()){
                    if(player.getShip().getNumCrew() == 0){
                        player.setIsAlive(false);
                        gd.update(player);
                    }
                    player.notifyUpdate(new ClientCommandUpdateState("CREW"));
                    player.notifyUpdate(new ClientCommandShowInfo("Checking ships", "The ships are all well built! Let's set the crew!"));
                }
                this.nextState(new GameStateSetCrew(game, gd));
            }
        }
        return allValid;
    }

    /**
     * Allows a player to remove a tile from their ship if the ship is not well built. Notifies all players of the update.
     * After removal, re-checks all ships for validity.
     *
     * @param playerName the name of the player
     * @param pos the position of the tile to remove
     * @throws ResourceNotFoundException if the player is not found
     */
    public void removeTile(String playerName, Position pos) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if (!p.getShip().isShipWellBuilt()){
            p.getShip().removeTile(pos);
            for(Player player : gd.getAllPlayers()) {
                player.notifyUpdate(new ClientCommandUpdateShip(pos.getX(), pos.getY(), -1, p.getUsername(), Orientation.TOP));
            }
        }

        checkShips();
    }

    /**
     * Allows a player to choose a valid sub-ship (island) if their ship is disconnected. Notifies all players of the update.
     * After selection, re-checks all ships for validity.
     *
     * @param playerName the name of the player
     * @param index the index of the sub-ship to keep
     * @throws ResourceNotFoundException if the player is not found
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    public void chooseSubShip(String playerName, int index) throws ResourceNotFoundException, IndexOutOfBoundsException{
        Player p = gd.getPlayerByName(playerName);
        List<Position> toBeRemoved = p.getShip().chooseSubShip(index);

        for(Player player : gd.getAllPlayers()) {
            for(Position pos : toBeRemoved) {
                player.notifyUpdate(new ClientCommandUpdateShip(pos.getX(), pos.getY(), -1, p.getUsername(), Orientation.TOP));
            }
        }

        checkShips(); //if all ships are well-built game goes to the next state
    }

    /**
     * Displays the current state of the game board.
     */
    public void displayBoard() {
        gd.displayBoard();
    }

    /**
     * Prints the ship for the specified player using the provided proxy.
     *
     * @param playerName the name of the player
     * @param playerProxy the proxy for player communication
     * @throws ResourceNotFoundException if the player is not found
     */
    public void printShip(String playerName, PlayerProxy playerProxy) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        p.getShip().printShip(playerProxy);
    }
}
