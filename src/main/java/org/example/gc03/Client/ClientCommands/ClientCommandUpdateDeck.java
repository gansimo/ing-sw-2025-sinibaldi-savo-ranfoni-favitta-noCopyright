package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Model.Game;

import java.util.List;

/**
 * Handles deck state modifications for a specific deck index in the client environment.
 * This implementation provides functionality to update deck contents by associating
 * a collection of card identifiers with a designated deck position.
 */
public class ClientCommandUpdateDeck extends ClientCommand {

    /** The index identifying which deck should be updated */
    private int index;

    /** A list of integer identifiers representing the cards in the deck */
    private List<Integer> deck;

    /**
     * Constructs a new ClientCommandUpdateDeck with the specified deck index and contents.
     *
     * @param index the index identifying which deck should be updated
     * @param deck a list of integer identifiers representing the cards in the deck
     */
    public ClientCommandUpdateDeck(int index, List<Integer> deck) {
        this.index = index;
        this.deck = deck;
        this.className = this.getClass().getName();
    }

    /**
     * This operation updates the specified deck index with the new card collection,
     * ensuring the client model reflects the current deck configuration.
     *
     * @param clientModel the client model where the deck update will be applied
     */
    public void execute(ClientModel clientModel){
        clientModel.setDeck(index, deck);
    }
}