package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.CapacityException;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Game command that handles the completion of ship setup.
 * This command is executed when a player has finished setting up their ship
 * and declares he is ready to join the game. It adds the player to the game and marks
 * their ship setup as complete.
 *
 */
public class GameCommandShipDone extends GameCommand {

    /** The starting point chosen by the player for their ship */
    private int startingPoint;

    /**
     * Constructs a new GameCommandShipDone with the specified sender and starting point.
     *
     * @param senderName the name of the player who completed the ship setup
     * @param startingPoint the starting position chosen by the player for their ship
     * @throws IllegalArgumentException if senderName is null or empty, or if startingPoint is invalid
     */
    public GameCommandShipDone(String senderName, int startingPoint) {
        super(senderName);
        this.className = this.getClass().getName();
        this.startingPoint = startingPoint;
    }

    /**
     * Executes the ship completion command by adding the player to the game
     * and marking their ship setup as complete.
     *
     * The execution performs the following steps:
     * <ol>
     *   <li>Adds the player to the game with their chosen starting point</li>
     *   <li>Marks the player's ship setup as done</li>
     * </ol>
     *
     * If any error occurs during processing, an error message is sent to the client
     * through the player proxy instead of the success message.
     *
     * @param game the game instance where the player should be added
     * @param playerProxy the proxy used to communicate with the player's client
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.addPlayer(senderName, startingPoint);
            game.setShipDone(senderName);
           // playerProxy.sendMessage("[INFO] ship completed ");
        } catch (InvalidArgumentException | ResourceNotFoundException | CapacityException | IllegalStateException e) {
            playerProxy.sendUpdate(new ClientCommandShowError("ShipDone Error", e.getMessage()));
        }
    }
}