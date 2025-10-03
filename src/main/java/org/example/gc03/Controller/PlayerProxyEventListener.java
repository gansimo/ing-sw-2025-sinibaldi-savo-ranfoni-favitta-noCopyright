package org.example.gc03.Controller;

import org.example.gc03.Client.ClientCommands.ClientCommand;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Event listener that bridges property change events and client command updates to player proxies.
 * This class implements the Observer pattern by listening to property changes and forwarding
 * relevant information to the associated player proxy for client communication.
 *
 */
public class PlayerProxyEventListener implements PropertyChangeListener {

    /** The player proxy associated with this event listener for client communication */
    private PlayerProxy playerProxy;

    /**
     * Constructs a new PlayerProxyEventListener with the specified player proxy.
     *
     * @param playerProxy The player proxy to which events and updates will be forwarded
     */
    public PlayerProxyEventListener(PlayerProxy playerProxy) {
        this.playerProxy = playerProxy;
    }

    /**
     * Handles property change events by forwarding the property name as an info message to the client.
     * This method is automatically called when a property change event occurs on observed objects.
     *
     * @param evt The property change event containing the changed property information
     */
    public void propertyChange(PropertyChangeEvent evt) {
        playerProxy.sendMessage("[INFO] " + evt.getPropertyName());
    }

    /**
     * Sends a client command update to the associated player proxy.
     * This method forwards client commands to the player proxy for transmission to the client.
     *
     * Used when we want to send updates calling the player
     *
     * @param c The client command to send to the player proxy
     */
    public void sendUpdate(ClientCommand c){
        playerProxy.sendUpdate(c);
    }
}