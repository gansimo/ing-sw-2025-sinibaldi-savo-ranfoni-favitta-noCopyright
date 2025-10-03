package org.example.gc03.Client.Views.TUI;

import org.example.gc03.Client.ClientModels.ClientModelTUI;
import org.example.gc03.Client.Views.TUI.Components.*;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITimerDecorator;
import org.example.gc03.Client.Views.TUI.Events.*;
import org.example.gc03.Client.Views.TUI.Scenes.*;
import org.example.gc03.Client.Views.View;
import org.example.gc03.Client.VirtualControllers.VirtualController;
import org.example.gc03.Model.Game;

import org.jline.keymap.BindingReader;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * The {@code ViewTUI} class implements the {@link View} interface for a Text User Interface (TUI)
 * using the JLine library. It manages the terminal interaction, rendering loop, input handling,
 * and scene transitions for the client application.
 * <p>
 * It acts as the central orchestrator for the TUI, initializing JLine components,
 * setting up event subscriptions from the {@link ClientModelTUI}, and managing
 * the active {@link TUIScene}.
 * </p>
 */
public class ViewTUI implements View {
    private VirtualController virtualController;
    private Terminal terminal;
    private TUIBuffer tuiBuffer;
    private BindingReader inputReader;
    private final ConcurrentLinkedQueue<String> inputBuffer; // Buffer for raw input strings
    private ClientModelTUI clientModel;
    private TUITimerDecorator hourglass; // A timer decorator instance, likely for game turns
    private LookAtBoardScene lookAtBoardScene; // Specific game scene for viewing the board
    private ShipBuildingScene shipBuildingScene; // Specific game scene for building ships
    private PlayCardScene playCardScene;         // Specific game scene for playing cards
    private LobbyScene lobbyScene;

    // Queue for UI updates that need to be run on the render thread
    private static final ConcurrentLinkedQueue<Runnable> runLaterQueue = new ConcurrentLinkedQueue<>();

    private TUIScene currentScene; // The currently active scene
    private Thread renderThread;   // Thread for rendering updates
    private Thread inputThread;    // Thread for reading terminal input
    private static String info = ""; // A static string for displaying general info/debug messages at the bottom of the screen

    /**
     * Constructs a new {@code ViewTUI}. Initializes the JLine terminal, sets up
     * the TUI buffer and input reader, subscribes to relevant client model events,
     * and sets the initial scene to {@link LoginScene}. It also creates instances
     * for game-specific scenes that will be used later.
     *
     * @param virtualController The virtual controller for handling user actions.
     * @param clientModel The client-side model providing game state and event dispatching.
     */
    public ViewTUI(VirtualController virtualController, ClientModelTUI clientModel) {
        this.virtualController = virtualController;
        this.clientModel = clientModel;
        this.inputBuffer = new ConcurrentLinkedQueue<>();
        try {
            // Initialize JLine terminal in raw mode for direct input control
            this.terminal = TerminalBuilder.builder().system(true).build();
            this.terminal.enterRawMode();
            // Initialize TUIBuffer with terminal's current dimensions
            this.tuiBuffer = new TUIBuffer(terminal.getWidth(), terminal.getHeight());
            // Initialize BindingReader for mapping raw input to logical commands
            this.inputReader = new BindingReader(terminal.reader());

            // Subscribe to client model events
            clientModel.getEventDispatcher().subscribe(JoinSuccessEvent.class, this::onJoinSuccess);
            clientModel.getEventDispatcher().subscribe(GameStartedEvent.class, this::onGameStarted);
            clientModel.getEventDispatcher().subscribe(ChangePhaseEvent.class, this::onChangeScene);
            clientModel.getEventDispatcher().subscribe(HourglassEvent.class, this::setHourglass);

            // Set the initial scene to LoginScene
            this.currentScene = new LoginScene(clientModel, terminal, virtualController, 0, 0, terminal.getWidth(), terminal.getHeight());

            clientModel.getEventDispatcher().subscribe(InfoEvent.class, e -> {
                currentScene.showMessage(e.title, e.message);
            });
            clientModel.getEventDispatcher().subscribe(ErrorEvent.class, e -> {
                currentScene.showError(e.title, e.message);
            });
            this.lobbyScene = new LobbyScene(clientModel, terminal, virtualController, 0, 0, terminal.getWidth(), terminal.getHeight());

            // Initialize input and render threads
            this.inputThread = new Thread(this::inputLoop);
            this.renderThread = new Thread(this::renderLoop);

            // Initialize hourglass timer decorator (not yet added to a scene)
            this.hourglass = new TUITimerDecorator(new TUIRect(0, 0, 100, 2, TUIBuffer.BG_BLACK, TUIBuffer.FG_WHITE, false), 4000, 0, 0,100, 2);
            this.hourglass.setTimeFormat(TUITimerDecorator.TimeFormat.MINUTES_SECONDS);
            this.hourglass.setIsFocusable(false); // Timer is not interactable by itself

            launchVIEW();

        }catch (IOException e){
            printInfo("[ERROR] while initializing terminal: " + e.getMessage());
            System.exit(1); // Exit if terminal cannot be initialized
        }
    }

