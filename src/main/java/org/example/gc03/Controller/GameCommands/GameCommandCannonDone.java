package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command that notifies the game that the player has confirmed cannon power usage.
 * <p>
 * This command is only valid in specific game states. If the game is not expecting
 * cannon power confirmation, an error message is sent to the client.
 */
public class GameCommandCannonDone extends GameCommand {

    /**
     * Constructs a new {@code GameCommandCannonDone}.
     *
     * @param senderName the name of the player who issued the command.
     */
    public GameCommandCannonDone(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the command by notifying the game that the player has finished assigning cannon power.
     * <p>
     * If the player is not in a valid state or if the cannon cannot be confirmed,
     * an error is sent back to the client via the {@link PlayerProxy}.
     *
     * @param game        the game instance in which to perform the action.
     * @param playerProxy the communication interface to the client who issued the command.
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.receiveCannonPowerDone(senderName);
        } catch (ResourceNotFoundException | InvalidArgumentException e) {
            playerProxy.sendUpdate(new ClientCommandShowError("Cannon Error", e.getMessage()));
        }
    }
}
