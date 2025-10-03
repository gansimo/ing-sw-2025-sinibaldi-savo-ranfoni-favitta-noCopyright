package org.example.gc03.Controller.VirtualView;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Set;

/**
 * Factory implementation for creating PlayerProxyRMI instances via RMI.
 * This class creates and exports RMI player proxies
 * with the current set of joinable games.
 */
public class PlayerProxyRMIFactory implements PlayerProxyRMIFactoryRemote {
    /** Set of joinable game information strings to be passed to new player proxies */
    private final Set<String> joinableGames;

    /**Int representing the rmi port */
    private final int port;

    /**
     * Constructs a new PlayerProxyRMIFactory with the specified joinable games.
     *
     * @param joinableGames the set of joinable game information to provide to new proxies
     * @param port the int representing rmi port
     */
    public PlayerProxyRMIFactory(Set<String> joinableGames, int port) {
        this.joinableGames = joinableGames;
        this.port = port;
    }

    /**
     * Creates and exports a new PlayerProxyRMI instance for RMI communication.
     * The created proxy is automatically exported as a remote object and can be
     * accessed by RMI clients.
     *
     * @return a new exported PlayerProxyRMIRemote instance ready for client connections
     * @throws RemoteException if there's an error creating or exporting the remote object
     */
    public PlayerProxyRMIRemote createPlayerProxyRMI() throws RemoteException {
        return (PlayerProxyRMIRemote) UnicastRemoteObject.exportObject(new PlayerProxyRMI(joinableGames), port);
    }
}