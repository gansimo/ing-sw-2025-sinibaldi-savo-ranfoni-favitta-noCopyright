package org.example.gc03.Model.Cards.PlayerSelectors;

import org.example.gc03.Model.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * A default implementation of the PlayerSelectorStrategy that selects all provided players.
 * This selector applies no filtering or special selection logic - it simply returns
 * all players that are passed to it. This is typically used for cards that should
 * affect all players in the game without any conditions or restrictions.
 *
 * <p>The actual filtering for alive players and exclusion of drawn/won players
 * is handled by the parent class's getPlayers() method.</p>
 */
public class DefaultPlayerSelector extends PlayerSelectorStrategy {

    /**
     * Selects all players from the provided list without applying any filtering criteria.
     * This method stores a copy of all provided players and returns the same list,
     * making all players eligible for the card's effects.
     *
     * @param players the complete list of players to select from
     * @return a copy of the input player list (all players are selected)
     */
    @Override
    public List<Player> selectPlayers(List<Player> players) {
        this.players = new ArrayList<>(players);
        return this.players;
    }
}