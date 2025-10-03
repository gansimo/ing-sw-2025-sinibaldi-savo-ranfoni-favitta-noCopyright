package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command for removing a box from a specific position and index on the game board.
 * This command allows players to remove boxes that have been placed during
 * gameplay from their designated locations.
 */
public class GameCommandRemoveBox extends GameCommand {
    /**The position on the board where the box will be removed*/
    private Position position;
    /**The index of the specific box to remove at the given position*/
    private int index;

    /**
     * Constructs a new GameCommandRemoveBox with the specified sender, position, and index.
     *
     * @param senderName the name of the player removing the box
     * @param position the position on the board where the box will be removed
     * @param index the index of the specific box to remove at the given position
     */
    public GameCommandRemoveBox(String senderName, Position position, int index) {
        super(senderName);
        this.className = this.getClass().getName();
        this.position = position;
        this.index = index;
    }

    /**
     * Executes the remove box command by attempting to remove the specified box
     * from the given position and index. If the operation fails due to resource
     * not being found or invalid arguments, an error message is sent to the client.
     *
     * @param game the current game instance where the box will be removed
     * @param playerProxy the player proxy used for sending error updates to the client
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try{
            game.removeBox(senderName, position, index);
        }
        catch (ResourceNotFoundException | InvalidArgumentException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Box Error", e.getMessage()));
            e.printStackTrace();
        }
    }
}