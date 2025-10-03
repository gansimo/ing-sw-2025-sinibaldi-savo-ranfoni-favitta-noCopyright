package org.example.gc03.Model.Save;

import org.example.gc03.Model.Player;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.*;
import java.util.*;

/**
 * The GameSaver class is responsible for persisting game state and data to JSON files.
 * It provides functionality to incrementally save different aspects of a game session,
 * including game parameters, player information, executed commands, and timing data.
 *
 * <p>This class follows an incremental saving approach where different game components
 * are saved at different times during the game lifecycle:
 * <ul>
 *   <li>Initial game setup (seed and level) when a new game is created</li>
 *   <li>Player information and game UUID when players join</li>
 *   <li>Game commands as they are executed during gameplay</li>
 *   <li>Timing information (remaining time and hourglass usage) during gameplay</li>
 * </ul>
 *
 * <p>The class manages JSON file operations safely by reading existing content,
 * modifying it, and writing it back to ensure data consistency and prevent data loss.
 *
 */
public class GameSaver {

    /** The file path where the game data will be saved in JSON format */
    String filepath;

    /**
     * Constructs a GameSaver instance with the specified file path.
     *
     * @param filepath The path where the JSON game file will be created and maintained
     */
    public GameSaver(String filepath) {
        this.filepath = filepath;
    }

