package org.example.gc03.Client.VirtualControllers;

import org.example.gc03.Client.ClientCommands.ClientCommand;
import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Client.ClientModels.ClientModelGUI;
import org.example.gc03.Client.ClientModels.ClientModelTUI;
import org.example.gc03.Client.Views.View;
import org.example.gc03.Client.Views.GUI.ViewGUI;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.Controller.GameCommands.*;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.Save.GameLoader;

import java.rmi.RemoteException;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/***
 * LITTLE SCHEMA TO CLARIFY
 *
 * Client Side:
 * ┌─────────────────────┐    ┌──────────────────┐
 * │ VirtualController   │    │ ViewRMI          │
 * │ (has local view)    │    │ (RMI remote obj) │
 * └─────────────────────┘    └──────────────────┘
 *          │                           │
 *          │                           │
 *     ┌────▼─────┐                     │
 *     │Local View│                     │
 *     │(GUI/TUI) │                     │
 *     └──────────┘                     │
 *                                      │
 * Server Side:                         │
 * ┌─────────────────────┐              │
 * │ PlayerProxyRMI      │◄─────────────┘
 * │ (calls ViewRMI)     │
 * └─────────────────────┘
 */

/**
 * Abstract controller class that handles communication from the client-side view to the server.
 * Manages the communication with the server
 *      - receive message from server (mostly ClientCommand)
 *      - sends message to server (GameCommands)
 */
public abstract class VirtualController {

    /** The IP address of the server. */
    protected String serverIP;

    /** The port of the server. */
    protected int serverPort;

    /** The nickname of the connected player. */
    protected String nickname;

    /** The client-side model used to store game state. */
    protected ClientModel clientModel;

    /** The view (GUI or TUI) associated with this controller. */
    protected View view;

    /** Queue for handling client-side commands asynchronously. */
    private BlockingQueue<ClientCommand> commandQueue;

    /**
     * Constructs the virtual controller and initializes the view and model based on the selected type.
     * @param serverIP The IP address of the server.
     * @param serverPort The server port.
     * @param viewType The type of view (GUI or TUI).
     */
    public VirtualController(String serverIP, int serverPort, String viewType) {
        this.serverIP = serverIP;
        this.serverPort = serverPort;
        this.commandQueue = new LinkedBlockingQueue<>();
        new Thread(this::pollCommandQueue).start();

        if (viewType.equals("GUI")) {
            ClientModelGUI client = ClientModelGUI.getInstance();
            ViewGUI view = ViewGUI.getInstance();
            view.setVirtualController(this);
            this.view = view;
            this.clientModel = client;
            this.view.launchVIEW();
        } else {
            ClientModelTUI clientModel = new ClientModelTUI();
            this.clientModel = clientModel;
            this.view = new ViewTUI(this, clientModel);
        }
    }

    /**
     * Continuously polls the command queue and executes received commands on the client model.
     */
    private void pollCommandQueue() {
        while (true) {
            ClientCommand command;
            try {
                command = commandQueue.take();
                command.execute(clientModel);
            } catch (InterruptedException e) {
                System.out.println("I soliti 69€ che non succede");
                throw new RuntimeException("Command queue error");
            }
        }
    }

    /**
     * Receives a command from the server and enqueues it for execution.
     * @param command The command to enqueue.
     */
    public void receiveUpdate(ClientCommand command) {
        try {
            commandQueue.put(command);
        } catch (InterruptedException e) {
            System.out.println("Gli ultimi 69€ che non succede");
            throw new RuntimeException("Command queue error");
        }
    }

    /**
     * Sends a raw message to the server.
     * @param msg The message to send.
     */
    public abstract void sendMessage(String msg);

    /**
     * Sends a create game command to the server.
     * @param c The create game command.
     */
    public abstract void executeCommand(GameCommandCreateGame c) ;

    /**
     * Sends a join game command to the server.
     * @param c The join game command.
     */
    public abstract void executeCommand(GameCommandJoinGame c) ;

    /**
     * Sends a load game command to the server.
     * @param c The load game command.
     */
    public abstract void executeCommand(GameCommandLoadGame c) ;

    /**
     * Sends a generic game command to the server.
     * @param c The game command.
     */
    public abstract void executeCommand(GameCommand c) ;

    /**
     * Sets the player's nickname.
     * @param nickname The nickname to assign.
     */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /**
     * Loads a game given its UUID. (To be overridden if needed.)
     * @param uuid The UUID of the game.
     * @throws RemoteException If a remote error occurs.
     */
    public void loadGame(UUID uuid) throws RemoteException {
    }

    /**
     * Returns the player's nickname.
     * @return The nickname.
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * Returns the view associated with this controller.
     * @return The view.
     */
    public View getView() {
        return view;
    }

    /**
     * Handles the event where the server becomes unreachable.
     * Notifies both the model and the view.
     */
    public void notifyServerUnreachable() {
        view.showMessage("[ERROR][VirtualController]  Server unreachable");
        receiveUpdate(new ClientCommandShowError("Server crashed", "The server is unreachable, If you want to resume this match use the saved id:", clientModel.getUuid()));
        view.notifyServerUnreachable();
    }
}
