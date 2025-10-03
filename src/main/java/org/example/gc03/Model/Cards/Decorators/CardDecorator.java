package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Cards.PlayerSelectors.PlayerSelectorStrategy;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Player;

/**
 * Abstract base class for implementing the Decorator pattern on {@link Card}.
 * This class allows for dynamic composition of card behaviors by wrapping
 * a base card and potentially adding or modifying its functionality.
 *
 * The decorator pattern enables extending card functionality without modifying
 * the original card classes, allowing for flexible combinations of card effects
 * and behaviors at runtime.
 */
public abstract class CardDecorator implements Card {

    /** The base card being decorated */
    private Card baseCard;

    /**
     * Constructs a new CardDecorator wrapping the specified base card.
     *
     * @param baseCard the card to be decorated
     * @throws IllegalArgumentException if baseCard is null
     */
    CardDecorator(Card baseCard) {
        this.baseCard = baseCard;
    }

    /**
     * Uses the card by first executing the base card's use method,
     * then returning true to indicate successful usage.
     *
     * Subclasses can override this method to add additional behavior
     * before or after the base card's execution.
     *
     * @param p the player using the card
     * @return true indicating the card was used successfully
     * @throws MissingCardDecisionException if the card requires a decision that hasn't been made
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        baseCard.use(p);
        return true;
    }

    /**
     * Returns the unique identifier of the base card.
     *
     * @return the card's unique identifier
     */
    @Override
    public int getId() {
        return baseCard.getId();
    }

    /**
     * Returns the player selector strategy of the base card.
     *
     * @return the strategy used to select which players this card affects
     */
    @Override
    public PlayerSelectorStrategy getPlayerSelector() {
        return baseCard.getPlayerSelector();
    }

    /**
     * Returns the name of the base card.
     *
     * @return the card's display name
     */
    @Override
    public String getName() {
        return baseCard.getName();
    }

    /**
     * Returns the image path of the base card.
     *
     * @return the file path to the card's image resource
     */
    @Override
    public String getImgPath() {
        return baseCard.getImgPath();
    }

    /**
     * Returns the level of the base card.
     *
     * @return the card's level or tier
     */
    @Override
    public int getLevel() {
        return baseCard.getLevel();
    }

    /**
     * Returns the base card being decorated.
     * This method provides access to the wrapped card for cases where
     * direct interaction with the base card is necessary.
     *
     * @return the base card instance
     */
    public Card getBaseCard() {
        return baseCard;
    }

    /**
     * Sets a fallback card decision for the base card.
     * This method delegates the decision fallback setting to the base card,
     * allowing the decorated card to maintain the same decision-making capabilities.
     *
     * @param c the card to use as a fallback decision
     */
    public void setDecisionFallback(Card c) {
        this.baseCard.setDecisionFallback(c);
    }
}