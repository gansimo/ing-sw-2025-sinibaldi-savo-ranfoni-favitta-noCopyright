package org.example.gc03.Controller.VirtualView;

import com.google.gson.Gson;
import org.example.gc03.Client.ClientCommands.ClientCommand;
import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Client.VirtualControllers.VirtualViewRMI;
import org.example.gc03.Controller.GameCommands.GameCommand;
import org.example.gc03.Controller.GameCommands.GameCommandCreateGame;
import org.example.gc03.Controller.GameCommands.GameCommandJoinGame;
import org.example.gc03.Controller.GameCommands.GameCommandLoadGame;
import org.example.gc03.ServerController;
import java.rmi.RemoteException;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Server-side RMI handler that manages communication between the server and client through RMI protocol.
 * This class extends PlayerProxy and implements PlayerProxyRMIRemote to provide RMI-specific functionality
 * for handling client connections, game commands, and maintaining connection health through ping-pong mechanism.
 *
 */
public class PlayerProxyRMI extends PlayerProxy implements PlayerProxyRMIRemote{

    /** Flag indicating whether a pong response has been received from the client */
    private boolean pongReceived;

    /** Reference to the client-side virtual view for RMI communication */
    private VirtualViewRMI vitualView;

    /**
     * Constructs a new PlayerProxyRMI with the specified set of available games.
     * Initializes the pong received flag to true, indicating a healthy connection state.
     *
     * @param games Set of available game information strings
     */
    public PlayerProxyRMI(Set<String> games) {
        super(games);
        this.pongReceived = true;
    }

    /**
     * Sends a message to the client through RMI using the ViewRMI which extends the {@link VirtualViewRMI}
     * Handles RemoteException by logging an error message if communication fails.
     *
     * @param msg The message string to send to the client
     */
    public void sendMessage(String msg) {
        try {
            vitualView.receiveMessage(msg);
        }catch (RemoteException e){
            System.out.println("[PlayerProxyRMI] Error receiving message in RMI");
        }
    }

    /**
     * Sends a client command update to the client through RMI always using {@link VirtualViewRMI}.
     * The command is executed directly on the client without serialization in RMI.
     *
     * @param clientCommand The client command to send for execution
     */
    public void sendUpdate(ClientCommand clientCommand){
        try{
            vitualView.receiveUpdate(clientCommand);
        }catch (RemoteException e){
            System.out.println("[PlayerProxyRMI] Error sending clientComand: " + clientCommand);
        }
    }

    /**
     * Receives and processes messages from the client.
     * Specifically handles "pong" messages to maintain connection health monitoring.
     *
     * @param message The message received from the client
     */
    @Override
    public void receiveMessage(String message) {
        if(message.equals("pong")){
            synchronized (this) {
                this.pongReceived = true;
            }
        }
    }

    /**
     * Establishes the initial connection with the client and sets up the RMI communication.
     * This is the first command called from ViewRMI which extends {@link VirtualViewRMI}to show available games and initialize the connection.
     * Sets up the ping-pong connection monitoring mechanism.
     *
     * @param view The client-side virtual view for RMI communication
     * @throws RemoteException if the connection cannot be established or if the view is null
     */
    @Override
    public void connect(VirtualViewRMI view) throws RemoteException{
        ServerController serverController = ServerController.getInstance();
        System.out.println("[DEBUG][PlayerProxyRMI] in connect with games: " + games);
        try{
            this.vitualView = view;
            if(view == null){
                throw new RemoteException("[ERROR][PlayerProxyRMI] view is null!!!");
            }
            System.out.println("PlayerProxyRMI connected");
            this.games = serverController.getJoinableInfo(); //updating joinableInfo
            //it is started the ping pong logic
            connectionChecker.scheduleAtFixedRate(new ConnectionCheckRoutine(), 1, 3, TimeUnit.SECONDS);
            //for an object to be passed through RMI, it must implement the Serializable interface
            //calling the methods directly on the client-view
            view.onConnect(games);
            serverController.addNotInGameClients(this);
        }catch(RemoteException e){
            System.out.println("[ERROR][PlayerProxyRMI] Failed to connect to server " + e.getMessage());
            throw new RemoteException("[ERROR][PlayerProxyRMI] Failed to connect to server ", e);
        }
    }

    /**
     * Executes a game command if the player is in the IN_GAME state.
     * Commands are saved and then executed through the game controller.
     *
     * This method is called from the VirtualControllerRMI to executes commands on server
     *
     * @param gc The game command to execute
     * @throws RemoteException if there's an error during command execution
     */
    @Override
    public void executeCommand(GameCommand gc) throws RemoteException {
        if(state == State.IN_GAME){
            this.saveCommand(gc);
            this.gameController.executeCommand(gc, this);
        }
        else{
            System.out.println("[ERROR][PlayerProxyRMI] you cannot execute this command: " + gc +" because you are in preGame state");
        }
    }

    /**
     * Creates a new game based on the provided create game command.
     * Updates the server controller and sets the player state to IN_GAME.
     *
     * @param gc The create game command containing game creation parameters
     */
    public void createGame(GameCommandCreateGame gc){
        ServerController serverController = ServerController.getInstance();
        try {
            serverController.addClientName(gc.getSenderName());
            this.gameController = gc.execute(this);
            serverController.addController(gameController);
            serverController.setInGame(this);
            state = State.IN_GAME;
        }catch (Exception e){
            this.sendUpdate(new ClientCommandShowError("Create Game Error: ", e.getMessage()));
        }
    }

    /**
     * Joins an existing game based on the provided join game command.
     *
     * @param gc The join game command containing game joining parameters
     */
    @Override
    public void joinGame(GameCommandJoinGame gc){
        try {
            this.gameController = gc.execute(this);
        }catch (Exception e){
            e.printStackTrace();
            this.sendUpdate(new ClientCommandShowError("Join Game Error: ", e.getMessage()));
        }
    }

    /**
     * Loads a previously saved game based on the provided load game command.
     * Sets the player state to IN_GAME after successful loading.
     *
     * @param gc The load game command containing game loading parameters
     */
    public void loadGame(GameCommandLoadGame gc){
        try {
            this.gameController = gc.execute(this);
            ServerController.getInstance().setInGame(this);
            state = State.IN_GAME;
        }catch (Exception e){
            this.sendUpdate(new ClientCommandShowError("Load Game Error: ", e.getMessage()));
        }
    }

    /**
     * Serializes and saves a game command using Gson for game state persistence.
     * The serialized command is added to the game saver for later retrieval.
     *
     * @param gc The game command to serialize and save
     */
    public void saveCommand(GameCommand gc){
        Gson gson = new Gson();
        String command = gson.toJson(gc);
        this.gameController.getGameSaver().addGameCommand(command);
    }

    /**
     * Inner class responsible for maintaining connection health through ping-pong mechanism.
     * Runs periodically to send ping messages and check for pong responses.
     * Closes the connection if no pong response is received.
     */
    private class ConnectionCheckRoutine implements Runnable {

        /**
         * Executes the connection check routine.
         * Sends a "ping" message if the previous pong was received, otherwise closes the connection.
         */
        @Override
        public void run() {
            synchronized(this) {
                try {
                    if (pongReceived) {
                        pongReceived = false;
                        vitualView.receiveMessage("ping");
                    } else {
                        System.out.println("[INFO] PONG NOT RECEIVED, PLAYER DISCONNECTED");
                        close();
                    }
                } catch (RemoteException e) {
                    close();
                    System.err.println("[ERROR][PlayerProxyRMI] Lost Connection to client" + e.getMessage());
                }
            }
        }
    }
}