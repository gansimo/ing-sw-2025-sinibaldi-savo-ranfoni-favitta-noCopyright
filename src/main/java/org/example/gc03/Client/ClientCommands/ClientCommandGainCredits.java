package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

/**
 * Represents a command to instruct the client to gain a specified amount of credits.
 * This command is used to update the credit balance within the {@link ClientModel}.
 */
public class ClientCommandGainCredits extends ClientCommand {

    /**
     * The amount of credits to be gained by the client.
     */
    private int creditGain;

    /**
     * Constructs a new {@code ClientCommandGainCredits} with the specified credit amount to gain.
     *
     * @param credits The number of credits the client will gain.
     */
    public ClientCommandGainCredits(int credits) {
        this.creditGain = credits;
        this.className = getClass().getName();
    }

    /**
     * Executes this command on the provided {@link ClientModel}.
     * This method calls the {@code gainCredits} method on the {@code clientModel},
     * passing the {@code creditGain} value to update the client's credit balance.
     *
     * @param clientModel The {@link ClientModel} instance on which the command will be executed.
     */
    @Override
    public void execute(ClientModel clientModel) {
        clientModel.gainCredits(creditGain);
    }
}