package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

/**
 * Command to display error messages in the client interface.
 * This command handles the presentation of error information to the user
 * The command can operate in two modes: with or without UUID identification.
 *
 */
public class ClientCommandShowError extends ClientCommand {

    /**
     * The error message content to be displayed to the user.
     */
    private String message;

    /**
     * The title or header of the error message.
     */
    private String errorTitle;

    /**
     * Unique identifier of the game, used in case of server crash.
     * Set to "noUUid" when no specific UUID is provided.
     */
    private String uuid;

    /**
     * Constructs a new ClientCommandShowError without a specific UUID.
     * This constructor creates a general error command
     *
     * @param title the title or header of the error message
     * @param message the detailed error message content to display
     */
    public ClientCommandShowError(String title, String message) {
        this.message = message;
        this.errorTitle = title;
        this.className = this.getClass().getName();
        this.uuid = "noUUid";
    }

    /**
     * Constructs a new ClientCommandShowError with a specific UUID of the game.
     * This constructor is used when the server crash, so that it is shown in a
     * copyable textField so that the game can be reloaded when server restart
     *
     * @param title the title or header of the error message
     * @param message the detailed error message content to display
     * @param uuid the unique identifier for the game load
     */
    public ClientCommandShowError(String title, String message, String uuid) {
        this.message = message;
        this.errorTitle = title;
        this.className = this.getClass().getName();
        this.uuid = uuid;
    }

    /**
     * Executes the show error command by updating the client model with error information.
     * This method configures the client model to display the error message and sets
     * the appropriate identification mode based on whether a UUID was provided.
     * If no UUID is provided (uuid equals "noUUid"), the withId flag is set to false;
     * otherwise, it's set to true
     *
     * @param clientModel the client model that will be updated with the error information
     */
    public void execute(ClientModel clientModel) {
        if(this.uuid.equals("noUUid")) {
            clientModel.setWithId(false);
        }else{
            clientModel.setWithId(true);
        }
        clientModel.setError(errorTitle, message);
    }
}