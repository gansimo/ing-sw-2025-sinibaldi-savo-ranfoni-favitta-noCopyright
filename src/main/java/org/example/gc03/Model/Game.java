package org.example.gc03.Model;


import org.example.gc03.Controller.PlayerProxyEventListener;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Model.GameStates.GameStateAborted;
import org.example.gc03.Model.Save.GameSaver;
import org.example.gc03.Model.GameStates.GameState;
import org.example.gc03.Model.GameStates.GameStateLobby;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.utils.Position;

import java.beans.PropertyChangeListener;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;

/**
 * The main class representing the state and flow of a game session.
 * It delegates actions to the current {@link GameState} and maintains
 * essential data via {@link GameData}.
 */
public class Game implements Serializable {

    /**Core game data including players, ships, and configuration.*/
    private GameData data;

    /** Current state of the game .*/
    private GameState state;

    /**
     * Creates a new Game instance with state equals to GameStateLobby, which
     * is the first state of the game
     *
     * @param level           the difficulty level of the game
     * @param numberOfPlayers the total number of players
     * @param uuid            unique identifier for this game
     * @param gameSaver       reference to the game saver for persistence
     */
    public Game(int level, int numberOfPlayers, UUID uuid, GameSaver gameSaver) {
        this.data = new GameData(level, numberOfPlayers, uuid, gameSaver);
        this.state = new GameStateLobby(this, data);

        System.out.println("[INFO] Game started with level " + level + " and number of players " + numberOfPlayers);
    }

    /**
     * Overloaded constructor used for game to be reloaded
     *
     * @param level            difficulty level
     * @param numberOfPlayers  number of players
     * @param uuid             game UUID
     * @param gameSaver        persistence handler
     * @param seed             seed for deterministic randomness
     * @param dice             pre-initialized Dice instance
     * @param hourglassUsages  remaining hourglass uses
     * @param remainPeriod     remaining period for actions
     */
    public Game(int level, int numberOfPlayers, UUID uuid, GameSaver gameSaver, long seed, Dice dice, int hourglassUsages, int remainPeriod) {
        this.data = new GameData(level, numberOfPlayers, uuid, gameSaver, seed, dice, hourglassUsages, remainPeriod);
        this.state = new GameStateLobby(this, data);

        System.out.println("[INFO] Game started with level " + level + " and number of players " + numberOfPlayers);
    }

    /**
     * Gets the number of disconnected players.
     *
     * @return number of disconnected players
     */
    public int getNumberDisconnected() {
        return data.getNumberDisconnected();
    }

    /**
     * Updates the current state of the game.
     *
     * @param state new game state
     */
    public void setState(GameState state) {
        this.state = state;
    }

    /** Starts the game. */
    public void startGame() {
        state.startGame();
    }

    /**
     * Handles a player joining the game.
     *
     * @param username       the player's name
     * @param color          selected color
     * @param playerListener listener for game events
     * @throws InvalidArgumentException if the player name or color is invalid
     */
    public void joinGame(String username, Color color, PlayerProxyEventListener playerListener) throws InvalidArgumentException {
        state.joinGame(username, color, playerListener);
    }

    /**
     * Marks the given player as disconnected.
     *
     * @param playerName the player's name
     */
    public void setPlayerDisconnected(String playerName) {
        data.setPlayerDisconnected(playerName);
    }


    /**
     * Player picks a hidden tile from the deck.
     *
     * @param playername name of the player performing the action
     * @return the picked hidden tile
     * @throws IllegalStateException if the action is not allowed in the current state
     * @throws ResourceNotFoundException if the player or tile is not found
     * @throws HourglassException if hourglass constraints are violated
     * @throws ShipDoneException if the ship is already marked as done
     */
    public Tile pickHiddenTile(String playername) throws IllegalStateException, ResourceNotFoundException, HourglassException, ShipDoneException {
        return state.pickHiddenTile(playername);
    }

