package org.example.gc03.Controller.GameCommands;
import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.HourglassException;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Exceptions.ShipDoneException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command for picking a revealed tile from the game at a specific position.
 * This command allows players to pick a tile from the revealed ones.
 */
public class GameCommandPickRevealedTile extends GameCommand{
    /**The index position of the revealed tile to pick*/
    private int index;

    /**
     * Constructs a new GameCommandPickRevealedTile with the specified sender and tile index.
     *
     * @param senderName the name of the player picking the revealed tile
     * @param index the index position of the revealed tile to pick
     */
    public GameCommandPickRevealedTile(String senderName, int index) {
        super(senderName);
        this.className = this.getClass().getName();
        this.index = index;
    }

    /**
     * Executes the pick revealed tile command by attempting to allow the player to take
     * a tile from the specified revealed position. If the operation fails due to game rules or invalid parameters, an error
     * message is sent to the client.
     *
     * @param game the current game instance where the tile picking will be performed
     * @param playerProxy the player proxy used for sending messages and error updates to the client
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy){
        try{
            game.pickRevealedTile(senderName, index);
        }catch(IllegalStateException | ResourceNotFoundException | HourglassException | ShipDoneException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Tile Error", e.getMessage()));
        }
    }
}