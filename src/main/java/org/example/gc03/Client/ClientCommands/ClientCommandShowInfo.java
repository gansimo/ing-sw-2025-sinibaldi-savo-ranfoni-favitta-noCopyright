package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

/**
 * Command to display informational messages in the client interface.
 * This command handles the presentation of general information
 */
public class ClientCommandShowInfo extends ClientCommand {

    /**
     * The informational message content to be displayed to the user.
     */
    private String message;

    /**
     * The title or header of the informational message.
     */
    private String title;

    /**
     * Constructs a new ClientCommandShowInfo with the specified title and message.
     *
     * @param title the title or header of the informational message
     * @param message the detailed informational message content to display
     */
    public ClientCommandShowInfo(String title, String message) {
        this.message = message;
        this.title = title;
        this.className = getClass().getName();
    }

    /**
     * Executes the show info command by updating the client model with informational content.
     * This method configures the client model to handle the display of the informational
     * message with its associated title.
     *
     * @param clientModel the client model that will be updated with the informational content
     */
    public void execute(ClientModel clientModel) {
        clientModel.setInfo(title, message);
    }
}