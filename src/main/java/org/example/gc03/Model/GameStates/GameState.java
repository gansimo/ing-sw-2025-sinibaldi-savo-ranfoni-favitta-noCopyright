package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateBoard;
import org.example.gc03.Controller.PlayerProxyEventListener;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.*;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Player;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * Abstract base class for the State Pattern implementation of game states.
 * 
 * This class defines the interface for all possible actions that can modify the game model.
 * Each concrete subclass represents a specific state of the game and overrides only the methods
 * that are valid in that state. If an action is not valid in the current state, the default
 * implementation (usually empty or throwing an exception) is used.
 * 
 * The state pattern ensures that only actions appropriate to the current game state are executed.
 * State transitions are managed by setting a new GameState instance in the Game.
 */
public abstract class GameState {
    /**
     * Reference to the main game logic.
     */
    protected Game game;
    /**
     * Reference to the game data model.
     */
    protected GameData gd;

    /**
     * Constructs a GameState with references to the game and its data.
     *
     * @param game the main game logic
     * @param gd   the game data model
     */
    public GameState(Game game, GameData gd) {
        this.game = game;
        this.gd = gd;
    }

    /**
     * Handles a player rejoining the game. Only valid in certain states.
     *
     * @param playerName   the name of the player rejoining
     * @param color        the color of the player
     * @param playerProxy  the proxy for player communication
     * @throws InvalidArgumentException if the arguments are invalid or not allowed in this state
     */
    public void reJoinGame(String playerName, Color color, PlayerProxy playerProxy) throws InvalidArgumentException {}

    /**
     * Handles a player joining the game. Only valid in certain states.
     *
     * @param username        the name of the player joining
     * @param color           the color of the player
     * @param playerListener  the event listener for the player
     * @throws InvalidArgumentException if the arguments are invalid or not allowed in this state
     */
    public void joinGame(String username, Color color, PlayerProxyEventListener playerListener) throws InvalidArgumentException {};

    /**
     * Handles playing a card. Only valid in certain states.
     */
    public void playCard(){};

    /**
     * Starts the game. Only valid in certain states.
     */
    public void startGame(){};

    /**
     * Handles picking a hidden tile. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @return the picked tile, or null if not handled
     * @throws HourglassException if the hourglass has expired
     * @throws IllegalStateException if not allowed in this state
     * @throws ResourceNotFoundException if there are no more hidden tiles
     * @throws ShipDoneException if the player has already completed his ship
     */
    public Tile pickHiddenTile(String playerName) throws HourglassException, IllegalStateException, ResourceNotFoundException, ShipDoneException {
        return null;    // TODO: handling return type correctly in command
    };

    /**
     * Handles picking a revealed tile. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param i          the index of the tile
     * @throws HourglassException if the hourglass has expired
     * @throws IllegalStateException if not allowed in this state
     * @throws ResourceNotFoundException if there are no more revealed tiles
     * @throws ShipDoneException if the player has already completed his ship
     */
    public void pickRevealedTile(String playerName, int i) throws HourglassException, IllegalStateException, ResourceNotFoundException, ShipDoneException {}

    /**
     * Handles picking a tile from the bench. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param i          the index of the tile
     * @throws HourglassException if the hourglass has expired
     * @throws IllegalStateException if not allowed in this state
     * @throws ResourceNotFoundException if there is no bench
     * @throws ShipDoneException if the player has already completed his ship
     * @throws CapacityException if the bench is empty
     */
    public void pickFromBench(String playerName, int i) throws CapacityException, HourglassException, IllegalStateException, ResourceNotFoundException, ShipDoneException {}

    /**
     * Handles discarding a tile. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws HourglassException if the hourglass has expired
     * @throws IllegalStateException if not allowed in this state
     * @throws ResourceNotFoundException if no tile has been picked
     */
    public void discardTile(String playerName) throws HourglassException, IllegalStateException, ResourceNotFoundException {}

    /**
     * Handles putting a tile in the bench. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws HourglassException if the hourglass has expired
     * @throws IllegalStateException if not allowed in this state
     * @throws CapacityException if the bench is full
     * @throws ResourceNotFoundException if there is no tile in hand
     */
    public void putInBench(String playerName) throws HourglassException, IllegalStateException, CapacityException, ResourceNotFoundException {}

    /**
     * Handles adding a tile to the ship. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param pos        the position to add the tile
     * @throws HourglassException the hourglass has expired
     * @throws IllegalStateException if not allowed in this state
     * @throws InvalidArgumentException added in a bad position
     * @throws ResourceNotFoundException if no resource is found
     * @throws ShipDoneException the ship is done
     */
    public void addTile(String playerName, Position pos) throws HourglassException, IllegalStateException, InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException, ShipDoneException {}

