package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.HourglassException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Game command that permits a player to start a hourglass.
 *
 */
public class GameCommandStartHourglass extends GameCommand {

    /**
     * Constructs a new GameCommandStartHourglass with the specified sender.
     *
     * @param senderName the name of the player who wants to start the hourglass
     * @throws IllegalArgumentException if senderName is null or empty
     */
    public GameCommandStartHourglass(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    /**
     * Executes the hourglass start command by attempting to start the
     * hourglass for the specified player.
     *
     * If the hourglass can be successfully started, the game state is updated
     * accordingly. If an error occurs (such as hourglass-specific constraints
     * or resource availability issues), an error message is sent to the client
     * through the player proxy.
     *
     * @param game the game instance where the hourglass should be started
     * @param playerProxy the proxy used to communicate with the player's client
     */
    @Override
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.startHourglass(senderName);
            //System.out.println(tile.getImgPath());
        } catch (HourglassException | ResourceNotFoundException e) {
            playerProxy.sendUpdate(new ClientCommandShowError("Hourglass Error", e.getMessage()));
            //System.out.println(e.getMessage());
        }
    }
}