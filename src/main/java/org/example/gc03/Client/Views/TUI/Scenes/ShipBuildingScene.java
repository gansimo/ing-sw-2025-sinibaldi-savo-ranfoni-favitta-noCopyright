package org.example.gc03.Client.Views.TUI.Scenes;

import org.example.gc03.Client.ClientCommands.ClientCommandUpdateShip;
import org.example.gc03.Client.ClientModelHelpers.ClientPlayer;
import org.example.gc03.Client.ClientModels.*;
import org.example.gc03.Client.Views.TUI.Components.*;
import org.example.gc03.Client.Views.TUI.Components.Decorators.*;
import org.example.gc03.Client.Views.TUI.Events.*;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.Client.VirtualControllers.VirtualController;
import org.example.gc03.Controller.GameCommands.*;
import org.example.gc03.utils.Position;
import org.jline.terminal.Terminal;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.function.Consumer; // Import Consumer for event handlers

/**
 * The {@code ShipBuildingScene} represents the game phase where players construct their ships
 * using tiles. This scene provides interactive elements for picking, rotating, placing,
 * discarding, and removing tiles. It also displays revealed tiles, manages a game timer,
 * and allows players to view other players' ships.
 * <p>
 * It extends {@link TUIScene} to manage its collection of UI elements and handle input specific
 * to the ship-building mechanics.
 * </p>
 */
public class ShipBuildingScene extends TUIScene {
    private final ClientModelTUI clientModel;
    private final TUITextDecorator pickedTile; // Displays the currently picked tile
    private final RevealedScene revealedTiles; // Scene/component for displaying revealed tiles
    private final TUITextDecorator crewDoneButton;
    private VirtualController virtualController;
    private final Terminal terminal;
    private TUITimerDecorator hourglass;
    private final TUIAnimationDecorator animatedElement; // Used for a sample animation
    private final TUITextDecorator abandonButton;
    private final TUIFormDecorator abandonDialog;
    private TUIFormDecorator shipDoneForm; // Form for confirming ship completion and setting board position

    private int showedShips; // Index for tracking which player's ship is currently displayed
    private final List<ShipScene> shipScenes; // List of all players' ship building scenes

    private int xDivisions; // Factor for calculating tile width
    private int dimX;       // Calculated width of a single tile/grid cell
    private int dimY;       // Calculated height of a single tile/grid cell
    private float ratio;    // Aspect ratio used for calculating dimY from dimX
    private TUITextDecorator helpDialog; // Dialog for displaying in-game commands
    private TUIElement helpIndicator; // Small indicator for accessing help
    private String helpText; // Content of the help dialog

    // Event Consumers/Handlers
    private final Consumer<PickedTileEvent> pickedTileEventHandler;
    private final Consumer<RotateTileEvent> rotateTileEventHandler;
    private final Consumer<SubShipEvent> subShipEventHandler;
    private final Consumer<ResetPickedEvent> resetPickedEventHandler;
    private final Consumer<RevealedTileEvent> revealedTileEventHandler;
    private final Consumer<ChangePhaseEvent> changePhaseEventHandler;

