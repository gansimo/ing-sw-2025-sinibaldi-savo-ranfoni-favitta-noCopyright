package org.example.gc03.Model.Cards;

import org.example.gc03.Model.Cards.PlayerSelectors.DefaultPlayerSelector;
import org.example.gc03.Model.Cards.PlayerSelectors.PlayerSelectorStrategy;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Player;
import java.nio.file.Paths;

/**
 * Base implementation of the Card interface providing common functionality for all cards.
 * This class serves as the foundation for all card types in the game, handling basic card operations
 * such as name, level, image path management, and the default card usage behavior.
 *
 * <p>The BaseCard includes support for:
 * <ul>
 *   <li>Basic card properties (name, level, image path, ID)</li>
 *   <li>Player selection strategies</li>
 *   <li>Fallback card mechanism for handling missing decisions</li>
 * </ul>
 *
 */
public class BaseCard implements Card{
    /** The display name of the card */
    private String name;

    /** Strategy for selecting which player this card affects */
    private PlayerSelectorStrategy playerSelector;

    /** File path to the card's image asset */
    private String imgPath;

    /** The level/tier of this card, typically used for game balance */
    private int level;

    /** Unique identifier for this card */
    private int id;

    /** Optional fallback card to use when card decisions are missing */
    private Card fallbackCard;

    /**
     * Constructs a new BaseCard with the specified properties.
     * Initializes the card with a DefaultPlayerSelector strategy.
     *
     * @param name the display name of the card
     * @param level the level/tier of the card
     * @param imgPath the file path to the card's image
     * @param id the unique identifier for this card
     */
    public BaseCard(String name, int level, String imgPath, int id) {
        this.id = id;
        this.name = name;
        this.playerSelector = new DefaultPlayerSelector();
        this.imgPath = imgPath;
        this.level = level;
    }

    /**
     * Copy constructor that creates a new BaseCard from an existing Card.
     * Copies all properties from the source card.
     *
     * @param card the source card to copy properties from
     */
    BaseCard(Card card) {
        this.name = card.getName();
        this.playerSelector = card.getPlayerSelector();
        this.imgPath = card.getImgPath();
        this.level = card.getLevel();
    }

    /**
     * Executes the card's effect when played by a player.
     * This default implementation logs the card usage with player information and ends the player's turn.
     * If a fallback card is set, it will be used after the base card logic executes.
     *
     * @param p the player who is using this card
     * @return true if the card was successfully used, or the result of the fallback card if one exists
     * @throws MissingCardDecisionException if the card requires a decision that hasn't been provided
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        String imgPathStr = getImgPath();
        String loggablePath;
        try {
            String fileUri = Paths.get(imgPathStr).toAbsolutePath().toUri().toString();
            loggablePath = "\u001B" + fileUri;
        } catch (Exception e) {
            System.err.println("Warning: Could not create clickable file link for path '" + imgPathStr + "'. Using plain text. Error: " + e.getMessage());
            loggablePath = imgPathStr;
        }
        System.out.println("[INFO] Card " + getName() + " played by player: " + p.getUsername() + " [card level: " + level + ", image path: " + loggablePath + "]");
        p.endTurn();
        if(fallbackCard != null) {
            return fallbackCard.use(p);
        }
        return true;
    }

    /**
     * Gets the player selection strategy for this card.
     * The strategy determines how the card selects which player(s) to affect.
     *
     * @return the current PlayerSelectorStrategy
     */
    @Override
    public PlayerSelectorStrategy getPlayerSelector() {
        return playerSelector;
    }

    /**
     * Sets the player selection strategy for this card.
     * This allows for dynamic changing of how the card selects target players.
     *
     * @param selector the new PlayerSelectorStrategy to use
     */
    public void setPlayerSelector(PlayerSelectorStrategy selector) {
        this.playerSelector = selector;
    }

    /**
     * Gets the display name of this card.
     *
     * @return the card's name
     */
    @Override
    public String getName(){
        return name;
    }

    /**
     * Gets the file path to this card's image.
     *
     * @return the image file path
     */
    @Override
    public String getImgPath(){
        return imgPath;
    }

    /**
     * Gets the level of this card.
     *
     * @return the card's level
     */
    @Override
    public int getLevel(){
        return level;
    }

    /**
     * Sets a fallback card to be used when this card encounters missing decisions.
     * The fallback card's use() method will be called after this card's base logic executes.
     *
     * @param c the fallback card to use, or null to remove the current fallback
     */
    public void setDecisionFallback(Card c){
        this.fallbackCard = c;
    }

    /**
     * Gets the unique identifier of this card.
     *
     * @return the card's unique ID
     */
    public int getId(){
        return id;
    }
}