    /**
     * Player picks a revealed tile from the common area.
     *
     * @param playername name of the player
     * @param i index of the revealed tile
     * @throws ResourceNotFoundException if tile or player is missing
     * @throws IllegalStateException if the action is not allowed
     * @throws HourglassException if hourglass usage is invalid
     * @throws ShipDoneException if ship construction is complete
     */
    public void pickRevealedTile(String playername, int i) throws ResourceNotFoundException, IllegalStateException, HourglassException, ShipDoneException {
        state.pickRevealedTile(playername, i);
    }

    /**
     * Player picks a tile from their bench.
     *
     * @param playerName player performing the action
     * @param i index of the tile on the bench
     * @throws CapacityException if bench limits are violated
     * @throws IllegalStateException if action is not allowed
     * @throws ResourceNotFoundException if tile or player is missing
     * @throws HourglassException if hourglass usage is invalid
     * @throws ShipDoneException if ship construction is complete
     */
    public void pickFromBench(String playerName, int i) throws CapacityException, IllegalStateException, ResourceNotFoundException, HourglassException, ShipDoneException {
        state.pickFromBench(playerName, i);
    }

    /**
     * Player discards the selected tile.
     *
     * @param playerName the player discarding the tile
     * @throws IllegalStateException if the action is not allowed
     * @throws ResourceNotFoundException if the tile is not found
     * @throws HourglassException if hourglass rules are violated
     */
    public void discardTile(String playerName) throws IllegalStateException, ResourceNotFoundException, HourglassException {
        state.discardTile(playerName);
    }

    /**
     * Places the selected tile into the player's bench.
     *
     * @param playerName the player performing the action
     * @throws IllegalStateException if the action is invalid in current state
     * @throws CapacityException if the bench is full
     * @throws ResourceNotFoundException if tile is missing
     * @throws HourglassException if hourglass rules are violated
     */
    public void putInBench(String playerName) throws IllegalStateException, CapacityException, ResourceNotFoundException, HourglassException {
        state.putInBench(playerName);
    }

    /**
     * Adds a tile to a specific position on the ship.
     *
     * @param playerName the player adding the tile
     * @param pos target position
     * @throws IllegalStateException if state does not allow this action
     * @throws ResourceNotFoundException if tile or ship is missing
     * @throws InvalidArgumentException if the position is invalid
     * @throws HourglassException if hourglass rule is violated
     * @throws ShipDoneException if ship construction is already finished
     */
    public void addTile(String playerName, Position pos) throws IllegalStateException, ResourceNotFoundException, InvalidArgumentException, HourglassException, ShipDoneException {
        state.addTile(playerName, pos);
    }

    /**
     * Rotates the selected tile clockwise.
     *
     * @param playerName the player performing the action
     * @throws IllegalStateException if the current state doesn't permit it
     * @throws ResourceNotFoundException if tile is not found
     * @throws HourglassException if hourglass usage is violated
     */
    public void rotateTileRight(String playerName) throws IllegalStateException, ResourceNotFoundException, HourglassException {
        state.rotateTileRight(playerName);
    }

    /**
     * Rotates the selected tile counter-clockwise.
     *
     * @param playerName the player performing the action
     * @throws IllegalStateException if the action is not allowed
     * @throws ResourceNotFoundException if tile is not found
     * @throws HourglassException if hourglass constraints are violated
     */
    public void rotateTileLeft(String playerName) throws IllegalStateException, ResourceNotFoundException, HourglassException {
        state.rotateTileLeft(playerName);
    }

    /**
     * Removes the most recently added tile to the ship.
     *
     * @param playerName the player removing the tile
     * @throws IllegalStateException if removal is not allowed
     * @throws ResourceNotFoundException if no tile is available
     * @throws HourglassException if hourglass is not usable
     * @throws ShipDoneException if ship is already marked complete
     */
    public void removeLastAddedTile(String playerName) throws IllegalStateException, ResourceNotFoundException, HourglassException, ShipDoneException {
        state.removeLastAddedTile(playerName);
    }

