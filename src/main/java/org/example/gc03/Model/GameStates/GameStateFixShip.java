package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.*;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.Player;
import org.example.gc03.utils.Position;

import java.util.List;

/**
 * Represents the state where a player must fix their ship after a card destroys a tile and causes a disconnection.
 * 
 * This state is entered when a ship becomes invalid (disconnected) due to a card effect. The player must remove tiles or
 * choose a sub-ship (island) to save in order to restore a valid ship. When the ship is valid, the state transitions back
 * to the previous card play state and resumes play.
 */
public class GameStateFixShip extends GameStateDecision {

    /**
     * Constructs a GameStateFixShip with references to the game, its data, and the current player fixing their ship.
     * Notifies all players if any ships are invalid and need fixing.
     *
     * @param game the main game logic
     * @param gd the game data model
     * @param currentPlayer the player fixing their ship
     */
    public GameStateFixShip(Game game, GameData gd, Player currentPlayer) {
        super(game,gd, currentPlayer);
        boolean allValid = checkShips();
        if(!allValid) {
            for (Player player : gd.getAllPlayers()) {
                player.notifyUpdate(new ClientCommandShowInfo("Ship Fix", "It seems that the ships aren't well built... Let's fix them!"));
            }
        }
    }

    /**
     * Checks if all ships are well built. Notifies players of their sub-ships and updates ship state.
     * If all ships are valid, transitions back to the previous card play state and resumes play.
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
            for(Player player: gd.getAllPlayers()){
                player.notifyUpdate(new ClientCommandShowInfo("Checking ships", "The ships are all well built! Let's play the cards!"));
            }
            this.nextState(prevState);
            prevState.resumePlayCard(currentPlayer);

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
