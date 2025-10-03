package org.example.gc03.Model.Cards;

import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Cards.PlayerSelectors.PlayerSelectorStrategy;
import org.example.gc03.Model.Player;
import org.example.gc03.utils.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Represents a planet card that allows players to colonize multiple planets.
 * This card extends ProgressiveCard and implements a multi-choice system where players
 * can select from available planets to colonize. Each planet can only be colonized once,
 * and the card tracks which players have participated in the colonization process.
 *
 * <p>Key features:
 * <ul>
 *   <li>Players can choose from multiple available planets (sub-cards)</li>
 *   <li>Each planet can only be colonized by one player</li>
 *   <li>Tracks all players who have colonized planets</li>
 *   <li>Notifies players when all planets are colonized or when other players are colonizing</li>
 *   <li>Handles decision-making through the player's DecisionManager</li>
 * </ul>
 *
 * <p>The card remains active until all sub-cards (planets) have been colonized,
 * at which point it completes and notifies all participating players.
 *
 */
public class PlanetCard extends ProgressiveCard{
    /** List of players who have successfully colonized planets from this card */
    private List<Player> playersPlayed;

    /**
     * Constructs a new PlanetCard with the specified properties.
     * Initializes the list of players who have participated in colonizing planets.
     *
     * @param name the display name of the planet card
     * @param level the level/tier of the card
     * @param imgPath the file path to the card's image
     * @param id the unique identifier for this card
     */
    PlanetCard(String name, int level, String imgPath, int id) {
        super(name, level, imgPath, id);
        playersPlayed = new ArrayList<>();
    }

    /**
     * Adds a sub-card representing a planet that can be colonized.
     * Each sub-card is initially marked as not colonized (false).
     *
     * @param card the Card representing a planet that can be colonized
     */
    public void addSubCard(Card card) {
        subCards.add(new Pair(card, false));
    }

    /**
     * Executes the planet colonization logic when a player uses this card.
     * The method handles the complete flow of planet selection and colonization:
     *
     * <p>Process flow:
     * <ol>
     *   <li>Checks if all planets have been colonized - if so, notifies all participants and completes</li>
     *   <li>Notifies other players that colonization is in progress</li>
     *   <li>Requests planet selection from the current player via DecisionManager</li>
     *   <li>Validates the player's choice and ensures the planet is available</li>
     *   <li>Executes the colonization if valid, or requests a new decision if invalid</li>
     * </ol>
     *
     * <p>Special cases:
     * <ul>
     *   <li>Returns true if all planets are colonized (card complete)</li>
     *   <li>Player can choose -1 to skip their turn</li>
     *   <li>Shows error if player selects an already colonized planet</li>
     *   <li>Throws MissingCardDecisionException if no decision is provided</li>
     * </ul>
     *
     * @param p the player attempting to colonize a planet
     * @return true if the card is completed (all planets colonized), false otherwise
     * @throws MissingCardDecisionException if the player hasn't made a planet selection decision
     *         or if they select an already colonized planet
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        try {
            if (checkAllSubPlayed()) {
                for(Player player : playersPlayed) {
                    player.notifyUpdate(new ClientCommandShowInfo("Card completed", "All planets colonized"));
                }
                return true;
            }
            try {
                for (Player player : playersPlayed) {
                    player.notifyUpdate(new ClientCommandShowInfo("Card completed", "Another player is colonizing planets"));
                }
            }catch(NoSuchElementException _){}
            p.getDecisionManager().setNumOfPlanets(this.subCards.size());
            Optional<Integer> opt_decision = p.getDecisionManager().getPlanetIndex();
            if (opt_decision.isPresent()) {
                int decision = opt_decision.get();
                if (decision == -1) {
                    p.endTurn();
                    return false;
                }
                Pair<Card, Boolean> subCard = subCards.get(decision);
                if (!subCard.getRight()) {
                    playersPlayed.add(p);
                    subCard.setRight(true);
                    subCard.getLeft().use(p);
                }
                else{
                    p.clearDecisions();
                    p.notifyUpdate(new ClientCommandShowError("Planet already taken", "Choose a different planet"));
                    throw new MissingCardDecisionException("Missing info for the planet", this, p);
                }
            } else {
                p.notifyUpdate(new ClientCommandShowInfo("Missing decision", "Declare where to land"));
                throw new MissingCardDecisionException("Missing info for the planet", this, p);
            }

            p.clearDecisions();
            return false;
        }
        catch (NoSuchElementException e) {
            return true; // end turn, cart defeated
        }
    }

    /**
     * Gets the player selection strategy for this planet card.
     *
     *
     * @return the PlayerSelectorStrategy used by this card
     */
    @Override
    public PlayerSelectorStrategy getPlayerSelector() {
        return super.getBasePlayerSelector();
    }
}