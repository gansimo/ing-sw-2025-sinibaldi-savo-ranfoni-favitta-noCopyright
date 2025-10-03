package org.example.gc03.Client.ClientModels;

import org.example.gc03.Client.ClientModelHelpers.*;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Orientation;
import org.example.gc03.utils.Isomorphism;
import org.example.gc03.utils.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Abstract base class representing a client-side game model that manages player data,
 * game state, and various game entities including tiles, cards, and game board elements.
 *
 * <p>This class serves as the foundation for different client model implementations,
 * providing common functionality for managing players, parsing game information from JSON,
 * and defining the contract for game state operations through abstract methods.</p>
 *
 *
 *
 * <p>The model maintains a list of players, handles game identification through UUIDs,
 * and provides comprehensive methods for updating various aspects of the game state
 * including tiles, cards, aliens, humans, batteries, and boxes.</p>
 *
 * All the methods in this abstract class are called from the ClientCommands, this class is
 * used to take trace of the game and its evolution
 *

 */
public abstract class ClientModel {
    /** List of players participating in the game */
    protected List<ClientPlayer> players;

    /** Unique identifier for the game session */
    protected String uuid;

    /** Flag indicating whether the errorPopup has or not the uuid */
    protected boolean withId;

    /*** The first deck of cards (deck 0).*/
    private List<Integer> deck0;
    /*** The second deck of cards (deck 1).*/
    private List<Integer> deck1;
    /** The third deck of cards (deck 2).*/
    private List<Integer> deck2;
    /** The fourth deck of cards (deck 3).*/
    private List<Integer> deck3;

    /**
     * Constructs a new ClientModel and initializes the players and decks list.
     */
    public ClientModel() {

        players = new ArrayList<>();
        this.deck0 = new ArrayList<>();
        this.deck1 = new ArrayList<>();
        this.deck2 = new ArrayList<>();
        this.deck3 = new ArrayList<>();
    }

    /**
     * Awards credits to the player.
     *
     * @param gain the amount of credits to gain
     */
    public abstract void gainCredits(int gain);

    /**
     * Sets player information including name, color, and level.
     *
     * @param playerName the name of the player
     * @param color the color assigned to the player
     * @param level the player's level
     */
    public abstract void setPlayer(String playerName, String color, int level);

    /**
     * Sets the game started state.
     *
     * @param value true if the game has started, false otherwise
     */
    public abstract void setGameStarted(boolean value);

    /**
     * Sets the current card by its ID.
     *
     * @param id the ID of the card to set
     */
    public abstract void setCard(int id);

    /**
     * Sets the unique identifier for this game session.
     *
     * @param uuid the UUID string to set
     */
    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    /**
     * Gets the unique identifier for this game session.
     *
     * @return the UUID string
     */
    public String getUuid() {
        return this.uuid;
    }

    /**
     * Sets whether the errorPopup has or not the uuid
     *
     * @param value true or false set from ClientCommandShowError
     */
    public void setWithId(boolean value) {
        this.withId = value;
    }

    /**
     * Gets whether the errorPopup has the uuid of the game so that
     * the copyable textField is set or not
     *
     * @return true if ID-based identification is enabled, false otherwise
     */
    public boolean getWithId() {
        return this.withId;
    }

    /**
     * Sets the game level.
     *
     * @param level the level to set
     */
    public abstract void setLevel(int level);

    /**
     * Gets the current game level.
     *
     * @return the current level
     */
    public abstract int getLevel();

