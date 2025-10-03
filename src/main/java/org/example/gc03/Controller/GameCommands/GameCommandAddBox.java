package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.CapacityException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command that allows the player to add a box in a cargo hold placed on a specified position.
 * <p>
 * The command includes the position of the cargo hold tile and the index within it where
 * the box should be placed.
 *
 * If the position is not of a cargo hold, is full, or the index is invalid,
 * an error is sent back to the client.
 */
public class GameCommandAddBox extends GameCommand {

    /**
     * The position of the cargo hold where the box should be added.
     */
    private Position position;

    /**
     * The index within the cargo hold where the box should be placed.
     */
    private int index;

    /**
     * Constructs a new {@code GameCommandAddBox}.
     *
     * @param senderName the name of the player who issued the command.
     * @param position   the position of the cargo hold tile.
     * @param index      the index in the cargo hold to place the box.
     */
    public GameCommandAddBox(String senderName, Position position, int index) {
        super(senderName);
        this.position = position;
        this.index = index;
        this.className = this.getClass().getName();

    }

    /**
     * Executes the command by attempting to add a box to the specified cargo hold position and index.
     * <p>
     * If an error occurs (e.g. the tile is not a cargo hold, the index is invalid or the hold is full),
     * an error message is sent to the client via the {@link PlayerProxy}.
     *
     * @param game        the game instance in which to perform the action.
     * @param playerProxy the communication interface to the client who issued the command.
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try{
            game.addBox(senderName, position, index);
        }catch(ResourceNotFoundException | CapacityException | InvalidArgumentException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Error Adding Box", e.getMessage()));
        }
    }
}