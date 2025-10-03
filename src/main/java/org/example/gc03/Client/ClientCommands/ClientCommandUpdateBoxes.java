package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.utils.Position;

/**
 * Client-side command that handles the updating of box information at a specific game position.
 */
public class ClientCommandUpdateBoxes extends ClientCommand {

    /** The position on the game board where the boxes are located */
    private Position position;

    /** An array of box types representing the boxes at the specified position */
    private BoxType[] boxes;

    /**
     * Constructs a new ClientCommandUpdateBoxes with the specified parameters.
     *
     * @param pos the position on the game board where the boxes are located
     * @param boxes an array of box types to be updated at the specified position
     * @param senderName the name of the sender who initiated this box update command
     */
    public ClientCommandUpdateBoxes(Position pos, BoxType[] boxes, String senderName) {
        this.className = this.getClass().getName();
        this.position = pos;
        this.senderName = senderName;
        this.boxes = boxes;
    }

    /**
     * Executes the box update command on the provided client model.
     *
     * @param clientModel the client model on which to execute the box update
     */
    public void execute(ClientModel clientModel) {
        if(position != null) {
            clientModel.updateBoxes(position, boxes, senderName);
        }
    }
}