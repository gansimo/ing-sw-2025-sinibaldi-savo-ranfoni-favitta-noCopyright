package org.example.gc03.Client.Views.TUI.Scenes;

import org.example.gc03.Client.ClientModelHelpers.ClientAvailableGame;
import org.example.gc03.Client.ClientModels.ClientModelTUI;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUIFormDecorator;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITextDecorator;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITitleDecorator;
import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.example.gc03.Client.Views.TUI.Components.TUIRect;
import org.example.gc03.Client.Views.TUI.Components.TUIScene;
import org.example.gc03.Client.Views.TUI.Events.AvailableGamesUpdatedEvent;
import org.example.gc03.Client.VirtualControllers.VirtualController;
import org.example.gc03.Controller.GameCommands.GameCommandCreateGame;
import org.example.gc03.Controller.GameCommands.GameCommandJoinGame;
import org.example.gc03.Controller.GameCommands.GameCommandLoadGame;
import org.example.gc03.Model.Color;
import org.jline.terminal.Terminal;


import java.rmi.RemoteException;
import java.util.*;
import java.util.function.Consumer;


/**
 * The {@code LoginScene} represents the initial screen in the Text User Interface (TUI)
 * where users can choose to create a new game, join an existing game, or load a saved game.
 * It displays a title, interactive forms for game actions, and a list of currently available games.
 * <p>
 * This scene extends {@link TUIScene} and manages multiple {@link TUIFormDecorator} instances
 * for user input, and a {@link TUITextDecorator} for displaying available game information.
 * It subscribes to {@link AvailableGamesUpdatedEvent} to keep the list of games current.
 * </p>
 */
public class LoginScene extends TUIScene {
    private TUITextDecorator title;
    private ClientModelTUI clientModel;
    private Consumer<AvailableGamesUpdatedEvent> availableGamesHandler; // Event handler for available games updates
    private VirtualController virtualController;
    private Map<String, UUID> gameIDs; // Map of simplified game IDs (e.g., "GAME-1") to actual UUIDs

    private TUITextDecorator availableGames; // Decorator for displaying the list of available games

    private Terminal terminal; // Reference to the JLine terminal

    private TUITextDecorator helpDialog; // Dialog for displaying in-game commands
    private TUIElement helpIndicator; // Small indicator for accessing help
    private String helpText; // Content of the help dialog

