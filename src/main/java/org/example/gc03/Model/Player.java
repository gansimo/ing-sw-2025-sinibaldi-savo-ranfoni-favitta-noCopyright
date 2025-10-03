package org.example.gc03.Model;

import org.example.gc03.Client.ClientCommands.ClientCommand;
import org.example.gc03.Client.ClientCommands.ClientCommandDiceValue;
import org.example.gc03.Controller.PlayerProxyEventListener;
import org.example.gc03.Model.Ships.SecondLevelShip;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.Model.Ships.TutorialShip;
import org.example.gc03.Model.Tiles.Tile;
import java.beans.PropertyChangeEvent;
import java.io.*;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Represents a player in the game, managing their state, ship, resources, and game interactions.
 *
 * <p>The Player class encapsulates all player-related data including their ship, credits,
 * game status, decision making, and communication with the game client. It implements
 * Serializable to support game state persistence.</p>
 */
public class Player implements Serializable {

    /** Unique identifier for this player instance */
    private UUID playerID;

    /** The player's chosen username */
    private String username;

    /** The player's current ship */
    private Ship ship;

    /** The tile currently selected by the player */
    private Tile pickedTile;

    /** The player's current credit balance */
    private int credits;

    /** Number of days difference/delay for the player */
    private int deltaDays;

    /** Flag indicating if the player has completed ship-related actions */
    private boolean shipDone;

    /** Flag indicating if the player has picked a tile this turn */
    private boolean hasPicked;

    /** Flag indicating if the player has picked from the bench */
    private boolean hasPickedFromBench;

    /** Flag indicating if the player is still alive in the game */
    private boolean isAlive;

    /** Flag indicating if the player is currently in the game */
    private boolean inGame;

    /** The player's assigned color */
    private Color color;

    /** Manager for handling player decisions */
    private final DecisionManager decisionManager;

    /** Flag indicating if crew-related actions are completed */
    private boolean crewDone;

    /** The dice object used for random number generation */
    private Dice dice;

    /** Flag indicating if the player's turn is completed */
    private boolean turnDone;

    /** Event listener for player proxy events */
    private PlayerProxyEventListener listener;

    /** Handler for processing client commands */
    private Consumer<ClientCommand> commandHandler;

    /**
     * Constructs a new Player with the specified parameters.
     *
     * <p>Initializes the player with default values and creates an appropriate ship
     * based on the specified level. Level 0 creates a TutorialShip, while other
     * levels create a SecondLevelShip.</p>
     *
     * @param username the player's username
     * @param level the player's level (0 for tutorial, 1 for regular game)
     * @param color the player's assigned color
     * @param dice the dice object for random number generation
     */
    public Player(String username, int level, Color color, Dice dice) {
        this.playerID = UUID.randomUUID();
        this.username = username;
        this.shipDone = false;
        this.crewDone = false;
        this.credits = 0;
        this.hasPicked = false;
        this.hasPickedFromBench = false;
        this.deltaDays = 0;
        this.inGame = true;
        this.color = color;
        this.isAlive = true;
        this.decisionManager = new DecisionManager();
        this.dice = dice;
        this.turnDone = false;

        if (level == 0) {
            this.ship = new TutorialShip(color);
            this.ship.addListener(this::shipListener);
        } else {
            this.ship = new SecondLevelShip(color);
            this.ship.addListener(this::shipListener);
        }
    }

    /**
     * Adds a command handler for processing client commands.
     *
     * @param commandHandler the consumer function to handle client commands
     */
    public void addCommandHandler(Consumer<ClientCommand> commandHandler) {
        this.commandHandler = commandHandler;
    }

    /**
     * Handles ship-related client commands and forwards them appropriately.
     *
     * <p>This method processes commands from the ship, setting the sender name
     * and either notifying updates for "own" commands or passing them to the
     * command handler for other commands.</p>
     *
     * @param clientCommand the client command to process
     */
    public void shipListener(ClientCommand clientCommand) {
        if(clientCommand.getSenderName() != null && clientCommand.getSenderName().equals("own")){
            clientCommand.setSenderName(this.username);
            notifyUpdate(clientCommand);
        }
        else{
            clientCommand.setSenderName(this.username);
            if(commandHandler != null) {
                commandHandler.accept(clientCommand);
            }
        }
    }

    /**
     * Gets the decision manager for this player.
     *
     * @return the DecisionManager instance
     */
    public DecisionManager getDecisionManager() {
        return decisionManager;
    }

    /**
     * Checks if the player is still alive in the game.
     *
     * @return true if the player is alive, false otherwise
     */
    public boolean isAlive() {
        return isAlive;
    }

    /**
     * Sets the player's alive status and ends their turn if they die.
     *
     * @param isAlive the new alive status
     */
    public void setIsAlive(boolean isAlive) {
        this.isAlive = isAlive;
        this.endTurn();
    }

    /**
     * Adds an event listener for player proxy events.
     *
     * @param listener the PlayerProxyEventListener to add
     */
    public void addEventListener(PlayerProxyEventListener listener) {
        this.listener = listener;
    }

    /**
     * Gets the player's username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Gets the player's unique identifier.
     *
     * @return the UUID of the player
     */
    public UUID getPlayerID() {
        return playerID;
    }

    /**
     * Gets the player's current credit balance.
     *
     * @return the number of credits
     */
    public int getCredits() {
        return credits;
    }