    /**
     * Constructs a new {@code ShipBuildingScene}.
     * Initializes the scene's layout, creates and positions various UI components
     * such as player's ship building area, revealed tiles display, help indicators,
     * and a timer. It also subscribes to various game events to update the UI
     * dynamically.
     *
     * @param clientModel The client-side model providing game state and event dispatching.
     * @param terminal The JLine {@link Terminal} instance.
     * @param vc The {@link VirtualController} for sending game commands.
     * @param x The x-coordinate of the scene's top-left corner.
     * @param y The y-coordinate of the scene's top-left corner.
     * @param width The width of the scene.
     * @param height The height of the scene.
     * @param hourglass A pre-configured {@link TUITimerDecorator} instance to be used in this scene.
     */
    public ShipBuildingScene(ClientModelTUI clientModel, Terminal terminal, VirtualController vc, int x, int y, int width, int height, TUITimerDecorator hourglass) {
        super(x, y, width, height);
        this.clientModel = clientModel;
        this.terminal = terminal;
        this.virtualController = vc;
        this.shipScenes = new ArrayList<>();
        this.showedShips = 0; // Starts showing the first ship (current player's)
        this.xDivisions = 20; // Used to determine tile dimensions
        this.ratio = (float) 1 / 1.95f; // Aspect ratio for tile height
        this.hourglass = hourglass;
        // Calculated width of a single tile/grid cell
        this.dimX = terminal.getWidth() / xDivisions;
        // Calculated height of a single tile/grid cell
        this.dimY = (int) (terminal.getHeight() / (xDivisions * ratio));

        // Calculate horizontal offset for ship display based on game level
        int xOffset;
        if (clientModel.getLevel() == 0) {
            xOffset = (terminal.getWidth() - (dimX * 5)) / 2; // Level 0 uses 5 tiles wide ship
        } else {
            xOffset = (terminal.getWidth() - (dimX * 7)) / 2; // Level 1 uses 7 tiles wide ship
        }
        int yOffset = 2 * terminal.getHeight() / 5; // Vertical offset for ship display
        int shipWidth = clientModel.getLevel() == 0 ? dimX * 5 : dimX * 7;
        int shipHeight = dimY * 5; // Ship height is always 5 tiles high

        setHelpText();        // Define the content of the help dialog
        initHelpIndicator();  // Initialize the "Help" button/indicator
        initHelpDialog();     // Initialize the actual help dialog

        // Create the current player's ship scene
        ShipScene ship = new ShipScene(clientModel.getName(), xOffset, yOffset, shipWidth, shipHeight, dimX, dimY, clientModel, virtualController);
        ship.setIsFocusable(true); // Player's own ship is focusable for interaction
        shipScenes.add(ship);
        ship.setParentScene(this);
        addElement(ship); // Add current player's ship to the scene for rendering and interaction

        // Create other players' ship scenes (initially not added to the scene's elements for rendering)
        for (ClientPlayer p : clientModel.getPlayers()) {
            if (!p.getName().equals(clientModel.getName())) {
                ship = new ShipScene(p.getName(), xOffset, yOffset, shipWidth, shipHeight, dimX, dimY, clientModel, virtualController);
                ship.setIsFocusable(false); // Other players' ships are not interactive
                shipScenes.add(ship);
                ship.setParentScene(this);
            }
        }

        // Add bench elements for level 1 games
        if (clientModel.getLevel() == 1) {
            TUIElement[] bench = this.shipScenes.getFirst().getBench(); // Get bench elements from the current player's ship
            addElement(bench[0]);
            addElement(bench[1]);
        }

        // Initialize display for the picked tile
        this.pickedTile = new TUITextDecorator(new TUIRect(10, 20, dimX, dimY, TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK, false), "", 1, 1);
        this.pickedTile.setIsFocusable(false);
        addElement(pickedTile);

        // Initialize display for revealed tiles
        int revealedDimX = dimX * 10 + 2; // Width for revealed tiles area
        this.revealedTiles = new RevealedScene(terminal.getWidth() / 2 - revealedDimX / 2, 3, revealedDimX, dimY + 2, terminal.getHeight() * 4 / 5, virtualController, this.clientModel);
        this.revealedTiles.setBorder(new TUITitleDecorator(new TUIRect(terminal.getWidth() / 2 - revealedDimX / 2, 3, revealedDimX, dimY + 2, TUIBuffer.BG_BLACK, TUIBuffer.FG_WHITE, true, TUIBuffer.FG_BLACK), "REVEALED TILES", TUIBuffer.FG_WHITE));
        addElement(revealedTiles);
        revealedTiles.setIsFocusable(false); // Revealed tiles display is not interactive itself

        // Define and subscribe event handlers
        pickedTileEventHandler = event -> {
            pickedTile.setText(event.pickedTile.getTuiRepresentation(dimX, dimY)); // Update picked tile display
            ViewTUI.printInfo(event.pickedTile.getTuiRepresentation(dimX, dimY)); // Debug/info output
        };
        clientModel.getEventDispatcher().subscribe(PickedTileEvent.class, pickedTileEventHandler);


        rotateTileEventHandler = event -> {
            if (!event.isPlaced) { // Only update picked tile display if it's not already placed
                pickedTile.setText(event.tile.getTuiRepresentation(dimX, dimY));
            }
        };
        clientModel.getPlayerByName(clientModel.getName()).getShip().getEventDispatcher().subscribe(RotateTileEvent.class, rotateTileEventHandler);


        // Event for when the player's ship is confirmed as done
        subShipEventHandler = event -> {
            if (this.shipDoneForm.getIsFocused()) {
                this.shipDoneForm.leaveFocus(); // Unfocus the ship done form if it's active
            }
            shipScenes.getFirst().setShipDone(); // Mark the current player's ship as done
        };
        clientModel.getPlayerByName(clientModel.getName()).getShip().getEventDispatcher().subscribe(SubShipEvent.class, subShipEventHandler);


        // Event for resetting the picked tile display
        resetPickedEventHandler = event -> {
            pickedTile.setText("");
            clientModel.setCanLookTheDeck(true); // Allow looking at deck after reset
        };
        clientModel.getEventDispatcher().subscribe(ResetPickedEvent.class, resetPickedEventHandler);


        // Event for newly revealed tiles
        revealedTileEventHandler = revealedTileEvent -> {
            if (revealedTileEvent.revealedTile != null) {
                // Add the revealed tile to the revealed tiles display
                revealedTiles.addRevealed(new TUITextDecorator(new TUIRect(revealedTiles.getX(), revealedTiles.getY(), dimX, dimY, TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK, false),
                        revealedTileEvent.revealedTile.getTuiRepresentation(dimX, dimY), 1, 1));
            }
        };

        // Add an "Abandon Game" button
        this.abandonButton = new TUITextDecorator(new TUIRect(getWidth() - 15, 3, 11, 3, TUIBuffer.FG_RED, TUIBuffer.BG_BLACK, false), "Abandon", 12 / 2 - "Abandon ".length() / 2, 1, TUIBuffer.FG_RED, TUIBuffer.BG_BLACK);

        TUIElement baseDialog = new TUITitleDecorator(new TUIRect(width / 2 - 25, height / 2 - 9, 50, 18, TUIBuffer.FG_RED, TUIBuffer.BG_BLACK, true), "ABANDON", TUIBuffer.FG_RED);
        baseDialog = new TUITextDecorator(baseDialog, "Are you sure to quit the race?\nIf so, write yes, \n\nOtherwise write no or press ESC: ", 2, 4, TUIBuffer.FG_BLACK, TUIBuffer.BG_RED);
        List<TUIFormDecorator.FormField> abandonFields = new ArrayList<>();
        abandonFields.add(new TUIFormDecorator.FormField("decision", "", 2, 8, 0, 3, TUIBuffer.FG_BLACK, TUIBuffer.BG_RED));
        this.abandonDialog = new TUIFormDecorator(baseDialog, abandonFields);

        abandonDialog.setOnSubmitCallback(data -> {
            String decision = data.get("decision").toLowerCase();
            if(decision.equals("yes")) {
                virtualController.executeCommand(new GameCommandAbandonGame(clientModel.getName()));
                abandonDialog.leaveFocus();
                setIsFocused(false);
                focus();
            }
            else if (decision.equals("no")) {
                abandonDialog.leaveFocus();
            }
        });

        this.abandonDialog.setOnLeaveFocus(() -> {
            removeElement(abandonDialog);
            setIsFocused(false);
            focus();
            abandonDialog.reset();
        });

        abandonButton.setOnSelect(() -> {
            addElement(abandonDialog);
            focus(abandonDialog);
        });

        abandonButton.setOnFocus(() -> {
            ViewTUI.runLater(() ->  {
                TUIRect r = (TUIRect) abandonButton.getBaseElement();
                abandonButton.setColors(TUIBuffer.FG_BLACK, TUIBuffer.BG_RED);
                r.setFilled(true);
            });
        });
        abandonButton.setOnLeaveFocus(() -> {
            ViewTUI.runLater(() -> {
                TUIRect r = (TUIRect) abandonButton.getBaseElement();
                abandonButton.setColors(TUIBuffer.FG_RED, TUIBuffer.BG_BLACK);
                r.setFilled(false);
            });
        });

        addElement(abandonButton);


        this.crewDoneButton = new TUITextDecorator(new TUIRect(ship.getX() + ship.getWidth() + dimX, ship.getY(), 15, 5, TUIBuffer.BG_BLACK, TUIBuffer.FG_CYAN, false), "Crew done", 15/2 - "Crew done".length()/2, 2, TUIBuffer.BG_BLACK, TUIBuffer.FG_CYAN);
        crewDoneButton.setOnSelect(() -> {
            virtualController.executeCommand(new GameCommandCrewDone(clientModel.getName()));
        });

        changePhaseEventHandler = event -> {
            if(event.phase.equals("CREW")){
                removeElement(this.abandonButton);
                addElement(this.crewDoneButton);
                addElement(this.abandonButton);
            }
        };

        clientModel.getEventDispatcher().subscribe(RevealedTileEvent.class, revealedTileEventHandler);
        clientModel.getEventDispatcher().subscribe(ChangePhaseEvent.class, changePhaseEventHandler);
        clientModel.getEventDispatcher().subscribe(InfoEvent.class, event -> {
            Runnable callBack = () -> {
                this.leaveFocus();
                for(TUIElement e : getElements()){
                    e.leaveFocus();
                }
                this.setIsFocused(false);

                this.setInfoBoxOnClose(null);
            };
            if(event.message.contains("Let's fix them!")){
                this.setInfoBoxOnClose(callBack);
            }
        });

        // Initialize "Ship Done" confirmation form
        TUIElement shipDoneElement = new TUITitleDecorator(new TUIRect(width / 2 - 25, height / 2 - 9, 50, 18, TUIBuffer.FG_GREEN, TUIBuffer.BG_BLACK, true), "< SHIP DONE >", TUIBuffer.FG_GREEN);
        shipDoneElement = new TUITextDecorator(shipDoneElement, "Are you sure to confirm your actual ship?\nIf so, insert the starting point on the board\nOtherwise press ESC", 2, 8, TUIBuffer.FG_BLACK, TUIBuffer.BG_GREEN);
        List<TUIFormDecorator.FormField> fields = new ArrayList<>();
        // Form field for entering the board starting point
        fields.add(new TUIFormDecorator.FormField("startingPoint", "Board Starting Point", 2, 4, "Board Starting Point".length() + 1, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_GREEN));
        this.shipDoneForm = new TUIFormDecorator(shipDoneElement, fields);

        // Callback for "Ship Done" form submission
        shipDoneForm.setOnSubmitCallback(data -> {
            try {
                int startingPoint = Integer.parseInt(data.get("startingPoint"));
                virtualController.executeCommand(new GameCommandShipDone(clientModel.getName(), startingPoint));

                // Update client model with board position
                for (ClientPlayer player : clientModel.getPlayers()) {
                    if (player.getName().equals(clientModel.getName())) {
                        player.setBoardPosition(startingPoint);
                    }
                }
            } catch (NumberFormatException e) {
                showError("Error", "Invalid number format for starting point.");
            }
        });

        // Callback for when the "Ship Done" form loses focus (e.g., ESC key)
        this.shipDoneForm.setOnLeaveFocus(() -> {
            this.removeElement(shipDoneForm);
            setIsFocused(false);
            focus();
            shipDoneForm.reset();
        });

        // Initialize a sample animation for demonstration
        this.animatedElement = new TUIAnimationDecorator(new TUIRect(0, 0, 10, 5, TUIBuffer.FG_YELLOW, TUIBuffer.BG_RED, true), new Position(-10, -10), new Position(ship.getX() + 4, ship.getY() + 4), TUIAnimation::EaseIn, 1000);
        addElement(animatedElement);
        animatedElement.setIsFocusable(false); // Animation is not interactive

        // Configure and add the hourglass timer to the scene
        this.hourglass.setBarSize(shipWidth, 2);
        this.hourglass.setDimensions(shipWidth, 2);
        this.hourglass.setPosition(new Position(xOffset, yOffset + shipHeight + 1)); // Position below the ship
        if(clientModel.getLevel() == 1) {
            addElement(this.hourglass);
        }

    }


