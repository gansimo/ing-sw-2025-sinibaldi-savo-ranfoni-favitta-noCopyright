package org.example.gc03.Client.ClientCommands;
import org.example.gc03.Client.ClientModels.ClientModel;
import java.util.Set;

/**
 * Command class responsible for updating the list of available games on the client side.
 * This command encapsulates a set of game identifiers that represent the currently
 * available games that clients can join
 */
public class ClientCommandUpdateAvailableGames extends ClientCommand {

    /** The set of available game identifiers to be updated in the client model */
    private Set<String> availableGames;

    /**
     * Constructs a new ClientCommandUpdateAvailableGames with the specified available games.
     *
     * @param availableGames the set of game identifiers representing currently available games
     */
    public ClientCommandUpdateAvailableGames(Set<String> availableGames) {
        this.availableGames = availableGames;
        this.className = this.getClass().getName();
    }

    /**
     * Executes the available games update command on the provided client model.
     * This method logs the available games information and delegates the actual
     * update operation to the client model so that new players can visualize available games
     *
     * @param clientModel the client model on which to execute the available games update
     */
    public void execute(ClientModel clientModel) {
        clientModel.updateGames(availableGames);
    }

}