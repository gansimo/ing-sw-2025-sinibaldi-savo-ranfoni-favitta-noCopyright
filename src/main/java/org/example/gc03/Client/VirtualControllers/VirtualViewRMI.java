package org.example.gc03.Client.VirtualControllers;

import org.example.gc03.Client.ClientCommands.ClientCommand;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Controller.VirtualView.PlayerProxyRMI;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Set;
import java.util.UUID;

/**
 * in this interface are defined the methods the server can call on client. It represents
 * the client-side RMI interface
 */
public interface VirtualViewRMI extends Remote {


    /**
     * Receives message from the server and handles it
     * @param message mesonConnsage from the server
     * @throws RemoteException If a remote communication error occurs.
     */
    void receiveMessage(String message) throws RemoteException;

    /**
     * first method called from server which sends the available games
     *
     * @param games available games at the moment of connection
     * @throws RemoteException If a remote communication error occurs.
     */
    void onConnect(Set<String> games) throws RemoteException;

    /**
     * this method is the equivalent method in the {@link PlayerProxy} for GameCommands deserialization
     *
     * @param clientCommand clientCommand received to execute for the update
     * @throws RemoteException If a remote communication error occurs.
     */
    void receiveUpdate(ClientCommand clientCommand) throws RemoteException;
}
