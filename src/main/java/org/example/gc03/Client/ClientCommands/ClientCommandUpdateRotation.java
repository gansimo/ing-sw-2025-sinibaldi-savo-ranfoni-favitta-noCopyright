package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Model.Orientation;

/**
 * Command to update the rotation of a tile in the client model.
 * This command rotates a tile for a specific player
 */
public class ClientCommandUpdateRotation extends ClientCommand {
    /** Indicates whether the tile is already placed on the board */
    private boolean isPlaced;

    /** The target orientation for the tile rotation */
    private Orientation orientation;

    /**
     * Constructs a new ClientCommandUpdateRotation command.
     *
     * @param senderName the name of the player who is rotating the tile
     * @param isPlaced whether the tile is already placed on the board
     * @param orientation the target orientation for the tile
     */
    public ClientCommandUpdateRotation(String senderName, boolean isPlaced, Orientation orientation) {
        this.className = getClass().getName();
        this.senderName = senderName;
        this.orientation = orientation;
        this.isPlaced = isPlaced;
    }

    /**
     * Executes the command by updating the client model with the tile rotation.
     * Rotates the tile for the specified player based on placement status and orientation.
     *
     * @param clientModel the client model to be updated
     */
    public void execute(ClientModel clientModel) {
        clientModel.rotateTile(senderName, isPlaced, orientation);
    }
}