package org.example.gc03.Controller.GameCommands;
import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command that allows the player to add a tile to their ship during the building phase.
 * <p>
 * The command includes the position where the tile should be placed.
 * If the action is not allowed due to game state, invalid arguments or
 * time constraints an error is sent to the client.
 */
public class GameCommandAddTile extends GameCommand {

    /**
     * The position in the ship grid where the tile should be added.
     */
    private Position pos;

    /**
     * Constructs a new {@code GameCommandAddTile}.
     *
     * @param senderName the name of the player who issued the command.
     * @param pos        the position where the tile should be placed.
     */
    public GameCommandAddTile(String senderName, Position pos) {
        super(senderName);
        this.className = this.getClass().getName(); //getName gives the class name with package
        this.pos = pos;
    }

    /**
     * Executes the command by attempting to add a tile at the specified position
     * in the ship grid of the player.
     * <p>
     * If an error occurs (e.g. tile can't be added due to invalid state or position),
     * an error message is sent to the client via the {@link PlayerProxy}.
     *
     * @param game        the game instance in which to perform the action.
     * @param playerProxy the communication interface to the client who issued the command.
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy) {
        try{
            game.addTile(senderName, pos);
            playerProxy.sendMessage("[INFO] tile added at position " + pos);
        }
        catch(IllegalStateException | ResourceNotFoundException | InvalidArgumentException | HourglassException |
              ShipDoneException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Tile Error", e.getMessage()));
        }
    }
}
