package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.utils.Position;

/**
 * Command class used to update the human-state of the ship according
 * with the information sent from server
 */
public class ClientCommandUpdateHumans extends ClientCommand{

    /** The position on the game board where the humans are located */
    private Position position;

    /** The count of human entities at the specified position */
    private int numberOfHumans;

    /**
     * Constructs a new ClientCommandUpdateHumans with the specified parameters.
     *
     * @param pos the position on the game board where the humans are located
     * @param numberOfHumans the count of human entities at the specified position
     * @param senderName the name of the sender who initiated this human count update command
     */
    public ClientCommandUpdateHumans(Position pos, int numberOfHumans, String senderName) {
        this.className = this.getClass().getName();
        this.position = pos;
        this.senderName = senderName;
        this.numberOfHumans = numberOfHumans;
    }

    /**
     * Updates the client model with the new human population data.
     * The operation synchronizes the human count at the specified position
     *
     * @param clientModel the client model that will receive the human population update
     */
    public void execute(ClientModel clientModel) {
        clientModel.updateHumans(position, numberOfHumans, senderName);
    }
}