    /**
     * Launches the TUI by starting the input and render threads.
     */
    @Override
    public void launchVIEW() {
        this.inputThread.start();
        this.renderThread.start();
    }

    /**
     * Handles the {@link HourglassEvent} to update or start the TUI's hourglass timer.
     *
     * @param event The {@link HourglassEvent} containing timer details.
     */
    private void setHourglass(HourglassEvent event) {
        if(!event.start){
            this.hourglass.setDuration(event.timeMillis);
        }
        else {
            this.hourglass.start();
        }
    }

    /**
     * The main input loop. It continuously reads input bindings from the terminal
     * using JLine's {@link BindingReader} and adds them to an internal input buffer.
     * This runs on a separate thread to avoid blocking the render loop.
     */
    private void inputLoop() {
        // This loop runs indefinitely, constantly reading input
        while(true) {
            // readBinding will block until a recognized key sequence is entered
            if(currentScene != null) {
                String input = inputReader.readBinding(currentScene.getKeyMap(), null, false);

                // If readBinding returns null, it might mean an unrecognized sequence or a special character.
                // getLastBinding retrieves the last *raw* sequence if readBinding returns null due to no match.
                // This ensures some form of input is captured.
                if (input == null) {
                    input = inputReader.getLastBinding();
                }
                inputBuffer.add(input); // Add the logical input string to the buffer
            }

        }
    }

    /**
     * Adds a {@link Runnable} to a queue to be executed on the render thread during the next frame.
     * This is a crucial mechanism for safely updating the UI from other threads (e.g., event listeners).
     *
     * @param r The {@link Runnable} to execute.
     */
    public static void runLater(Runnable r){
        runLaterQueue.add(r);
    }

    /**
     * The main rendering loop. It continuously clears the buffer, processes queued UI updates,
     * handles buffered input, renders the current scene, and flushes the buffer to the terminal.
     * It attempts to maintain a target framerate (e.g., 60 FPS).
     */
    private void renderLoop() {
        String read = ""; // Stores the last processed input for debugging display
        long frametime = 16; // Target frame time in milliseconds (approx. 60 FPS)

        // This loop runs indefinitely, managing rendering
        while(true) {
            long startTime = System.currentTimeMillis();

            // Process all pending UI updates queued via runLater()
            while (!runLaterQueue.isEmpty()) {
                runLaterQueue.poll().run();
            }

            tuiBuffer.clear(); // Clear the entire TUI buffer for the new frame

            // Process one input from the buffer if available
            String input = inputBuffer.poll();
            if (currentScene != null) {
                if (input != null) {
                    read = input; // Store for debug display
                    currentScene.handleInput(input); // Delegate input to the current active scene
                }

                currentScene.render(tuiBuffer); // Render the current scene and all its elements to the buffer
            tuiBuffer.printString(40, terminal.getHeight() - 2, currentScene.getKeyMap().toString(), TUIBuffer.FG_BLACK, TUIBuffer.BG_BLACK);
            }

            // Debug/info display at the bottom of the terminal
            //tuiBuffer.printString(1, terminal.getHeight()-3, "READ", TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK);
            //tuiBuffer.printString(7, terminal.getHeight()-3, read, TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK);
            // This line printing currentScene.getKeyMap().toString() might be very verbose depending on the KeyMap implementation
            //tuiBuffer.printString(1, terminal.getHeight()-2, "INFO", TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK);
            //tuiBuffer.printString(7, terminal.getHeight()-2, info, TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK);

            tuiBuffer.render(terminal); // Render the buffer content to the actual terminal

            long delta = System.currentTimeMillis() - startTime;
            if(frametime > delta){
                try {
                    Thread.sleep(frametime-delta);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Render loop interrupted", e);
                }
            }
        }
    }

    /**
     * Sets a static info message to be displayed at the bottom of the terminal.
     * This is a utility for general debugging or status updates.
     *
     * @param _info The information string to display.
     */
    public static void printInfo(String _info){
        info = _info;
    }

