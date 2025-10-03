package org.example.gc03.Client.ClientModelHelpers;

import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.Color;
import org.example.gc03.utils.Isomorphism;

import java.util.UUID;

/**
 * Represents an available game in the client model.
 * This class contains information about a game that can be joined by players,
 * including its configuration, current state, and player information.
 */
public class ClientAvailableGame {
    /** The difficulty level of the game (0 = tutorial and 1 = second level) */
    private int level;

    /** The unique identifier of the game */
    private UUID uuid;

    /** The maximum number of players allowed in the game */
    private int numOfPlayers;

    /** The current number of players who have joined the game */
    private int numPlayersJoined;

    /** The mapping between player names and their assigned colors */
    private Isomorphism <String, Color> playersAndColors;

    /** Indicates whether the available game has been loaded or not
     * this attribute is necessary to know where to display the game in the
     * loginScene*/
    private boolean isLoadable;

    /**
     * Constructs a new ClientAvailableGame instance.
     *
     * @param uuid the unique identifier of the game
     * @param level the difficulty level of the game
     * @param numOfPlayers the maximum number of players allowed
     * @param numPlayersJoined the current number of players who have joined
     * @param playersAndColors the mapping between player names and their colors
     * @param isLoadable whether the game has been
     */
    public ClientAvailableGame(UUID uuid, int level, int numOfPlayers, int numPlayersJoined, Isomorphism <String, Color> playersAndColors, boolean isLoadable) {
        this.level = level;
        this.isLoadable = isLoadable;
        this.uuid = uuid;
        this.numOfPlayers = numOfPlayers;
        this.numPlayersJoined = numPlayersJoined;
        this.playersAndColors = playersAndColors;
    }

    /**
     * Gets whether the game has been loaded
     *
     * @return true if the game is loadable, false otherwise
     */
    public boolean isLoadable() {return isLoadable;}

    /**
     * Gets the difficulty level of the game.
     *
     * @return the game's difficulty level
     */
    public int getLevel() {return level;}

    /**
     * Gets the unique identifier of the game.
     *
     * @return the game's UUID
     */
    public UUID getUuid() {return uuid;}

    /**
     * Gets the maximum number of players allowed in the game.
     *
     * @return the maximum number of players
     */
    public int getNumOfPlayers() {return numOfPlayers;}

    /**
     * Gets the current number of players who have joined the game.
     *
     * @return the number of players currently joined
     */
    public int getNumPlayersJoined() {return numPlayersJoined;}

    /**
     * Gets the mapping between player names and their assigned colors.
     *
     * @return the isomorphism mapping players to colors
     */
    public Isomorphism <String, Color> getPlayersAndColors() {return playersAndColors;}
}