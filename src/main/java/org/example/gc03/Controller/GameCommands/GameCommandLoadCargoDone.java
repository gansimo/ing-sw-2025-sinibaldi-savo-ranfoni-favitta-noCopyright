package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command that notifies the game that the player has finished the cargo loading phase.
 * <p>
 * This command is valid only in specific game states. If the game is not currently
 * expecting a cargo load confirmation from the player, an error is returned to the client.
 */
public class GameCommandLoadCargoDone extends GameCommand {

    /**
     * Constructs a new {@code GameCommandLoadCargoDone}.
     *
     * @param senderName the name of the player who issued the command.
     */
    public GameCommandLoadCargoDone(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the command by notifying the game that the player has completed loading cargo.
     * <p>
     * If the action is invalid an error is sent back to the client through the {@link PlayerProxy}.
     *
     * @param game        the game instance in which to perform the action.
     * @param playerProxy the communication interface to the client who issued the command.
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try{
            game.loadCargoDone(senderName);
        }catch (ResourceNotFoundException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Cargo Error", e.getMessage()));
        }
    }
}
