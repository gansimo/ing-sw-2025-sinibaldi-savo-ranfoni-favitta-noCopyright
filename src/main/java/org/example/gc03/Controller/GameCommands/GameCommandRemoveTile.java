package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command sent by a player to request the remove of a tile from a specific position.
 * <p>
 * The {@link Game#removeTile(String, Position)} method is invoked to process the request.
 * If the tile cannot be removed (e.g. position is invalid or empty), an error is sent to the client.
 */
public class GameCommandRemoveTile extends GameCommand{

    /**
     * The position of the tile to remove.
     */
    private Position position;

    /**
     * Constructs a new {@code GameCommandRemoveTile}.
     *
     * @param senderName the name of the player issuing the command.
     * @param p the position from which the tile should be removed.
     */
    public GameCommandRemoveTile(String senderName, Position p){
        super(senderName);
        this.className = this.getClass().getName();
        this.position = p;
    }

    /**
     * Executes the tile removal request.
     *
     *  <p>
     *      * If the action is not valid an error is sent back to the client via the {@link PlayerProxy}.
     *
     * @param game        the game instance where the action should be applied.
     * @param playerProxy the communication interface to the client who issued the command.
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.removeTile(senderName, position);
            //playerProxy.sendMessage("[INFO] tile removed at pos " + position);
        } catch (ResourceNotFoundException e) {
            playerProxy.sendUpdate(new ClientCommandShowError("Tile Error", e.getMessage()));
        }
    }

}
