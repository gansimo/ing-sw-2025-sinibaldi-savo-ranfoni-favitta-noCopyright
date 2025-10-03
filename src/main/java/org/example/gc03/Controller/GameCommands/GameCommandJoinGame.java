package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Controller.GameController;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Game;
import org.example.gc03.ServerController;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

import java.util.UUID;

/**
 * Game command that handles a player joining an existing game.
 * This command allows players to join a game by specifying their chosen color
 * and the UUID of the game they want to join.
 *
 * <p>The command provides multiple execution methods to handle different scenarios:
 * joining a new game or joining an existing GameController instance.</p>
 */
public class GameCommandJoinGame extends GameCommand {

    /** The color chosen by the player joining the game. */
    private Color color;

    /** The unique identifier of the game to join. */
    private UUID uuid;


    /**
     * Constructs a new GameCommandJoinGame with the specified player information and game ID.
     *
     * @param senderName the name of the player joining the game
     * @param color the color chosen by the joining player
     * @param uuid the unique identifier of the game to join
     */
    public GameCommandJoinGame(String senderName, Color color, UUID uuid) {
        super(senderName);
        this.className = this.getClass().getName();
        this.uuid = uuid;
        this.color = color;
    }

    /**
     * Empty implementation of the standard execute method.
     * This command uses overloaded execute methods for actual functionality.
     *
     * @param game the game instance (unused in this implementation)
     * @param p the player proxy (unused in this implementation)
     */
    public void execute(Game game, PlayerProxy p) {}

    /**
     * Executes the join game command on an existing GameController.
     * This method is used when the GameController instance is already available,
     * typically for loading saved games.
     *
     * @param gameController the GameController instance to join
     * @param playerProxy the player proxy for the joining player
     */
    public void execute(GameController gameController, PlayerProxy playerProxy) {
        //for the command joinGame the virtualview is obviously null, it is created in the gameController
        //used for load
        try {
            gameController.joinGame(senderName, color, playerProxy);
        }
        catch(InvalidArgumentException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Join Game Error", e.getMessage()));
            //e.printStackTrace();
        }

    }

    /**
     * Executes the join game command by finding and joining the specified game.
     * Retrieves the GameController for the specified UUID from the ServerController
     * and attempts to join the game with the player's chosen name and color.
     *
     * if the join is successfull, it also sets the new state of the player (IN_GAME(
     *
     * @param playerProxy the player proxy for the joining player
     * @return the GameController instance that the player joined, or null if joining failed
     */
    public GameController execute(PlayerProxy playerProxy) {
        //for the command joinGame the virtualview is obviously null, it is created in the gameController
        ServerController serverController = ServerController.getInstance();
        try {
            GameController gc = ServerController.getInstance().getGameController(uuid); //it is taken the GameController of the game the player wants
            if(!gc.getIsLoadable()){
                //if the game is not loadable, the check of the name has to be done before calling joinGame
                serverController.addClientName(senderName);
            }
            gc.joinGame(senderName, color, playerProxy);
            //playerProxy.sendMessage("[INFO] You joined the game with username: " + senderName + " and color: " + color);
            playerProxy.setState(1);
            serverController.setInGame(playerProxy);
            return gc;
        }
        catch(InvalidArgumentException e){
            //playerProxy.sendMessage("[ERROR] join failed "+ e.getMessage());
            playerProxy.sendUpdate(new ClientCommandShowError("Join Game Error", e.getMessage()));
            //e.printStackTrace();
            System.out.println("[ERROR][GameCommandJoinGame] "+e.getMessage());
            return null;
        }
    }
}