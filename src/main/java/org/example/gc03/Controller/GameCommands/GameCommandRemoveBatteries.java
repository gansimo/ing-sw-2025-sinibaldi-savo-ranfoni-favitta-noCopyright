package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command for removing batteries from a specific position on the game board.
 * This command allows players to remove a specified quantity of batteries
 * from a particular location during gameplay.
 */
public class GameCommandRemoveBatteries extends GameCommand {
    /**The position on the board where batteries will be removed*/
    private Position position;
    /**The number of batteries to remove*/
    private int quantity;

    /**
     * Constructs a new GameCommandRemoveBatteries with the specified sender, position, and quantity.
     *
     * @param senderName the name of the player removing the batteries
     * @param position the position on the board where batteries will be removed
     * @param quantity the number of batteries to remove
     */
    public GameCommandRemoveBatteries(String senderName, Position position, int quantity) {
        super(senderName);
        this.className = this.getClass().getName();
        this.position = position;
        this.quantity = quantity;
    }

    /**
     * Executes the remove batteries command by attempting to remove the specified
     * quantity of batteries from the given position. If the operation fails due to
     * resource not being found, an error message is sent to the client.
     *
     * @param game the current game instance where the batteries will be removed
     * @param playerProxy the player proxy used for sending error updates to the client
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try{
            game.removeBatteries(senderName, position, quantity);
        }catch (ResourceNotFoundException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Battery Error", e.getMessage()));
        }

    }
}