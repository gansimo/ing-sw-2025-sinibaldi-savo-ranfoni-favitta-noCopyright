package org.example.gc03.Controller.VirtualView;
import org.example.gc03.Client.ClientCommands.ClientCommand;
import org.example.gc03.Controller.GameController;
import org.example.gc03.Controller.PlayerProxyEventListener;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Abstract base class representing a proxy for a player connection.
 * This class manages the communication between the server and a connected player,
 * handling game state synchronization and connection monitoring.
 */
public abstract class PlayerProxy {
    /** The game controller managing the current game session */
    protected GameController gameController;

    /** Set of available game identifiers that the player can join */
    protected Set<String> games;

    /** Event listener for handling player proxy events and state changes */
    protected PlayerProxyEventListener listener;

    /** Scheduled executor service for monitoring connection health */
    protected final ScheduledExecutorService connectionChecker = Executors.newSingleThreadScheduledExecutor();

    /**
     * Returns the event listener associated with this player proxy.
     *
     * @return the PlayerProxyEventListener instance
     */
    public PlayerProxyEventListener getListener() {
        return listener;
    }

    /**
     * Enumeration representing the possible states of a player proxy.
     */
    protected enum State {
        /** Player is not currently in an active game */
        PRE_GAME,
        /** Player is actively participating in a game */
        IN_GAME
    }

    /** Current state of the player proxy */
    protected State state = State.PRE_GAME;

    /**
     * Constructs a new PlayerProxy with the specified set of available games.
     * Initializes the games set and creates a new event listener.
     *
     * @param games the set of available game identifiers
     */
    public PlayerProxy(Set<String> games) {
        this.games = new HashSet<>(games);
        this.listener = new PlayerProxyEventListener(this);
    }

    /**
     * Sends a message to the connected player.
     * This method should be implemented by subclasses to handle the specific
     * communication protocol.
     *
     * @param message the message to send to the player
     */
    public void sendMessage(String message) {}

    /**
     * Closes the player proxy connection and performs cleanup.
     * Signals the game controller about player disconnection and shuts down
     * the connection checker executor service.
     */
    public void close() {
        gameController.signalPlayerDisconnected(this);
        connectionChecker.shutdownNow();
    }

    /**
     * Sends a client command update to the connected player.
     * This method should be implemented by subclasses to handle the specific
     * update mechanism for their communication protocol.
     *
     * @param clientCommand the client command to send as an update
     */
    public void sendUpdate(ClientCommand clientCommand) {}

    /**
     * method to set the state of the playerProxy, used for joinGame
     * so that an invalid join process do not set IN_STATE
     *
     * @param st value, if == 1 it means that the join succeeded
     */
    public void setState(int st) {
        if(st == 1){
            this.state = State.IN_GAME;
        }
    }
}