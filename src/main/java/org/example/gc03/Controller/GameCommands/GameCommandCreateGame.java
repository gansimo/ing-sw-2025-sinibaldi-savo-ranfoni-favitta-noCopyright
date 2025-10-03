package org.example.gc03.Controller.GameCommands;


import org.example.gc03.Controller.GameController;
import java.util.UUID;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Game;

/**
 * Game command that handles the creation of a new game instance.
 * This command is responsible for initializing a new game with specified parameters
 * including difficulty level, number of players, and the host player's color.
 *
 * <p>Unlike other game commands, this command creates and returns a new GameController
 * rather than operating on an existing game instance.</p>
 */
public class GameCommandCreateGame extends GameCommand{

    /** The difficulty level of the game to create. */
    private int level;

    /** The number of players for the game. */
    private int numOfPlayers;

    /** The color chosen by the game creator. */
    private Color color;


    /**
     * Constructs a new GameCommandCreateGame with the specified game parameters.
     *
     * @param level the difficulty level for the new game
     * @param numOfPlayers the number of players that will participate in the game
     * @param senderName the name of the player creating the game
     * @param color the color chosen by the game creator
     */
    public GameCommandCreateGame(int level, int numOfPlayers, String senderName, Color color) {
        super(senderName);
        this.className = getClass().getName();
        this.level = level;
        this.numOfPlayers = numOfPlayers;
        this.color = color;
    }

    /**
     * Empty implementation of the standard execute method.
     * This command uses the overloaded execute method that returns a GameController instead.
     *
     * @param game the game instance (unused in this implementation)
     * @param playerProxy the player proxy (unused in this implementation)
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy) {}

    /**
     * Executes the game creation command and returns a new GameController.
     * Creates a new game with the specified parameters, generates a unique game ID,
     * and sends a confirmation message to the creating player.
     *
     * @param playerProxy the player proxy of the game creator
     * @return a new GameController instance configured with the specified parameters
     */
    public GameController execute(PlayerProxy playerProxy){
        UUID uuid = UUID.randomUUID();
        playerProxy.sendMessage("[INFO] game started with level " + level + " and number of players " + numOfPlayers);

        return new GameController(level, numOfPlayers, senderName, color, uuid, playerProxy);
    }

}