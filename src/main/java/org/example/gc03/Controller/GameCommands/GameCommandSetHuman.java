package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command sent by a player to request the placement of humans on their ship.
 * <p>
 * This command is typically used during the crew placement phase to assign human crew members
 * to a specific cabin located at the given {@link Position}. The request is processed by calling
 * {@link Game#setHuman(String, Position)}.
 * <p>
 * If the position is invalid or placing humans is not allowed at that moment, an error message
 * is sent back to the client.
 */
public class GameCommandSetHuman extends GameCommand {

    /**
     * The position of the cabin where the player wants to place the humans.
     */
    private Position position;

    /**
     * Constructs a new {@code GameCommandSetHuman}.
     *
     * @param senderName the name of the player issuing the command.
     * @param position   the position where the humans should be placed.
     */
    public GameCommandSetHuman(String senderName, Position position) {
        super(senderName);
        this.position = position;
        this.className = this.getClass().getName();
    }

    /**
     * Executes the command by requesting the placement of human crew members at the specified position.
     *
     * @param game        the current game instance.
     * @param playerProxy the communication interface to the client who issued the command.
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try{
            game.setHuman(senderName, position);
            playerProxy.sendMessage("[INFO] you put the Humans" );
        }catch (ResourceNotFoundException | InvalidArgumentException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Crew Error", e.getMessage()));
        }
    }
}
