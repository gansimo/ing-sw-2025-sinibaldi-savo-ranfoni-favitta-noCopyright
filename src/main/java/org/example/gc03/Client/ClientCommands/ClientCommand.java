package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

import java.io.Serializable;

/**
 * Abstract base class for all client commands.
 * Client commands are used to perform actions on the client-side
 * and can be serialized and sent over a network.
 */
public abstract class ClientCommand implements Serializable {

    /**
     * The name of the class used to deserialize the command, all commands will
     * set this.className = this.getClass().getName(); in their constructor
     */
    protected String className;

    /**
     * The name of the sender of this command
     */
    protected String senderName;

    /**
     * Default constructor for ClientCommand.
     */
    public ClientCommand(){}

    /**
     * Executes the command on the provided {@link ClientModel}.
     * This method contains the core logic of the command and how it interacts with the client model.
     * @param clientModel The {@link ClientModel} instance on which the command will be executed.
     */
    public abstract void execute(ClientModel clientModel);

    /**
     * Sets the name of the sender of this command.
     * @param senderName The name of the sender.
     */
    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    /**
     * Gets the name of the sender of this command.
     * @return The name of the sender.
     */
    public String getSenderName() {
        return senderName;
    }
}