    /**
     * Lets the player preview a tile in the deck.
     *
     * @param playerName the player previewing
     * @param index the index in the deck
     * @throws InvalidArgumentException if the index is invalid
     * @throws IllegalStateException if action not permitted
     * @throws ResourceNotFoundException if tile or player not found
     * @throws HourglassException if hourglass constraints violated
     */
    public void lookAtDeck(String playerName, int index) throws InvalidArgumentException, IllegalStateException, ResourceNotFoundException, HourglassException {
        state.lookAtDeck(playerName, index);
    }

    /**
     * Marks the ship of the player as displayed (layout complete).
     *
     * @param playerName the player finalizing the ship
     * @throws InvalidArgumentException if action or data is invalid
     * @throws ResourceNotFoundException if ship/player not found
     */
    public void displayShip(String playerName) throws InvalidArgumentException, ResourceNotFoundException {
        state.displayShip(playerName);
    }

    /**
     * Sends the player's ship layout to their view.
     *
     * @param playerName the player's name
     * @param playerProxy the proxy to send visual data to
     * @throws ResourceNotFoundException if player not found
     */
    public void printShip(String playerName, PlayerProxy playerProxy) throws ResourceNotFoundException {
        state.printShip(playerName, playerProxy);
    }

    /**
     * Marks the ship-building phase as complete for the player.
     *
     * @param playerName name of the player
     * @throws CapacityException if tile/bench constraints violated
     * @throws IllegalStateException if state does not allow this action
     * @throws ResourceNotFoundException if data missing
     */
    public void setShipDone(String playerName) throws CapacityException, IllegalStateException, ResourceNotFoundException {
        state.setShipDone(playerName);
    }

    /**
     * Activates the player's hourglass, signaling start of timed phase.
     *
     * @param playerName the player activating hourglass
     * @throws ResourceNotFoundException if player not found
     * @throws HourglassException if already used or invalid state
     */
    public void startHourglass(String playerName) throws ResourceNotFoundException, HourglassException {
        state.startHourglass(playerName);
    }

    /**
     * Player removes a tile from a specific position on the ship.
     *
     * @param playerName the player performing the action
     * @param pos the position to remove tile from
     * @throws ResourceNotFoundException if tile or position is invalid
     */
    public void removeTile(String playerName, Position pos) throws ResourceNotFoundException {
        state.removeTile(playerName, pos);
    }


    /**
     * Player selects a sub-ship based on the provided index.
     *
     * @param playerName the player making the choice
     * @param index the index of the sub-ship
     * @throws ResourceNotFoundException if player or ship data not found
     */
    public void chooseSubShip(String playerName, int index) throws ResourceNotFoundException {
        state.chooseSubShip(playerName, index);
    }

    /**
     * Records the player's decision on which planet to land on.
     *
     * @param playerName the player making the decision
     * @param dec the planet index (-1 if skipping)
     * @throws ResourceNotFoundException if player not found
     * @throws InvalidArgumentException if the decision is outside allowed bounds
     */
    public void receivePlanetIndexDecision(String playerName, int dec) throws ResourceNotFoundException, InvalidArgumentException {
        state.receivePlanetIndexDecision(playerName, dec);
    }

    /**
     * Marks engine power calculation as done for the player.
     *
     * @param playerName the player marking engine as done
     * @throws ResourceNotFoundException if player not found
     * @throws InvalidArgumentException if state/logic error
     */
    public void receiveEnginePowerDone(String playerName) throws ResourceNotFoundException, InvalidArgumentException {
        state.receiveEnginePowerDone(playerName);
    }

    /**
     * Marks cannon power calculation as done for the player.
     *
     * @param playerName the player marking cannon as done
     * @throws ResourceNotFoundException if player not found
     * @throws InvalidArgumentException if state/logic error
     */
    public void receiveCannonPowerDone(String playerName) throws ResourceNotFoundException, InvalidArgumentException {
        state.receiveCannonPowerDone(playerName);
    }