    /**
     * Constructs a new {@code LoginScene}.
     * It initializes the scene's layout, creates forms for game creation, joining, and loading,
     * and sets up event listeners to update the available games display.
     *
     * @param clientModel The client-side model providing game state and event dispatching.
     * @param terminal The JLine {@link Terminal} instance for display information.
     * @param vc The {@link VirtualController} for sending commands to the server.
     * @param x The x-coordinate of the scene's top-left corner.
     * @param y The y-coordinate of the scene's top-left corner.
     * @param width The width of the scene.
     * @param height The height of the scene.
     */
    public LoginScene(ClientModelTUI clientModel, Terminal terminal, VirtualController vc, int x, int y, int width, int height) {
        super(x, y, width, height);
        this.clientModel = clientModel;
        this.virtualController = vc;
        this.terminal = terminal;

        setHelpText();        // Define the content of the help dialog
        initHelpIndicator();  // Initialize the "Help" button/indicator
        initHelpDialog();     // Initialize the actual help dialog

        // Define the event handler for available games updates
        this.availableGamesHandler = event -> {
            updateAvailableGames(event.availableGames);
        };
        // Subscribe to the event dispatcher
        this.clientModel.getEventDispatcher().subscribe(AvailableGamesUpdatedEvent.class, availableGamesHandler);

        this.gameIDs = new HashMap<>(); // Initialize map for game IDs

        // Define the large ASCII art title
        int titleHorizontalLength = "  ██████╗  █████╗ ██╗      █████╗ ██╗  ██╗██╗   ██╗     ████████╗██████╗ ██╗   ██╗ ██████╗██╗  ██╗███████╗██████╗ ".length();
        String titleString = "   ██████╗  █████╗ ██╗      █████╗ ██╗  ██╗██╗   ██╗    ████████╗██████╗ ██╗   ██╗ ██████╗██╗  ██╗███████╗██████╗ " +
                "  ██╔════╝ ██╔══██╗██║     ██╔══██╗╚██╗██╔╝╚██╗ ██╔╝    ╚══██╔══╝██╔══██╗██║   ██║██╔════╝██║ ██╔╝██╔════╝██╔══██╗" +
                "  ██║  ███╗███████║██║     ███████║ ╚███╔╝  ╚████╔╝        ██║   ██████╔╝██║   ██║██║     █████╔╝ █████╗  ██████╔╝" +
                "  ██║   ██║██╔══██║██║     ██╔══██║ ██╔██╗   ╚██╔╝         ██║   ██╔══██╗██║   ██║██║     ██╔═██╗ ██╔══╝  ██╔══██╗" +
                "  ╚██████╔╝██║  ██║███████╗██║  ██║██╔╝ ██╗   ██║          ██║   ██║  ██║╚██████╔╝╚██████╗██║  ██╗███████╗██║  ██║" +
                "   ╚═════╝ ╚═╝  ╚═╝╚══════╝╚═╝  ╚═╝╚═╝  ╚═╝   ╚═╝          ╚═╝   ╚═╝  ╚═╝ ╚═════╝  ╚═════╝╚═╝  ╚═╝╚══════╝╚═╝  ╚═╝";
        // Create a rectangle to contain the title
        TUIRect titleContainer = new TUIRect(terminal.getWidth() / 2 - titleHorizontalLength / 2, 4, titleHorizontalLength, 6, TUIBuffer.BG_BLACK, TUIBuffer.BG_BLACK, false);
        this.title = new TUITextDecorator(titleContainer, titleString, 0, 0, TUIBuffer.FG_CYAN, TUIBuffer.BG_BLACK);
        this.title.setIsFocusable(false); // Title is not interactive
        this.addElement(this.title); // Add title to the scene

        // Create containers for the three main action forms
        // Positioned relative to terminal width/height
        TUIElement CreateGame = new TUITitleDecorator(new TUIRect(terminal.getWidth() / 4 - 20, terminal.getHeight() / 2 - terminal.getHeight() / 3 + 3, 50, 18, TUIBuffer.FG_RED, TUIBuffer.BG_BLACK, false), "Create Game", TUIBuffer.FG_GREEN);
        TUIElement JoinGame = new TUITitleDecorator(new TUIRect(2 * terminal.getWidth() / 4 - 20, terminal.getHeight() / 2 - terminal.getHeight() / 3 + 3, 50, 18, TUIBuffer.FG_RED, TUIBuffer.BG_BLACK, false), "Join Game", TUIBuffer.FG_GREEN);
        TUIElement LoadGame = new TUITitleDecorator(new TUIRect(3 * terminal.getWidth() / 4 - 20, terminal.getHeight() / 2 - terminal.getHeight() / 3 + 3, 50, 18, TUIBuffer.FG_RED, TUIBuffer.BG_BLACK, false), "Load Game", TUIBuffer.FG_GREEN);

        initAvailableGames(); // Initialize the available games display

        // Define form fields for "Create Game"
        List<TUIFormDecorator.FormField> createGameFormFields = new ArrayList<>();
        createGameFormFields.add(new TUIFormDecorator.FormField("username", "Username: ", 3, 3, "Username: ".length() + 1, 20));
        createGameFormFields.add(new TUIFormDecorator.FormField("color", "Color:    ", 3, 4, "Color:    ".length() + 1, 30));
        createGameFormFields.add(new TUIFormDecorator.FormField("level", "Level: ", 3, 5, "Level: ".length() + 1, 20));
        createGameFormFields.add(new TUIFormDecorator.FormField("numOfPlayers", "Number of Players: ", 3, 6, "Number of Players: ".length() + 1, 20));
        TUIElement createFormText = new TUITextDecorator(CreateGame, "Compile this form in order to start a new\ngame", 3, 8);

        TUIFormDecorator createForm = new TUIFormDecorator(createFormText, createGameFormFields);
        // Add instructional text to the form
        this.addElement(createForm); // Add the decorated form to the scene

        // Define form fields for "Join Game"
        List<TUIFormDecorator.FormField> joinGameFormFields = new ArrayList<>();
        joinGameFormFields.add(new TUIFormDecorator.FormField("username", "Username: ", 3, 3, "Username: ".length() + 1, 20));
        joinGameFormFields.add(new TUIFormDecorator.FormField("color", "Color:    ", 3, 4, "Color:    ".length() + 1, 30));
        joinGameFormFields.add(new TUIFormDecorator.FormField("gameid", "Game ID: ", 3, 5, "Game ID: ".length() + 1, 50)); // This ID will map to simplified display ID
        TUIFormDecorator joinForm = new TUIFormDecorator(JoinGame, joinGameFormFields);
        // Add instructional text to the form
        TUIElement joinFormText = new TUITextDecorator(joinForm, "Compile this form in order join an existing game", 3, 8);
        this.addElement(joinFormText); // Add the decorated form to the scene
        this.addElement(availableGames); // Add the available games display

        try {
            // Set callback for "Create Game" form submission
            createForm.setOnSubmitCallback((formData) -> {
                try {
                    // Parse input and create command
                    GameCommandCreateGame gc = new GameCommandCreateGame(
                            Integer.parseInt(formData.get("level")),
                            Integer.parseInt(formData.get("numOfPlayers")),
                            formData.get("username"),
                            Color.valueOf(formData.get("color").toUpperCase())
                    );
                    virtualController.executeCommand(gc); // Execute the command
                } catch (NumberFormatException e) {
                    showError("Input Error", "Invalid number format for Level or Number of Players.");
                } catch (IllegalArgumentException e) {
                    showError("Input Error", "Invalid color. Please use RED, GREEN, BLUE, or YELLOW.");
                }
            });

            // Set callback for "Join Game" form submission
            joinForm.setOnSubmitCallback((formData) -> {
                try {
                    // Retrieve the actual UUID from the simplified game ID entered by user
                    UUID gameUuid = gameIDs.get(formData.get("gameid"));
                    if (gameUuid == null) {
                        showError("Input Error", "Invalid Game ID. Please select from available games.");
                        return;
                    }
                    GameCommandJoinGame gc = new GameCommandJoinGame(
                            formData.get("username"),
                            Color.valueOf(formData.get("color").toUpperCase()),
                            gameUuid
                    );
                    virtualController.executeCommand(gc); // Execute the command
                } catch (IllegalArgumentException e) {
                    showError("Input Error", "Invalid color or UUID format.");
                }
            });

            // Immediately update the available games list on scene initialization
            updateAvailableGames(clientModel.getAvailableGames());

            // Define form fields for "Load Game"
            List<TUIFormDecorator.FormField> loadGameFormFields = new ArrayList<>();
            loadGameFormFields.add(new TUIFormDecorator.FormField("username", "Username: ", 3, 3, "Username: ".length() + 1, 20));
            loadGameFormFields.add(new TUIFormDecorator.FormField("uuid", "UUID: ", 3, 4, "UUID ".length() + 1, 40)); // Expecting the full UUID string
            TUIFormDecorator reloadForm = new TUIFormDecorator(LoadGame, loadGameFormFields);
            // Add instructional text to the form
            TUIElement reloadFormText = new TUITextDecorator(reloadForm, "Compile this form in order reload a saved\ngame", 3, 8);
            this.addElement(reloadFormText); // Add the decorated form to the scene

            // Set callback for "Load Game" form submission
            reloadForm.setOnSubmitCallback((formData) -> {
                try {
                    GameCommandLoadGame gc = new GameCommandLoadGame(formData.get("username"), UUID.fromString(formData.get("uuid")));
                    virtualController.executeCommand(gc); // Execute the command
                } catch (IllegalArgumentException e) {
                    showError("Input Error", "Invalid UUID format.");
                }
            });
        }catch (NumberFormatException e) {
            // This catch block is redundant as specific NumberFormatExceptions are caught within the onSubmitCallbacks.
            // If any form-related parsing could fail outside the onSubmit, it should be handled.
            showError("Error", e.getMessage());
        }
    }

