package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Model.Orientation;

/**
 * Command to update a ship tile placement in the client model.
 * This command places a ship tile at a specific grid position with
 * the specified tile ID, player association, and orientation.
 */
public class ClientCommandUpdateShip extends ClientCommand {
    /** The row position on the game board where the ship tile should be placed */
    private int row;

    /** The column position on the game board where the ship tile should be placed */
    private int col;

    /** The unique identifier of the ship tile to be placed, used to get the img */
    private int tileID;

    /** The orientation of the ship tile */
    private Orientation orientation;

    /**
     * Constructs a new ClientCommandUpdateShip command.
     *
     * @param row the row position on the game board
     * @param col the column position on the game board
     * @param tileID the unique identifier of the ship tile
     * @param senderName the name of the player placing the ship tile
     * @param orientation the orientation of the ship tile
     */
    public ClientCommandUpdateShip(int row, int col, int tileID, String senderName, Orientation orientation) {
        this.className = this.getClass().getName();
        this.row = row;
        this.col = col;
        this.tileID = tileID;
        this.senderName = senderName;
        this.orientation = orientation;
    }

    /**
     * Executes the command by updating the client model with the ship tile placement.
     * Places the ship tile at the specified grid coordinates with the given properties.
     *
     * @param clientModel the client model to be updated
     */
    public void execute(ClientModel clientModel) {
        clientModel.setShipTile(row, col, tileID, senderName, orientation);
    }

}