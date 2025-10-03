package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.*;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.HourglassListener;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.*;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.utils.Position;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * Represents the ship building state of the game, where players construct their ships by picking, placing,
 * rotating, benching, and discarding tiles. In level 1, players can also restart the hourglass.
 * 
 * Players interact with tiles, manage their benches, and can finish building to secure a position on the board.
 * Once a player finishes building, they must wait for others to finish and cannot perform further actions in this phase.
 * This state also manages hourglass timing and transitions to the next state when all players are done or time expires.
 */
public class  GameStateShipBuilding extends GameState implements HourglassListener {
    /**
     * Constructs a GameStateShipBuilding with references to the game and its data, and starts the hourglass timer.
     *
     * @param game the main game logic
     * @param gd   the game data model
     */
    public GameStateShipBuilding(Game game, GameData gd){
        super(game, gd);
        gd.setHourglassListener(this);
        try {
            gd.getHourglass().startHourglass();
            //System.out.println("Hourglass started");
            int remainingSeconds = gd.getHourglass().getRemainingPeriod();
            if(remainingSeconds == 0){
                remainingSeconds = gd.getHourglass().getPeriod();
            }
            for(Player p: gd.getAlivePlayers()){
                System.out.println("Period: "+remainingSeconds);
                p.notifyUpdate(new ClientCommandUpdateHourglass(remainingSeconds));

            }
        }catch(HourglassException e){
            System.out.println("[INFO]: statement unreachable");
        }
    }

    /**
     * Called when the hourglass timer expires or when every player has finished his ship. Notifies all players, finalizes ship building for those not done,
     * assigns positions on the board, and transitions to the next state.
     */
    @Override
    public void onTimerExpired(){
        try {
            for (Player pl : gd.getAllPlayers()) {
                pl.notifyUpdate(new ClientCommandUpdateHourglass(0));
            }
        }catch (Exception e){
            System.out.println("[INFO]: statement unreachable1");
        }
        gd.getHourglass().setListener(null);
        for(Player p: gd.getAlivePlayers()){
            p.notifyUpdate(new ClientCommandUpdateState("CHECK"));
            if(gd.getGameBoard().getPlayerPos(p) == -1){
                if(p.getHasPicked() == true){
                    //the player is setting the ship as done but has a tile in his hand, so this tile goes to the destroyedTiles
                    p.getShip().addToDestroyed(p.getPickedTile());
                }
                p.setShipDone(true);
                try {
                    int pos = gd.getGameBoard().getFreeStartPos().getFirst();
                    gd.addPlayer(p, pos);
                    for(Player pl: gd.getAlivePlayers()){
                        pl.notifyUpdate(new ClientCommandUpdateBoard(p.getUsername(), pos));
                    }
                }catch (NoSuchElementException | InvalidArgumentException e){
                    System.out.println("[INFO]: statement unreachable2");
                }
            }
        }
        GameStateCheckShips s = new GameStateCheckShips(game, gd);
        this.nextState(s);
        s.check();

    }

    /**
     * Allows a player to pick a hidden tile if allowed. Updates player state and notifies clients.
     *
     * @param playerName the name of the player
     * @return the picked tile
     * @throws HourglassException if out of time
     * @throws IllegalStateException if the player cannot pick
     * @throws ResourceNotFoundException if no tiles are available
     * @throws ShipDoneException if the player has finished building
     */
    public Tile pickHiddenTile(String playerName) throws HourglassException, IllegalStateException, ResourceNotFoundException, ShipDoneException {
        if(gd.getHourglass().isOutOfTime()){
            throw new HourglassException("Out of time to pick a Tile!");
        }
        Player p = gd.getPlayerByName(playerName);

        if(p.getShipDone()){
            throw new ShipDoneException("SHIP COMPLETED!");
        }

        if(p.getHasPicked() || !p.isAlive()){
            if(p.getHasPicked()){
                throw new IllegalStateException("Player has already picked a tile!");
            }else{
                throw new IllegalStateException("You are dead!");
            }

        }

        if(gd.getHiddenTiles().isEmpty()){
            throw new ResourceNotFoundException("No more hidden tiles available!");
        }
        p.setHasPicked(true);
        p.setHasPickedFromBench(false);

        p.setPickedTile(gd.getHiddenTiles().removeFirst());


        p.notifyUpdate(new ClientCommandUpdatePicked(p.getPickedTile().getId(), p.getUsername(), p.getPickedTile().getOrientation()));
        //synchronized(hiddenTiles)? What happen if two players call simultaneously this method?
        return p.getPickedTile();
    }


