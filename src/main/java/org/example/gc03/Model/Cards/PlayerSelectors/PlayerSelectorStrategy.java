package org.example.gc03.Model.Cards.PlayerSelectors;

import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Abstract base class that defines the strategy pattern for selecting players in card effects.
 * This class manages the selection of players who should be affected by a card's effects,
 * while keeping track of players who have drawn cards or won games to exclude them from
 * future selections within the same context.
 *
 * Concrete implementations should define the specific logic for how players are selected
 * from the available pool of players.
 */
public abstract class PlayerSelectorStrategy {

    /** The complete list of players that this selector can choose from.*/
    protected List<Player> players;

    /** This prevents the same player from being selected multiple times for drawing effects.*/
    protected List<Player> drawnPlayers;

    /**
     * List of players who have won and should be excluded from further selections.
     * This prevents winners from being affected by additional card effects.
     */
    protected List<Player> wonPlayers;

    /**
     * Constructs a new PlayerSelectorStrategy with empty lists for players,
     * drawn players, and won players.
     */
    PlayerSelectorStrategy(){
        this.players = new ArrayList<>();
        this.drawnPlayers = new ArrayList<>();
        this.wonPlayers = new ArrayList<>();
    }

    /**
     * Abstract method that must be implemented by concrete subclasses to define
     * the specific strategy for selecting players from the available pool.
     *
     * @param allPlayers the complete list of players available for selection
     * @return a list of players selected according to the implemented strategy
     * @throws MissingCardDecisionException if player decisions are required but missing
     */
    public abstract List<Player> selectPlayers(List<Player> allPlayers) throws MissingCardDecisionException;

    /**
     * Returns the list of players who are currently eligible for card effects.
     * This method filters the player list to include only:
     * - Players who are still alive
     * - Players who haven't drawn cards (not in drawnPlayers)
     * - Players who haven't won (not in wonPlayers)
     *
     * @return a filtered list of eligible players
     */
    public List<Player> getPlayers() {
        List<Player> alivePlayers = players.stream().filter(player -> player.isAlive()).collect(Collectors.toList());
        List<Player> res = new ArrayList<>();
        for (Player player : alivePlayers) {
            if(!drawnPlayers.contains(player) && !wonPlayers.contains(player)) {
                res.add(player);
            }
        }
        return res;
    }

    /**
     * Marks a player as having drawn a card, excluding them from future selections
     * that should not affect players who have already drawn.
     *
     * @param p the player to mark as having drawn a card
     */
    public void setDraw(Player p) {
        drawnPlayers.add(p);
    }

    /**
     * Marks a player as having won, excluding them from future selections
     * that should not affect winning players.
     *
     * @param p the player to mark as having won
     */
    public void setWon(Player p) {
        wonPlayers.add(p);
    }
}