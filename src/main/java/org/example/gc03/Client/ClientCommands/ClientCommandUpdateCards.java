package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

import java.util.List;

/**
 * A specialized command implementation that manages card collection updates within the client model.
 * This class encapsulates a list of card identifiers sent from server so that the communication
 * for cards is handled only using ids
 */
public class ClientCommandUpdateCards extends ClientCommand{

    /** A list containing the unique identifiers of the cards to be updated */
    private List<Integer> cardsIds;

    /**
     * Constructs a new ClientCommandUpdateCards with the specified card identifiers.
     *
     * @param cardsIds a list of integer identifiers representing the cards to be updated
     */
    public ClientCommandUpdateCards(List<Integer> cardsIds) {
        this.cardsIds = cardsIds;
        this.className = this.getClass().getName();

    }

    /**
     * Executes the card update operation by applying the changes to the client model.
     * The method directly invokes the client model's card setting functionality with
     * the provided card identifiers.
     *
     * @param clientModel the client model that will receive the card updates
     */
    public void execute(ClientModel clientModel){
        clientModel.setCards(cardsIds);
    }
}