package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;

/**
 * Command that notifies the game that the player has finished assigning their crew.
 * <p>
 * This command is only valid in specific phases of the game. If the player or state
 * is not valid for this action, an error is sent back to the client.
 */
public class GameCommandCrewDone extends GameCommand{

    /**
     * Constructs a new {@code GameCommandCrewDone}.
     *
     * @param senderName the name of the player who issued the command.
     */
    public GameCommandCrewDone(String senderName) {
        super(senderName);
        this.senderName = senderName;
        this.className = this.getClass().getName();
    }

    /**
     * Executes the command by notifying the game that the player has completed the crew placement phase.
     * <p>
     * If the player is not in a valid state or cannot perform this action,
     * an error is sent back to the client via the {@link PlayerProxy}.
     *
     * @param game        the game instance in which to perform the action.
     * @param playerProxy the communication interface to the client who issued the command.
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy){
        try{
            game.setCrewDone(senderName);

        }
        catch(ResourceNotFoundException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Crew Error", e.getMessage()));
        }
    }
}