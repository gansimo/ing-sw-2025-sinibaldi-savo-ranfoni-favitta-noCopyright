package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.utils.Position;

import java.util.List;

/**
 * Command class responsible for updating the list of available boxes on the client side.
 */
public class ClientCommandUpdateAvailableBoxes extends ClientCommand {
    /**
     * Update boxes' list from server
     */
    private List<BoxType> boxes;

    /**
     * Constructs a new ClientCommandUpdateAvailableBoxes with the specified box types.
     *
     * @param boxes the list of box types to be made available in the client model
     */
    public ClientCommandUpdateAvailableBoxes(List<BoxType> boxes) {
        this.className = this.getClass().getName();
        this.boxes = boxes;
    }

    /**
     * Executes the available boxes update command on the provided client model.
     *
     * @param clientModel the client model on which to execute the available boxes update
     */
    public void execute(ClientModel clientModel) {
        clientModel.updateAvailableBoxes(boxes, senderName);
    }
}