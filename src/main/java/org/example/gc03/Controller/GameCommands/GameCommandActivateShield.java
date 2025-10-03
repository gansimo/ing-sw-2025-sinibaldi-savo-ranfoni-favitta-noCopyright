package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command that requests the activation of a shield component on the player's ship.
 * <p>
 * The activation requires specifying the shield's position and of the battery to spend to activate the shield.
 * If the operation is invalid (e.g. positions are invalid, batteries are missing),
 * an error message is sent back to the client.
 */
public class GameCommandActivateShield extends GameCommand {

    /**
     * The position of the shield generator component to be activated.
     */
    private Position shieldPosition;

    /**
     * The position of the battery providing power for the shield.
     */
    private Position batteryPosition;

    /**
     * Constructs a new {@code GameCommandActivateShield}.
     *
     * @param senderName      the name of the player who sent the command.
     * @param shieldPosition  the position of the shield component.
     * @param batteryPosition the position of the battery component to be used.
     */
    public GameCommandActivateShield(String senderName, Position shieldPosition, Position batteryPosition) {
        super(senderName);
        this.className = this.getClass().getName();
        this.shieldPosition = shieldPosition;
        this.batteryPosition = batteryPosition;
    }

    /**
     * Executes the command by attempting to activate the shield for the given player in the specified game.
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
            game.activateShield(senderName, shieldPosition, batteryPosition);
        }catch (ResourceNotFoundException | IllegalStateException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Error Activation", e.getMessage()));
        }
    }
}
