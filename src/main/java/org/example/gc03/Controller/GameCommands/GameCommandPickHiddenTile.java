package org.example.gc03.Controller.GameCommands;

import com.google.gson.Gson;
import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.HourglassException;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Exceptions.ShipDoneException;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command for picking a hidden tile from the game.
 * This command allows players to draw tiles from a hidden pool
 * without knowing what tile they will receive in advance.
 */
public class GameCommandPickHiddenTile extends GameCommand{

    /**
     * Constructs a new GameCommandPickHiddenTile with the specified sender.
     *
     * @param senderName the name of the player picking the hidden tile
     */
    public GameCommandPickHiddenTile(String senderName){
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the pick hidden tile command by attempting to allow the player to draw
     * a tile from the hidden tile pool. If the operation fails due to game rules or
     * invalid state, an error message is sent to the client.
     *
     * @param game the current game instance where the tile picking will be performed
     * @param playerProxy the player proxy used for sending error updates to the client
     */
    public void execute(Game game, PlayerProxy playerProxy){
        try {
            Tile tile = game.pickHiddenTile(senderName);
            //playerProxy.sendMessage("[INFO] you picked " + tile.getImgPath());
        }catch (IllegalStateException | ResourceNotFoundException | HourglassException | ShipDoneException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Tile Error", e.getMessage()));
        }
    }
}