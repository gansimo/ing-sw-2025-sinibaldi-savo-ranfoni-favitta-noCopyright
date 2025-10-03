package org.example.gc03.Controller.VirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Remote interface for creating PlayerProxyRMI instances via RMI.
 * This interface extends Remote to enable remote method invocation
 * for creating RMI-based player proxy connections.
 */
public interface PlayerProxyRMIFactoryRemote extends Remote {

    /**
     * Creates a new PlayerProxyRMI instance for RMI-based client connections.
     * This method is called remotely by clients through the VirtualControllerRMI
     * to establish their RMI proxy.
     *
     * @return a new PlayerProxyRMIRemote instance for the requesting client
     * @throws RemoteException if there's an error during remote method invocation
     */
    PlayerProxyRMIRemote createPlayerProxyRMI() throws RemoteException;
}