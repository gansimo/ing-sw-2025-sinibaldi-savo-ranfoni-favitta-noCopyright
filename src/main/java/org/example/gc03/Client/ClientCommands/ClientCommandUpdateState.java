package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

import java.rmi.RemoteException;

/**
 * Command to update the game state in the client model.
 * This command changes the current state of the game to the specified state value so
 * that it can be changed also the visibility of the element of the scene based on the state.
 */
public class ClientCommandUpdateState extends ClientCommand {
    /** The new state value to be set in the game */
    private String state;

    /**
     * Constructs a new ClientCommandUpdateState command.
     *
     * @param state the new state value to update the game to
     */
    public ClientCommandUpdateState(String state) {
        this.state = state;
        this.className = getClass().getName();
    }

    /**
     * Executes the command by updating the client model with the new game state.
     * Changes the current game state to the specified state value.
     *
     * @param clientModel the client model to be updated
     */
    public void execute(ClientModel clientModel){
        clientModel.updateState(state);

    }
}