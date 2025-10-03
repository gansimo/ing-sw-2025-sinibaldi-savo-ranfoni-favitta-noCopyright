package org.example.gc03.Controller.GameCommands;

import com.google.gson.Gson;
import org.example.gc03.Client.ClientCommands.ClientCommandCanLookDeck;
import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.HourglassException;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command for allowing players to look at a specific deck during the shipBuilding phase.
 * This command handles the request to examine cards of a specific deck
 * identified by its index position.
 */
public class GameCommandLookAtDeck extends GameCommand{
    /**The index of the deck that the player wants to examine*/
    private int deckIndex;

    /**
     * Constructs a new GameCommandLookAtDeck with the specified sender and deck index.
     *
     * @param senderName the name of the player requesting to look at the deck
     * @param deckIndex the index of the deck to examine
     */
    public GameCommandLookAtDeck(String senderName, int deckIndex){
        super(senderName);
        this.className = this.getClass().getName();
        this.deckIndex = deckIndex;
    }

    /**
     * Executes the look at deck command by attempting to allow the player to view
     * the specified deck. If the operation fails due to game rules or invalid parameters,
     * appropriate error messages are sent to the client.
     *
     * @param game the current game instance where the deck lookup will be performed
     * @param playerProxy the player proxy used for sending updates and error messages to the client
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy){
        try{
            game.lookAtDeck(senderName, deckIndex);

        } catch(InvalidArgumentException | IllegalStateException | ResourceNotFoundException | HourglassException e){
            System.out.println("[ERROR][GameCommandLookAtDeck] " + e.getMessage());
            playerProxy.sendUpdate(new ClientCommandCanLookDeck(false));
            playerProxy.sendUpdate(new ClientCommandShowError("Deck Error", e.getMessage()));
        }
    }
}