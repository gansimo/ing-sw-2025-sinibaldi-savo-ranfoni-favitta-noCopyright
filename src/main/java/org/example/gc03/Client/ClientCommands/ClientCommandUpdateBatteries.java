package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.utils.Position;

/**
 * Command class responsible for updating battery information at a specific position on the client side.
 */
public class ClientCommandUpdateBatteries extends ClientCommand{

    /** The position where the batteries are located */
    private Position position;

    /** The number of batteries at the specified position */
    private int numberOfBatteries;

    /**
     * Constructs a new ClientCommandUpdateBatteries with the specified parameters.
     *
     * @param pos the position where the batteries are located
     * @param numberOfBatteries the number of batteries at the specified position
     * @param senderName the name of the sender who initiated this update command
     */
    public ClientCommandUpdateBatteries(Position pos, int numberOfBatteries, String senderName) {
        this.className = this.getClass().getName();
        this.position = pos;
        this.senderName = senderName;
        this.numberOfBatteries = numberOfBatteries;
    }

    /**
     * Executes the batteries update command on the provided client model.
     *
     * @param clientModel the client model on which to execute the batteries update
     */
    public void execute(ClientModel clientModel) {
        clientModel.updateBatteries(position, numberOfBatteries, senderName);
    }
}