    /**
     * Initializes the {@link TUITextDecorator} for displaying available games.
     * It creates a container rectangle and sets up the text decorator.
     */
    private void initAvailableGames() {
        TUIElement element = new TUITitleDecorator(new TUIRect(terminal.getWidth() / 2 - terminal.getWidth() / 4, 2 * terminal.getHeight() / 3 - 2, terminal.getWidth() / 2, 18, TUIBuffer.FG_YELLOW, TUIBuffer.BG_BLACK, false), "Available Games", TUIBuffer.FG_GREEN);
        this.availableGames = new TUITextDecorator(element, "", 3, 2);
        this.availableGames.setIsFocusable(false); // The list itself is not interactable
        addElement(this.availableGames); // Add to the scene
    }

    /**
     * Updates the displayed list of available games. It clears the previous list,
     * assigns simple "GAME-X" IDs to the actual UUIDs, and formats the information
     * for display.
     *
     * @param availableGames A list of {@link ClientAvailableGame} objects.
     */
    private void updateAvailableGames(List<ClientAvailableGame> availableGames) {
        int displayCounter = 1;
        this.gameIDs.clear(); // Clear previous mappings

        // Populate gameIDs map with simplified IDs and actual UUIDs
        for (ClientAvailableGame game : availableGames) {
            String simpleDisplayId = "GAME-" + displayCounter;
            this.gameIDs.put(simpleDisplayId, game.getUuid());
            displayCounter++;
        }

        // Update the TUITextDecorator with the formatted list
        if(gameIDs.isEmpty()) {
            this.availableGames.setText("No available games");
        }
        else {
            this.availableGames.setText(""); // Clear previous text
            int i = 0;
            for(String id : gameIDs.keySet()) {
                // Format each game's information
                this.availableGames.concatText(
                        "> " + id +
                                " Level: " + availableGames.get(i).getLevel() +
                                " Players: " + availableGames.get(i).getNumPlayersJoined() + "/" + availableGames.get(i).getNumOfPlayers() +
                                " Names: " + availableGames.get(i).getPlayersAndColors().getDefaultMap() +
                                " Colors: " + availableGames.get(i).getPlayersAndColors().getInverseMap()
                );
                this.availableGames.endl(); // Add a newline after each game entry
                i++;
            }
        }
    }

