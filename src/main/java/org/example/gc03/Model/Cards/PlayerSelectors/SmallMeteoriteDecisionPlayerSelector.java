package org.example.gc03.Model.Cards.PlayerSelectors;

import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Player;
import org.example.gc03.utils.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A specialized player selector strategy for small meteorite cards that manages
 * player decision-making phases. This selector ensures that all players with
 * available batteries make decisions about activating their shield generators
 * before the meteorite effect is applied.
 *
 * The selector tracks which players have completed their decision-making process
 * and validates that all required shield activation decisions have been made
 * before allowing the card effect to proceed.
 */
public class SmallMeteoriteDecisionPlayerSelector extends PlayerSelectorStrategy{

    /**
     * The card that is using this selector strategy.
     * Used for exception handling and decision management.
     */
    private Card card;

    /**
     * Map tracking which players have completed their decision-making process.
     * The key is the player, and the value indicates whether they have finished
     * making their required decisions (true) or not (false).
     */
    private Map<Player, Boolean> playersPlayed;

    /**
     * Constructs a new SmallMeteoriteDecisionPlayerSelector for the specified card.
     *
     * @param card the small meteorite card that will use this selector strategy
     */
    public SmallMeteoriteDecisionPlayerSelector(Card card) {
        this.card = card;
        this.playersPlayed = new HashMap<>();
    }

    /**
     * Selects all players and validates that they have made required shield decisions.
     * This method performs the following steps:
     * <ol>
     *     <li>Initializes the decision tracking map if it's empty</li>
     *     <li>Checks each player to ensure they have made shield activation decisions</li>
     *     <li>Throws an exception if any player with batteries hasn't decided on shields</li>
     * </ol>
     *
     * @param allPlayers the complete list of players available for selection
     * @return the complete list of all players
     * @throws MissingCardDecisionException if any player with batteries hasn't made shield decisions
     */
    public List<Player> selectPlayers(List<Player> allPlayers) throws MissingCardDecisionException {
        this.players = new ArrayList<>(allPlayers);

        // Initialize the decision tracking map on first use
        if(this.playersPlayed.isEmpty()){
            for(Player player : allPlayers){
                playersPlayed.put(player, false);
            }
        }

        // Validate that all players with batteries have made shield decisions
        for(Player player : allPlayers) {
            if(!playersPlayed.get(player) &&  player.getShip().getTotalBatteries() > 0 && !player.getDecisionManager().getShieldDone()) {
                player.notifyUpdate(new ClientCommandShowInfo("Missing decision", "Activate shield generators"));
                throw new MissingCardDecisionException("[INFO] Missing declarations about shields", card, null);
            }
        }
        return allPlayers;
    }

    /**
     * Checks whether all players have completed their decision-making process.
     * This method is used to determine if the meteorite effect can be applied.
     *
     * @return true if all players have made their decisions, false otherwise
     */
    public boolean isApplied() {
        for(Player player : playersPlayed.keySet()) {
            if(!playersPlayed.get(player)) return false;
        }
        return true;
    }

    /**
     * Marks a specific player as having completed their decision-making process.
     * This should be called after a player has made all required decisions
     * for the small meteorite effect.
     *
     * @param p the player to mark as having completed their decisions
     */
    public void setIsApplied(Player p) {
        playersPlayed.replace(p, true);
    }
}