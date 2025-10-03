package org.example.gc03.Controller;

import org.example.gc03.Controller.GameCommands.*;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Save.GameLoader;
import org.example.gc03.Model.Save.GameSaver;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.ServerController;
import org.example.gc03.utils.Isomorphism;
import org.example.gc03.utils.Pair;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Controller class that manages game lifecycle, player interactions, and command execution.
 * This class serves as the main coordinator between the game model and player views,
 * handling game creation, loading, player joining/rejoining, and command processing
 * through a multi-threaded command queue system.
 */
public class GameController {

    /** The game model instance managed by this controller */
    private Game game;

    /** Unique identifier for this game instance */
    private UUID uuid;

    /** Bidirectional mapping between player names and their corresponding player proxies */
    private Isomorphism<String, PlayerProxy> views;

    /** Game saver instance for persisting game state */
    private GameSaver gameSaver;

    /** Difficulty level of the game */
    private int level;

    /** Maximum number of players allowed in the game */
    private int numOfPlayers;

    /** List of players who can load this game */
    private List<Player> playersForLoad;

    /** Bidirectional mapping between player names and their assigned colors */
    private Isomorphism<String, Color> playerAndColors;

    /** Game loader instance for restoring saved game states */
    private GameLoader gameLoader;

    /** Thread-safe queue for processing game commands sequentially */
    private BlockingQueue<Pair<GameCommand, PlayerProxy>> commandQueue;

    /** Flag indicating whether this game was loaded from a saved state */
    private boolean isLoaded;

    /**
     * Constructs a new GameController for a fresh game with the specified parameters.
     * Initializes the game, sets up command processing, and automatically joins the first player.
     *
     * @param level The difficulty level of the game
     * @param numOfPlayers The maximum number of players allowed
     * @param playerName The name of the first player
     * @param color The color assigned to the first player
     * @param uuid The unique identifier for this game
     * @param firstPlayerProxy The player proxy for the first player
     */
    public GameController(int level, int numOfPlayers, String playerName, Color color, UUID uuid, PlayerProxy firstPlayerProxy) {
        this.uuid = uuid;
        this.isLoaded = false;
        this.playersForLoad = new ArrayList<>();
        this.gameSaver = new GameSaver(ServerController.getInstance().getSavePath() + uuid.toString()+".json");
        this.game = new Game(level, numOfPlayers, uuid, gameSaver);
        this.views = new Isomorphism<>();
        this.playerAndColors = new Isomorphism<>();
        this.numOfPlayers = numOfPlayers;
        this.level = level;
        this.commandQueue = new LinkedBlockingQueue<>();
        new Thread(this::pollCommandQueue).start();
        new GameCommandJoinGame(playerName, color, uuid).execute(this, firstPlayerProxy);
    }

    /**
     * Constructs a GameController for loading a previously saved game with specified game state.
     * Initializes the game with saved parameters and sets up command processing for loaded players.
     *
     * @param level The difficulty level of the saved game
     * @param numOfPlayers The maximum number of players in the saved game
     * @param seed The random seed used in the saved game
     * @param dice The dice state from the saved game
     * @param gameLoader The game loader containing saved game data
     * @param uuid The unique identifier of the saved game
     * @param hourglassUsages The number of hourglass usages from the saved game
     * @param remainPeriod The remaining period from the saved game
     */
    public GameController(int level, int numOfPlayers, long seed, Dice dice, GameLoader gameLoader, UUID uuid, int hourglassUsages, int remainPeriod) {
        //game controller after loading
        this.uuid = uuid;
        this.isLoaded = true;
        this.gameSaver = new GameSaver(ServerController.getInstance().getSavePath() + uuid.toString()+".json");
        this.game = new Game(level, numOfPlayers, uuid, gameSaver, seed, dice, hourglassUsages, remainPeriod);
        this.views = new Isomorphism<>();
        this.gameLoader = gameLoader;
        this.playersForLoad = new ArrayList<>(gameLoader.getPlayers());
        this.playerAndColors = new Isomorphism<>();
        this.numOfPlayers = numOfPlayers;
        this.level = level;
        this.commandQueue = new LinkedBlockingQueue<>();
        new Thread(this::pollCommandQueue).start();
    }