    /**
     * Allows a player to pick a revealed tile by index if allowed. Updates player state and notifies clients.
     *
     * @param playerName the name of the player
     * @param i the index of the revealed tile
     * @throws HourglassException if out of time
     * @throws IllegalStateException if the player cannot pick
     * @throws ResourceNotFoundException if no tiles are available or index is invalid
     * @throws ShipDoneException if the player has finished building
     */
    public void pickRevealedTile(String playerName, int i) throws HourglassException, IllegalStateException, ResourceNotFoundException, ShipDoneException {
        Player p = gd.getPlayerByName(playerName);
        if(gd.getHourglass().isOutOfTime()){
            throw new HourglassException("Out of time to pick a Tile!");
        }

        if(gd.getRevealedTiles().isEmpty()){
            throw new ResourceNotFoundException("No more revealed tiles available!");
        }


        if(p.getShipDone() == true){
            throw new ShipDoneException("SHIP COMPLETED!");
        }
        if(p.getHasPicked() || !p.isAlive()){
            if(p.getHasPicked()){
                throw new IllegalStateException("Player has already picked a tile!");
            }else{
                throw new IllegalStateException("You are dead!");
            }

        }
        if(i > gd.getRevealedTiles().size() - 1 || i < 0){
            throw new ResourceNotFoundException("Index out of bounds!");
        }

        p.setPickedTile(gd.getRevealedTiles().remove(i));
        p.setHasPicked(true);
        p.setHasPickedFromBench(false);
        p.notifyUpdate(new ClientCommandUpdatePicked(p.getPickedTile().getId(), p.getUsername(), p.getPickedTile().getOrientation()));
        for(Player player : gd.getAllPlayers())
            player.notifyUpdate(new ClientCommandRemoveRevealed(i, p.getPickedTile().getId()));
    }

    /**
     * Allows a player to pick a tile from their bench by index if allowed. Updates player state and notifies clients.
     *
     * @param playerName the name of the player
     * @param i the index of the benched tile
     * @throws CapacityException if the bench is empty
     * @throws HourglassException if out of time
     * @throws IllegalStateException if the player cannot pick
     * @throws ResourceNotFoundException if the bench is not available or index is invalid
     * @throws ShipDoneException if the player has finished building
     */
    public void pickFromBench(String playerName, int i) throws CapacityException, HourglassException, IllegalStateException, ResourceNotFoundException, ShipDoneException {
        if(gd.getLevel() == 0){
            throw new ResourceNotFoundException("No bench in level 0!");
        }

        if(gd.getHourglass().isOutOfTime()){
            throw new HourglassException("Out of time to pick a Tile!");
        }

        Player p = gd.getPlayerByName(playerName);
        if(p.getShipDone()){
            throw new ShipDoneException("SHIP COMPLETED!");
        }
        if(p.getHasPicked() || !p.isAlive()){
            if(p.getHasPicked()){
                throw new IllegalStateException("Player has already picked a tile!");
            }else{
                throw new IllegalStateException("You are dead!");
            }

        }

        if(p.getShip().getBenchedTiles().isEmpty()){
            throw new CapacityException("The player's bench is empty!");
        }
        if(i >= p.getShip().getBenchedTiles().size() || i < 0){
            throw new IndexOutOfBoundsException("Invalid input value");
        }
        p.setPickedTile(p.getShip().getBenchedTiles().get(i));
        p.getShip().getBenchedTiles().remove(i);
        p.setHasPicked(true);
        p.setHasPickedFromBench(true);
        p.notifyUpdate(new ClientCommandUpdatePicked(p.getPickedTile().getId(), p.getUsername(), p.getPickedTile().getOrientation()));
        p.notifyUpdate(new ClientCommandUpdateBench(i, -1, p.getUsername(), Orientation.TOP));
    }

    /**
     * Discards the currently picked tile for the player, if allowed. Updates player state and notifies clients.
     *
     * @param playerName the name of the player
     * @throws IllegalStateException if the player cannot discard
     * @throws ResourceNotFoundException if the player is not found
     */
    public void discardTile(String playerName) throws IllegalStateException, IllegalStateException, ResourceNotFoundException{
        Player p = gd.getPlayerByName(playerName);
        discardTile(p);
    }