    /**
     * Checks if the player is currently in the game.
     *
     * @return true if the player is in game, false otherwise
     */
    public boolean isInGame() {
        return inGame;
    }

    /**
     * Sets whether the player is in the game.
     *
     * @param bool the new in-game status
     */
    public void setInGame(boolean bool) {
        inGame = bool;
    }

    /**
     * Gets the player's in-game status.
     *
     * @return true if the player is in game, false otherwise
     */
    public boolean getInGame(){
        return inGame;
    }

    /**
     * Gets the player's current ship.
     *
     * @return the Ship object
     */
    public Ship getShip() {
        return ship;
    }

    /**
     * Gets the tile currently picked by the player.
     *
     * @return the picked Tile, or null if none is picked
     */
    public Tile getPickedTile() {
        return pickedTile;
    }

    /**
     * Rolls the dice and sends the result to the client.
     *
     * @return the rolled dice value
     */
    public int rollDice() {
        return dice.rollDice();
    }

    /**
     * Sets the delta days for the player.
     *
     * @param days the number of delta days to set
     */
    public void setDeltaDays(int days){
        this.deltaDays = days;
    }

    /**
     * Gets the current delta days for the player.
     *
     * @return the number of delta days
     */
    public int getDeltaDays(){
        return deltaDays;
    }

    /**
     * Adds credits to the player's balance.
     *
     * @param credits the number of credits to add
     */
    public void gainCredits(int credits){
        this.credits += credits;
    }

    /**
     * Checks if the player has picked a tile this turn.
     *
     * @return true if the player has picked, false otherwise
     */
    public boolean getHasPicked(){
        return hasPicked;
    }

    /**
     * Sets whether the player has picked a tile this turn.
     *
     * @param hasPicked the new picked status
     */
    public void setHasPicked(boolean hasPicked) {
        this.hasPicked = hasPicked;
    }

    /**
     * Checks if the player has picked from the bench.
     *
     * @return true if the player has picked from bench, false otherwise
     */
    public boolean getHasPickedFromBench(){
        return hasPickedFromBench;
    }

    /**
     * Sets whether the player has picked from the bench.
     *
     * @param hasPicked the new bench picked status
     */
    public void setHasPickedFromBench(boolean hasPicked) {
        this.hasPickedFromBench = hasPicked;
    }

    /**
     * Sets the tile currently picked by the player.
     *
     * @param pickedTile the Tile to set as picked
     */
    public void setPickedTile(Tile pickedTile) {
        this.pickedTile = pickedTile;
    }

    /**
     * Returns a string representation of the player.
     *
     * @return a string containing the player's name
     */
    @Override
    public String toString() {
        return "Player{name='" + username + "}";
    }

    /**
     * Checks if the player has completed ship-related actions.
     *
     * @return true if ship actions are done, false otherwise
     */
    public boolean getShipDone(){
        return shipDone;
    }

    /**
     * Checks if the player has completed crew-related actions.
     *
     * @return true if crew actions are done, false otherwise
     */
    public boolean getCrewDone(){
        return crewDone;
    }

    /**
     * Sets the ship completion status and resets the picked status.
     *
     * @param value the new ship done status
     */
    public void setShipDone(boolean value){
        this.shipDone = value;
        setHasPicked(false);
    }

    /**
     * Sets the crew completion status.
     *
     * @param value the new crew done status
     */
    public void setCrewDone(boolean value){
        this.crewDone = value;
    }

    /**
     * Gets the player's assigned color.
     *
     * @return the Color of the player
     */
    public Color getColor(){
        return color;
    }

    /**
     * Gets the emoji symbol representing the player's color.
     *
     * @return a string containing the color emoji with spaces
     */
    public String getColorSymbol(){
        return switch (color) {
            case org.example.gc03.Model.Color.RED -> "  🔴 ";
            case org.example.gc03.Model.Color.BLUE -> "  🔵 ";
            case org.example.gc03.Model.Color.YELLOW -> "  🟡 ";
            case org.example.gc03.Model.Color.GREEN -> "  🟢 ";
        };
    }

    /**
     * Notifies listeners of property changes.
     *
     * @param evt the PropertyChangeEvent to propagate
     */
    public void notifyPropertyChange(PropertyChangeEvent evt) {
        if(this.listener != null) {
            this.listener.propertyChange(evt);
        }
    }

    /**
     * Sends an update command to the listener.
     *
     * @param command the ClientCommand to send as an update
     */
    public void notifyUpdate(ClientCommand command){
        if(listener != null){
            this.listener.sendUpdate(command);
        }
    }

    /**
     * Clears all pending decisions and resets ship components.
     *
     * <p>This method clears the decision manager and resets all double engines,
     * double cannons, and shield generators to their default state.</p>
     */
    public void clearDecisions(){
        decisionManager.clear();
        ship.getDoubleEngines().defaultKeySet().stream().forEach(x -> x.reset());
        ship.getDoubleCannons().defaultKeySet().stream().forEach(x -> x.reset());
        ship.getShieldGenerators().defaultKeySet().stream().forEach(x -> x.reset());
    }

    /**
     * Marks the player's turn as completed.
     */
    public void endTurn() {
        this.turnDone = true;
    }

    /**
     * Starts a new turn for the player.
     */
    public void beginTurn() {
        this.turnDone = false;
    }

    /**
     * Checks if the player's turn is completed.
     *
     * @return true if the turn is done, false otherwise
     */
    public boolean isTurnDone() {
        return turnDone;
    }
}