package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.HourglassException;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command sent by a player to request discarding a tile.
 * <p>
 * The {@link Game#discardTile(String)} method will process the discard action.
 * If the game is not in a valid state for discarding or the action is otherwise invalid,
 * an error will be sent back to the client.
 */
public class GameCommandDiscardTile extends GameCommand {

    /**
     * Constructs a new {@code GameCommandDiscardTile}.
     *
     * @param senderName the name of the player issuing the discard request.
     */
    public GameCommandDiscardTile(String senderName){
        super(senderName);
        this.className = this.getClass().getName();
        this.senderName=senderName;
    }

    /**
     * Executes the discard tile request.
     *
     * <p>
     * If the action is not valid an error is sent back to the client via the {@link PlayerProxy}.
     *
     * @param game        the game instance in which the action should occur.
     * @param playerProxy the communication interface to the client.
     */
    public void execute(Game game, PlayerProxy playerProxy){
        try {
            game.discardTile(senderName);
        }catch (IllegalStateException | ResourceNotFoundException | HourglassException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Tile Error", e.getMessage()));
        }
    }
}