    /**
     * Saves or updates timing information in the game file.
     *
     * <p>This method updates the saved game file with current timing data, including
     * the remaining time period and the number of hourglass power-ups that have been used.
     * This information is crucial for restoring the exact game state when loading a saved game.
     *
     * <p>The method performs the following operations:
     * <ul>
     *   <li>Verifies that the game file exists</li>
     *   <li>Reads the current JSON content</li>
     *   <li>Updates the timing fields</li>
     *   <li>Writes the modified content back to the file</li>
     * </ul>
     *
     * @param remainPeriod The number of seconds remaining in the current game period/timer
     * @param usages The total number of hourglass power-ups that have been used in the game
     */
    public void saveTime(long remainPeriod, int usages){
        try {
            File jsonFile = new File(filepath);
            if(!jsonFile.exists()){
                System.out.println("[ERROR]File does not exist");
                return;
            }
            FileReader fileReader = new FileReader(jsonFile);
            //reads the existing file
            JSONObject saveGameJson = new JSONObject(new JSONTokener(fileReader));
            fileReader.close();
            //adding to the existing file
            saveGameJson.put("hourglassUsages", usages);
            saveGameJson.put("remainPeriod", remainPeriod);
            FileWriter fileWriter = new FileWriter(jsonFile);
            fileWriter.write(saveGameJson.toString(2));
            fileWriter.close();

        } catch (IOException e) {
            System.err.println("[ERROR][GAMESAVER] An error occurred while writing to the file to save the game " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Adds a serialized game command to the saved game's command history.
     *
     * <p>This method appends a new game command to the commands array in the JSON file.
     * Each command represents an action that was performed during the game session.
     * When a game is loaded, these commands are replayed in order to restore the exact
     * game state that existed when the game was saved.
     *
     * <p>The method handles the commands array initialization if it doesn't exist yet,
     * ensuring that the first command can be saved even in a newly created game file.
     *
     * <p>Operations performed:
     * <ul>
     *   <li>Verifies the game file exists</li>
     *   <li>Reads the current JSON content</li>
     *   <li>Retrieves or creates the commands array</li>
     *   <li>Parses the command string into a JSON object</li>
     *   <li>Appends the command to the array</li>
     *   <li>Saves the updated JSON back to the file</li>
     * </ul>
     *
     * @param command A JSON string representation of the game command to be saved.
     *                This is a properly formatted JSON object containing all
     *                necessary information to recreate and execute the command later.
     */
    public void addGameCommand(String command){
        try{
            File f = new File(filepath);
            if(!f.exists()){
                System.out.println("[ERROR]File does not exist");
                return;
            }
            FileReader reader = new FileReader(f);
            //reads the existing file
            JSONObject json = new JSONObject(new JSONTokener(reader));
            reader.close();

            //getting the gameCommands array
            JSONArray commands;
            if(json.has("commands")){
                commands = json.getJSONArray("commands");
            }else{
                commands = new JSONArray();
                json.put("commands", commands);
            }

            //adding the command
            JSONObject newCommand = new JSONObject(command);
            commands.put(newCommand);

            FileWriter fw = new FileWriter(f);
            fw.write(json.toString(2));
            fw.close();


        } catch (IOException e) {
            System.err.println("[ERROR][GAMESAVER] An error occurred while writing to the file to save the game " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Saves the initial game parameters (random seed generated from gameData and difficulty level) to a new game file.
     *
     * <p>This method is called when a new game is created. It initializes the JSON
     * game file with the fundamental game parameters that determine the game's behavior:
     * the random seed (for consistent randomization) and the difficulty level.
     *
     * <p>The method implements a safety check to prevent overwriting existing game files.
     * If a file with the specified path already exists, the method assumes the seed and level
     * are already saved and takes no action to preserve existing game data. So that even a laded
     * game can continue to save its information for a following loading
     *
     *
     * @param seed The random seed value used for game card randomization. This ensures that
     *             when a game is loaded, the same random events will occur in the same order.
     * @param level The difficulty level of the game, which affects various game mechanics
     *              and player setup.
     */
    public void saveSeedAndLevel(long seed, int level){
        try{
            File jsonFile = new File(filepath);
            if(!jsonFile.exists()){
                System.out.println("[INFO] File does not exist --> new game");
                JSONObject saveGameJson = new JSONObject(); //creates a new JsonObject
                //ATTENZIONE!!
                saveGameJson.put("level", level);
                saveGameJson.put("seed", seed);
                FileWriter fileWriter = new FileWriter(filepath);
                fileWriter.write(saveGameJson.toString(2));
                fileWriter.close();
            }else{
                //does nothing, information about level and seed are already stored
            }


        } catch (IOException e) {
            System.err.println("[ERROR][GAMESAVER] An error occurred while writing to the file to save the game " + e.getMessage());
            e.printStackTrace();
        }

    }

    /**
     * Saves the complete player roster and game UUID to the existing game file.
     *
     * <p>This method is called after all players have joined the game session.
     * It saves essential information about each player (username and assigned color) along
     * with the unique game identifier. This information is critical for game restoration,
     * as it ensures players can reconnect with their original identities and colors.
     * <p>The game's UUID is also
     * saved to uniquely identify this game session for future loading operations.
     *
     * <p>Process:
     * <ul>
     *   <li>Creates a JSON array of player objects with name and color information</li>
     *   <li>Reads the existing game file content</li>
     *   <li>Adds the UUID and players array to the existing JSON structure</li>
     *   <li>Writes the complete updated JSON back to the file</li>
     * </ul>
     *
     * @param players A list of Player objects representing all players in the game.
     *                Each player's username and color will be extracted and saved.
     * @param uuid The unique identifier for this game session, used for game loading
     *             and identification purposes.
     */
    public void savePlayersAndID(List<Player> players, UUID uuid){
        try {
            JSONArray playersArray = new JSONArray();
            for(Player player : players){
                JSONObject playerInfoJson = new JSONObject();
                playerInfoJson.put("name", player.getUsername());
                playerInfoJson.put("color", player.getColor());
                playersArray.put(playerInfoJson);
            }
            File jsonFile = new File(filepath);
            if(!jsonFile.exists()){
                System.out.println("[ERROR]File does not exist");
                return;
            }
            FileReader fileReader = new FileReader(jsonFile);
            //reads the existing file
            JSONObject saveGameJson = new JSONObject(new JSONTokener(fileReader));
            fileReader.close();
            //adding to the existing file
            saveGameJson.put("uuid", uuid.toString());
            saveGameJson.put("players", playersArray);
            FileWriter fileWriter = new FileWriter(jsonFile);
            fileWriter.write(saveGameJson.toString(2));
            fileWriter.close();

        } catch (IOException e) {
            System.err.println("[ERROR][GAMESAVER] An error occurred while writing to the file to save the game " + e.getMessage());
            e.printStackTrace();
        }
    }

}