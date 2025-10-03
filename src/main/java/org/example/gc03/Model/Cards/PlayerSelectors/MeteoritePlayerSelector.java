package org.example.gc03.Model.Cards.PlayerSelectors;


import org.example.gc03.Model.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * A specialized player selector strategy for meteorite attacks that extends DefaultPlayerSelector.
 * This selector is designed specifically for meteorite card effects and provides a simplified
 * filtering mechanism that only considers whether players are alive, without the additional
 * filtering for drawn/won players that the base PlayerSelectorStrategy provides.
 *
 * This is typically used when meteorite effects should affect all living players
 */
public class MeteoritePlayerSelector extends DefaultPlayerSelector{

    /**Constructs a new MeteoritePlayerSelector with an empty list of players.*/
    public MeteoritePlayerSelector(){
        this.players = new ArrayList<>();
    }

    /**
     * Selects players for meteorite effects by storing the provided player list
     * and delegating to the parent class implementation.
     *
     * @param players the complete list of players to select from
     * @return the result of the parent class's selectPlayers method
     */
    public List<Player> selectPlayers(List<Player> players) {
        this.players = players;
        return super.selectPlayers(players);
    }

    /**
     * Returns only the players who are currently alive.
     * This method overrides the parent class behavior to provide simplified filtering
     * that only checks for player survival status, ignoring the drawn/won player exclusions
     * that are applied by the base PlayerSelectorStrategy.
     *
     * @return a filtered list containing only alive players
     */
    public List<Player> getPlayers() {
        return players.stream().filter(player -> player.isAlive()).collect(Collectors.toList());
    }

}