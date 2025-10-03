package org.example.gc03.Model.Cards.PlayerSelectors;

import org.example.gc03.Model.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A player selector strategy that reverses the order of players before selection.
 * This selector takes the provided list of players and returns them in reverse order
 */
public class ReversePlayerSelector extends PlayerSelectorStrategy {

    /**
     * Selects all players from the provided list but returns them in reverse order.
     * This method creates a copy of the input list, reverses it, and stores it
     * as the selected players.
     *
     * @param players the list of players to select from in their original order
     * @return a new list containing all players in reverse order
     */
    @Override
    public List<Player> selectPlayers(List<Player> players) {
        List<Player> rev = new ArrayList<>(players);
        Collections.reverse(rev);
        this.players = rev;
        return rev;
    }
}