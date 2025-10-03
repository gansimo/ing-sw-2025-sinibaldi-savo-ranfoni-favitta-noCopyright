package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;

/**
 * Command for playing a card that has been drawn by the player.
 * This command allows players to activate or use a card they have
 * previously drawn from the deck.
 */
public class GameCommandPlayDrawnCard extends GameCommand {

    /**
     * Constructs a new GameCommandPlayDrawnCard with the specified sender.
     *
     * @param senderName the name of the player playing the drawn card
     */
    public GameCommandPlayDrawnCard(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the play drawn card command by attempting to allow the player to
     * activate their drawn card. If the player is not found in the game,
     * an error message is sent to the client.
     *
     * @param game the current game instance where the card will be played
     * @param playerProxy the player proxy used for sending error updates to the client
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.playDrawnCard(senderName);
        } catch (ResourceNotFoundException e) {
            playerProxy.sendUpdate(new ClientCommandShowError("Unrecognized client","You don't exist in this game"));
        }
    }
}