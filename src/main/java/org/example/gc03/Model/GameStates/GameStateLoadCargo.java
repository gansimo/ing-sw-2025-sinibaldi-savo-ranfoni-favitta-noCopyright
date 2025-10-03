package org.example.gc03.Model.GameStates;

import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;
import org.example.gc03.utils.Position;

/**
 * Represents the state where a player must make decisions about loading, switching, or discarding cargo boxes as a reward.
 * 
 * This state is entered when a player receives a box reward (e.g., from a planet card) and must decide how to manage their cargo.
 * The player can add boxes, switch boxes between positions, remove boxes, or finish loading. The state transitions back to the
 * previous card play state when all cargo decisions are complete.
 */
public class GameStateLoadCargo extends GameStateDecision {

    /**
     * Constructs a GameStateLoadCargo with references to the game, its data, and the current player making cargo decisions.
     *
     * @param game the main game logic
     * @param gd the game data model
     * @param currentPlayer the player making cargo decisions
     */
    public GameStateLoadCargo(Game game, GameData gd, Player currentPlayer) {
        super(game, gd, currentPlayer);
        this.currentPlayer = currentPlayer;
    }

    /**
     * Adds a box to the player's ship at the specified position and index, if allowed.
     *
     * @param playerName the name of the player
     * @param position the position to add the box
     * @param index the index for the box
     * @throws ResourceNotFoundException if the target is not found
     * @throws CapacityException if the cargo is full
     * @throws InvalidArgumentException if the position or index is invalid
     */
    public void addBox(String playerName, Position position, int index) throws ResourceNotFoundException, CapacityException, InvalidArgumentException, InvalidArgumentException {
        Player p = gd.getPlayerByName(playerName);
        if(playerName.equals(currentPlayer.getUsername())){
            p.getShip().gainBox(position, index);
        }
    }

    /**
     * Switches boxes between two positions in the player's ship, if allowed.
     *
     * @param playerName the name of the player
     * @param source the source position
     * @param s the index in the source
     * @param dest the destination position
     * @param d the index in the destination
     * @throws ResourceNotFoundException if the 
     * @throws InvalidArgumentException if the positions or indices are invalid
     * @throws CapacityException if the switch is not allowed
     */
    public void switchBoxes(String playerName, Position source, int s, Position dest, int d) throws ResourceNotFoundException, InvalidArgumentException, CapacityException, InvalidArgumentException, InvalidArgumentException {
        Player p = gd.getPlayerByName(playerName);
        if(playerName.equals(currentPlayer.getUsername())){
            p.getShip().switchBoxes(source, s, dest, d);
            //transition(p);
        }
    }

    /**
     * Removes a box from the player's ship at the specified position and index, if allowed.
     *
     * @param playerName the name of the player
     * @param position the position to remove the box from
     * @param index the index of the box to remove
     * @throws ResourceNotFoundException if the 
     * @throws InvalidArgumentException if the position or index is invalid
     */
    public void removeBox(String playerName, Position position, int index) throws ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException {
        Player p = gd.getPlayerByName(playerName);
        if(playerName.equals(currentPlayer.getUsername())){
            p.getShip().removeBox(position, index);
        }
    }

    /**
     * Marks the player's cargo loading as done, clears available boxes, and checks if all cargo decisions are complete.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if the 
     */
    public void loadCargoDone(String playerName) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(playerName.equals(currentPlayer.getUsername())) {
            p.getShip().clearAvailableBoxes();
            transition(p);
        }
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
     * @throws ResourceNotFoundException if the 
     */
    public void displayShip(String playerName) throws InvalidArgumentException, ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        p.getShip().displayShip();
    }

    /**
     * Checks if the player has completed all cargo decisions and, if so, transitions back to the previous card play state.
     *
     * @param p the player to check
     */
    public void transition(Player p){
        if(p.getShip().getCargoToLose() == 0 && p.getShip().getAvailableBoxes().isEmpty()){
            this.nextState(prevState);
            prevState.resumePlayCard(currentPlayer);
        }
    }

}
