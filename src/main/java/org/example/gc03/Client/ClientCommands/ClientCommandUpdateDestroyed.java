package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

/**
 * Represents a client operation for tracking the number of destroyed tiles
 * A tile is put in the destroyed array when:
 *      - the time has expired and the player has a tile in his hand
 *      - the time has expired and there are tiles in bench
 *      - destroyed tiles from meteorite's attacks
 */
public class ClientCommandUpdateDestroyed extends ClientCommand {

    /** The count of destroyed items or entities to be recorded */
    private int numOfDestroyed;

    /**
     * Constructs a new ClientCommandUpdateDestroyed with the specified destruction count.
     *
     * @param numOfDestroyed the number of destroyed items or entities to be updated
     */
    public ClientCommandUpdateDestroyed(int numOfDestroyed) {
        this.numOfDestroyed = numOfDestroyed;
        this.className = getClass().getName();
    }

    /**
     * Applies the destruction count update to the client model.
     * This operation records the number of destroyed elements along with the sender
     * information, maintaining an accurate destruction record in the client state.
     *
     * @param clientModel the client model that will receive the destruction count update
     */
    public void execute(ClientModel clientModel) {
        clientModel.updateDestroyed(numOfDestroyed, senderName);
    }
}