    /**
     * Handles input specific to the LoginScene.
     * In addition to the base scene's input handling, it includes a debug shortcut
     * to load a specific game using a hardcoded UUID (triggered by pressing '.').
     *
     * @param input The logical input string.
     */
    @Override
    public void handleInput(String input) {
        super.handleInput(input); // Delegate to base TUIScene input handling

        // Handle help dialog visibility
        if (helpDialog != null && helpDialog.getIsFocused()) {
            if (input.equals("!")) {
                helpDialog.leaveFocus();
                removeElement(helpDialog);
                setIsFocused(false);
                focus();
            }
            return;
        }

        // Scene-specific key bindings
        if (input.equals("?")) {
            try {
                addElement(this.helpDialog);
                this.focus(helpDialog);
            } catch (Exception e) {
                showError("Error", "Could not show help dialog: " + e.getMessage());
            }
        }

    }

    /**
     * Initializes the small help indicator displayed at the bottom right.
     * This element is not focusable.
     */
    private void initHelpIndicator() {
        String helpText = "?: Help";
        int indicatorWidth = helpText.length() + 5;
        int indicatorHeight = 3;

        int posX = terminal.getWidth() - indicatorWidth - 10;
        int posY = terminal.getHeight() - indicatorHeight - 5;

        helpIndicator = new TUITextDecorator(
                new TUIRect(posX, posY, indicatorWidth, indicatorHeight,
                        TUIBuffer.FG_YELLOW, TUIBuffer.BG_BLACK, false),
                helpText, 2, 1
        );

        helpIndicator.setIsFocusable(false);
        addElement(helpIndicator);
    }

    /**
     * Initializes the detailed help dialog that appears when '?' is pressed.
     * The dialog is not added to the scene initially; it's added and focused
     * when needed.
     */
    protected void initHelpDialog() {
        TUIElement helpElement = new TUITitleDecorator(
                new TUIRect(terminal.getWidth() / 2 - 30, terminal.getHeight() / 2 - 10, 75, 20, TUIBuffer.FG_CYAN, TUIBuffer.BG_BLACK, true),
                "COMMANDS LEGEND",
                TUIBuffer.FG_CYAN
        );

        // The help text is set here, but the helpDialog itself is not added to the scene until '?'.
        helpDialog = new TUITextDecorator(helpElement, helpText, 2, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_CYAN);
    }

    /**
     * Defines the static text content for the help dialog, listing various commands.
     */
    private void setHelpText() {
        helpText = "TAB (FORM FOCUSED) - Move to the next field\n" +
                "ESC - Exit form field focus\n" +
                "TAB - Switch between forms\n\n" +
                "? - Show this help\n" +
                "! - Close this dialog (I know it would be easier with ESC but in this\nway you read it ;))";
    }



    /**
     * Disposes of resources held by the scene when it is no longer active.
     * Specifically, it unsubscribes the {@link AvailableGamesUpdatedEvent} handler
     * to prevent memory leaks and unnecessary updates.
     */
    @Override
    public void dispose() {
        // Unsubscribe the event handler to clean up resources
        this.clientModel.getEventDispatcher().unsubscribe(AvailableGamesUpdatedEvent.class, availableGamesHandler);
        // Additional cleanup for elements if necessary (though TUIScene.clear() is not called here)
    }

}