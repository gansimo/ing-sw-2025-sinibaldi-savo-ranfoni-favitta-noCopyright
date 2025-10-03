package org.example.gc03.Model.Save;

import com.google.gson.*;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.gc03.Controller.GameCommands.GameCommand;
import org.example.gc03.Controller.GameCommands.GameCommandJoinGame;
import org.example.gc03.Controller.GameController;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Player;
import org.example.gc03.ServerController;
import org.example.gc03.utils.Isomorphism;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * The GameLoader class is responsible for loading and restoring saved games from JSON files.
 * It handles the deserialization of game state, player information, and command history,
 * allowing players to reconnect to previously saved games and continue from where they left off.
 *
 * <p>The class manages the process of:
 * <ul>
 *   <li>Loading game data from JSON files stored in the savedGames directory</li>
 *   <li>Reconstructing player objects with their associated colors and states</li>
 *   <li>Recreating the game controller with the saved parameters</li>
 *   <li>Executing stored commands to restore the game state</li>
 *   <li>Managing player reconnection process</li>
 * </ul>
 *
 */
public class GameLoader {

    /** The parsed JSON object representing the entire saved game */
    private JsonObject game;

    /** The file path to the saved game JSON file */
    private String filepath;

    /** List of game commands that were executed during the original game session */
    private List<GameCommand> commands;

    /** The PlayerProxy of the first player to reconnect to the saved game */
    PlayerProxy firstPlayerProxy;

    /** The username of the first player to reconnect */
    String nameFirstPlayerProxy;

    /** List of Player objects reconstructed from the saved game data */
    private List<Player> players;

    /** Counter tracking how many players have joined the restored game */
    private int hasJoined; //when is equal to numPlayers, it is loaded the entire game with commands

    /** Unique identifier for the game session */
    private UUID uuid;

    /** Random seed used for game randomization, preserved from the original game */
    private long seed;

    /** Difficulty level of the game */
    private int level;

    /** Total number of players in the game */
    private int numPlayers;

    /** The reconstructed game controller managing the restored game */
    private GameController gameController;

    /** Dice object initialized with the saved seed for consistent randomization */
    private Dice dice;

    /** Number of hourglass power-ups used in the game */
    private int hourglassUsages;

    /** Remaining seconds in the current game hourglass */
    private int remainSeconds;

