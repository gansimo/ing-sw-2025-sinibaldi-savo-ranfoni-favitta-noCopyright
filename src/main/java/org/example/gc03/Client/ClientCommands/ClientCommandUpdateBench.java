package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Model.Orientation;

/**
 * Command to udpate and display bench information on the client side.
 * This command encapsulates the data needed to set a tile on a player's bench,
 * including its position, ID, and orientation
 */
public class ClientCommandUpdateBench extends ClientCommand {

    /** The index position on the bench where the tile should be placed */
    private int index;

    /** The unique identifier of the tile to be placed on the bench used to get the img */
    private int tileID;

    /** The orientation of the tile when placed on the bench */
    private Orientation orientation;

    /**
     * Constructs a new ClientCommandUpdateBench with the specified parameters.
     *
     * @param index the index position on the bench where the tile should be placed
     * @param tileID the unique identifier of the tile to be benched
     * @param senderName the name of the sender who initiated this bench update command
     * @param orientation the orientation of the tile when placed on the bench
     */
    public ClientCommandUpdateBench(int index, int tileID, String senderName, Orientation orientation) {
        this.index = index;
        this.tileID = tileID;
        this.className = this.getClass().getName();
        this.senderName = senderName;
        this.orientation = orientation;
    }

    /**
     * Executes the bench update command on the provided client model.
     * This method delegates the actual bench operation to the client model,
     * setting the specified tile at the given bench position with the correct orientation.
     *
     * @param clientModel the client model on which to execute the bench update
     */
    public void execute(ClientModel clientModel) {
        clientModel.setBenchedTile(tileID, index, senderName, orientation);
    }
}