    /**
     * Disposes of resources held by the scene.
     * This method unsubscribes all event listeners that were subscribed in the constructor
     * to prevent memory leaks. It also calls the `dispose()` method of the hourglass timer
     * if it has one, ensuring its internal `Timer` is properly cancelled.
     */
    @Override
    public void dispose() {
        // Unsubscribe all clientModel event listeners
        clientModel.getEventDispatcher().unsubscribe(PickedTileEvent.class, pickedTileEventHandler);
        clientModel.getEventDispatcher().unsubscribe(RotateTileEvent.class, rotateTileEventHandler);
        clientModel.getEventDispatcher().unsubscribe(ResetPickedEvent.class, resetPickedEventHandler);
        clientModel.getEventDispatcher().unsubscribe(RevealedTileEvent.class, revealedTileEventHandler);
        clientModel.getEventDispatcher().unsubscribe(ChangePhaseEvent.class, changePhaseEventHandler);

        clientModel.getPlayerByName(clientModel.getName()).getShip().getEventDispatcher().unsubscribe(SubShipEvent.class, subShipEventHandler);

        if (hourglass != null) {
            hourglass.dispose();
        }
    }

    /**
     * Handles input specific to the ShipBuildingScene.
     * It intercepts input for sub-elements like `revealedTiles` and `shipDoneForm`
     * when they are focused. It also defines key bindings for various ship-building
     * actions (e.g., pick tile, rotate, discard, confirm ship) and help.
     *
     * @param input The logical input string (e.g., "p", "q", "f", "TAB").
     */
    @Override
    public void handleInput(String input) {
        if(abandonDialog.getIsFocused()){
            abandonDialog.handleInput(input);
            return;
        }

        if(getErrorBox().getIsFocused()){
            getErrorBox().handleInput(input);
            return;
        }
        if(getInfoBox().getIsFocused()){
            getInfoBox().handleInput(input);
            return;
        }
        // Delegate input if specific sub-elements are focused
        if (revealedTiles != null && revealedTiles.getIsFocused()) {
            revealedTiles.handleInput(input);
            return;
        }
        if (shipDoneForm != null && shipDoneForm.getIsFocused()) {
            shipDoneForm.handleInput(input);
            return;
        }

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
        if (input.equals("?")) { // '?' key to show help dialog
            try {
                addElement(this.helpDialog);
                this.focus(helpDialog); // Set focus to the help dialog
            } catch (Exception e) {
                showError("Error", "Could not show help dialog: " + e.getMessage());
            }
            return;
        }

        if (input.equals("p")) { // Pick hidden tile
            virtualController.executeCommand(new GameCommandPickHiddenTile(clientModel.getName()));
        }
        if (input.equals("q")) { // Rotate tile left
            virtualController.executeCommand(new GameCommandRotateLeft(clientModel.getName()));
        }
        if (input.equals("e")) { // Rotate tile right
            virtualController.executeCommand(new GameCommandRotateRight(clientModel.getName()));
        }
        if (input.equals("f")) { // Discard current tile
            virtualController.executeCommand(new GameCommandDiscardTile(clientModel.getName()));
        }
        if (input.equals("r")) { // Remove last added tile
            virtualController.executeCommand(new GameCommandRemoveLastAddedTile(clientModel.getName()));
        }

        if (input.equals("n")) { // Show next player's ship
            showNextShip();
        }
        if (input.equals("o")) { // Focus on revealed tiles
            this.focus(revealedTiles);
        }
        if (input.equals("c")) { // Confirm ship done, shows form
            addElement(this.shipDoneForm);
            this.focus(shipDoneForm);
            shipDoneForm.reset();
            return;
        }
        if (input.equals("j")) {
            this.animatedElement.startAnimation();
        }
        if (input.equals("x")) {
            removeElement(helpDialog);
            clientModel.getEventDispatcher().publish(new ChangePhaseEvent("BOARD"));
        }
        if (input.equals("h")) {
            virtualController.executeCommand(new GameCommandStartHourglass(clientModel.getName()));
        }
        if (input.equals("b")) { // Put tile in bench (level 1 specific)
            virtualController.executeCommand(new GameCommandPutInBench(clientModel.getName()));
        }

        super.handleInput(input);
    }

