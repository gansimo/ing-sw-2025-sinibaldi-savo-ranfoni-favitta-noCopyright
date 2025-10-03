package org.example.gc03.Model.Boards;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;
import org.example.gc03.utils.Pair;

/**
 * Abstract class representing a game board that manages player positions, movements, and state.
 * Handles the logic for adding, moving, and tracking players, including dead players, and provides
 * utility methods for subclasses to implement board-specific behavior.
 *
 * Implements Serializable for persistence.
 */
public abstract class Board implements Serializable {
    /**
     * List representing the positions on the board. Each index corresponds to a position and holds a Player or null if empty.
     */
    protected List<Player> boardPositions;
    /**
     * List of pairs representing board positions and their occupation status.
     * Each pair contains the position index (Integer) and a boolean indicating if it is occupied.
     */
    protected List<Pair<Integer, Boolean>> pos;
    /**
     * List of players who have been marked as dead and removed from the board.
     */
    private final List<Player> deadPlayers;
     //number of position of the board, does it change from a board to another

    /**
     * Constructs a Board with the specified number of positions.
     * Initializes the board positions and dead players list.
     *
     * @param totalPositions the total number of positions on the board
     */
    public Board(int totalPositions) {
        this.boardPositions = new ArrayList<>(totalPositions);
        this.deadPlayers = new ArrayList<>();
        this.pos = new ArrayList<>();

        for(int i=0; i<totalPositions; i++){
            boardPositions.add(null);
        }
    }

    /**
     * Adds a player to the board at the specified starting point if available.
     * Throws InvalidArgumentException if the starting point is already occupied.
     * Returns the initial order of players present at the starting positions.
     *
     * @param player the player to add
     * @param startingPoint the index of the starting position
     * @return list of players in the initial order at starting positions
     * @throws InvalidArgumentException if the starting point is not available
     */
    public List<Player> addPlayer(Player player, int startingPoint) throws InvalidArgumentException {
        List<Player> initialOrder = new ArrayList<>();
        if(!pos.stream().map(Pair::getLeft).collect(Collectors.toList()).contains(startingPoint)){
            throw new InvalidArgumentException("Invalid position");
        }
        for(int i = 0; i < pos.size(); i++){
            if(pos.get(i).getLeft().equals(startingPoint)){
                boolean occupied = pos.get(i).getRight();
                if(occupied) {
                    throw new InvalidArgumentException("starting point not available!");
                }
                boardPositions.set(startingPoint, player);
                pos.get(i).setRight(true);
            }

            Player p = boardPositions.get(pos.get(i).getLeft());
            if(p != null) {
                initialOrder.add(p);
            }

        }


        return initialOrder;
    }

    //abstract public void addPlayers(List<Player> players);
    /**
     * Returns a list of players in the order starting from the specified first player, wrapping around the board.
     * Dead players are appended at the end of the list.
     *
     * @param firstPlayer the player to start the order from
     * @return list of players in board order, followed by dead players
     */
    public List<Player> getTop4Players(Player firstPlayer) {
        List<Player> top4Players = new ArrayList<>();
        int i = boardPositions.indexOf(firstPlayer);
        int j = 0;
        while(j < boardPositions.size()) {
            Player currentPlayer = boardPositions.get(i);
            if(currentPlayer != null) {
                top4Players.add(currentPlayer);
            }
            i = (i + 1)%boardPositions.size();
            j++;
        }
        if(!deadPlayers.isEmpty()){
            top4Players.addAll(deadPlayers);
        }
        return top4Players;
    }

    /**
     * Moves a player forward or backward on the board by a specified number of days (positions).
     * Handles player encounters, deaths, and updates the board state accordingly.
     *
     * @param firstPlayer the player currently considered first on the board
     * @param toMove the player to move
     * @param days the number of positions to move (positive for backward, negative for forward)
     * @return updated list of players in board order, followed by dead players
     */
    public List<Player> movePlayers(Player firstPlayer, Player toMove, int days){
        boolean isFirstPlayer=false;
        if(firstPlayer.equals(toMove)){
            isFirstPlayer=true;
        }

        int movePlayerPos = boardPositions.indexOf(toMove);
        // TODO: if movePlayerPos == -1 throw InvalidPlayerException

        boardPositions.set(movePlayerPos, null); //the position is set as an empty position
         //losing days
            while (days < 0) {
                // Move to the next position
                movePlayerPos = (movePlayerPos + 1)%boardPositions.size();
                if(firstPlayer.equals(boardPositions.get(movePlayerPos)) && !isFirstPlayer){
                    toMove.setIsAlive(false);
                    deadPlayers.add(toMove);
                    return getTop4Players(firstPlayer);
                }
                //if i find a useful position, we jump over the if and decrement days, else we continue to move until we find a null position, than we decrement
                // Skip this position, but don't count it as a day, we just want to find a useful position
                if (boardPositions.get(movePlayerPos) != null) {
                    if(isFirstPlayer){ //if we do not enter in here, it is sure that the first player remains the first
                        //it means that the first player has encountered the second one, so now the new first player is the second
                       firstPlayer = boardPositions.get(movePlayerPos);
                       isFirstPlayer=false;
                    }
                    while (boardPositions.get(movePlayerPos) != null) {
                        movePlayerPos = (movePlayerPos + 1)%boardPositions.size();
                    }
                }
                days++;
            }
            //gaining days
            while (days > 0) {
                // Move to the next position
                movePlayerPos = (movePlayerPos - 1 + boardPositions.size())%boardPositions.size();
                //if i find a useful position, we jump over the if and decrement days, else we continue to move until we find a null position, than we decrement
                // Skip this position, but don't count it as a day, we just want to find a useful position

                while (boardPositions.get(movePlayerPos) != null) {
                    if(isFirstPlayer){
                        boardPositions.get(movePlayerPos).setIsAlive(false);
                        deadPlayers.add(boardPositions.get(movePlayerPos));
                        boardPositions.set(movePlayerPos, null);
                    }
                    else{
                        if(firstPlayer.equals(boardPositions.get(movePlayerPos))){
                            firstPlayer = toMove;
                            isFirstPlayer=true;
                        }
                    }
                    movePlayerPos = (movePlayerPos - 1 + boardPositions.size())%boardPositions.size();
                }
                days--;
            }

        // Find the current positions of the players
        //when days==0, we set the toMove player in his new position
        boardPositions.set(movePlayerPos, toMove);
        return getTop4Players(firstPlayer);
    }

    /**
     * Returns the index of the specified player on the board.
     *
     * @param player the player to find
     * @return the index of the player, or -1 if not found
     */
    public int getPlayerPos(Player player){
        return boardPositions.indexOf(player);
    }

    /**
     * Returns a list of free (unoccupied) starting positions on the board.
     *
     * @return list of indices of free starting positions
     */
    public List<Integer> getFreeStartPos() {
        return pos.stream().filter(x -> !x.getRight()).map(Pair::getLeft).collect(Collectors.toList());
    }


    /**
     * Abstract method to display the board. Must be implemented by subclasses.
     */
    public abstract void displayBoard() ;

    /**
     * Adds a player to the dead players list and removes them from the board if present.
     *
     * @param p the player to mark as dead
     */
    public void addDeadPlayer(Player p) {
        if(!deadPlayers.contains(p)) {
            deadPlayers.add(p);
            for(int i=0; i<boardPositions.size(); i++){
                if(p.equals(boardPositions.get(i))){
                    boardPositions.set(i, null);
                }
            }
        }
    }
}
