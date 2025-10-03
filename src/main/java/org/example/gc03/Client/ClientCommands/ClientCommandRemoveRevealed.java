package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

/**
 * Represents a command to remove a previously revealed tile from the client's view.
 * This command is used to update the client model by indicating which tile,
 * identified by its ID and its position in a list, should no longer be considered revealed.
 */
public class ClientCommandRemoveRevealed extends ClientCommand {

    /**
     * The index of the tile in the client's list of revealed tiles that needs to be removed.
     */
    private int index;

    /**
     * The unique identifier of the tile to be removed from the revealed tiles.
     */
    private int tileID;

    /**
     * Constructs a new {@code ClientCommandRemoveRevealed} with the specified index and tile ID.
     *
     * @param index  The index of the tile in the revealed list to be removed.
     * @param tileID The unique ID of the tile to be removed.
     */
    public ClientCommandRemoveRevealed(int index, int tileID) {
        this.className = this.getClass().getName();
        this.index = index;
        this.tileID = tileID;
    }

    /**
     * Executes this command on the provided {@link ClientModel}.
     * This method instructs the client model to remove the specified tile
     * from its collection of revealed tiles, using both its ID and its index.
     *
     * @param clientModel The {@link ClientModel} instance on which the command will be executed.
     */
    @Override
    public void execute(ClientModel clientModel) {
        clientModel.removeRevealedTile(tileID, index);
    }
}