    /**
     * Marks shield calculation as done for the player.
     *
     * @param playerName the player marking shield as done
     * @throws ResourceNotFoundException if player not found
     * @throws InvalidArgumentException if state/logic error
     */
    public void receiveShieldDone(String playerName) throws ResourceNotFoundException, InvalidArgumentException {
        state.receiveShieldDone(playerName);
    }

    /**
     * Displays the current game board.
     *
     * @throws InvalidArgumentException if board cannot be shown in current state
     */
    public void displayBoard() throws InvalidArgumentException {
        state.displayBoard();
    }

    /**
     * Adds a player to the game with the given starting point.
     *
     * @param playerName name of the new player
     * @param startingPoint the player’s initial score/position
     * @throws InvalidArgumentException if arguments are invalid
     * @throws ResourceNotFoundException if resources for the player cannot be initialized
     */
    public void addPlayer(String playerName, int startingPoint) throws InvalidArgumentException, ResourceNotFoundException {
        state.addPlayer(playerName, startingPoint);
    }

    /**
     * Records a player's decision to accept or decline a reward.
     *
     * @param playerName the player responding to the reward
     * @param accepted true if the reward is accepted
     * @throws ResourceNotFoundException if player not found
     */
    public void setGainReward(String playerName, boolean accepted) throws ResourceNotFoundException {
        state.setGainReward(playerName, accepted);
    }

    /**
     * Removes a specified number of crew members from a position.
     *
     * @param playerName the player removing the crew
     * @param position tile position
     * @param quant number of crew members to remove
     * @throws ResourceNotFoundException if player or position is invalid
     * @throws InvalidArgumentException if quantity is negative or exceeds available
     */
    public void removeCrew(String playerName, Position position, int quant) throws ResourceNotFoundException, InvalidArgumentException {
        state.removeCrew(playerName, position, quant);
    }

    /**
     * Places an alien of the specified type on a tile.
     *
     * @param playerName the player placing the alien
     * @param position position on the ship
     * @param type type of alien to place
     * @throws ResourceNotFoundException if player or position is invalid
     * @throws InvalidArgumentException if alien type cannot be placed
     */
    public void setAlien(String playerName, Position position, AlienType type) throws ResourceNotFoundException, InvalidArgumentException {
        state.setAlien(playerName, position, type);
    }

    /**
     * Places a human crew member on the specified position.
     *
     * @param playerName the player placing the human
     * @param position tile position
     * @throws ResourceNotFoundException if player or tile is not found
     * @throws InvalidArgumentException if human cannot be placed at position
     */
    public void setHuman(String playerName, Position position) throws ResourceNotFoundException, InvalidArgumentException {
        state.setHuman(playerName, position);
    }

    /**
     * Marks the crew assignment phase as complete for the player.
     *
     * @param playerName the player finishing crew assignment
     * @throws ResourceNotFoundException if player not found
     */
    public void setCrewDone(String playerName) throws ResourceNotFoundException {
        state.setCrewDone(playerName);
    }

    /**
     * Removes a box from a specific cargo tile.
     *
     * @param playerName player performing the action
     * @param position position of cargo tile
     * @param index index of the box in that tile
     * @throws ResourceNotFoundException if resources are invalid
     * @throws InvalidArgumentException if index is invalid
     */
    public void removeBox(String playerName, Position position, int index) throws ResourceNotFoundException, InvalidArgumentException {
        state.removeBox(playerName, position, index);
    }

    /**
     * Removes a specified number of batteries from a tile.
     *
     * @param playerName player removing the batteries
     * @param position tile position
     * @param quantity number of batteries to remove
     * @throws ResourceNotFoundException if player or tile not found
     */
    public void removeBatteries(String playerName, Position position, int quantity) throws ResourceNotFoundException {
        state.removeBatteries(playerName, position, quantity);
    }