    /**
     * Rotates the last picked tile to the right. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws HourglassException the hourglass has expired
     * @throws IllegalStateException if not allowed in this state
     * @throws ResourceNotFoundException if no resource is found
     */
    public void rotateTileRight(String playerName) throws HourglassException, IllegalStateException, ResourceNotFoundException {};

    /**
     * Rotates the last picked tile to the left. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws HourglassException the hourglass has expired
     * @throws IllegalStateException if not allowed in this state
     * @throws ResourceNotFoundException if no resource is found
     */
    public void rotateTileLeft(String playerName) throws HourglassException, IllegalStateException, ResourceNotFoundException {};

    /**
     * Removes the last added tile. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws HourglassException the hourglass has expired
     * @throws IllegalStateException if not allowed in this state
     * @throws ResourceNotFoundException if no resource is found
     * @throws ShipDoneException if not allowed in this state
     */
    public void removeLastAddedTile(String playerName) throws HourglassException, IllegalStateException, ResourceNotFoundException, ShipDoneException {};

    /**
     * Displays the ship for the specified player. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws InvalidArgumentException bad command
     * @throws ResourceNotFoundException if no resource is found
     */
    public void displayShip(String playerName) throws InvalidArgumentException, ResourceNotFoundException {};

    /**
     * Allows a player to look at a deck. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param index      the index of the deck
     * @throws InvalidArgumentException for example if it is called in level 0
     * @throws HourglassException if the hourglass has expired
     * @throws IllegalStateException if not allowed in this state
     * @throws ResourceNotFoundException if no resource is found
     */
    public void lookAtDeck(String playerName, int index) throws InvalidArgumentException, HourglassException, IllegalStateException, ResourceNotFoundException {
        throw new InvalidArgumentException("Decks are visible only in ship building state");
    }

    /**
     * Prints the ship for the specified player using the provided proxy. Only valid in certain states.
     *
     * @param playerName  the name of the player
     * @param playerProxy the proxy for player communication
     * @throws ResourceNotFoundException if not allowed in this state
     */
    public void printShip(String playerName, PlayerProxy playerProxy) throws ResourceNotFoundException {}

    /**
     * Transitions the game to the next state.
     *
     * @param state the new game state
     */
    public void nextState(GameState state) {
        game.setState(state);
    }

    /**
     * Marks the ship as done for the specified player. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if not allowed in this state
     */
    public void setShipDone(String playerName) throws ResourceNotFoundException {}

    /**
     * Starts the hourglass for the specified player. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException resource not found
     * @throws HourglassException if the hourglass has been started for the third time or has not finished yet
     */
    public void startHourglass(String playerName) throws ResourceNotFoundException, HourglassException {}

    /**
     * Removes a tile from the specified position. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param pos        the position of the tile
     * @throws ResourceNotFoundException if not allowed in this state
     */
    public void removeTile(String playerName, Position pos) throws ResourceNotFoundException {};

    /**
     * Allows a player to choose a sub-ship. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param index      the index of the sub-ship
     * @throws ResourceNotFoundException badCommand
     * @throws IndexOutOfBoundsException index passed out of bound
     */
    public void chooseSubShip(String playerName, int index)  throws ResourceNotFoundException, IndexOutOfBoundsException {}

    /**
     * Displays the board. Only valid in certain states.
     */
    public void displayBoard(){};

    /**
     * Adds a player to the game at the specified starting point. Only valid in certain states.
     *
     * @param playerName    the name of the player
     * @param startingPoint the starting position
     * @throws InvalidArgumentException the player has chosen the same position of another player
     * @throws ResourceNotFoundException no resource found
     */
    public void addPlayer(String playerName, int startingPoint) throws InvalidArgumentException, ResourceNotFoundException {};

    /**
     * Receives the player's decision for planet index. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param dec        the decision index
     * @throws ResourceNotFoundException no resource found
     * @throws InvalidArgumentException if not allowed in this state
     */
    public void receivePlanetIndexDecision(String playerName, int dec) throws ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException{};

    /**
     * Receives the player's confirmation for engine power. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException no resource found
     * @throws InvalidArgumentException if not allowed in this state
     */
    public void receiveEnginePowerDone(String playerName) throws ResourceNotFoundException, InvalidArgumentException {};

    /**
     * Receives the player's confirmation for cannon power. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException no resource found
     * @throws InvalidArgumentException if not allowed in this state
     */
    public void receiveCannonPowerDone(String playerName) throws ResourceNotFoundException, InvalidArgumentException {};

    /**
     * Receives the player's confirmation for shield. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException no resource found
     * @throws InvalidArgumentException if not allowed in this state
     */
    public void receiveShieldDone(String playerName) throws ResourceNotFoundException, InvalidArgumentException {};

    /**
     * Sets whether the player accepts a reward. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param accepted   true if the reward is accepted
     * @throws ResourceNotFoundException if not allowed in this state
     */
    public void setGainReward(String playerName, boolean accepted) throws ResourceNotFoundException {}

