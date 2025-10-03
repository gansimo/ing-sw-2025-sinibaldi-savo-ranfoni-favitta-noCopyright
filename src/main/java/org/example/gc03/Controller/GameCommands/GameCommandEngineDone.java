package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command that notifies the game that the player has confirmed engine power usage.
 * <p>
 * This command is only valid in specific game states. If the game is not expecting
 * engine power confirmation, an error message is sent to the client.
 */
public class GameCommandEngineDone extends GameCommand {

    /**
     * Constructs a new {@code GameCommandEngineDone}.
     *
     * @param senderName the name of the player who issued the command.
     */
    public GameCommandEngineDone(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the command by notifying the game that the player has completed engine power assignment.
     * <p>
     * If the action is not valid in the current state or the player is not recognized,
     * an error is sent back to the client via the {@link PlayerProxy}.
     *
     * @param game        the game instance in which to perform the action.
     * @param playerProxy the communication interface to the client who issued the command.
     */
    public void execute(Game game, PlayerProxy playerProxy) {
    try {
        game.receiveEnginePowerDone(senderName);
    }catch (ResourceNotFoundException | InvalidArgumentException e) {
        playerProxy.sendUpdate(new ClientCommandShowError("Engine Error", e.getMessage()));
    }
    }
}
