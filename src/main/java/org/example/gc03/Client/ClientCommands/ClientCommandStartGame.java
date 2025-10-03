package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

/**
 * Command to inform the client that the game has started
 * It is marked game as started, transitioning the client into active gameplay mode.
 */
public class ClientCommandStartGame extends ClientCommand{

    /**
     * The unique identifier for the game session.
     */
    private String uuid;

    /**
     * Constructs a new ClientCommandStartGame setting the specified game UUID.
     *
     * @param uuid the unique identifier for the game session to be started
     */
    public ClientCommandStartGame(String uuid) {
        this.uuid = uuid;
        this.className = this.getClass().getName();
    }

    /**
     * This method sets the game UUID in the client model and marks the game
     * as started, enabling the client to transition into the active game scene.
     *
     * @param clientModel the client model that will be configured for the started game
     */
    public void execute(ClientModel clientModel){
        clientModel.setUuid(this.uuid);
        clientModel.setGameStarted(true);
    }
}