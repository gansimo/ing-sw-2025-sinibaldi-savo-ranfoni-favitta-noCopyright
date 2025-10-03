package org.example.gc03;

import org.example.gc03.Client.ClientCommands.ClientCommandUpdateAvailableGames;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateLobby;
import org.example.gc03.Controller.GameController;
import org.example.gc03.Controller.VirtualView.*;
import org.example.gc03.Exceptions.InvalidArgumentException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.file.*;
import java.rmi.AlreadyBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Singleton class that manages the main server functionality for the game application.
 * Handles both TCP and RMI connections, manages game controllers, and coordinates
 * player connections and game sessions.
 */
public class ServerController {
    /** Singleton instance of the ServerController */
    private static ServerController instance;

    /** Server socket for accepting TCP connections */
    private ServerSocket serverSocket;

    /** TCP port number for socket connections */
    private int tcp_port = 40000;

    /** RMI port number for remote method invocation */
    private int rmi_port = 50000;

    /** Path to save game */
    private String savePath;

    /** List of player proxies not currently in a game session */
    private List<PlayerProxy> notInGameClients;

    /** Map of game UUIDs to their corresponding game controllers */
    private Map<UUID, GameController> controllers;

    /** Factory for creating RMI player proxy instances */
    private PlayerProxyRMIFactory proxyFactory;

    /** Set of unique client names currently connected */
    private Set<String> namesOfClients;

    /** Set of joinable game information strings */
    private Set<String> joinableGames;