    /**
     * Returns whether this game controller represents a loadable (previously saved) game.
     *
     * @return true if the game was loaded from a saved state, false otherwise
     */
    public boolean getIsLoadable() {
        return this.isLoaded;
    }

    /**
     * Continuously polls the command queue and executes commands in a separate thread.
     * This method runs in an infinite loop, processing commands sequentially to ensure thread safety.
     */
    private void pollCommandQueue() {
        while (true){
            try {
                Pair<GameCommand, PlayerProxy> c = commandQueue.take();
                GameCommand command = c.getLeft();
                PlayerProxy playerProxy = c.getRight();
                if (command != null && playerProxy != null) {
                    command.execute(game, playerProxy);
                }
            }catch (InterruptedException e){
                System.out.println("69€ che non succede");
            }

        }
    }

    /**
     * Handles player joining logic for both new and loaded games.
     * For new games, allows any player to join. For loaded games, only allows previously saved players to rejoin.
     *
     * @param playerName The name of the player attempting to join
     * @param color The color requested by the player
     * @param playerProxy The player proxy for communication
     * @throws InvalidArgumentException if the player cannot join due to name conflicts or game restrictions
     */
    public void joinGame(String playerName, Color color, PlayerProxy playerProxy) throws InvalidArgumentException {
        if(playersForLoad.isEmpty()){
            //the game can be joined by everyone
            try {
                this.playerAndColors.put(playerName, color);
            }catch (InvalidArgumentException e){
                System.out.println("[GameController] Invalid argument");
                throw new InvalidArgumentException("The name you choose has already been used");
            }
            game.joinGame(playerName, color, playerProxy.getListener());
            views.put(playerName, playerProxy);
        }else{
            System.out.println("[GameController] playersForLoad is not empty and the player name is " + playerName);
            for(Player player : playersForLoad){
                System.out.println("player: " + player.getUsername());
            }
            boolean canLoad = false;
            for(Player player : playersForLoad){
                if(player.getUsername().equals(playerName)){
                    canLoad = true;
                    //the player can rejoin the game
                    System.out.println("[GameController] player has name " + player.getUsername() + " and color " + player.getColor());
                    game.joinGame(playerName, player.getColor(), playerProxy.getListener());
                    views.put(playerName, playerProxy);
                    this.gameLoader.newPlayerHasJoined();
                    try {
                        this.playerAndColors.put(playerName, player.getColor());
                    }catch (InvalidArgumentException e){
                        System.out.println("[GameController] Invalid argument");
                        throw new InvalidArgumentException("The name you choose has already been used");
                    }
                }
            }
            if(!canLoad){
                throw new InvalidArgumentException("No player with this name was a player of this game");
            }else{
                ServerController.getInstance().addController(this);
            }

            /*//FIXME: resilienza alle disconnessioni
            //the game can be joined only by some players
            if(!views.defaultContainsKey(playerName)) {
                playerProxy.sendMessage("[INFO][GameController] you cannot join, you were not a player of this game");
                throw new InvalidArgumentException("not a player of this game");
            }
            else{
                views.replace(playerName, playerProxy);
                // this will be changed with notifier inside game method to restore player isInGame state variable
                game.joinGame(playerName, color, playerProxy.getListener());
                //views.put(playerName, playerProxy);
                playerProxy.sendMessage("[INFO] Welcome back " + playerName + " you can continue your match!");

            }*/
        }

    }

    /**
     * Handles player rejoining for existing games after disconnection.
     * Validates that the player was previously part of the game before allowing rejoin.
     *
     * @param playerName The name of the player attempting to rejoin
     * @param color The color of the rejoining player
     * @param playerProxy The new player proxy for communication
     * @throws InvalidArgumentException if the player was not part of the original game
     * @throws IOException if there's an error during the rejoin process
     */
    public void reJoinGame(String playerName, Color color, PlayerProxy playerProxy) throws InvalidArgumentException, IOException {
        if(!views.defaultContainsKey(playerName)) {
            playerProxy.sendMessage("[INFO][GameController] you cannot join, you were not a player of this game");
            throw new InvalidArgumentException("not a player of this game");
            //game.joinGame(playerName, color, playerProxy.getListener());
            //views.put(playerName, playerProxy);
        }
        else{
            views.replace(playerName, playerProxy);
            // this will be changed with notifier inside game method to restore player isInGame state variable
            playerProxy.sendMessage("[INFO] Welcome back " + playerName + " you can continue your match!");
        }

    }

