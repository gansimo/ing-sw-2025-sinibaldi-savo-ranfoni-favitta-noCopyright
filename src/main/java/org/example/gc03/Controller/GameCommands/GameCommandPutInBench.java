package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.CapacityException;
import org.example.gc03.Exceptions.HourglassException;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command for placing a picked tile into the player's bench.
 * This command allows players to store tiles they have picked
 * into their bench for later use or strategic placement.
 */
public class GameCommandPutInBench extends GameCommand {

    /**
     * Constructs a new GameCommandPutInBench with the specified sender.
     *
     * @param senderName the name of the player putting a tile in their bench
     */
    public GameCommandPutInBench(String senderName){
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the put in bench command by attempting to place the player's picked tile
     * into their bench.
     * If it fails due to game rules, capacity limits, or invalid state, an error
     * message is sent to the client.
     *
     * @param game the current game instance where the tile will be placed in bench
     * @param playerProxy the player proxy used for sending messages and error updates to the client
     */
    public void execute(Game game, PlayerProxy playerProxy){
        try {
            game.putInBench(senderName);
            //playerProxy.sendMessage("[INFO] you put in bench the tile you have picked");
        }catch(IllegalStateException | CapacityException | ResourceNotFoundException | HourglassException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Tile Error", e.getMessage()));
        }
    }
}