package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

/**
 * Command to show a specific card in the client interface.
 * This command updates the client model to display the card identified by the given card ID,
 * along with information about who initiated the show card action.
 */
public class ClientCommandShowCard extends ClientCommand {

    /**
     * The unique identifier of the card to be shown.
     */
    private int cardID;

    /**
     * Constructs a new ClientCommandShowCard with the specified card ID and sender name.
     *
     * @param cardID the unique identifier of the card to show
     * @param senderName the name of the player or entity that initiated the show card command
     */
    public ClientCommandShowCard(int cardID, String senderName) {
        this.className = this.getClass().getName();
        this.cardID = cardID;
        this.senderName = senderName;
    }

    /**
     * Executes the show card command by updating the client model with the current card information.
     * This method delegates to the client model to handle the display of the specified card
     * and associate it with the sender who initiated the action.
     *
     * @param clientModel the client model that will be updated with the card information
     */
    public void execute(ClientModel clientModel) {
        clientModel.updateCurrentCard(cardID, senderName);
    }
}