    /**
     * Removes crew from the specified position. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param position   the position to remove crew from
     * @param quant      the quantity to remove
     * @throws ResourceNotFoundException resource not found
     * @throws InvalidArgumentException if not allowed in this state
     */
    public void removeCrew(String playerName, Position position, int quant) throws ResourceNotFoundException, InvalidArgumentException {}

    /**
     * Sets a human crew member at the specified position. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param position   the position to set the human
     * @throws ResourceNotFoundException resource not found
     * @throws InvalidArgumentException if not allowed in this state
     */
    public void setHuman(String playerName, Position position) throws ResourceNotFoundException, InvalidArgumentException {}

    /**
     * Sets an alien crew member at the specified position. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param position   the position to set the alien
     * @param type       the type of alien
     * @throws ResourceNotFoundException resource not found
     * @throws InvalidArgumentException if not allowed in this state
     */
    public void setAlien(String playerName, Position position, AlienType type) throws ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException {};

    /**
     * Removes a box from the specified position. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param position   the position to remove the box from
     * @param index      the index of the box
     * @throws ResourceNotFoundException resource not found
     * @throws InvalidArgumentException if not allowed in this state
     */
    public void removeBox(String playerName, Position position, int index) throws ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException {}

    /**
     * Removes batteries from the specified position. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param position   the position to remove batteries from
     * @param quantity   the number of batteries to remove
     * @throws ResourceNotFoundException if not allowed in this state
     */
    public void removeBatteries(String playerName, Position position, int quantity) throws ResourceNotFoundException {}

    /**
     * Marks the cargo loading as done for the player. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if not allowed in this state
     */
    public void loadCargoDone(String playerName) throws ResourceNotFoundException {}

    /**
     * Adds a box to the specified position. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param position   the position to add the box to
     * @param index      the index for the box
     * @throws ResourceNotFoundException resource not found
     * @throws CapacityException the cargo is full
     * @throws InvalidArgumentException if not allowed in this state
     */
    public void addBox(String playerName, Position position, int index) throws ResourceNotFoundException, CapacityException, InvalidArgumentException, InvalidArgumentException {}

    /**
     * Switches boxes between two positions. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param source     the source position
     * @param s          the index in the source
     * @param dest       the destination position
     * @param d          the index in the destination
     * @throws ResourceNotFoundException resource not found
     * @throws InvalidArgumentException bad command
     * @throws CapacityException if not allowed in this state
     */
    public void switchBoxes(String playerName, Position source, int s, Position dest, int d) throws ResourceNotFoundException, InvalidArgumentException, CapacityException, InvalidArgumentException, InvalidArgumentException {}

    /**
     * Activates a double engine at the specified positions. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param ep         the engine position
     * @param bp         the battery position
     * @throws ResourceNotFoundException if there is no double engine to be activated
     * @throws IllegalStateException if not allowed in this state
     */
    public void activateDoubleEngine(String playerName, Position ep, Position bp) throws ResourceNotFoundException, IllegalStateException {}

    /**
     * Activates a double cannon at the specified positions. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param ep         the cannon position
     * @param bp         the battery position
     * @throws ResourceNotFoundException if there is no double cannon to be activated
     * @throws IllegalStateException if not allowed in this state
     */
    public void activateDoubleCannon(String playerName, Position ep, Position bp) throws ResourceNotFoundException, IllegalStateException {}

    /**
     * Activates a shield at the specified positions. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @param ep         the shield position
     * @param bp         the battery position
     * @throws ResourceNotFoundException if there is no shield to be activated
     * @throws IllegalStateException if not allowed in this state
     */
    public void activateShield(String playerName, Position ep, Position bp) throws ResourceNotFoundException, IllegalStateException {}

    /**
     * Handles a player abandoning the game. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if not allowed in this state
     */
    public void abandon(String playerName) throws ResourceNotFoundException {
        // decide in which states this is legit
        Player p = gd.getPlayerByName(playerName);
        p.setIsAlive(false);
        p.notifyUpdate(new ClientCommandShowInfo("Dead", "You are out of the race!"));
        List<Player> players = gd.getAllPlayers();
        for(Player player: players){
            player.notifyUpdate(new ClientCommandUpdateBoard(p.getUsername(), -1));
        }
    }

    /**
     * Handles a player attempting to play a drawn card. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if not allowed in this state
     */
    public void playDrawnCard(String playerName) throws ResourceNotFoundException {
        gd.getPlayerByName(playerName).notifyUpdate(new ClientCommandShowError("Draw error","Wait for your turn!"));
    }

    /**
     * Marks the crew setup as done for the player. Only valid in certain states.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if not allowed in this state
     */
    public void setCrewDone(String playerName) throws ResourceNotFoundException {}
}

