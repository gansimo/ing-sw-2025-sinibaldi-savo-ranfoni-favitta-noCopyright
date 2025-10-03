package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

/**
 * Orchestrates lobby player information updates within the client environment.
 * This implementation handles the registration and configuration of new players
 */
public class ClientCommandUpdateLobby extends ClientCommand {

    /** The name of the new player joining the lobby */
    private String newPayerName;

    /** The color selection chosen by the player for visual identification */
    private String selectedColor;

    /** The level of the game he joined */
    private int level;

    /**
     * Constructs a new ClientCommandUpdateLobby with the specified player information.
     *
     * @param newPlayerName the name of the new player joining the lobby
     * @param selectedColor the color selection chosen by the player for visual identification
     * @param level the level of the game he joined
     */
    public ClientCommandUpdateLobby(String newPlayerName, String selectedColor, int level) {
        this.className = this.getClass().getName();
        this.selectedColor = selectedColor;
        this.newPayerName = newPlayerName;
        this.level = level;
    }

    /**
     * Registers the new player information in the client model's lobby system.
     * This method establishes the player's presence
     *
     * @param clientModel the client model where the new player information will be registered
     */
    public void execute(ClientModel clientModel) {
        clientModel.setPlayer(newPayerName, selectedColor, level);
    }
}