package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command for handling planet selection decisions made by players.
 * This command processes the player's choice of planet by its index, which
 * indicates the row of boxes he wants to add to his ship
 */
public class GameCommandPlanetDecision extends GameCommand {
    /**The index of the planet chosen by the player*/
    private int index;

    /**
     * Constructs a new GameCommandPlanetDecision with the specified planet index and sender.
     *
     * @param index the index of the planet selected by the player
     * @param senderName the name of the player making the planet decision
     */
    public GameCommandPlanetDecision(int index, String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
        this.index = index;
    }

    /**
     * Executes the planet decision command by processing the player's planet choice.If it fails due to
     * invalid planet index or resource issues, an error message is sent to the client.
     *
     * @param game the current game instance where the planet decision will be processed
     * @param playerProxy the player proxy used for sending messages and error updates to the client
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy){
        try {
            game.receivePlanetIndexDecision(senderName, index);
            //playerProxy.sendMessage("[INFO] planet index decision received");
        }catch (ResourceNotFoundException | InvalidArgumentException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Card Error", e.getMessage()));
        }
    }
}