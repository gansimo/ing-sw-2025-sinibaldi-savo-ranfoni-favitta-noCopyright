package org.example.gc03.Controller.VirtualView;

import org.example.gc03.Client.VirtualControllers.VirtualViewRMI;
import org.example.gc03.Controller.GameCommands.GameCommand;
import org.example.gc03.Controller.GameCommands.GameCommandCreateGame;
import org.example.gc03.Controller.GameCommands.GameCommandJoinGame;
import org.example.gc03.Controller.GameCommands.GameCommandLoadGame;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Remote interface defining server-side RMI methods that clients can invoke.
 * This interface extends Remote to enable remote method invocation for
 * game operations, connection management, and command execution.
 *
 * VirtualControllerRMI would use these methods to execute actions on server
 */
public interface PlayerProxyRMIRemote extends Remote {
    /**
     * Establishes a connection from the client to the server.
     * Links the client-side RMI interface (VirtualViewRMI)ith the server-side proxy.
     *
     * @param v the client-side RMI interface for bidirectional communication
     * @throws RemoteException if there's an error during remote method invocation
     */
    void connect(VirtualViewRMI v) throws RemoteException;

    /**
     * Executes a game command that was created on the client-side.
     * Processes the command through the game controller and updates game state.
     *
     * @param gc the game command to execute
     * @throws RemoteException if there's an error during remote method invocation
     */
    void executeCommand(GameCommand gc) throws RemoteException;

    /**
     * Creates a new game session based on the provided command.
     * Initializes a new game controller and adds it to the server's active games.
     *
     * @param gc the game creation command containing game parameters
     * @throws RemoteException if there's an error during remote method invocation
     */
    void createGame(GameCommandCreateGame gc) throws RemoteException;

    /**
     * Joins an existing game session based on the provided command.
     * Adds the player to the specified game if it exists and has available slots.
     *
     * @param gc the game join command containing game identifier and player info
     * @throws RemoteException if there's an error during remote method invocation
     */
    void joinGame(GameCommandJoinGame gc) throws RemoteException;

    /**
     * Receives a message from the client for processing.
     * Handles general message communication between client and server.
     *
     * @param message the message content to process
     * @throws RemoteException if there's an error during remote method invocation
     */
    void receiveMessage(String message) throws RemoteException;

    /**
     * Loads a previously saved game session based on the provided command.
     * Restores game state and allows the player to continue from where they left off.
     *
     * @param gameCommandLoadGame the game load command containing save file information
     * @throws RemoteException if there's an error during remote method invocation
     */
    void loadGame(GameCommandLoadGame gameCommandLoadGame) throws RemoteException;
}