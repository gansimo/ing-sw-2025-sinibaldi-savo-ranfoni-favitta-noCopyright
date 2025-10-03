package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command for removing crew members from a specific position on the game board.
 * This command allows players to remove a specified quantity of crew members
 * from a particular location during gameplay.
 */
public class GameCommandRemoveCrew extends GameCommand {
    /**The position on the board where crew members will be removed*/
    private Position position;
    /**The number of crew members to remove*/
    private int quantity;

    /**
     * Constructs a new GameCommandRemoveCrew with the specified sender, position, and quantity.
     *
     * @param senderName the name of the player removing the crew members
     * @param p the position on the board where crew members will be removed
     * @param quantity the number of crew members to remove
     */
    public GameCommandRemoveCrew(String senderName, Position p, int quantity) {
        super(senderName);
        this.className = this.getClass().getName();
        this.position = p;
        this.quantity = quantity;
    }

    /**
     * Executes the remove crew command by attempting to remove the specified
     * quantity of crew members from the given position. If the operation fails due to
     * resource not being found or invalid arguments, an error message is sent to the client.
     *
     * @param game the current game instance where the crew members will be removed
     * @param playerProxy the player proxy used for sending error updates to the client
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.removeCrew(senderName, position, quantity);
        }catch (ResourceNotFoundException | InvalidArgumentException e) {
            playerProxy.sendUpdate(new ClientCommandShowError("Crew Error", e.getMessage()));
            e.printStackTrace();
        }
    }
}