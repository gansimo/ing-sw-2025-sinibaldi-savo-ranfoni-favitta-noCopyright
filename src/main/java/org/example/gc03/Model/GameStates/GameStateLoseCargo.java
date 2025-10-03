package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;
import org.example.gc03.utils.Position;
import org.example.gc03.utils.Pair;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Represents the state where a player must make decisions about losing cargo (boxes or batteries) as a penalty.
 * 
 * This state is entered when a player is required to lose cargo, typically as a result of a card effect. The player must
 * remove the most valuable boxes or batteries as required. The state ensures only the current player can perform removal actions.
 * When the penalty is resolved, the state transitions back to the previous card play state.
 */
public class GameStateLoseCargo extends GameStateDecision {

    /**
     * Constructs a GameStateLoseCargo with references to the game, its data, and the current player making loss decisions.
     *
     * @param game the main game logic
     * @param gd the game data model
     * @param currentPlayer the player making loss decisions
     */
    public GameStateLoseCargo(Game game, GameData gd, Player currentPlayer) {
        super(game, gd, currentPlayer);
        this.currentPlayer = currentPlayer;
    }

    /**
     * Removes a box from the player's ship at the specified position and index, if allowed. Only the most valuable boxes can be removed.
     * Updates the number of boxes to lose and checks if the penalty is resolved.
     *
     * @param playerName the name of the player
     * @param position the position to remove the box from
     * @param index the index of the box to remove
     * @throws ResourceNotFoundException if the target is not found
     * @throws InvalidArgumentException if the position or index is invalid or the box is not eligible for removal
     */
    public void removeBox(String playerName, Position position, int index) throws ResourceNotFoundException, InvalidArgumentException {
        Player p = gd.getPlayerByName(playerName);
        if(playerName.equals(currentPlayer.getUsername())){
            Pair<List<Pair<Position, Integer>>, Integer> mostPreciousBoxes = p.getShip().getMostPreciousBoxes();
            if(mostPreciousBoxes.getLeft() != null && mostPreciousBoxes.getLeft().contains(new Pair<>(position, index))){
                p.getShip().removeBox(position, index);
                p.getShip().setBoxesToLose(p.getShip().getBoxesToLose()-1);
                p.getShip().clearAvailableBoxes();
                transition(p);
            }// here is it possible to add some notification with exception about invalid preciousness of selected box
            else if (mostPreciousBoxes.getLeft() == null && mostPreciousBoxes.getRight() == 0) {
                p.getShip().setBoxesToLose(0);
                p.getShip().clearAvailableBoxes();
                transition(p);
            }
            else if(mostPreciousBoxes.getLeft() == null && mostPreciousBoxes.getRight() > 0) {
                transition(p);
            }
        }
        else{
            p.notifyUpdate(new ClientCommandShowError("Remove not permitted", "You are not the currentPlayer"));
        }

    }

    /**
     * Removes batteries from the player's ship at the specified position, if allowed. Only performed if there are no valuable boxes left.
     * Updates the number of boxes to lose and checks if the penalty is resolved.
     *
     * @param playerName the name of the player
     * @param position the position to remove batteries from
     * @param quantity the number of batteries to remove
     * @throws ResourceNotFoundException if the target is not found
     */
    public void removeBatteries(String playerName, Position position, int quantity) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(playerName.equals(currentPlayer.getUsername())){
            Pair<List<Pair<Position, Integer>>, Integer> mostPreciousBoxes = p.getShip().getMostPreciousBoxes();
            if(mostPreciousBoxes.getLeft() == null && mostPreciousBoxes.getRight() > 0){
                if(p.getShip().getTotalBatteries() >= quantity){
                    List<Pair<Position, Integer>> remainingBatteries = p.getShip().getAllRemainingBatteries();
                    for(Pair<Position, Integer> b : remainingBatteries){
                        if(b.getLeft().equals(position) && b.getRight() >= quantity){
                            p.getShip().setBoxesToLose(p.getShip().getBoxesToLose() - p.getShip().removeBatteries(position,quantity));
                            break;
                        }
                    }
                    //if(remainingBatteries.contains(new Pair<>(position, quantity))){
                    //    p.getShip().setBoxesToLose(p.getShip().getBoxesToLose() - p.getShip().removeBatteries(position,quantity));
                    //}
                }
                else{
                    p.getShip().setBoxesToLose(0);
                    p.getShip().clearAvailableBoxes();
                }

                transition(p);
            }
            else if (mostPreciousBoxes.getLeft() == null && mostPreciousBoxes.getRight() == 0) {
                p.getShip().setBoxesToLose(0);
                p.getShip().clearAvailableBoxes();
                transition(p);
            }
        }
        else{
            p.notifyUpdate(new ClientCommandShowError("Remove not permitted", "You are not the currentPlayer"));
        }

    }

    /**
     * Checks if the player has completed all cargo loss requirements and, if so, transitions back to the previous card play state.
     *
     * @param p the player to check
     */
    public void transition(Player p){
        List<Box> boxes = new java.util.ArrayList<>(p.getShip().getCargoHolds().defaultKeySet()
                .stream()
                .flatMap(x -> Arrays.stream(x.getBoxes()))
                .toList());
        boxes.addAll(p.getShip().getRestrictedCargoHolds().defaultKeySet()
                .stream()
                .flatMap(x -> Arrays.stream(x.getBoxes()))
                .toList());
        boxes = boxes.stream()
                .filter(Objects::nonNull)
                .toList();
        if((p.getShip().getCargoToLose() == 0 && p.getShip().getAvailableBoxes().isEmpty()) || p.getShip().getTotalBatteries() + boxes.size() == 0){
            p.getShip().setBoxesToLose(0);
            p.getShip().clearAvailableBoxes();
            this.nextState(prevState);
            prevState.resumePlayCard(currentPlayer);
        }
    }

}