    /**
     * Retrieves a player by their name.
     *
     * @param playerName the name of the player to find
     * @return the ClientPlayer with the specified name, or null if not found
     */
    public ClientPlayer getPlayerByName(String playerName) {
        for (ClientPlayer p : players) {
            if(p.getName().equals(playerName)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Updates the game state with the provided state string.
     *
     * @param state the new state to set
     */
    public abstract void updateState(String state);

    /**
     * Sets information about a picked tile.
     *
     * @param pickedTileID the ID of the picked tile
     * @param senderName the name of the player who picked the tile
     * @param orientation the orientation of the tile
     */
    public abstract void setPickedTile(int pickedTileID, String senderName, Orientation orientation);

    /**
     * Sets information about a benched tile.
     *
     * @param benchedTileID the ID of the benched tile
     * @param index the index position of the tile on the bench
     * @param senderName the name of the player who benched the tile
     * @param orientation the orientation of the tile
     */
    public abstract void setBenchedTile(int benchedTileID, int index, String senderName, Orientation orientation);

    /**
     * Sets information about a revealed tile.
     *
     * @param revealedTileID the ID of the revealed tile
     * @param index the index position of the revealed tile
     * @param orientation the orientation of the tile
     */
    public abstract void setRevealedTile(int revealedTileID, int index, Orientation orientation);

    /**
     * Removes a revealed tile from the specified index.
     *
     * @param revealedTileID the ID of the tile to remove
     * @param index the index position to remove from
     */
    public abstract void removeRevealedTile(int revealedTileID, int index);

    /**
     * Places a tile on the ship at the specified position.
     *
     * @param row the row position on the ship
     * @param col the column position on the ship
     * @param tileID the ID of the tile to place
     * @param senderName the name of the player placing the tile
     * @param orientation the orientation of the tile
     */
    public abstract void setShipTile(int row, int col, int tileID, String senderName, Orientation orientation);

    /**
     * Sets the sub-ship positions for a player.
     *
     * @param radices list of positions representing sub-ship radices
     * @param senderName the name of the player setting the sub-ships
     */
    public abstract void setSubShips(List<Position> radices, String senderName);

    /**
     * Rotates a tile for the specified player.
     *
     * @param senderName the name of the player rotating the tile
     * @param isPlaced whether the tile is already placed
     * @param orientation the new orientation of the tile
     */
    public abstract void rotateTile(String senderName, boolean isPlaced, Orientation orientation);

    /**
     * Updates a player's position on the game board.
     *
     * @param playerName the name of the player to update
     * @param position the new board position
     */
    public abstract void updateBoardPosition(String playerName, int position);

    /**
     * Gets the list of all players in the game.
     *
     * @return an unmodifiable view of the players list
     */
    public List<ClientPlayer> getPlayers() {
        return players;
    }

    /**
     * Sets the successful join information for a player.
     *
     * @param playerName the name of the player who joined
     * @param color the color assigned to the player
     */
    public abstract void setJoinSuccess(String playerName, Color color);

    /**
     * Sets an error message to be displayed.
     *
     * @param title the title of the error
     * @param message the error message content
     */
    public abstract void setError(String title, String message);

    /**
     * Sets an informational message to be displayed.
     *
     * @param title the title of the information
     * @param message the information message content
     */
    public abstract void setInfo(String title, String message);

    //DECKS
    /**
     * Sets a deck of cards at the specified index.
     *
     * @param index the deck index (0, 1, or 2)
     * @param deck list of card IDs representing the deck
     */
    public void setDeck(int index, List<Integer> deck) {
        if(index == 0){
            this.deck0 = deck;
        } else if(index == 1){
            this.deck1 = deck;
        }else if(index == 2){
            this.deck2 = deck;
        } else{
            this.deck3 = deck;
        }
    }

    /**
     * Gets the deck of cards at the specified index.
     *
     * @param index the deck index (0, 1, or 2)
     * @return list of card IDs in the specified deck
     */
    public List<Integer> getDeck(int index) {
        if(index == 0){
            return deck0;
        }
        if(index == 1){
            return deck1;
        }else if(index == 2){
            return deck2;
        }
        return deck3;
    }

    /**
     * Sets the player's hand of cards.
     *
     * @param cards list of card IDs representing the player's cards
     */
    public abstract void setCards(List<Integer> cards);

    /**
     * Gets the list of client cards.
     *
     * @return list of ClientCard objects
     */
    public abstract List<ClientCard> getCards();

    /**
     * Updates alien information at the specified position.
     *
     * @param position the position of the alien
     * @param alienType the type of alien (yellow or purple)
     * @param playerName the name of the player associated with the alien
     */
    public abstract void updateAlien(Position position, AlienType alienType, String playerName);

    /**
     * Updates the number of humans at the specified position.
     *
     * @param position the position to update
     * @param numberOfHumans the number of humans at this position
     * @param playerName the name of the player associated with the humans
     */
    public abstract void updateHumans(Position position, int numberOfHumans, String playerName);

    /**
     * Updates the number of batteries at the specified position.
     *
     * @param position the position to update
     * @param numberOfBatteries the number of batteries at this position
     * @param playerName the name of the player associated with the batteries
     */
    public abstract void updateBatteries(Position position, int numberOfBatteries, String playerName);

    /**
     * Updates the boxes at the specified position.
     *
     * @param position the position to update
     * @param b array of box types at this position
     * @param playerName the name of the player associated with the boxes
     */
    public abstract void updateBoxes(Position position, BoxType[] b, String playerName);

    /**
     * Updates the list of available games.
     *
     * @param games set of game identifiers
     */
    public abstract void updateGames(Set<String> games);

    /**
     * Updates the current card for a player.
     *
     * @param cardID the ID of the current card
     * @param playerName the name of the player whose card is being updated
     */
    public abstract void updateCurrentCard(int cardID, String playerName);

    /**
     * Starts the hourglass timer.
     */
    public abstract void startHourglass();

    /**
     * Sets the period for the hourglass timer.
     *
     * @param period the period duration
     */
    public abstract void setPeriod(int period);

    /**
     * Gets the current hourglass period.
     *
     * @return the hourglass period duration
     */
    public abstract int getHourglassPeriod();

    /**
     * Parses game information from a JSON string to create a ClientAvailableGame object.
     *
     * <p>This method uses regular expressions to extract various game properties including
     * UUID, level, number of players, joined players count, player-color mappings, and
     * loadable status from the provided JSON string.</p>
     *
     * @param json the JSON string containing game information
     * @return a ClientAvailableGame object populated with the parsed data
     * @throws IllegalArgumentException if the JSON format is invalid
     */
    protected ClientAvailableGame parseGameInfo(String json) {
        System.out.println("[INFO][ClientModel] parsing game: " + json);

        int level = 0;
        int numOfPlayers = 0;
        int numPlayersJoined = 0;
        UUID uuid = null;
        Isomorphism<String, Color> playersAndColors = new Isomorphism<>();
        boolean isLoadable = false;

        // Extract UUID
        Pattern uuidPattern = Pattern.compile("\"uuid\":\"([^\"]+)\"");
        Matcher uuidMatcher = uuidPattern.matcher(json);
        if (uuidMatcher.find()) {
            uuid = UUID.fromString(uuidMatcher.group(1));
        }

        // Extract level
        Pattern levelPattern = Pattern.compile("\"level\":(\\d+)");
        Matcher levelMatcher = levelPattern.matcher(json);
        if (levelMatcher.find()) {
            level = Integer.parseInt(levelMatcher.group(1));
        }

        // Extract numOfPlayers
        Pattern numPlayersPattern = Pattern.compile("\"numOfPlayers\":(\\d+)");
        Matcher numPlayersMatcher = numPlayersPattern.matcher(json);
        if (numPlayersMatcher.find()) {
            numOfPlayers = Integer.parseInt(numPlayersMatcher.group(1));
        }

        // Extract numOfPlayersJoined
        Pattern numJoinedPattern = Pattern.compile("\"numOfPlayersJoined\":(\\d+)");
        Matcher numJoinedMatcher = numJoinedPattern.matcher(json);
        if (numJoinedMatcher.find()) {
            numPlayersJoined = Integer.parseInt(numJoinedMatcher.group(1));
        }

        // Extract isLoadable
        Pattern isLoadablePattern = Pattern.compile("\"isLoadable\":(true|false)");
        Matcher isLoadableMatcher = isLoadablePattern.matcher(json);
        if (isLoadableMatcher.find()) {
            String isLoadableJson = isLoadableMatcher.group(1);
            isLoadable = Boolean.parseBoolean(isLoadableJson);
        }

        // Extract playersAndColors
        Pattern playersPattern = Pattern.compile("\"playersAndColors\":(\\{[^}]+\\})");
        Matcher playersMatcher = playersPattern.matcher(json);
        if (playersMatcher.find()) {
            String playersJson = playersMatcher.group(1);
            playersAndColors = parsePlayersAndColors(playersJson);
        }

        return new ClientAvailableGame(uuid, level, numOfPlayers, numPlayersJoined, playersAndColors, isLoadable);
    }

    /**
     * Parses player names and their associated colors from a JSON string.
     *
     * <p>This method extracts player-color mappings from a JSON object string,
     * handling the parsing of key-value pairs where keys are player names and
     * values are color names. Invalid color names are logged and ignored.</p>
     *
     * @param playersJson the JSON string containing player-color mappings
     * @return an Isomorphism mapping player names to Color objects
     */
    protected Isomorphism<String, Color> parsePlayersAndColors(String playersJson) {
        System.out.println("String to parse: " + playersJson);
        Isomorphism<String, Color> result = new Isomorphism<>();

        // Remove braces
        playersJson = playersJson.trim().replaceAll("[{}]", "");

        if (playersJson.isEmpty()) {
            return result;
        }

        String[] playerEntries = playersJson.split("\",\"");
        // Clean up the first and last entries which might have extra quotes
        if (playerEntries.length > 0) {
            playerEntries[0] = playerEntries[0].replaceAll("^\"", "");
            playerEntries[playerEntries.length - 1] = playerEntries[playerEntries.length - 1].replaceAll("\"$", "");
        }
        System.out.println("[INFO][ClientModel] playerEntries: " + playerEntries.length);
        for (String entry : playerEntries) {
            String[] playerColor = entry.split(":", 2);
            if (playerColor.length == 2) {
                String playerName = playerColor[0].trim().replaceAll("\"", "");
                String colorName = playerColor[1].trim().replaceAll("\"", "");

                try {
                    Color color = Color.valueOf(colorName);
                    result.put(playerName, color);
                } catch (Exception e) {
                    System.err.println("Invalid color: " + colorName);
                }
            }
        }

        return result;
    }

    /**
     * Sets whether the player can look at the deck.
     *
     * @param b true if the player can look at the deck, false otherwise
     */
    public abstract void setCanLookTheDeck(boolean b);

    /**
     * Sets the values for both dice.
     *
     * @param firstDiceValue the value of the first die
     * @param secondDiceValue the value of the second die
     */
    public abstract void setDiceValues(int firstDiceValue, int secondDiceValue);

    /**
     * Updates the list of available boxes for a player.
     *
     * @param boxes list of available box types
     * @param senderName the name of the player whose available boxes are being updated
     */
    public abstract void updateAvailableBoxes(List<BoxType> boxes, String senderName);

    /**
     * Updates the number of destroyed items for a player.
     *
     * @param destroyed the number of destroyed items
     * @param senderName the name of the player whose destroyed count is being updated
     */
    public abstract void updateDestroyed(int destroyed, String senderName);
}