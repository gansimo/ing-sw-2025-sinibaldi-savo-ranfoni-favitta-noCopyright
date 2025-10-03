package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Controller.GameController;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.Save.GameLoader;

import java.util.UUID;

/**
 * Command for loading a previously saved game from storage.
 * This command handles the loading process of a game using a unique game identifier
 * and creates a new GameController instance for the loaded game.
 */
public class GameCommandLoadGame extends GameCommand {
    /**
     * The unique identifier of the game to be loaded
     */
    private UUID gameId;

    /**
     * Constructs a new GameCommandLoadGame with the specified sender and game ID.
     *
     * @param senderName the name of the player requesting to load the game
     * @param id the unique identifier of the game to load
     */
    public GameCommandLoadGame(String senderName, UUID id) {
        super(senderName);
        this.className = getClass().getName();
        this.gameId = id;
    }

    /**
     * Empty implementation of the base execute method.
     * The actual execution logic is handled by the overloaded execute method.
     *
     * @param game the game instance (not used in this implementation)
     * @param playerProxy the player proxy for communication (not used in this implementation)
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy){}

    /**
     * Executes the game loading command and returns a GameController for the loaded game.
     * This method attempts to load a saved game using the GameLoader and handles
     * any exceptions that may occur during the loading process.
     *
     * @param playerProxy the player proxy used for sending messages to the client
     * @return a GameController instance for the loaded game, or null if loading fails
     */
    public GameController execute(PlayerProxy playerProxy) throws ResourceNotFoundException {
        System.out.println("[INFO][GameCommandLoadGame] in gameController Load Game ");
        //the user can load the game and we also already have the gameController
        //the other player will just join the game normally
        GameLoader gameLoader = new GameLoader(gameId, playerProxy, senderName);
        System.out.println("[INFO][GameCommandLoadGame] load OK ");

        return gameLoader.createGame();

    }

}