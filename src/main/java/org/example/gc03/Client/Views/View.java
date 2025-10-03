package org.example.gc03.Client.Views;

import org.example.gc03.Client.VirtualControllers.VirtualController;
import org.example.gc03.Model.Game;

import java.util.Set;
import java.util.UUID;

/**
 * Represents the interface for the client-side view in the game application.
 * Defines the methods required for interaction between the view and the virtual controller.
 */
public interface View {

    /**
     * Sets the virtual controller responsible for processing game commands.
     * @param virtualController The virtual controller to associate with this view.
     */
    void setVirtualController(VirtualController virtualController);

    /**
     * Launches the view and initializes any necessary components.
     */
    void launchVIEW();

    /**
     * Signals that a player associated with the given virtual controller has disconnected.
     * @param virtualController The virtual controller of the disconnected player.
     */
    void signalPlayerDisconnected(VirtualController virtualController);

    /**
     * Notifies the user that the server is unreachable.
     */
    void notifyServerUnreachable();

    /**
     * Displays a message to the user.
     * @param message The message to be displayed.
     */
    void showMessage(String message);
}