    /**
     * Helper method to discard the currently picked tile for a player.
     *
     * @param p the player
     * @throws IllegalStateException if the player cannot discard
     */
    private void discardTile(Player p) throws IllegalStateException, IllegalStateException{
        if(!p.getHasPicked()){
            throw new IllegalStateException("Player has not picked a tile!");
        }
        if(p.getHasPickedFromBench()){
            throw new IllegalStateException("You cannot discard a benched tile!");
        }

        gd.getRevealedTiles().add(p.getPickedTile());
        for(Player player : gd.getAllPlayers())
            player.notifyUpdate(new ClientCommandUpdateRevealed(gd.getRevealedTiles().size() - 1, p.getPickedTile().getId(), p.getPickedTile().getOrientation()));
        p.setPickedTile(null);
        p.setHasPicked(false);
        p.notifyUpdate(new ClientCommandUpdatePicked(-1, p.getUsername(), Orientation.TOP));
    }


    /**
     * Puts the currently picked tile in the player's bench, if allowed. Updates player state and notifies clients.
     *
     * @param playerName the name of the player
     * @throws HourglassException if out of time
     * @throws CapacityException if the bench is full
     * @throws IllegalStateException if the player cannot bench
     * @throws ResourceNotFoundException if the bench is not available
     */
    public void putInBench(String playerName) throws HourglassException, CapacityException, IllegalStateException, ResourceNotFoundException {
        if(gd.getLevel() == 0){
            throw new ResourceNotFoundException("No bench in level 0!");
        }

        Player p = gd.getPlayerByName(playerName);
        if(gd.getHourglass().isOutOfTime()) {

            throw new HourglassException("Out of time to hold the tile!");
        }

        if(!p.getHasPicked() || !p.isAlive()){
            if(!p.getHasPicked()){
                throw new IllegalStateException("Player has not picked a tile!");
            }else{
                throw new IllegalStateException("You are dead!");
            }

        }

        if(p.getShip().getBenchedTiles().size() == 2){
            throw new CapacityException("The player's bench is already full!");
        }

        p.getShip().getBenchedTiles().add(p.getPickedTile());
        p.notifyUpdate(new ClientCommandUpdateBench(p.getShip().getBenchedTiles().size() - 1, p.getPickedTile().getId(), p.getUsername(), p.getPickedTile().getOrientation()));

        p.setHasPicked(false);
        p.setPickedTile(null);
        p.notifyUpdate(new ClientCommandUpdatePicked(-1, p.getUsername(), Orientation.TOP));
    }

    /**
     * Adds the currently picked tile to the player's ship at the specified position, if allowed. Notifies clients.
     *
     * @param playerName the name of the player
     * @param pos the position to add the tile
     * @throws HourglassException if out of time
     * @throws IllegalStateException if the player cannot add
     * @throws ResourceNotFoundException if the position is invalid
     * @throws InvalidArgumentException if the position is already taken
     * @throws ShipDoneException if the player has finished building
     */
    public void addTile(String playerName, Position pos) throws HourglassException, IllegalStateException, ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException, ShipDoneException {
        Player p = gd.getPlayerByName(playerName);
        if(gd.getHourglass().isOutOfTime()) {
            this.discardTile(p);
            throw new HourglassException("Out of time to add a Tile!");
        }
        if(p.getShipDone()){
            throw new ShipDoneException("SHIP COMPLETED!");
        }
        if(!p.getHasPicked() || !p.isAlive()){
            if(!p.getHasPicked()){
                throw new IllegalStateException("Player has not picked a tile!");
            }else{
                throw new IllegalStateException("You are dead!");
            }

        }
        Tile[][] tiles = p.getShip().getTiles();
        if(tiles[pos.getX()][pos.getY()] != null){
            throw new IllegalStateException("The position is already taken!");
        }

        p.getPickedTile().addToShip(pos, p.getShip());

        for(Player player : gd.getAllPlayers()){
            player.notifyUpdate(new ClientCommandUpdateShip(pos.getX(), pos.getY(), p.getPickedTile().getId(), p.getUsername(), p.getPickedTile().getOrientation()));
        }

        p.setHasPicked(false);
        p.notifyUpdate(new ClientCommandUpdatePicked(-1, p.getUsername(), Orientation.TOP));
    }

