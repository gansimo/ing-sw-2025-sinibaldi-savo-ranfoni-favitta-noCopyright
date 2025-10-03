package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.CapacityException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Game command that handles switching or swapping boxes between two positions.
 * This command allows a player to exchange items or boxes from one location
 * to another, typically used for inventory management or strategic repositioning
 * of game elements.
 *
 */
public class GameCommandSwitchBoxes extends GameCommand {

    /** The source position from which to take the box */
    private Position source;

    /** The index of the box at the source position */
    private int source_index;

    /** The destination position where the box should be moved */
    private Position dest;

    /** The index of the box at the destination position */
    private int dest_index;

    /**
     * Constructs a new GameCommandSwitchBoxes with the specified parameters.
     *
     * @param senderName the name of the player performing the switch operation
     * @param source the source position from which to take the box
     * @param source_index the index of the box at the source position
     * @param dest the destination position where the box should be moved
     * @param dest_index the index of the box at the destination position
     */
    public GameCommandSwitchBoxes(String senderName, Position source, int source_index, Position dest, int dest_index) {
        super(senderName);
        this.className = this.getClass().getName();
        this.source = source;
        this.source_index = source_index;
        this.dest_index = dest_index;
        this.dest = dest;
    }

    /**
     * Executes the box switching command by attempting to swap boxes between
     * the specified source and destination positions.
     *
     * The command delegates the actual switching logic to the game model,
     * which handles the validation and execution of the box swap operation.
     * If the operation is successful, the boxes are exchanged between the
     * two positions. If any error occurs during the process, an error message
     * is sent to the client through the player proxy.
     *
     * @param game the game instance where the box switching should be performed
     * @param playerProxy the proxy used to communicate with the player's client
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.switchBoxes(senderName, source, source_index, dest, dest_index);
        } catch (ResourceNotFoundException | CapacityException | InvalidArgumentException e) {
            playerProxy.sendUpdate(new ClientCommandShowError("BoxError Error", e.getMessage()));
        }
    }
}