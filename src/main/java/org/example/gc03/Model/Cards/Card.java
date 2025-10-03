package org.example.gc03.Model.Cards;

import org.example.gc03.Model.Cards.PlayerSelectors.PlayerSelectorStrategy;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Player;

/**
 * Interface representing a game card that can be used by players.
 * Cards define various effects, challenges, or actions that players can encounter
 * during the game. Each card has a specific behavior when used, selection criteria
 * for which players are affected, and metadata describing the card's properties.
 *
 * Cards may require player decisions before their effects can be applied, and
 * they can have fallback behaviors when decisions are missing.
 */
public interface Card {

    /**
     * Executes the card's effect for the specified player.
     * This method defines the core behavior of the card when it is played or activated.
     * The return value indicates whether the player successfully defeats or overcomes
     * the card's challenge.
     *
     * @param p the player using or being affected by this card
     * @return true if the player defeats the card, false otherwise
     * @throws MissingCardDecisionException if the card requires player decisions that haven't been made
     */
    boolean use(Player p) throws MissingCardDecisionException;

    /**
     * Returns the player selector strategy used by this card.
     * The selector strategy determines which players are affected by the card's effects
     * and in what order they are processed.
     *
     * @return the PlayerSelectorStrategy instance used by this card
     */
    PlayerSelectorStrategy getPlayerSelector();

    /**
     * Sets a fallback card to be used when player decisions are missing.
     * This allows cards to have alternative behaviors or simpler versions
     * that can be applied when players haven't made required decisions.
     *
     * @param c the fallback card to use when decisions are missing
     */
    void setDecisionFallback(Card c);

    /**
     * Returns the display name of this card.
     *
     * @return the card's name as it should be displayed to players
     */
    String getName();

    /**
     * Returns the difficulty level of this card.
     * Higher levels typically indicate more challenging or complex card effects.
     *
     * @return the card's difficulty level
     */
    int getLevel();

    /**
     * Returns the file path to the card's image resource.
     * This is used for displaying the card's visual representation in the game interface.
     *
     * @return the path to the card's image file
     */
    String getImgPath();

    /**
     * Returns the unique identifier for this card.
     * This ID can be used for tracking, logging, or referencing the card in game systems.
     *
     * @return the card's unique identifier
     */
    int getId();
}