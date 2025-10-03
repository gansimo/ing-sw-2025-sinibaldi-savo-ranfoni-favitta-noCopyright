package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Game command that handles a player's choice of a sub-ship.
 * This command allows players to select one of the sub-ship that have been created
 * after the initial fix or after a meteorite attack choosing the tile-root of the sub-ship he chooses
 * by providing an index value.
 *
 * <p>The command validates the selection and provides appropriate feedback to the player,
 * including error handling for invalid selections.</p>
 */
public class GameCommandChooseSubShip extends GameCommand{

    /** The index of the root of the sub-ship to choose. */
    private int index;

    /**
     * Constructs a new GameCommandChooseSubShip with the specified sender and sub-ship index.
     *
     * @param senderName the name of the player choosing the sub-ship
     * @param index the index of the sub-ship to select
     */
    public GameCommandChooseSubShip(String senderName, int index){
        super(senderName);
        this.className = this.getClass().getName();
        this.index = index;
    }

    /**
     * Executes the sub-ship selection command.
     * Attempts to set the player's chosen sub-ship in the game and sends
     * a confirmation message. If the selection fails due to an invalid index
     * or unavailable sub-ship, an error message is sent to the player.
     *
     * @param game the game instance to execute the command on
     * @param playerProxy the player proxy for sending responses and updates
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.chooseSubShip(senderName, index);
            playerProxy.sendMessage("[INFO] you chose your subship! ");
        }
        catch (ResourceNotFoundException e) {
            playerProxy.sendUpdate(new ClientCommandShowError("Subship Error", e.getMessage()));
        }
    }
}