
package org.example.gc03.Controller.GameCommands;
import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.HourglassException;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command sent by a player to request a rotation of the currently selected tile to the right.
 * <p>
 * This command is used during the ship building phase, when a player wants
 * to rotate a tile. The {@link Game#rotateTileRight(String)}
 * method is called to perform the action. If the action is invalid due to the game state
 * or time constraints, an appropriate error is sent to the client.
 */
public class GameCommandRotateRight extends GameCommand {

    /**
     * Constructs a new {@code GameCommandRotateRight}.
     *
     * @param senderName the name of the player who issued the command.
     */
    public GameCommandRotateRight(String senderName){
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the tile rotation request.
     *
     * @param game        the game instance where the rotation should occur.
     * @param playerProxy the communication interface to the client who issued the command.
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy){
        try{
            game.rotateTileRight(senderName);
            playerProxy.sendMessage("[INFO] tile rotate to right");
        }
        catch(IllegalStateException | ResourceNotFoundException | HourglassException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Tile Error", e.getMessage()));
        }
    }
}