    /**
     * Retrieves the player proxy associated with the given player name.
     *
     * @param playerName The name of the player
     * @return The PlayerProxy associated with the player, or null if not found
     */
    public PlayerProxy getPlayerProxy(String playerName) {
        return views.defaultGet(playerName);
    }

    /**
     * Generates a JSON string containing comprehensive game information.
     * Includes game UUID, level, player counts, loadable status, and player-color mappings.
     *
     * @return A JSON formatted string with game information
     */
    public String getInformation() {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"uuid\":\"").append(uuid.toString()).append("\",");
        json.append("\"level\":").append(level).append(",");
        json.append("\"numOfPlayers\":").append(numOfPlayers).append(",");
        json.append("\"numOfPlayersJoined\":").append(playerAndColors.defaultSize()).append(",");
        json.append("\"isLoadable\":").append(getIsLoadable()).append(",");
        json.append("\"playersAndColors\":{");

        // Build players and colors object
        boolean first = true;
        for (Map.Entry<String, Color> entry : playerAndColors.entrySet()) {
            if (!first) {
                json.append(",");
            }
            json.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue().toString()).append("\"");
            first = false;
        }

        json.append("}");
        json.append("}");

        return json.toString();
    }

    /**
     * Returns the game saver instance used for persisting game state.
     *
     * @return The GameSaver instance associated with this game
     */
    public GameSaver getGameSaver() {
        return gameSaver;
    }

    /**
     * Returns the unique identifier of this game.
     *
     * @return The UUID of this game instance
     */
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Validates and queues a game command for execution.
     * Ensures that only the actual sender can execute commands under their name.
     *
     * @param command The game command to execute
     * @param playerProxy The player proxy attempting to execute the command
     */
    public void executeCommand(GameCommand command, PlayerProxy playerProxy) {
        try {
            PlayerProxy sender = views.defaultGet(command.getSenderName());
            if(sender!= null) {
                if (sender.equals(playerProxy)) {
                    commandQueue.put(new Pair<>(command, playerProxy));
                } else {
                    playerProxy.sendMessage("[ERROR] You are not " + command.getSenderName());
                }
            }
            else{
                if(playerProxy != null) {
                    playerProxy.sendMessage("[ERROR] You are not a valid player");
                }
            }
        }
        catch(InterruptedException e){
            System.out.println("altri 69€ che non succede");
            playerProxy.sendMessage("[ERROR] unexpected error");
        }
    }

    /**
     * Handles player disconnection by updating game state and potentially ending the game.
     * If all players disconnect, removes the game from the server and cleans up resources.
     *
     * @param playerProxy The player proxy of the disconnected player
     */
    public synchronized void signalPlayerDisconnected(PlayerProxy playerProxy) {
        game.setPlayerDisconnected(views.inverseGet(playerProxy));
        System.out.println("[INFO] player " + views.inverseGet(playerProxy) + " disconnected");
        //if(game.getNumberDisconnected() == views.defaultSize()){ commented in order to implement the base behavior without resilience
        if(game.getNumberDisconnected() > 0){
            //all the players has been disconnected in the resilience case, in this case just one
            ServerController.getInstance().removeController(uuid);
            for(String playerName: views.getDefaultMap()){
                //line removed so that the name is removed only if the game goes in gameOver state
                //ServerController.getInstance().removeClientName(playerName);
                game.abort();
            }
        }
    }

    /**
     * Checks whether the game has been started.
     *
     * @return true if the game has started, false otherwise
     */
    public boolean isStarted(){
        return game.isStarted();
    }
}