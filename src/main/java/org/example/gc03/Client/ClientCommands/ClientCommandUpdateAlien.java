package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Model.AlienType;
import org.example.gc03.utils.Position;

/**
 * Command class responsible for updating alien information on the client side.
 * This command encapsulates the necessary data to update an alien's position and type
 * within the client model
 */
public class ClientCommandUpdateAlien extends ClientCommand {
    /**
     * new Position of the alien
     */
    private Position position;
    /**
     * type (purple or yellow) of the alien
     */
    private AlienType alienType;

    /**
     * Constructs a new ClientCommandUpdateAlien with the specified parameters.
     *
     * @param pos the new position of the alien
     * @param type the type of the alien to be updated
     * @param senderName the name of the sender who initiated this update command
     */
    public ClientCommandUpdateAlien(Position pos, AlienType type, String senderName) {
        this.className = this.getClass().getName();
        this.position = pos;
        this.senderName = senderName;
        this.alienType = type;
    }

    /**
     * Executes the alien update command on the provided client model.
     * This method delegates the actual update operation to the client model,
     * passing the alien's position, type, and sender information.
     *
     * @param clientModel the client model on which to execute the alien update
     */
    public void execute(ClientModel clientModel) {
        clientModel.updateAlien(position, alienType, senderName);
    }
}