    /**
     * Removes the last added tile from the player's ship, if allowed. Notifies clients.
     *
     * @param playerName the name of the player
     * @throws HourglassException if out of time
     * @throws IllegalStateException if the player cannot remove
     * @throws ResourceNotFoundException if the player is not found
     * @throws ShipDoneException if the player has finished building
     */
    public void removeLastAddedTile(String playerName) throws HourglassException, IllegalStateException, ResourceNotFoundException, ShipDoneException {
        Player p = gd.getPlayerByName(playerName);
        if(gd.getHourglass().isOutOfTime()) {
            throw new HourglassException("Out of time to remove the last tile you picked!");
        }
        if(p.getShipDone()){
            throw new ShipDoneException("SHIP COMPLETED!");
        }

        if(p.getHasPicked() || !p.isAlive()){
            if(p.getHasPicked()){
                throw new IllegalStateException("You have already picked a new tile, you cannot remove the old one!");
            }else{
                throw new IllegalStateException("You are dead!");
            }

        }
        if(p.getPickedTile() == null){
            throw new IllegalStateException("You cannot remove the last tile added!");
        }

        Position lastAddedPos = p.getShip().getPosition(p.getPickedTile());
        for(Player player : gd.getAllPlayers()){
            player.notifyUpdate(new ClientCommandUpdateShip(lastAddedPos.getX(), lastAddedPos.getY(), -1, p.getUsername(), p.getPickedTile().getOrientation()));
        }
        p.getPickedTile().removeFromShip(p.getShip());
        p.setHasPicked(true);
        p.notifyUpdate(new ClientCommandUpdatePicked(p.getPickedTile().getId(), p.getUsername(), p.getPickedTile().getOrientation()));
    }

    /**
     * Rotates the currently picked or the last added tile, if the player has not picked a tile, to the left for the player, if allowed. Notifies clients.
     *
     * @param playerName the name of the player
     * @throws HourglassException if out of time
     * @throws IllegalStateException if the player cannot rotate
     * @throws ResourceNotFoundException if the player is not found
     */
    public void rotateTileLeft(String playerName) throws HourglassException, IllegalStateException, ResourceNotFoundException {

        if(gd.getHourglass().isOutOfTime()) {
            throw new HourglassException("Out of time to rotate the tile!");
        }
        Player p = gd.getPlayerByName(playerName);
        if(p.getPickedTile() == null || !p.isAlive()){
            if(p.getPickedTile() == null){
                throw new IllegalStateException("Player has not picked a tile!");
            }else{
                throw new IllegalStateException("You are dead!");
            }
        }
        p.getPickedTile().rotateLeft();

        if(!p.getHasPicked()) {
            for (Player player : gd.getAllPlayers()) {
                player.notifyUpdate(new ClientCommandUpdateRotation(p.getUsername(), !p.getHasPicked(), p.getPickedTile().getOrientation()));
            }
        }
        else {
            p.notifyUpdate(new ClientCommandUpdateRotation(p.getUsername(), !p.getHasPicked(), p.getPickedTile().getOrientation()));
        }
    }

    /**
     * Rotates the currently picked or the last added tile, if the player has not picked a tile, to the right for the player, if allowed. Notifies clients.
     *
     * @param playerName the name of the player
     * @throws HourglassException if out of time
     * @throws IllegalStateException if the player cannot rotate
     * @throws ResourceNotFoundException if the player is not found
     */
    public void rotateTileRight(String playerName) throws HourglassException, IllegalStateException, ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(gd.getHourglass().isOutOfTime()) {
            throw new HourglassException("Out of time to rotate the tile!");
        }
        if(p.getPickedTile() == null || !p.isAlive()){
            if(p.getPickedTile() == null){
                throw new IllegalStateException("Player has not picked a tile!");
            }else{
                throw new IllegalStateException("You are dead!");
            }
        }
        p.getPickedTile().rotateRight();

