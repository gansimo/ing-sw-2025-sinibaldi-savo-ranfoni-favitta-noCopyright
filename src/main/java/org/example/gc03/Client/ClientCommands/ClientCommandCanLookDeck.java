package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

/**
 * Represents a command sent to the client to update whether the client is allowed to look at the deck.
 * This command is responsible for modifying the
 * {@code canLookTheDeck} property within the {@link ClientModel}.
 */
public class ClientCommandCanLookDeck extends ClientCommand {

    /**
     * A boolean value indicating whether the client is permitted to look at the deck.
     * {@code true} if the client can look at the deck, {@code false} otherwise.
     */
    private boolean canLookDeck;

    /**
     * Constructor of ClientCommandCanLookDeck with the specified permission status.
     *
     * @param canLookDeck {@code true} if the client should be allowed to look at the deck, {@code false} otherwise.
     */
    public ClientCommandCanLookDeck(boolean canLookDeck) {
        this.canLookDeck = canLookDeck;
        this.className = this.getClass().getName();
    }

    /**
     * Executes this command on the provided {@link ClientModel}.
     * This method sets the {@code canLookTheDeck} property of the {@code clientModel}
     * to the value specified during the command's construction.
     *
     * @param clientModel The {@link ClientModel} instance on which the command will be executed.
     */
    @Override
    public void execute(ClientModel clientModel) {
        clientModel.setCanLookTheDeck(canLookDeck);
    }
}