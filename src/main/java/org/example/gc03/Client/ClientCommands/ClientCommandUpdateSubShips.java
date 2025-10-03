package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.utils.Position;

import java.util.List;

/**
 * Command to update subShip in the client model.
 * A subShip is generated when a tile is destroyed or removed and the ship results to be
 * disconnected.
 */
public class ClientCommandUpdateSubShips extends ClientCommand {
    /** The list of positions representing the sub-ship radices */
    private List<Position> subShipRadices;

    /**
     * Constructs a new ClientCommandUpdateSubShips command.
     *
     * @param subShipRadices the list of positions where subShips are located
     * @param senderName the name of the player who owns the ship
     */
    public ClientCommandUpdateSubShips(List<Position> subShipRadices, String senderName) {
        this.className = this.getClass().getName();
        this.subShipRadices = subShipRadices;
        this.senderName = senderName;
    }

    /**
     * Executes the command by updating the client model with the subShip positions.
     *
     * @param clientModel the client model to be updated
     */
    public void execute(ClientModel clientModel) {
        clientModel.setSubShips(subShipRadices, senderName);
    }

}