package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command that requests the activation of a double engine on the player's ship.
 * <p>
 * The activation requires specifying the position of the engine and of the battery to spend to activate the engine.
 * If the operation is invalid (e.g. positions are invalid, batteries are missing),
 * an error message is sent back to the client.
 */
public class GameCommandActivateDoubleEngine extends GameCommand {

    /**
     * The position of the double engine component to be activated.
     */
    private Position enginePosition;

    /**
     * The position of the battery providing power for the engine.
     */
    private Position batteryPosition;

    /**
     * Constructs a new {@code GameCommandActivateDoubleEngine}.
     *
     * @param senderName      the name of the player who sent the command.
     * @param enginePosition  the position of the double engine component.
     * @param batteryPosition the position of the battery component to be used.
     */
    public GameCommandActivateDoubleEngine(String senderName, Position enginePosition, Position batteryPosition) {
        super(senderName);
        this.className = this.getClass().getName();
        this.enginePosition = enginePosition;
        this.batteryPosition = batteryPosition;
    }


    /**
     * Executes the command by attempting to activate the double engine for the given player in the specified game.
     * <p>
     * If the activation fails due to a missing battery or invalid state,
     * an error message is sent back to the client via the provided {@link PlayerProxy}.
     *
     * @param game         the game instance where the action is to be performed.
     * @param playerProxy  the communication interface to the client who issued the command.
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy) {
        try{
            game.activateDoubleEngine(senderName, enginePosition, batteryPosition);
        }catch (ResourceNotFoundException | IllegalStateException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Error Activation", e.getMessage()));
        }
    }
}
