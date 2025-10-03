package org.example.gc03.Controller.VirtualView;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.gc03.Client.ClientCommands.ClientCommand;
import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateAvailableGames;
import org.example.gc03.Controller.GameCommands.GameCommand;
import org.example.gc03.Controller.GameCommands.GameCommandCreateGame;
import org.example.gc03.Controller.GameCommands.GameCommandJoinGame;
import org.example.gc03.Controller.GameCommands.GameCommandLoadGame;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.ServerController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * TCP implementation of PlayerProxy that handles communication with clients over socket connections.
 * Implements the Runnable interface to process incoming messages in a separate thread.
 * Manages the connection lifecycle, message processing, and heartbeat monitoring.
 */
public class PlayerProxyTCP extends PlayerProxy implements Runnable{
    /** TCP socket connection to the client */
    private Socket socket;

    /** Buffered reader for receiving messages from the client */
    private BufferedReader in;

    /** Print writer for sending messages to the client */
    private PrintWriter out;

    /** Gson instance for JSON serialization and deserialization */
    private Gson gson;

    /** Flag indicating whether a pong response has been received from the client */
    private boolean pongReceived;

    /**
     * Constructs a new PlayerProxyTCP for the given socket connection.
     * Initializes I/O streams, starts the connection checker, and sends initial game updates.
     *
     * @param socket the TCP socket connection to the client
     * @param games the set of available games to send to the client
     * @throws IOException if there's an error setting up the I/O streams
     */
    public PlayerProxyTCP(Socket socket, Set<String> games) throws IOException {
        super(games);
        this.socket = socket;
        this.gson = new Gson();
        this.out = new PrintWriter(socket.getOutputStream());
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        connectionChecker.scheduleAtFixedRate(new ConnectionCheckRoutine(), 1, 3, TimeUnit.SECONDS);
        this.pongReceived = true;
        this.sendUpdate(new ClientCommandUpdateAvailableGames(games));
        System.out.println("[INFO][PlayerProxyTCP] Player Proxy TCP connected, sent the update of the available games");
    }

    /**
     * Main message processing loop that runs in a separate thread.
     * Continuously reads messages from the client and processes them based on the current state.
     * Handles different types of game commands and maintains connection health.
     *
     * <p> it handles also the deserialization of GameCommands sends from client </p>
     */
    @Override
    public void run(){
        ServerController serverController = ServerController.getInstance();
        Gson gson = new Gson();
        String msg;
        try{
            while((msg = in.readLine()) != null){
                try {
                    if (msg.equals("pong")) {
                        synchronized (this) {
                            pongReceived = true;
                        }
                    } else {
                        String finalMsg = msg;
                        JsonObject json = JsonParser.parseString(finalMsg).getAsJsonObject();
                        String className = json.get("className").getAsString();
                        if (state == State.PRE_GAME) {
                            //understanding the type of action the player wants to do
                            if (className.contains("GameCommandCreateGame")) {
                                GameCommandCreateGame gc = gson.fromJson(finalMsg, GameCommandCreateGame.class);
                                try{
                                    serverController.addClientName(gc.getSenderName()); //first check of the name
                                    this.gameController = gc.execute(this);
                                    serverController.addController(gameController);
                                    serverController.setInGame(this);
                                    state = State.IN_GAME; //the state of the PlayerProxy changes
                                }catch(InvalidArgumentException e){
                                    this.sendMessage(e.getMessage());
                                    System.out.println(e.getMessage());
                                    this.sendUpdate(new ClientCommandShowError("Create Game Error", e.getMessage()));
                                }
                            } else if (className.contains("GameCommandJoinGame")) {
                                GameCommandJoinGame gc = gson.fromJson(finalMsg, GameCommandJoinGame.class);
                                //it is set the gameController of the playerProxy
                                try {
                                    this.gameController = gc.execute(this);
                                }catch (Exception e){
                                    this.sendUpdate(new ClientCommandShowError("Join Game Error", e.getMessage()));
                                }

                            } else if (className.contains("GameCommandLoadGame")) {
                                System.out.println("[INFO][PlayerProxyTCP] Player Proxy TCP load game");
                                try {
                                    System.out.println("[INFO][PlayerProxyTCP] load game " + className);
                                    GameCommandLoadGame gc = gson.fromJson(finalMsg, GameCommandLoadGame.class);
                                    System.out.println("[INFO][playerProxy TCP] Load Game deserialized " + gc.toString());
                                    this.gameController = gc.execute(this);
                                    serverController.setInGame(this);
                                    state = State.IN_GAME; //the state of the PlayerProxy changes
                                }catch (ResourceNotFoundException e){
                                    this.sendUpdate(new ClientCommandShowError("Load Game Error", e.getMessage()));
                                }
                            }

                        } else if (state == State.IN_GAME) {
                            this.gameController.getGameSaver().addGameCommand(finalMsg);
                            try {
                                /*
                                 * in Java Class<?> indicates that the class object is of an unknown type
                                 * the Class.forName(String className) method takes the fully qualified class name
                                 * (e.g. org.example.gc03.GameCommands.GameCommandAddTile), locates, loads and links the class
                                 * then returns the Class object representing that class if successful
                                 *
                                 * so it is dinamically get the class object for the specific command type.
                                 * casting to GameCommand is not a problem, the only limit is that we might have
                                 * limited "visibility" to the object's methods, we can see only those methods declared
                                 * in the GameCommand interface, but it is not a problem because we only have to call execute
                                 *
                                 * */
                                Class<?> commandClass = Class.forName(className);
                                GameCommand command = (GameCommand) gson.fromJson(json, commandClass);
                                gameController.executeCommand(command, this); //the controller will execute the command on the right VirtualView
                            } catch (ClassNotFoundException e) {
                                System.out.println("Class not found: " + className);
                            }
                        }
                        //});
                    }
                }catch (Exception e) {
                    System.out.println("messaggio: "+ msg);
                    sendMessage("[ERROR] bad command");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            this.close();
        }

    }

    /**
     * Sends a message to the connected client over the TCP socket.
     * Thread-safe implementation using synchronized block on the output stream.
     *
     * @param msg the message to send to the client
     */
    public void sendMessage(String msg) {
        synchronized(out){
            out.println(msg);
            out.flush();
        }
    }

    /**
     * Inner class that implements the connection health check routine.
     * Sends ping messages and monitors for pong responses to detect disconnections.
     */
    private class ConnectionCheckRoutine implements Runnable {
        /**
         * Executes the connection check by sending ping and monitoring pong responses.
         * Closes the connection if no pong is received within the timeout period.
         */
        public void run() {
            synchronized(this) {
                if (pongReceived) {
                    pongReceived = false;
                    sendMessage("ping");
                    //System.out.println("[INFO] SENDING PING");
                } else {
                    System.out.println("[INFO] PONG NOT RECEIVED, PLAYER DISCONNECTED");
                    close();
                }
            }
        }
    }

    /**
     * Closes the TCP connection and performs cleanup.
     * Calls the parent close method and closes the socket connection.
     */
    public void close(){
        super.close();
        try{
            socket.close();
        }catch (IOException e){}
    }

    /**
     * Sends a client command update to the connected client.
     * Serializes the command to JSON and sends it as a message.
     *
     * The ClientCommand is deserialized in the VirtualControllerTCP
     *
     * @param c the client command to send as an update
     */
    public void sendUpdate(ClientCommand c){
        //in TCP the command is serialized and sent directly to the client
        String command = gson.toJson(c);
        this.sendMessage(command);
    }
}