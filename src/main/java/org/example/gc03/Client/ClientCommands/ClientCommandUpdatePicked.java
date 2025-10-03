package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Model.Orientation;

/**
 * This class maintains information about tile selection event, including the tile's
 * identity, orientation, and the player responsible for the selection action.
 */
public class ClientCommandUpdatePicked extends ClientCommand {

    /** The unique identifier of the tile that has been picked by a player */
    private int pickedTileID;

    /** The orientation of the picked tile when selected */
    private Orientation orientation;

    /**
     * Constructs a new ClientCommandUpdatePicked with the specified tile selection details.
     *
     * @param pickedTileID the unique identifier of the tile that has been picked
     * @param senderName the name of the player who picked the tile
     * @param orientation the orientation of the picked tile when selected
     */
    public ClientCommandUpdatePicked(int pickedTileID, String senderName, Orientation orientation) {
        this.className = this.getClass().getName();
        this.pickedTileID = pickedTileID;
        this.senderName = senderName;
        this.orientation = orientation;
    }

    /**
     * Records the tile picking event in the client model's game state.
     * This operation captures the selected tile's details along with the player
     * information and orientation data
     *
     * @param clientModel the client model where the picked tile information will be recorded
     */
    public void execute(ClientModel clientModel) {
        clientModel.setPickedTile(pickedTileID, senderName, orientation);
    }
}