    /**
     * Private constructor for singleton pattern.
     * Initializes all collections and starts the TCP server socket.
     */
    private ServerController(){
        namesOfClients = new HashSet<>();
        controllers = new HashMap<>();
        notInGameClients = new ArrayList<>();
        joinableGames = new HashSet<>();
        try {
            serverSocket = new ServerSocket( tcp_port );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.savePath = "src/main/java/org/example/gc03/Model/Save/savedGames/";
        System.out.println("Server started");
        addLoadableNamesOfClients();
    }

    /**
     * Configures the server controller to other ports
     * @param tcp_port tcp_port chosen
     * @param rmi_port rmi_port chosen
     * @param savePath path where to save the games to be reloaded
     */
    public void configure(int tcp_port, int rmi_port, String savePath){
        if(tcp_port != this.tcp_port) {
            this.tcp_port = tcp_port;
            try {
                serverSocket = new ServerSocket( tcp_port );
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        this.rmi_port = rmi_port;
        this.savePath = savePath + "/";

        ensureDirectoryExists(savePath);

        System.out.println("Server configured");

    }

    /**
     * It creates a directory for saves if it doesn't exist
     * @param directoryPathString
     */
    private void ensureDirectoryExists(String directoryPathString) {
        Path directoryPath = Paths.get(directoryPathString);
        if (Files.exists(directoryPath)) {
            if (Files.isDirectory(directoryPath)) {
                System.out.println("Directory for saves already exists: " + directoryPath);
            } else {
                System.err.println("A file exists with the same name as the target directory: " + directoryPath);
            }
        } else {
            try {
                Files.createDirectories(directoryPath);
                System.out.println("Directory for saves created successfully: " + directoryPath);
            } catch (IOException e) {
                System.err.println("Failed to create saves directory: " + directoryPath + " - " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Retrieves a game controller by its UUID.
     *
     * @param uuid the unique identifier of the game
     * @return the GameController associated with the UUID
     * @throws InvalidArgumentException if the UUID is not found
     */
    public GameController getGameController(UUID uuid) throws InvalidArgumentException {
        if(!controllers.containsKey(uuid)){ throw new InvalidArgumentException("Invalid game ID");
        }
        return controllers.get(uuid);
    }

    /**
     * Returns the singleton instance of ServerController.
     * Creates the instance if it doesn't exist.
     *
     * @return the singleton ServerController instance
     */
    public static ServerController getInstance(){
        if (instance == null){
            instance = new ServerController();
        }
        return instance;
    }

    /**
     *Method to get the saved path chosen
     *
     * @return the path where to store saves
     */
    public String getSavePath() {
        return savePath;
    }
    /**
     * Adds a new client name to the set of connected clients checking the
     * new username is not already contained in the names of the client connected
     *
     * @param name the client name to add
     * @throws InvalidArgumentException if the name is already taken
     */
    public void addClientName(String name) throws InvalidArgumentException {
        if(!namesOfClients.contains(name)){
            namesOfClients.add(name);
        }
        else{
            System.out.println("Client name already exists");
            throw new InvalidArgumentException("This username has already been chosen by another player");
        }
    }

    /**
     * method called ONLY in the GameComamndJoinGame, because the name of the client
     * has to be unique only for game which are new not the loadable ones
     *
     * <p><strong>NOTE:</strong> in reality this method it is not used because
     * we want unique names on server </p>
     *
     * @param gc GameController of the game whose name belongs
     * @param name the client name to add
     * @throws InvalidArgumentException if the name is already taken
     */
    public void addClientName(String name, GameController gc) throws InvalidArgumentException {
        if(!gc.getIsLoadable()){
            addClientName(name);
        }
        //the game has been loaded, so the client name has not to be unique
    }



    /**
     * Removes a client name from the set of connected clients.
     *
     * @param name the client name to remove
     */
    public void removeClientName(String name){

        namesOfClients.remove(name);
    }

    /**
     * Replaces an existing game controller with a new one for the given UUID.
     *
     * @param uuid the UUID of the game controller to replace
     * @param gameController the new game controller
     * @throws InvalidArgumentException if UUID or gameController is null, or UUID not found
     */
    public void substituteGameController(UUID uuid, GameController gameController) throws InvalidArgumentException {
        if (uuid == null || gameController == null) {
            throw new InvalidArgumentException("UUID o GameController non possono essere null");
        }
        if (!controllers.containsKey(uuid)) {
            throw new InvalidArgumentException("Nessun GameController associato all'UUID fornito");
        }
        try {
            controllers.put(uuid, gameController); //substituting the gameController
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * Adds a new game controller and notifies all clients about updated available games.
     *
     * @param controller the game controller to add
     */
    public void addController(GameController controller){
        try {
            controllers.put(controller.getUuid(), controller);
        }catch (Exception e){
            e.printStackTrace();
        }

        for(PlayerProxy p : notInGameClients){
            /* it sends the entire keyset in order to ensure that the case of started games is well handled
             *  removing them from the client model
             * */
            Set<String> joinableGamesInfo = controllers.entrySet().stream()
                    .filter(z -> !z.getValue().isStarted())
                    .map(entry -> entry.getValue().getInformation())
                    .collect(Collectors.toSet());
            this.joinableGames = joinableGamesInfo;
            p.sendUpdate(new ClientCommandUpdateAvailableGames(joinableGamesInfo));
        }
        //System.out.println("Adding controller: " + controllers.size());
    }

    /**
     * Resends game information to all clients not currently in a game.
     * Updates the list of joinable games and notifies all waiting clients.
     *
     * method used when a new client joins the game so that everyone can see the update
     * of that game
     */
    public void resendInfo(){
        for(PlayerProxy p : notInGameClients){
            /* it sends the entire keyset in order to ensure that the case of started games is well handled
             *  removing them from the client model
             * */
            Set<String> joinableGamesInfo = controllers.entrySet().stream()
                    .filter(z -> !z.getValue().isStarted())
                    .map(entry -> entry.getValue().getInformation())
                    .collect(Collectors.toSet());
            this.joinableGames = joinableGamesInfo;
            p.sendUpdate(new ClientCommandUpdateAvailableGames(joinableGamesInfo));
        }
    }

    /**
     * Removes a game controller from the active controllers map.
     *
     * @param uuid the UUID of the controller to remove
     */
    public void removeController(UUID uuid){
        controllers.remove(uuid);
    }

    /**
     * Starts both TCP and RMI listeners for client connections.
     * TCP runs in a separate thread while RMI runs on the main thread.
     *
     * @throws IOException if there's an error starting the listeners
     */
    public void listen() throws IOException {
        //listen permits to connect in different ways
        new Thread(this::startTCP).start();
        startRMI();
    }

    /**
     * Gets information about all joinable games (games that haven't started yet).
     *
     * @return set of strings containing joinable game information in json format
     */
    public Set<String> getJoinableInfo(){
        Set<String> joinableGamesInfo = controllers.entrySet().stream()
                .filter(z -> !z.getValue().isStarted())
                .map(entry -> entry.getValue().getInformation())
                .collect(Collectors.toSet());

        return joinableGamesInfo;
    }

    /**
     * Starts the TCP server and listens for incoming socket connections.
     * Creates a new PlayerProxyTCP for each connection and runs it in a separate thread.
     */
    private void startTCP(){
        System.out.println("[INFO][TCP] Listening on port " + tcp_port);

        while(true) {

            Socket clientSocket = null;
            try {
                //it receives a TCP connection, it is created the playerProxyTCP
                clientSocket = serverSocket.accept();
                System.out.println("[INFO][TCP] DemoClient connected");
                joinableGames = getJoinableInfo();
                PlayerProxyTCP playerProxyTCP = new PlayerProxyTCP(clientSocket, joinableGames);
                System.out.println(getJoinableInfo());
                notInGameClients.add(playerProxyTCP);
                Thread thread = new Thread(playerProxyTCP);
                thread.start();

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Starts the RMI server and binds the PlayerProxyRMIFactory to the registry.
     * Creates or uses existing RMI registry on the specified port.
     *
     * Then the PlayerProxyRMIFactory would create a new instance of PlayerProxyRMI
     *
     * @throws IOException if there's an error starting the RMI server
     */
    private void startRMI() throws IOException {
        Registry registry = null;
        try {
            try {
                registry = LocateRegistry.createRegistry(rmi_port);
                System.out.println("[INFO][RMI] Created a new RMI registry on port " + rmi_port);
            }catch (RemoteException e){
                //if creation fails, we try to get the existing one
                registry = LocateRegistry.getRegistry(rmi_port);
                System.out.println("[INFO][RMI] Using existing RMI registry on port " + rmi_port);
            }
            joinableGames = getJoinableInfo();
            System.out.println("[DEBUG][ServerController] Creating a playerProxyRMI with joinableGames: " + joinableGames);
            this.proxyFactory = new PlayerProxyRMIFactory(joinableGames, rmi_port);
            /*
             * A good practice is to use a different RMI port for RMI registry and exporting the remote object
             * */
            PlayerProxyRMIFactoryRemote expPPF = (PlayerProxyRMIFactoryRemote) UnicastRemoteObject.exportObject(this.proxyFactory, rmi_port);
            registry.bind("PlayerProxyRMIFactory", expPPF);
            System.out.println("[INFO][RMI] Server bound and ready on port: " + rmi_port);
        } catch (RemoteException | AlreadyBoundException e) {
            System.out.println("[ERROR] Failed to start RMI server ");
            e.printStackTrace();
        }
    }

    /**
     * Moves a player proxy from the waiting list to in-game status.
     *
     * @param playerProxy the player proxy to move to in-game status
     */
    public void setInGame(PlayerProxy playerProxy){
        notInGameClients.remove(playerProxy);
    }

    /**
     * Adds a player proxy to the list of clients not currently in a game.
     *
     * @param playerProxy the player proxy to add to the waiting list
     */
    public void addNotInGameClients(PlayerProxy playerProxy){
        notInGameClients.add(playerProxy);
    }

    /**
     * Scans all files in the saved games directory and extracts player names from JSON save files.
     *
     * <p>This method reads all files in the configured save directory, parses them as JSON,
     * and extracts player names from the "players" array. All discovered names are added
     * to the {@code namesOfClients} set, automatically avoiding duplicates.</p>
     *
     * <p>The method expects JSON files with the following structure:</p>
     * <pre>
     * {
     *   "players": [
     *     {
     *       "name": "player1",
     *       "color": "YELLOW"
     *     },
     *     {
     *       "name": "player2",
     *       "color": "BLUE"
     *     }
     *   ]
     * }
     * </pre>
     *
     * <p> This method has been implemented to be sure that names on Server are unique, also for
     * loadable-game's players</p>>
     *
     * @throws SecurityException if the application doesn't have permission to read the directory
     * @since 1.0
     */
    private void addLoadableNamesOfClients() {
        String savePath = "src/main/java/org/example/gc03/Model/Save/savedGames/";
        Path saveDir = Paths.get(savePath);

        if (!Files.exists(saveDir) || !Files.isDirectory(saveDir)) {
            System.err.println("Save directory does not exist: " + savePath);
            return;
        }

        // Regex pattern to match "name": "player_name" in the json of the saved commands
        Pattern namePattern = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");

        try {
            Files.list(saveDir)
                    .filter(Files::isRegularFile)
                    .forEach(filePath -> {
                        try {
                            String content = Files.readString(filePath);

                            // Find all name matches in the file
                            Matcher matcher = namePattern.matcher(content);
                            while (matcher.find()) {
                                String playerName = matcher.group(1);
                                if (!playerName.trim().isEmpty()) {
                                    namesOfClients.add(playerName);
                                }
                            }

                        } catch (IOException e) {
                            System.err.println("Error reading file: " + filePath + " - " + e.getMessage());
                        }
                    });

        } catch (IOException e) {
            System.err.println("Error listing files in directory: " + e.getMessage());
        }
        System.out.println("number of names added: " + namesOfClients.size());
    }

}