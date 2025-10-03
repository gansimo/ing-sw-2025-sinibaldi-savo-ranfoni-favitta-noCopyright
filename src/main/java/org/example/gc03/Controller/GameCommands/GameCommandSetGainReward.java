package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

/**
 * Command for setting the player's decision about gaining a reward.
 * This command allows players to accept or decline rewards that are
 * offered during gameplay.
 */
public class GameCommandSetGainReward extends GameCommand {
    /**Whether the player accepts the reward offer (true) or declines it (false)*/
    private boolean accepted;

    /**
     * Constructs a new GameCommandSetGainReward with the specified sender and acceptance decision.
     *
     * @param senderName the name of the player making the reward decision
     * @param accepted true if the player accepts the reward, false if they decline it
     */
    public GameCommandSetGainReward(String senderName, boolean accepted)  {
        super(senderName);
        this.className = this.getClass().getName();
        this.accepted = accepted;
    }

    /**
     * Executes the set gain reward command by processing the player's decision to
     * accept or decline the offered reward. If the operation fails due to the
     * player not being found, an error message is sent to the client.
     *
     * @param game the current game instance where the reward decision will be processed
     * @param playerProxy the player proxy used for sending error updates to the client
     */
    public void execute(Game game, PlayerProxy playerProxy) {
        try{
            game.setGainReward(senderName, accepted);
        }
        catch (ResourceNotFoundException e){
            playerProxy.sendUpdate(new ClientCommandShowError("Reward Error", e.getMessage()));
            e.printStackTrace();
        }
    }
}