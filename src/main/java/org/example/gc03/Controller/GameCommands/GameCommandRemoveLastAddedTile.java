package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.HourglassException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Exceptions.ShipDoneException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command for removing the last tile that was added to the game board.
 * This command allows players to undo their most recent tile placement,
 * providing a way to correct mistakes or reconsider strategic decisions.
 */
public class GameCommandRemoveLastAddedTile extends GameCommand {

    /**
     * Constructs a new GameCommandRemoveLastAddedTile with the specified sender.
     *
     * @param senderName the name of the player removing the last added tile
     */
    public GameCommandRemoveLastAddedTile(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the remove last added tile command by attempting to undo the player's
     * most recent tile placement.
     * If it fails due to game state restrictions or resource issues, an error message
     * is sent to the client.
     *
     * @param game the current game instance where the last tile will be removed
     * @param playerProxy the player proxy used for sending messages and error updates to the client
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.removeLastAddedTile(senderName);
            //playerProxy.sendMessage("[INFO] you removed the last added tile");
        }
        catch (IllegalStateException | org.example.gc03.Exceptions.IllegalStateException | ResourceNotFoundException |
               HourglassException | ShipDoneException e) {
            playerProxy.sendUpdate(new ClientCommandShowError("Tile Error", e.getMessage()));

        }
    }
}