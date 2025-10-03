package org.example.gc03.Controller.GameCommands;

import com.google.gson.Gson;
import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command for picking a tile from the bench at a specific position.
 * This command allows players to select and take tiles from their bench
 * during gameplay.
 */
public class GameCommandPickFromBench extends GameCommand{
    /**The index position of the tile to pick from the bench*/
    private int index;

    /**
     * Constructs a new GameCommandPickFromBench with the specified sender and tile index.
     *
     * @param senderName the name of the player picking the tile from the bench
     * @param index the index position of the tile to pick from the bench
     */
    public GameCommandPickFromBench(String senderName, int index) {
        super(senderName);
        this.className = this.getClass().getName();
        this.index = index;
    }

    /**
     * Executes the pick from bench command by attempting to allow the player to take
     * a tile from the specified bench position. If the operation succeeds, a confirmation
     * message is sent. If it fails due to game rules or invalid parameters, an error
     * message is sent to the client.
     *
     * @param game the current game instance where the tile picking will be performed
     * @param playerProxy the player proxy used for sending messages and error updates to the client
     */
    public void execute(Game game, PlayerProxy playerProxy){
        try {
            game.pickFromBench(senderName, index);
            playerProxy.sendMessage("[INFO] tile picked from bench ");
        }catch(IllegalStateException | CapacityException | ResourceNotFoundException | HourglassException |
               ShipDoneException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Tile Error", e.getMessage()));
        }
    }
}