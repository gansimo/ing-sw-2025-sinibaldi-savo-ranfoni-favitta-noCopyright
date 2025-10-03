package org.example.gc03.Client.VirtualControllers;

import org.example.gc03.Controller.GameCommands.GameCommand;
import org.example.gc03.Controller.GameCommands.GameCommandCreateGame;
import org.example.gc03.Controller.GameCommands.GameCommandJoinGame;
import org.example.gc03.Controller.GameCommands.GameCommandLoadGame;
import org.example.gc03.Controller.VirtualView.PlayerProxyRMIFactoryRemote;
import org.example.gc03.Controller.VirtualView.PlayerProxyRMIRemote;

import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * RMI implementation of the VirtualController.
 * <p>
 * This class manages the client-side RMI connection to the server, initializes the RMI registry,
 * and forwards commands and messages to the remote PlayerProxyRMI interface on the server.
 */
public class VirtualControllerRMI extends VirtualController {

    /** Reference to the server-side remote player proxy. */
    private PlayerProxyRMIRemote playerProxy;

    /** Factory used to create PlayerProxyRMI instances via RMI. */
    private PlayerProxyRMIFactoryRemote playerProxyFactory;

    /** Client-side RMI view used for receiving updates from the server. */
    private final ViewRMI viewRMI;

    /**
     * Constructs a new RMI virtual controller, connects to the server, and sets up the remote proxy and view.
     *
     * @param serverIP  the IP address of the RMI server
     * @param serverPort the port of the RMI server
     * @param viewType the type of view to use ("GUI" or "TUI")
     * @throws IOException if an error occurs during RMI lookup or connection
     */
    public VirtualControllerRMI(String serverIP, int serverPort, String viewType) throws IOException {
        super(serverIP, serverPort, viewType);

        try {
            // Lookup the registry and retrieve the remote factory for player proxies
            Registry registry = LocateRegistry.getRegistry(serverIP, serverPort);
            this.playerProxyFactory = (PlayerProxyRMIFactoryRemote) registry.lookup("PlayerProxyRMIFactory");

            view.showMessage("[INFO][VirtualControllerRMI] Connected to RMI server at " + serverIP + ":" + serverPort);

            // Create the player proxy
            this.playerProxy = playerProxyFactory.createPlayerProxyRMI();

            // Set up the RMI-compatible view
            this.viewRMI = new ViewRMI(view);
            view.showMessage("[INFO][VirtualControllerRMI] the view type is GUI, setting the clientModel in the viewRMI");

            this.viewRMI.setClientModel(this.clientModel);
            this.viewRMI.setControllerRMI(this);

            // Register the view with the server
            playerProxy.connect(this.viewRMI);

        } catch (Exception e) {
            System.err.println("[ERROR] Client Exception: " + e.toString());
            //e.printStackTrace();
            notifyServerUnreachable();
            throw new IOException("Failed to connect to RMI server", e);
        }
    }

    /**
     * Executes a generic game command remotely via the server proxy.
     *
     * @param command the command to execute
     */
    @Override
    public void executeCommand(GameCommand command) {
        try {
            playerProxy.executeCommand(command);
        } catch (RemoteException e) {
            notifyServerUnreachable();
        }
    }

    /**
     * Executes a create game command via the server proxy.
     *
     * @param gameCommandCreateGame the create game command
     */
    @Override
    public void executeCommand(GameCommandCreateGame gameCommandCreateGame) {
        try {
            playerProxy.createGame(gameCommandCreateGame);
        } catch (RemoteException e) {
            notifyServerUnreachable();
        }
    }

    /**
     * Executes a load game command via the server proxy.
     *
     * @param gameCommandLoadGame the load game command
     */
    @Override
    public void executeCommand(GameCommandLoadGame gameCommandLoadGame) {
        try {
            playerProxy.loadGame(gameCommandLoadGame);
        } catch (RemoteException e) {
            notifyServerUnreachable();
        }
    }

    /**
     * Executes a join game command via the server proxy.
     *
     * @param gameCommandJoinGame the join game command
     */
    @Override
    public void executeCommand(GameCommandJoinGame gameCommandJoinGame) {
        try {
            playerProxy.joinGame(gameCommandJoinGame);
        } catch (RemoteException e) {
            notifyServerUnreachable();
        }
    }

    /**
     * Sends a raw message to the server through the RMI proxy.
     * method used to send pong
     *
     * @param message the message to send
     */
    @Override
    public void sendMessage(String message) {
        try {
            if (playerProxy != null) {
                playerProxy.receiveMessage(message);
            }
        } catch (RemoteException e) {
            System.err.println("[ERROR][VirtualControllerRMI] Client Exception: " + e.toString());
            notifyServerUnreachable();
        }
    }

    /**
     * Returns the remote player proxy used for server communication.
     *
     * @return the remote PlayerProxyRMI instance
     */
    public PlayerProxyRMIRemote getPlayerProxy() {
        return playerProxy;
    }
}