    /**
     * Initializes the small help indicator displayed at the bottom right.
     * This element is not focusable.
     */
    private void initHelpIndicator() {
        String helpText = "TAB: Switch | ?: Help";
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
                new TUIRect(terminal.getWidth() / 2 - 30, terminal.getHeight() / 2 - 12, 75, 29, TUIBuffer.FG_CYAN, TUIBuffer.BG_BLACK, true),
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
        helpText = "p - Pick hidden tile from deck\n" +
                "q - Rotate tile left\n" +
                "e - Rotate tile right\n" +
                "f - Discard current tile\n" +
                "r - Remove last added tile\n" +
                "b - Put tile in bench\n" +
                "c - Confirm ship done\n" +
                "n - Show next ship\n" +
                "o - Focus on revealed tiles\n" +
                "j - Easter egg, i didn't have enough time :(\n" +
                "h - Start hourglass\n" +
                "x - Change to board phase\n\n" +
                "SHIP NAVIGATION (when ship focused):\n" +
                "w - Move focus up\n" +
                "s - Move focus down\n" +
                "d - Move focus right\n" +
                "a - Move focus left\n" +
                "r - Remove tile at current position\n\n" +
                "TILE COMMANDS:\n" +
                "CABIN:\n" +
                "  1 - Add purple alien\n" +
                "  2 - Add yellow alien\n" +
                "  3 - Add human\n" +
                "? - Show this help\n" +
                "! - Close this dialog (I know it would be easier with ESC but in this\nway you read it ;))";
    }

    /**
     * Cycles through the list of {@link ShipScene}s, removing the currently displayed
     * ship and adding the next one to the scene. This allows the player to view
     * other players' ships or cycle back to their own.
     */
    private void showNextShip() {
        ViewTUI.runLater(() -> {
            ViewTUI.printInfo("SHOW NEXT SHIP REQUESTED WITH SHOWEDSHIPS = " + showedShips);
            if (showedShips == shipScenes.size() - 1) {
                // If at the last ship, remove it and go back to the first
                removeElement(shipScenes.get(showedShips));
                showedShips = 0;
                addElement(shipScenes.get(showedShips));
            } else {
                // Otherwise, remove current and show the next
                removeElement(shipScenes.get(showedShips));
                showedShips++;
                addElement(shipScenes.get(showedShips));
            }
            // Ensure the newly displayed ship is focused if the scene is focused
            if (getIsFocused()) {
                focus(shipScenes.get(showedShips));
            }
        });
    }

    /**
     * Returns the list of all {@link ShipScene}s managed by this scene.
     * This is primarily used for sharing these scenes with other game phases (e.g., PlayCardScene).
     *
     * @return A list of {@link ShipScene} objects.
     */
    public List<ShipScene> getShipScenes() {
        return shipScenes;
    }
}