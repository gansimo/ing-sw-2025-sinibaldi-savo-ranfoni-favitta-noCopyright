package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

/**
 * Command class responsible for updating board position information on the client side.
 * This command is used each time there is a change of position of a player on the game board,
 */
public class ClientCommandUpdateBoard extends ClientCommand{

    /** The new position on the board for the specified player */
    private int position;

    /**
     * Constructs a new ClientCommandUpdateBoard with the specified parameters.
     *
     * @param senderName the name of the player whose board position should be updated
     * @param position the new position on the board for the specified player
     */
    public ClientCommandUpdateBoard(String senderName, int position) {
        this.className = this.getClass().getName();
        this.position = position;
        this.senderName = senderName;
    }

    /**
     * Executes the board position update command on the provided client model.
     * This method delegates the actual update operation to the client model,
     * updating the specified player's position on the board.
     *
     * @param clientModel the client model on which to execute the board position update
     */
    public void execute(ClientModel clientModel) {
        clientModel.updateBoardPosition(senderName, position);
    }
}