        if(!p.getHasPicked()) {
            for (Player player : gd.getAllPlayers()) {
                player.notifyUpdate(new ClientCommandUpdateRotation(p.getUsername(), !p.getHasPicked(), p.getPickedTile().getOrientation()));
            }
        }
        else {
            p.notifyUpdate(new ClientCommandUpdateRotation(p.getUsername(), !p.getHasPicked(), p.getPickedTile().getOrientation()));
        }
    }

    /**
     * Displays the ship for the specified player.
     *
     * @param playerName the name of the player
     * @throws InvalidArgumentException if the player is invalid
     * @throws ResourceNotFoundException if the player is not found
     */
    public void displayShip(String playerName) throws InvalidArgumentException, ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        p.getShip().displayShip();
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

    /**
     * Allows a player to look at a deck by index, if allowed. Only available in level 2 and under certain conditions.
     *
     * @param playerName the name of the player
     * @param index the index of the deck
     * @throws InvalidArgumentException if the deck cannot be seen
     * @throws HourglassException if out of time
     * @throws IllegalStateException if the player cannot look
     * @throws ResourceNotFoundException if the player is not found
     */
    public void lookAtDeck(String playerName, int index) throws InvalidArgumentException, HourglassException, IllegalStateException, ResourceNotFoundException {


        Player p = gd.getPlayerByName(playerName);
        if(!p.isAlive()){
            throw new InvalidArgumentException("You are dead!");
        }
        if(gd.getLevel() == 1){
            if(index == 0){
                System.out.println("index = 0!");
                throw new InvalidArgumentException("This deck cannot be seen!");
            }
            if (index < 0 || index > 3){
                throw new InvalidArgumentException("invalid index");
            }
            if(gd.getHourglass().isOutOfTime()) {
                throw new HourglassException("Out of time to look at decks!");
            }
            if(p.getHasPicked() == false) {
                p.setPickedTile(null);
                p.notifyUpdate(new ClientCommandCanLookDeck(true));
            }else{
                throw new IllegalStateException("You cannot look at decks with tile in hand");
            }

        }else{
            throw new InvalidArgumentException("Decks are visible only in level 2!");
        }

    }

    /**
     * Checks if all players have finished building their ships.
     *
     * @return true if all players are done, false otherwise
     */
    public boolean checkAllShipDone(){
        for(Player p: gd.getAllPlayers()){
            if(!p.getShipDone()){
                return false;
            }
        }
        return true;
    }

    /**
     * Marks the specified player's ship as done, moves any remaining tiles to destroyed, and checks if all players are done.
     * If all are done, triggers the end of the phase.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if the player is not found
     */
    public void setShipDone(String playerName) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(!p.isAlive()){
            throw new ResourceNotFoundException("You are dead!");
        }
        if(p.getHasPicked()){
            //the player is setting the ship as done but has a tile in his hand, so this tile goes to the destroyedTiles
            p.getShip().addToDestroyed(p.getPickedTile());
        }

        p.setShipDone(true);

        for (Tile tile : p.getShip().getBenchedTiles()) {
            p.getShip().addToDestroyed(tile);
            p.notifyUpdate(new ClientCommandUpdateBench(0, -1, p.getUsername(), Orientation.TOP));
        }

        //every time a player finished the ship, we check if he is the last one so that we can pass to the next state even if the hourglass is not over yet
        if(checkAllShipDone()){
            onTimerExpired(); //fa scadere clessidra
        }
    }

    /**
     * Adds a player to the game board at the specified starting point. Notifies all players.
     *
     * @param playerName the name of the player
     * @param startingPoint the starting position
     * @throws InvalidArgumentException if the position is invalid
     * @throws ResourceNotFoundException if the player is not found
     */
    public void addPlayer(String playerName, int startingPoint) throws InvalidArgumentException, ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        if(p.isAlive()) {
            gd.addPlayer(p, startingPoint);
            for (Player player : gd.getAllPlayers()) {
                player.notifyUpdate(new ClientCommandUpdateBoard(playerName, startingPoint));
            }
        }
        else{
            p.notifyUpdate(new ClientCommandShowError("Error", "You are dead!"));
        }

    }

    /**
     * Starts the hourglass timer for the player, if allowed. Only available in second level and under certain conditions.
     * Notifies all players of the new timer.
     *
     * @param playername the name of the player
     * @throws ResourceNotFoundException if the player is not found
     * @throws HourglassException if the timer cannot be started
     */
    public void startHourglass(String playername) throws ResourceNotFoundException, HourglassException {
        Player p = gd.getPlayerByName(playername); // called in order to ensure the player is valid
         //this method can be called only 3 times in the first level
        if(!p.isAlive()){
            throw new HourglassException("You are dead!");
        }
        if (gd.getHourglass().getUsages() == 2) {
            //it is the third time we want to startHourglass, so we have to check if the you have finished his ship
            if (p.getShipDone()) {
                gd.getHourglass().startHourglass();
                for(Player player : gd.getAlivePlayers()) {
                    player.notifyUpdate(new ClientCommandUpdateHourglass(gd.getHourglass().getPeriod()));
                }
            }
            else{
                throw new HourglassException("you can't start the final hourglass!");
            }
        }
        else{
            gd.getHourglass().startHourglass();
            for(Player player : gd.getAlivePlayers()) {
                player.notifyUpdate(new ClientCommandUpdateHourglass(gd.getHourglass().getPeriod()));
            }
        }


    }


    /**
     * Displays the current state of the game board.
     */
    public void displayBoard() {
        gd.displayBoard();
    }

}

