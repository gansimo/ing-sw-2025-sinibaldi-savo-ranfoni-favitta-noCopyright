package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Model.Color;

/**
 * Represents a command sent to the client to confirm a successful join operation.
 * This command is very important and is responsible for updating
 * the client model with information about the successful join and the
 * following change of scene or not
 */
public class ClientCommandJoinSuccess extends ClientCommand {

    /**
     * The color assigned to the client upon successful joining.
     */
    private Color color;

    /**
     * Constructs a new {@code ClientCommandJoinSuccess} with the sender's name and the assigned color.
     *
     * @param senderName The name of the player who successfully joined.
     * @param color      The {@link Color} assigned to the client for their representation in the game
     */
    public ClientCommandJoinSuccess(String senderName, Color color) {
        this.senderName = senderName;
        this.color = color;
        this.className = this.getClass().getName();
    }

    /**
     * Executes this command on the provided {@link ClientModel}.
     * This method calls the {@code setJoinSuccess} method on the {@code clientModel},
     * passing the sender's name and the assigned color to update the client's state
     * to reflect the successful join.
     *
     * @param clientModel The {@link ClientModel} instance on which the command will be executed.
     */
    @Override
    public void execute(ClientModel clientModel){
        clientModel.setJoinSuccess(senderName, color);
    }
}