    /**
     * Constructs a GameLoader instance and initializes it by loading game data from a JSON file.
     *
     * <p>This constructor performs the following operations:
     * <ul>
     *   <li>Constructs the file path based on the provided UUID</li>
     *   <li>Parses the JSON file containing the saved game data</li>
     *   <li>Extracts game parameters (seed, level, hourglass usages, remaining time)</li>
     *   <li>Reconstructs the Dice object with the saved seed</li>
     *   <li>Deserializes player information and creates Player objects</li>
     * </ul>
     *
     * @param uuid The unique identifier of the saved game to load
     * @param firstPlayerProxy The PlayerProxy of the first player attempting to reconnect
     * @param nameFirstPlayerProxy The username of the first player attempting to reconnect
     * @throws RuntimeException if the JSON file cannot be read or parsed
     */
    public GameLoader(UUID uuid, PlayerProxy firstPlayerProxy, String nameFirstPlayerProxy) throws ResourceNotFoundException {
        hasJoined = 0;
        this.filepath = ServerController.getInstance().getSavePath() + uuid.toString() + ".json";
        this.firstPlayerProxy = firstPlayerProxy;
        this.nameFirstPlayerProxy = nameFirstPlayerProxy;
        try(FileReader reader = new FileReader(filepath)) {
            JsonElement json = new JsonParser().parseReader(reader);
            game = json.getAsJsonObject();
            commands = new ArrayList<>();
            this.uuid = uuid;
            this.seed = game.get("seed").getAsLong();
            this.level = game.get("level").getAsInt();
            this.hourglassUsages = game.has("hourglassUsages") ? game.get("hourglassUsages").getAsInt() : 0;
            this.remainSeconds = game.has("remainPeriod") ? game.get("remainPeriod").getAsInt() : 0;
            this.dice = new Dice(this.seed);
            JsonArray JsonPlayers = game.getAsJsonArray("players");
            this.players = new ArrayList<>();
            for(JsonElement player: JsonPlayers) {
                JsonObject playerJson = player.getAsJsonObject();
                String name = playerJson.get("name").getAsString();
                Color color = Color.valueOf(playerJson.get("color").getAsString());
                players.add(new Player(name, level, color, dice));
            }
            this.numPlayers = players.size();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        boolean firstIsOk = false;
        for(Player p: players) {
            if(p.getUsername().equals(nameFirstPlayerProxy)) {
                firstIsOk = true;
                break;
            }
        }
        if(!firstIsOk) {
            throw new ResourceNotFoundException("The player is not a player of the game!");
        }
    }

    /**
     * Creates and initializes a new GameController instance with the loaded game parameters.
     *
     * <p>This method reconstructs the game controller using the saved game state parameters
     * and automatically joins the first player who initiated the game loading process.
     * The GameController is initialized with the original game settings including level,
     * number of players, seed, dice state, hourglass usages, and remaining time.
     *
     * @return A fully initialized GameController ready to continue the saved game
     */
    public GameController createGame(){
        this.gameController = new GameController(this.level, this.numPlayers, this.seed, this.dice, this, uuid, hourglassUsages, remainSeconds);
        new GameCommandJoinGame(nameFirstPlayerProxy, this.getColor(nameFirstPlayerProxy), uuid).execute(this.gameController, firstPlayerProxy);
        return gameController;
    }

    /**
     * Retrieves the color associated with a specific player name.
     *
     * <p>This method searches through the reconstructed player list to find the player
     * with the specified username and returns their associated color. This is used
     * during the reconnection process to ensure players maintain their original colors.
     *
     * @param playerName The username of the player whose color is being requested
     * @return The Color enum value associated with the player, or null if player not found
     */
    private Color getColor(String playerName) {
        for(Player p: players) {
            if(p.getUsername().equals(playerName)) {
                return p.getColor();
            }
        }
        return null;
    }

    /**
     * Increments the counter of players who have joined the restored game.
     *
     * <p>This method is called each time a player successfully reconnects to the saved game.
     * When the number of joined players equals the original number of players in the game,
     * it triggers the execution of all stored commands to fully restore the game state.
     * This ensures that the game state is only restored once all original players have reconnected.
     */
    public void newPlayerHasJoined(){
        hasJoined++;
        if(hasJoined == this.numPlayers){
            this.applyCommands();
        }
        System.out.println("New player has joined the game");
    }

    /**
     * Returns the list of players reconstructed from the saved game data.
     *
     * @return An immutable view of the list of Player objects loaded from the saved game
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Applies all stored game commands to restore the complete game state.
     *
     * <p>This method deserializes and executes all commands that were performed during
     * the original game session. It uses Gson to deserialize each command from JSON
     * back into its original GameCommand subclass, then executes them in the same order
     * they were originally performed. This process reconstructs the exact game state
     * that existed when the game was saved.
     *
     * <p>The method handles:
     * <ul>
     *   <li>Parsing the commands array from the JSON game data</li>
     *   <li>Deserializing command parameters using Gson</li>
     *   <li>Executing commands through the game controller</li>
     * </ul>
     *
     * @throws RuntimeException if command classes cannot be found or deserialized
     */
    public void applyCommands() {
        try {
            JsonArray jsonCommands = game.has("commands")? game.getAsJsonArray("commands") : new JsonArray();
            Gson gson = new Gson();
            this.commands = new ArrayList<>();
            if(jsonCommands.size() > 0) {
                for (JsonElement com : jsonCommands) {
                    JsonObject commInfo = com.getAsJsonObject();
                    String className = commInfo.get("className").getAsString();
                    String senderName = commInfo.get("senderName").getAsString();

                    //System.out.println("[DEBUG] Trying to deserialize: " + className);
                    //System.out.println("[DEBUG] JSON: " + commInfo.toString());

                    try {
                        Class<?> commandClass = Class.forName(className);
                        GameCommand gc = (GameCommand) gson.fromJson(commInfo, commandClass);
                        this.gameController.executeCommand(gc, this.gameController.getPlayerProxy(senderName));
                        //System.out.println("[DEBUG] EXECUTED: " + commInfo.toString());
                    } catch (Exception e) {
                        System.err.println("[ERROR] Failed to deserialize command: " + className);
                        System.err.println("[ERROR] JSON was: " + commInfo.toString());
                        throw e;
                    }
                }
            }


        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}