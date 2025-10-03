package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command sent by a player to request the placement of an alien on their ship.
 * <p>
 * This command is used to assign an alien of a specific {@link AlienType} to a cabin placed on a given {@link Position}
 * during the appropriate phase of the game. The action is processed by calling
 * {@link Game#setAlien(String, Position, AlienType)}.
 * <p>
 * If the position is invalid or the alien type is not allowed, an error message is sent back
 * to the client.
 */
public class GameCommandSetAlien extends GameCommand {

    /**
     * The position of the cabin where player wants to place the alien.
     */
    private Position position;

    /**
     * The type of the alien to place.
     */
    private AlienType alienType;

    /**
     * Constructs a new {@code GameCommandSetAlien}.
     *
     * @param senderName the name of the player issuing the command.
     * @param position   the position where the alien should be placed.
     * @param alienType  the type of alien to place.
     */
    public GameCommandSetAlien(String senderName, Position position, AlienType alienType) {
        super(senderName);
        this.className = this.getClass().getName();
        this.alienType = alienType;
        this.position = position;
    }

    /**
     * Executes the command by requesting the placement of the specified alien.
     *
     * @param game        the current game instance.
     * @param playerProxy the communication interface to the client who issued the command.
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try{
            game.setAlien(senderName, position, alienType);
        }catch (ResourceNotFoundException | InvalidArgumentException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Alien Error", e.getMessage()));
        }
    }
}
