package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.ClientCommandUpdateHumans;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;
import org.example.gc03.utils.Position;

/**
 * Represents the state where a player must make decisions about losing crew members as a penalty.
 * 
 * This state is entered when a player is required to lose crew, typically as a result of a card effect. The player must
 * remove the required number of crew from specified positions. The state ensures only the current player can perform removal actions.
 * When the penalty is resolved or the player is eliminated, the state transitions back to the previous card play state.
 */
public class GameStateCrewDecision extends GameStateDecision {

    /**
     * Constructs a GameStateCrewDecision with references to the game, its data, and the current player making crew loss decisions.
     *
     * @param game the main game logic
     * @param gd the game data model
     * @param currentPlayer the player making crew loss decisions
     */
    public GameStateCrewDecision(Game game, GameData gd, Player currentPlayer) {
        super(game, gd, currentPlayer);
    }

    /**
     * Removes the specified quantity of crew from the given position for the player, if allowed. If the player loses all crew, they are eliminated.
     * When the penalty is resolved or the player is eliminated, transitions back to the previous card play state.
     *
     * @param playerName the name of the player
     * @param position the position to remove crew from
     * @param quant the quantity of crew to remove
     * @throws ResourceNotFoundException if the target is not found
     * @throws InvalidArgumentException if the position is invalid
     */
    public void removeCrew(String playerName, Position position, int quant) throws ResourceNotFoundException, InvalidArgumentException {
        Player p = gd.getPlayerByName(playerName);
        if(currentPlayer.getUsername().equals(playerName)) {
            for(int i = 0; i < quant; i++) {
                p.getShip().loseCrew(position);
                //p.notifyUpdate(new ClientCommandUpdateHumans(position, quant, p.getUsername()));
                if(p.getShip().getNumHumanCrew() == 0){
                    p.setIsAlive(false);
                    currentPlayer = gd.update(p);
                }
                if(p.getShip().getCrewToLose() == 0 || !p.isAlive() ){
                    this.nextState(prevState);
                    prevState.resumePlayCard(currentPlayer);
                }
            }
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
     * @throws ResourceNotFoundException if the target is not found
     */
    public void displayShip(String playerName) throws InvalidArgumentException, ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        p.getShip().displayShip();
    }

}
