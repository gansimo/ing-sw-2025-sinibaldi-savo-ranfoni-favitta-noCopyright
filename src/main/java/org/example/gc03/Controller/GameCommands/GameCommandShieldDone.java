package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;

/**
 * Game command that handles the completion of the activation of a shield.
 * This command is executed when a player has finished using a shield ability
 * and notifies the game model to process the shield completion.
 *
 */
public class GameCommandShieldDone extends GameCommand {

    /**
     * Constructs a new GameCommandShieldDone with the specified sender.
     *
     * @param senderName the name of the player who completed the shield action
     * @throws IllegalArgumentException if senderName is null or empty
     */
    public GameCommandShieldDone(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the shield completion command by notifying the game model
     * and handling any exceptions that may occur during processing.
     *
     * If the shield completion is successful, the game state is updated accordingly.
     * If an error occurs (such as invalid arguments or resource not found),
     * an error message is sent to the client through the player proxy.
     *
     * @param game the game instance where the shield completion should be processed
     * @param playerProxy the proxy used to communicate with the player's client
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.receiveShieldDone(senderName);
        } catch (ResourceNotFoundException | InvalidArgumentException e) {
            playerProxy.sendUpdate(new ClientCommandShowError("Shield Error", e.getMessage()));
        }
    }
}