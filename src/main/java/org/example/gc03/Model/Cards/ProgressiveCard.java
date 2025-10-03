package org.example.gc03.Model.Cards;

import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Cards.PlayerSelectors.ConditionalPlayerSelector;
import org.example.gc03.Model.Cards.PlayerSelectors.PlayerSelectorStrategy;
import org.example.gc03.Model.Player;
import org.example.gc03.utils.Pair;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a progressive card that contains multiple sub-cards executed in sequence.
 * Progressive cards are complex cards that maintain a sequence of sub-cards, each with
 * a completion state, and execute them one at a time until all are completed.
 *
 * <p>Key features:
 * <ul>
 *   <li>Contains a list of sub-cards that are executed sequentially</li>
 *   <li>Tracks completion state of each sub-card</li>
 *   <li>Supports conditional player selection strategies</li>
 *   <li>Automatically progresses to next sub-card when current one completes</li>
 *   <li>Maintains a set of players who have interacted with the card</li>
 * </ul>
 *
 * <p>The card uses a CompleteStep inner class to handle progression between sub-cards,
 * which removes completed sub-cards and updates the conditional player selector.
 *
 */
public class ProgressiveCard extends BaseCard {
    /** List of sub-cards with their completion status (Card, isCompleted) */
    protected List<Pair<Card, Boolean>> subCards;

    /** Conditional player selector that changes based on current sub-card */
    private ConditionalPlayerSelector conditionalPlayerSelector;

    /** Set of players who have played this progressive card */
    private Set<Player> playersPlayed;

    /**
     * Inner class that handles the completion and progression of sub-cards.
     * When a sub-card completes, this class removes it from the sequence and
     * updates the conditional player selector accordingly.
     */
    private class CompleteStep extends BaseCard {
        /**
         * Constructs a CompleteStep with default values.
         * This is used internally to handle sub-card progression.
         */
        public CompleteStep() {
            super(new BaseCard("", 0, "", 0));
        }

        /**
         * Executes the completion step for a sub-card.
         * Removes the first sub-card from the sequence, pops the condition
         * from the conditional player selector, and begins the player's turn again.
         *
         * @param p the player who completed the sub-card
         * @return always returns false to continue the progressive card sequence
         */
        public boolean use(Player p){
            subCards.removeFirst();
            conditionalPlayerSelector.popCondition();
            p.beginTurn(); // because warzone with one player is skipped
            return false;
        }
    }

    /**
     * Constructs a new ProgressiveCard with the specified properties.
     * Initializes the sub-cards list and players tracking set.
     *
     * @param name the display name of the progressive card
     * @param level the level/tier of the card
     * @param imgPath the file path to the card's image
     * @param id the unique identifier for this card
     */
    public ProgressiveCard(String name, int level, String imgPath, int id) {
        super(name, level, imgPath, id);
        subCards = new ArrayList<>();
        playersPlayed = new HashSet<>();
    }

    /**
     * Adds a sub-card to the progressive sequence.
     * Each sub-card is initially marked as not completed and is configured
     * with a CompleteStep fallback to handle progression when completed.
     *
     * @param card the Card to add to the progressive sequence
     */
    public void addSubCard(Card card) {
        boolean add = subCards.add(new Pair(card, false));
        card.setDecisionFallback(new CompleteStep());
    }

    /**
     * Gets a list of all sub-cards in the progressive sequence.
     * Returns only the Card objects without their completion status.
     *
     * @return a List of Card objects representing all sub-cards in sequence
     */
    public List<Card> getSubCards(){
        return subCards.stream().map(x -> x.getLeft() ).collect(Collectors.toList());
    }

    /**
     * Executes the current sub-card in the progressive sequence.
     * Uses the first sub-card in the list and delegates execution to it.
     * If no sub-cards remain, the progressive card is considered defeated.
     *
     * @param p the player using this progressive card
     * @return false if there are remaining sub-cards to execute, true if the card is defeated
     * @throws MissingCardDecisionException if the current sub-card requires a decision that hasn't been provided
     * @throws NoSuchElementException internally caught when no sub-cards remain
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        try {
            subCards.getFirst().getLeft().use(p);
            return false;
        } catch (NoSuchElementException e ) {
            return true; // end turn, cart defeated
        }
    }

    /**
     * Sets the conditional player selector for this progressive card.
     * The conditional player selector manages which players are affected
     * by each sub-card based on the current conditions.
     *
     * @param conditionalPlayerSelector the ConditionalPlayerSelector to use for this card
     */
    public void setConditionalPlayerSelector(ConditionalPlayerSelector conditionalPlayerSelector){
        this.conditionalPlayerSelector = conditionalPlayerSelector;
    }

    /**
     * Gets the current player selection strategy.
     * Returns the conditional player selector if one is set, which determines
     * player targeting based on the current sub-card conditions.
     *
     * @return the ConditionalPlayerSelector used by this progressive card
     */
    @Override
    public PlayerSelectorStrategy getPlayerSelector() {
        return this.conditionalPlayerSelector;
    }

    /**
     * Gets the base player selection strategy from the parent class.
     * This provides access to the underlying BaseCard's player selector
     * when needed by subclasses or for fallback behavior.
     *
     * @return the base PlayerSelectorStrategy from the parent BaseCard
     */
    protected PlayerSelectorStrategy getBasePlayerSelector() {
        return super.getPlayerSelector();
    }

    /**
     * Checks if all sub-cards in the progressive sequence have been completed.
     * Iterates through all sub-cards and verifies that each one has been
     * marked as completed
     *
     * @return true if all sub-cards have been completed, false otherwise
     */
    public boolean checkAllSubPlayed(){
        boolean allSubPlayed = true;
        for(Pair<Card, Boolean> subCard : subCards){
            allSubPlayed = subCard.getRight() && allSubPlayed;
        }
        return allSubPlayed;
    }


}