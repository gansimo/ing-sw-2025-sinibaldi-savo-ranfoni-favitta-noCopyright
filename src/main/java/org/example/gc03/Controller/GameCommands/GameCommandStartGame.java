package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Game command that initiates the start of a game session.
 * This command is executed when the last player joins and triggers the game to begin.
 *
 */
public class GameCommandStartGame extends GameCommand {

    /**
     * Constructs a new GameCommandStartGame with the specified sender.
     *
     * @param senderName the name of the player who initiated the game start
     * @throws IllegalArgumentException if senderName is null or empty
     */
    public GameCommandStartGame(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the game start command
     *
     *
     * Note: This method does not include exception handling, assuming that
     * the game start operation should always succeed or that exceptions
     * will be handled at a higher level.
     *
     * @param game the game instance to be started
     * @param playerProxy the proxy used to communicate with the player's client
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        //playerProxy.sendMessage("[INFO] the game STARTED! ");
        game.startGame();
    }
}
