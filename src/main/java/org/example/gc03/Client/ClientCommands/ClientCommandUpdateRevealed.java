package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Model.Orientation;

/**
 * Command to update a revealed tile in the client model.
 * This command sets a tile as revealed with its corresponding ID and orientation
 * at a specific index position in the revealedTile array.
 */
public class ClientCommandUpdateRevealed extends ClientCommand {
    /** index of wehere to remove the tile*/
    private int index;
    /** The unique identifier of the tile that has been added to the revealed ones*/
    private int tileID;
    /** The orientation of the tile */
    private Orientation orientation;

    /**
     * Constructs a new ClientCommandUpdateRevealed command.
     *
     * @param index the index position where the tile should be placed
     * @param tileID the unique identifier of the tile to be revealed
     * @param orientation the orientation of the revealed tile
     */
    public ClientCommandUpdateRevealed(int index, int tileID, Orientation orientation) {
        this.className = this.getClass().getName();
        this.index = index;
        this.tileID = tileID;
        this.orientation = orientation;
    }

    /**
     * Executes the command by updating the client model with the revealed tile information.
     * Sets the revealed tile with the specified tile ID, index, and orientation.
     *
     * @param clientModel the client model to be updated
     */
    // FIXME REMOVE INDEX
    public void execute(ClientModel clientModel) {
        clientModel.setRevealedTile(tileID, index, orientation);
    }
}