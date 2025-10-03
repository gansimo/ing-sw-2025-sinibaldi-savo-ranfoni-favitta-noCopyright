package org.example.gc03.Client.VirtualControllers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.gc03.Client.ClientCommands.ClientCommand;
import org.example.gc03.Client.Views.View;
import org.example.gc03.Controller.GameCommands.GameCommand;
import org.example.gc03.Controller.GameCommands.GameCommandCreateGame;
import org.example.gc03.Controller.GameCommands.GameCommandJoinGame;
import org.example.gc03.Controller.GameCommands.GameCommandLoadGame;

import java.io.*;
import java.net.Socket;

/**
 * Implementation of the VirtualController using TCP sockets.
 * <p>
 * Handles client-side communication with the server over a TCP connection:
 * sending JSON-encoded commands and receiving updates as JSON messages.
 */
public class VirtualControllerTCP extends VirtualController {

    /** TCP socket connection to the server. */
    private Socket socket;

    /** Output stream to send data to the server. */
    private PrintWriter out;

    /** Input stream to read data from the server. */
    private BufferedReader in;

    /** Gson instance for JSON serialization and deserialization. */
    private final Gson gson;

    /** Used internally for testing connection (optional). */
    private boolean pongReceived = false;

    /**
     * Constructs a TCP-based virtual controller, establishing a connection to the server.
     *
     * @param serverIP   IP address of the server
     * @param serverPort Port number of the server
     * @param viewType   Type of client view ("GUI", "TUI", etc.)
     * @throws IOException if connection fails
     */
    public VirtualControllerTCP(String serverIP, int serverPort, String viewType) throws IOException {
        super(serverIP, serverPort, viewType);

        try {
            this.socket = new Socket(serverIP, serverPort);
        } catch (IOException e) {
            view.showMessage("[ERROR][SocketVirtualController] Could not connect to server (constructor)");
            notifyServerUnreachable();
            throw new IOException("Socket connection to server failed");
        }

        try {
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(socket.getOutputStream(), true);
            view.showMessage("[INFO][VirtualControllerTCP] Input/output stream initialized successfully");
        } catch (IOException e) {
            view.showMessage("[ERROR][VirtualControllerTCP] Could not initialize I/O streams");
            notifyServerUnreachable();
        }

        this.gson = new Gson();

        // Start thread to listen for server messages
        new Thread(this::readFromServer).start();
        view.showMessage("[INFO][SocketVirtualController] Socket connection to server established");
    }

    /**
     * Sends a raw message to the server.
     *
     * @param msg the message to send
     */
    @Override
    public void sendMessage(String msg) {
        synchronized (out) {
            out.println(msg);
            out.flush();
        }
    }

    /**
     * Serializes and sends a generic GameCommand.
     *
     * @param gc the game command
     */
    @Override
    public void executeCommand(GameCommand gc) {
        sendMessage(gson.toJson(gc));
    }

    /**
     * Serializes and sends a create game command.
     *
     * @param c the create game command
     */
    public void executeCommand(GameCommandCreateGame c) {
        sendMessage(gson.toJson(c));
    }

    /**
     * Serializes and sends a join game command.
     *
     * @param c the join game command
     */
    public void executeCommand(GameCommandJoinGame c) {
        sendMessage(gson.toJson(c));
    }

    /**
     * Serializes and sends a load game command.
     *
     * @param c the load game command
     */
    public void executeCommand(GameCommandLoadGame c) {
        sendMessage(gson.toJson(c));
    }

    /**
     * Continuously listens for messages from the server and dispatches them appropriately.
     */
    public void readFromServer() {
        if (in == null) {
            view.showMessage("[ERROR][SocketServerReader] BufferedReader not initialized");
            notifyServerUnreachable();
            return;
        }

        view.showMessage("[INFO][SocketServerReader] Starting to read from server");

        String msg;
        try {
            while ((msg = in.readLine()) != null) {
                handleServerInput(msg);
            }
        } catch (IOException e) {
            view.showMessage("[ERROR][SocketServerReader] Error reading from server: " + e.getMessage());
        } catch (Exception e) {
            view.showMessage("[ERROR][SocketServerReader] Unexpected error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            view.showMessage("[INFO][SocketServerReader] Connection ended, notifying controller");
            notifyServerUnreachable();
        }
    }

    /**
     * Handles a message received from the server. If is a ClientCommand is deserialized (as the GameCommand in the server)
     * and puts it in the queue
     *
     * @param msg the message as a JSON string
     */
    private void handleServerInput(String msg) {
        if (msg == null) {
            view.showMessage("[WARN][SocketServerReader] Received null message");
            return;
        }

        switch (msg) {
            case "ping":
                sendMessage("pong");
                return;
            case "pong":
                synchronized (this) {
                    pongReceived = true;
                }
                return;
            default:
                view.showMessage("[INFO][Command received] " + msg);
                try {
                    JsonObject json = JsonParser.parseString(msg).getAsJsonObject();
                    String className = json.get("className").getAsString();
                    Class<?> commandClass = Class.forName(className);
                    ClientCommand command = (ClientCommand) gson.fromJson(json, commandClass);
                    receiveUpdate(command);
                } catch (Exception e) {
                    view.showMessage("[ERROR][SocketServerReader] Failed to deserialize command: " + msg);
                }
        }
    }
}