    /**
     * Event handler for {@link JoinSuccessEvent}.
     * When a player successfully joins, it transitions the scene to {@link LobbyScene}.
     * It ensures proper re-subscription of global info/error handlers to the new scene.
     *
     * @param event The {@link JoinSuccessEvent}.
     */
    private void onJoinSuccess(JoinSuccessEvent event) {
        ViewTUI.runLater(() -> {
            clientModel.getEventDispatcher().unsubscribe(InfoEvent.class, e -> {
                currentScene.showMessage(e.title, e.message);
            });
            clientModel.getEventDispatcher().unsubscribe(ErrorEvent.class, e -> {
                currentScene.showError(e.title, e.message);
            });
            this.currentScene = lobbyScene;

            clientModel.getEventDispatcher().subscribe(InfoEvent.class, e -> {
                currentScene.showMessage(e.title, e.message);
            });
            clientModel.getEventDispatcher().subscribe(ErrorEvent.class, e -> {
                currentScene.showError(e.title, e.message);
            });
        });
    }

    /**
     * Event handler for {@link GameStartedEvent}.
     * When a game begins, it initializes the specific game scenes (ShipBuilding, LookAtBoard, PlayCard)
     * and sets the initial game scene to {@link ShipBuildingScene}.
     *
     * @param event The {@link GameStartedEvent}.
     */
    private void onGameStarted(GameStartedEvent event){
        printInfo("[game started]");
        ViewTUI.runLater(() -> {
            // Initialize game-specific scenes
            this.shipBuildingScene = new ShipBuildingScene(clientModel, terminal, virtualController, 0, 0,terminal.getWidth(), terminal.getHeight(), hourglass);
            this.lookAtBoardScene = new LookAtBoardScene(clientModel, terminal, virtualController, 0, 0,terminal.getWidth(), terminal.getHeight());
            this.playCardScene = new PlayCardScene(0, 0, terminal.getWidth(), terminal.getHeight(), shipBuildingScene.getShipScenes(), lookAtBoardScene.getBoardScene(), clientModel, virtualController);
            this.currentScene = shipBuildingScene; // Set the initial game scene
        });
    }

    /**
     * Event handler for {@link ChangePhaseEvent}.
     * It transitions the {@code currentScene} based on the received game phase.
     * It also handles re-subscribing global info/error handlers to the new active scene.
     *
     * @param event The {@link ChangePhaseEvent} indicating the new game phase.
     */
    private void onChangeScene(ChangePhaseEvent event){
        ViewTUI.runLater(() -> {
            // Unsubscribe existing global message handlers (again, potential lambda instance issue)
            clientModel.getEventDispatcher().unsubscribe(InfoEvent.class, e -> {
                currentScene.showMessage(e.title, e.message);
            });
            clientModel.getEventDispatcher().unsubscribe(ErrorEvent.class, e -> {
                currentScene.showError(e.title, e.message);
            });
            // Change current scene based on phase
            if(event.phase.equals("CARD")){
                this.currentScene = playCardScene;
                lookAtBoardScene.getBoardScene().resizeBoardScene(terminal.getWidth()/2, terminal.getHeight()/2);
            }
            if(event.phase.equals("BOARD")){
                this.currentScene = lookAtBoardScene;
            }
            if(event.phase.equals("SHIP")){
                this.currentScene = shipBuildingScene;
            }

            // Re-subscribe global message handlers to the new currentScene
            clientModel.getEventDispatcher().subscribe(InfoEvent.class, e -> {
                currentScene.showMessage(e.title, e.message);
            });
            clientModel.getEventDispatcher().subscribe(ErrorEvent.class, e -> {
                currentScene.showError(e.title, e.message);
            });
        });
    }

    /**
     * Displays a message using the static info display area.
     *
     * @param message The message to display.
     */
    public void showMessage(String message){
        printInfo(message);
    }

    /**
     * Sets the virtual controller.
     *
     *
     * @param virtualController The virtual controller to set.
     */
    @Override
    public void setVirtualController(VirtualController virtualController) {
        this.virtualController = virtualController;
    }

    /**
     * Signals that a player has disconnected, displaying an error message on the current scene.
     *
     * @param virtualController The virtual controller associated with the disconnected player.
     */
    @Override
    public void signalPlayerDisconnected(VirtualController virtualController) {
        currentScene.showError("Error", "player disconnected");
    }

    /**
     * Notifies that the server is unreachable, displaying an error message on the current scene.
     */
    @Override
    public void notifyServerUnreachable() {
        currentScene.showError("Error", "Server unreachable");
    }
}