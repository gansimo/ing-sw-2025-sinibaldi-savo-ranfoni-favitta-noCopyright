package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command sent by a player to abandon the current game.
 * <p>
 * This command is typically used when a player voluntarily leaves a game before it is completed.
 * Upon execution, the {@link Game#abandon(String)} method is called to remove the player from the game.
 */
public class GameCommandAbandonGame extends GameCommand {

    /**
     * Constructs a new {@code GameCommandAbandonGame} with the name of the player who sent it.
     *
     * @param senderName the name of the player who wants to abandon the game.
     */
    public GameCommandAbandonGame(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the command on the provided {@link Game} instance.
     * <p>
     * Calls the {@code abandon} method of the game to remove the player identified by {@code senderName}.
     * Any exception is silently caught.
     *
     * @param game         the game instance from which the player wants to be removed.
     * @param playerProxy  the communication interface to the client who issued the command.
     *                     (Not used in this implementation.)
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try{
            game.abandon(senderName);
        }catch (Exception e){}
    }

}