    /**
     * Marks the cargo loading phase as completed by the player.
     *
     * @param playerName the player completing the phase
     * @throws ResourceNotFoundException if player not found
     */
    public void loadCargoDone(String playerName) throws ResourceNotFoundException {
        state.loadCargoDone(playerName);
    }

    /**
     * Adds a cargo box to a tile's cargo hold.
     *
     * @param playerName the player adding the box
     * @param position position of the tile
     * @param index index where the box will be placed
     * @throws ResourceNotFoundException if resources are invalid
     * @throws CapacityException if no room is available
     * @throws InvalidArgumentException if index is invalid
     */
    public void addBox(String playerName, Position position, int index) throws ResourceNotFoundException, CapacityException, InvalidArgumentException {
        state.addBox(playerName, position, index);
    }

    /**
     * Switches two cargo boxes between two tiles.
     *
     * @param playerName the player performing the switch
     * @param source position of the first tile
     * @param s index of the source box
     * @param dest position of the second tile
     * @param d index of the destination slot
     * @throws ResourceNotFoundException if a tile is missing
     * @throws CapacityException if destination is full
     * @throws InvalidArgumentException if index is invalid
     */
    public void switchBoxes(String playerName, Position source, int s, Position dest, int d) throws ResourceNotFoundException, CapacityException, InvalidArgumentException {
        state.switchBoxes(playerName, source, s, dest, d);
    }

    /**
     * Activates a double engine using a battery.
     *
     * @param playerName the player activating the engine
     * @param enginePosition position of the double engine
     * @param batteryPosition position of the battery tile
     * @throws ResourceNotFoundException if tiles are missing
     * @throws IllegalStateException if action is not allowed
     */
    public void activateDoubleEngine(String playerName, Position enginePosition, Position batteryPosition) throws ResourceNotFoundException, IllegalStateException {
        state.activateDoubleEngine(playerName, enginePosition, batteryPosition);
    }

    /**
     * Activates a double cannon using a battery.
     *
     * @param playerName the player activating the cannon
     * @param cannonPosition position of the double cannon
     * @param batteryPosition battery location
     * @throws ResourceNotFoundException if cannon or battery not found
     * @throws IllegalStateException if action is not permitted
     */
    public void activateDoubleCannon(String playerName, Position cannonPosition, Position batteryPosition) throws IllegalStateException, ResourceNotFoundException {
        state.activateDoubleCannon(playerName, cannonPosition, batteryPosition);
    }

    /**
     * Activates the shield system using battery power.
     *
     * @param playerName the player activating the shield
     * @param shieldPosition position of the shield tile
     * @param batteryPosition position of the battery
     * @throws ResourceNotFoundException if tiles are invalid
     * @throws IllegalStateException if shield cannot be activated
     */
    public void activateShield(String playerName, Position shieldPosition, Position batteryPosition) throws IllegalStateException, ResourceNotFoundException {
        state.activateShield(playerName, shieldPosition, batteryPosition);
    }

    /**
     * Allows a player to abandon the game.
     *
     * @param playerName the player who is abandoning
     * @throws ResourceNotFoundException if player not found
     */
    public void abandon(String playerName) throws ResourceNotFoundException {
        state.abandon(playerName);
    }

    /**
     * Plays the current drawn card effect for the player.
     *
     * @param playerName player playing the card
     * @throws ResourceNotFoundException if player not found
     */
    public void playDrawnCard(String playerName) throws ResourceNotFoundException {
        state.playDrawnCard(playerName);
    }

    /**
     * Forcefully aborts the game and sets its state to aborted.
     */
    public void abort() {
        this.state = new GameStateAborted(this, data);
    }

    /**
     * Checks if the game has started.
     *
     * @return true if the game is in progress or beyond; false if still in the lobby
     */
    public boolean isStarted() {
        return data.isStarted();
    }

}

