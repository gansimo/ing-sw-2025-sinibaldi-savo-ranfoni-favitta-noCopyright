package org.example.gc03.Client.VirtualControllers;

import com.google.gson.Gson;
import org.example.gc03.Client.ClientCommands.ClientCommand;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateAvailableGames;
import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Client.Views.View;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Set;

/**
 * Handles incoming communication from the server via RMI and updates the client view and model accordingly.
 * uses {@link VirtualControllerRMI} to send something to the server
 *
 */
public class ViewRMI extends UnicastRemoteObject implements VirtualViewRMI {

    /** The controller responsible for sending messages to the server. */
    private VirtualControllerRMI controllerRMI;

    /** The client-side model of the application. */
    private ClientModel clientModel;

    /** The view to be updated in response to server messages. */
    private View view;

    /**
     * Constructs a new ViewRMI instance.
     * @param view The client view to associate with this object.
     * @throws RemoteException If an RMI error occurs during initialization.
     */
    public ViewRMI(View view) throws RemoteException {
        super();
        this.view = view;
    }

    /**
     * Sets the controller for this view.
     * @param controllerRMI The RMI controller.
     */
    public void setControllerRMI(VirtualControllerRMI controllerRMI) {
        this.controllerRMI = controllerRMI;
    }

    /**
     * Receives a message from the server, the update are received from the {@code receiveUpdate} method
     * @param message The message from the server.
     * @throws RemoteException If a remote error occurs.
     */
    @Override
    public void receiveMessage(String message) throws RemoteException {
        try {
            if (message.equals("ping")) {
                controllerRMI.sendMessage("pong");
            }
        } catch (Exception e) {
            System.err.println("[ERROR][ViewRMI] Error sending message: " + e);
            e.printStackTrace();
        }
    }

    /**
     * Called by the server to send available games to the client view.
     * @param games The set of available games.
     * @throws RemoteException If a remote error occurs.
     */
    @Override
    public void onConnect(Set<String> games) throws RemoteException {
        if (this.clientModel != null) {
            ClientCommandUpdateAvailableGames cg = new ClientCommandUpdateAvailableGames(games);
            cg.execute(this.clientModel);
        } else {
            view.showMessage("[ERROR][ViewRMI] Client model is null");
        }
    }

    /**
     * Sets the client-side model.
     * @param clientModel The client model to be used.
     */
    public void setClientModel(ClientModel clientModel) {
        this.clientModel = clientModel;
    }

    /**
     * Receives a command update from the server and forwards it to the controller.
     * @param clientCommand The command to forward.
     * @throws RemoteException If a remote error occurs.
     */
    public void receiveUpdate(ClientCommand clientCommand) throws RemoteException {
        controllerRMI.receiveUpdate(clientCommand);
    }
}
