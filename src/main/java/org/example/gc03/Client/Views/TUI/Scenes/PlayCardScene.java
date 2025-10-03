package org.example.gc03.Client.Views.TUI.Scenes;

import org.example.gc03.Client.ClientModelHelpers.ClientCard;
import org.example.gc03.Client.ClientModels.ClientModelTUI;
import org.example.gc03.Client.Views.GUI.ViewGUI;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUIFormDecorator;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITextDecorator;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITitleDecorator;
import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.example.gc03.Client.Views.TUI.Components.TUIRect;
import org.example.gc03.Client.Views.TUI.Components.TUIScene;
import org.example.gc03.Client.Views.TUI.Events.*;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.Client.VirtualControllers.VirtualController;
import org.example.gc03.Controller.GameCommands.*;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.utils.Position;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * The {@code PlayCardScene} represents the core gameplay phase where players
 * draw and play cards, interact with game elements based on card effects,
 * and manage their ship's resources. It combines views of player ships, the game board,
 * and dynamic card-specific interaction elements.
 * <p>
 * This scene extends {@link TUIScene}, integrating several sub-scenes and components
 * to create a rich interactive experience for the card-playing phase.
 * </p>
 */
public class PlayCardScene extends TUIScene {
    private List<ShipScene> ships;
    private BoardScene board;
    private ClientModelTUI clientModel;
    private VirtualController virtualController;
    private TUITextDecorator currentCard;

    int cardWidth;
    int cardHeight;
    private int dimX ;
    private int dimY;
    private ClientCard currentClientCard;
    private TUITextDecorator currentDiceDisplay;


    private int avBoxIndex = -1; // Index of the available box chosen by the player

    private int showedShips;

    private List<TUITextDecorator> planetButtons = new ArrayList<>(); // Buttons for planet landing options
    private List<TUIRect> availableBoxes = new ArrayList<>(); // Visual representation of available boxes
    private TUITextDecorator gainReward; // Button for gaining a reward
    private TUITextDecorator rejectReward; // Button for rejecting a reward
    private TUITextDecorator abandonButton;
    private TUIFormDecorator abandonDialog;

    String helpText;
    private TUITextDecorator helpDialog;
    private TUIElement helpIndicator;
    int boardTileHeight;
    int boardTileWidth;

    // Event Consumers/Handlers (stored as fields for proper unsubscription)
    private Consumer<CurrentCardEvent> currentCardEventHandler;
    private Consumer<InfoEvent> infoEventHandler;
    private Consumer<AvailableBoxesEvent> availableBoxesEventHandler;
    private Consumer<DiceEvent> diceEventHandler;


    /**
     * Constructs a new {@code PlayCardScene}.
     * Initializes the scene with references to player ships and the main board,
     * sets up the layout for the current card display, reward buttons, and various
     * interactive elements related to card effects and ship management.
     * Subscribes to events for card updates, info messages, and available boxes.
     *
     * @param x The x-coordinate of the scene's top-left corner.
     * @param y The y-coordinate of the scene's top-left corner.
     * @param width The width of the scene.
     * @param height The height of the scene.
     * @param ships A list of {@link ShipScene} instances representing all players' ships.
     * @param board The main {@link BoardScene} instance.
     * @param clientModel The {@link ClientModelTUI} providing game state.
     * @param virtualController The {@link VirtualController} for sending game commands.
     */
    public PlayCardScene(int x, int y, int width, int height, List<ShipScene> ships, BoardScene board, ClientModelTUI clientModel, VirtualController virtualController) {
        super(x, y, width, height);
        this.ships = ships;
        this.board = board;
        this.virtualController = virtualController;
        this.clientModel = clientModel;

        this.dimX = width;
        this.dimY = height;

        for(ShipScene ship : ships){
            ship.setPosition(new Position(0, 0));
        }
        addElement(ships.getFirst());
        ships.getFirst().setParentScene(this);
        this.showedShips = 0;

        calculateCardDimensions(); // Calculate dimensions for card displays

        initHelpIndicator(); // Initialize help indicator
        setHelpText();       // Define help text
        initHelpDialog();    // Initialize help dialog

        cardWidth = Math.max(boardTileWidth, 35);
        cardHeight = Math.max(boardTileHeight * 2, 28);

        // Initialize and add the current card display
        this.currentCard = new TUITextDecorator(new TUIRect(getWidth() - cardWidth*2 + cardWidth/3,  2 + cardHeight/3 , cardWidth, cardHeight, TUIBuffer.FG_YELLOW, TUIBuffer.BG_BLACK, false), "", 1, 1);
        currentCard.setIsFocusable(false);
        addElement(currentCard);


        board.setPosition(new Position(0, 0));
        addElement(board);

        // Initialize reward decision buttons
        this.gainReward = new TUITextDecorator(new TUIRect(getWidth() - cardWidth*2 + cardWidth/3,  2 + cardHeight/3 + cardHeight, cardWidth, 4, TUIBuffer.FG_YELLOW, TUIBuffer.BG_BLACK, false), "Gain reward", cardWidth/2 - "Gain reward".length()/2 , 1, TUIBuffer.FG_YELLOW, TUIBuffer.BG_BLACK);
        this.rejectReward = new TUITextDecorator(new TUIRect(getWidth() - cardWidth*2 + cardWidth/3,  2 + cardHeight/3 + cardHeight + 5 , cardWidth, 4, TUIBuffer.FG_YELLOW, TUIBuffer.BG_BLACK, false), "Reject reward", cardWidth/2 - "Reject reward".length()/2, 1, TUIBuffer.FG_YELLOW, TUIBuffer.BG_BLACK);

        // Set action for "Gain reward" button
        this.gainReward.setOnSelect(() -> {
            virtualController.executeCommand(new GameCommandSetGainReward(clientModel.getName(), true));
        });

        // Set action for "Reject reward" button
        this.rejectReward.setOnSelect(() -> {
            virtualController.executeCommand(new GameCommandSetGainReward(clientModel.getName(), false));
        });



        // Subscribe to CurrentCardEvent to update the displayed card
        currentCardEventHandler = event -> {
            hideGainRewardButtons(); // Hide reward buttons when a new card is drawn
            ViewTUI.printInfo(" CARD SETTED AFTER EVENT DISPATCH");
            this.currentClientCard = event.currentCard;
            currentCard.setText(event.currentCard.getTuiRepresentation(cardWidth, cardHeight));
        };
        clientModel.getEventDispatcher().subscribe(CurrentCardEvent.class, currentCardEventHandler);

        // Subscribe to DiceEvent to display dice values
        diceEventHandler = event -> {
            displayDiceValues(event.firstDiceValue, event.secondDiceValue);
        };
        clientModel.getEventDispatcher().subscribe(DiceEvent.class, diceEventHandler);

        // Subscribe to InfoEvent for contextual messages (e.g., prompting for box placement or reward decision)
        infoEventHandler = e -> {
            if(e.message.equals("Declare where to put new boxes")){
                clearPlanetButtons(); // Clear planet buttons if prompted for box placement
            }
            if (e.message.equals("Do you want the reward")) {
                clearPlanetButtons(); // Clear planet buttons if prompted for reward decision
                showGainRewardButtons(); // Show reward buttons
            }
            if(e.message.equals("Declare where to land") && currentClientCard.getName().equals("PIANETI")){
                createPlanetButtons(currentClientCard); // Create planet landing buttons for "PIANETI" card
            }
        };
        clientModel.getEventDispatcher().subscribe(InfoEvent.class, infoEventHandler);

        // Subscribe to AvailableBoxesEvent to display available box types
        availableBoxesEventHandler = event -> {
            for(TUIElement box : availableBoxes){
                removeElement(box);
            }
            this.availableBoxes.clear();
            int i = 0;
            for(BoxType b : event.availableBoxes){
                int cardX = getWidth() - cardWidth*2 + cardWidth/3;
                int cardY = 2 + cardHeight/3;
                int buttonsY = cardY + cardHeight + 1;
                int contentY = buttonsY + 4;

                short boxColor = 0;
                switch (b) { // Determine color based on BoxType
                    case BLUE -> boxColor = TUIBuffer.FG_BLUE;
                    case RED -> boxColor = TUIBuffer.FG_RED;
                    case YELLOW -> boxColor = TUIBuffer.FG_YELLOW;
                    case GREEN -> boxColor = TUIBuffer.FG_GREEN;
                }
                var box = new TUIRect(cardX + i*5, contentY, 5, 3,
                        boxColor, TUIBuffer.BG_BLACK, true);

                int finalI = i;
                box.setOnSelect(() -> {
                    this.avBoxIndex = finalI; // Store selected box index
                    this.ships.getFirst().setBoxIndex(avBoxIndex); // Pass index to player's ship scene
                    showMessage("INFO", "Select the cargo hold, then press 1 to load, 2 to remove"); // Prompt user
                });
                availableBoxes.add(box);
                addElement(box); // Add box to scene for rendering

                i++;
            }
        };
        clientModel.getPlayerByName(clientModel.getName()).getShip().getEventDispatcher().subscribe(AvailableBoxesEvent.class, availableBoxesEventHandler);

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
    }

    /**
     * Shows the "Gain reward" and "Reject reward" buttons and focuses the "Gain reward" button.
     */
    private void showGainRewardButtons(){
        addElement(gainReward);
        addElement(rejectReward);
        focus(gainReward);
    }

    /**
     * Hides the "Gain reward" and "Reject reward" buttons and refocuses the current player's ship.
     */
    private void hideGainRewardButtons(){
        removeElement(gainReward);
        removeElement(rejectReward);
        focus(ships.getFirst());
    }


    /**
     * Clears all dynamically created planet buttons and their associated content display.
     */
    private void clearPlanetButtons() {
        for (TUITextDecorator button : planetButtons) {
            removeElement(button);
        }
        planetButtons.clear();
    }

    /**
     * Creates and displays interactive buttons for planet landing options based on a planet card.
     *
     * @param planetCard The {@link ClientCard} representing a planet, providing landing options.
     */
    private void createPlanetButtons(ClientCard planetCard) {
        clearPlanetButtons();

        int cardX = getWidth() - cardWidth*2 + cardWidth/3;
        int cardY = 2 + cardHeight/3;

        int buttonsY = cardY + cardHeight + 1;

        int buttonWidth = 4;
        int buttonHeight = 3;
        int buttonSpacing = 1;

        int totalButtonsWidth = (buttonWidth * planetCard.getBaseCardOptions().size()) + (buttonSpacing * (planetCard.getBaseCardOptions().size() - 1));
        int startX = cardX + (cardWidth - totalButtonsWidth) / 2;

        for (int i = 0; i < planetCard.getBaseCardOptions().size(); i++) {
            final int planetIndex = i;

            int buttonX = startX + i * (buttonWidth + buttonSpacing);

            TUITextDecorator planetButton = new TUITextDecorator(
                    new TUIRect(buttonX, buttonsY, buttonWidth, buttonHeight,
                            TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK, true),
                    String.valueOf(i + 1), 1, 1, TUIBuffer.FG_BLACK, TUIBuffer.BG_WHITE
            );

            planetButton.setOnSelect(() -> {
                virtualController.executeCommand(new GameCommandPlanetDecision(planetIndex, clientModel.getName()));
            });

            planetButtons.add(planetButton);
            addElement(planetButton);
        }
    }

    /**
     * Calculates the dimensions for displaying cards within this scene, specifically for `boardTileWidth`
     * and `boardTileHeight` which are used for general card sizing calculations.
     */
    private void calculateCardDimensions() {
        int availableWidth = dimX - 20;
        int availableHeight = dimY - 10;

        if (clientModel.getLevel() == 0) {
            boardTileWidth = Math.max(8, availableWidth / 10);
            boardTileHeight = Math.max(4, availableHeight / 8);

        } else {
            boardTileWidth = Math.max(6, availableWidth / 12);
            boardTileHeight = Math.max(3, availableHeight / 10);

        }

        boardTileWidth = Math.min(boardTileWidth, 20);
        boardTileHeight = Math.min(boardTileHeight, 8);
    }

    /**
     * Handles input specific to the `PlayCardScene`.
     * This includes showing/hiding the help dialog, playing a drawn card,
     * confirming actions related to card effects, and navigating between ships.
     *
     * @param input The logical input string (e.g., "?", "p", "o", "n").
     */
    public void handleInput(String input) {
        if(ships.getFirst().getFocusedDialog() != null){
            ships.getFirst().getFocusedDialog().handleInput(input);
            return;
        }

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
        if(helpDialog != null && helpDialog.getIsFocused()){
            if(input.equals("!")) {
                ships.getFirst().closeDialogs();
                helpDialog.leaveFocus();
                removeElement(helpDialog);
                setIsFocused(false);
                focus();
            }
            return;
        }

        if(input.equals("?")){
            try{
                removeElement(helpDialog);
                initHelpDialog();
                addElement(this.helpDialog);
                this.focus(helpDialog);
            }catch (Exception e){
                showError("Error", "Could not show help dialog");
            }
            return;
        }

        if(input.equals("c")){
            try{
                removeElement(helpDialog);
                initCardDialog();
                addElement(this.helpDialog);
                this.focus(helpDialog);
            }catch (Exception e){
                showError("Error", "Could not show card dialog");
            }
        }

        if (input.equals("p")) {
            virtualController.executeCommand(new GameCommandPlayDrawnCard(clientModel.getName()));
        }
        if(input.equals("o")){
            this.ships.getFirst().clearMessages();
            virtualController.executeCommand(new GameCommandLoadCargoDone(clientModel.getName()));
            virtualController.executeCommand(new GameCommandPlanetDecision(-1, clientModel.getName()));

            switch (clientModel.getState()){
                case "CANNON_DECISION": virtualController.executeCommand(new GameCommandCannonDone(clientModel.getName())); break;
                case "ENGINE_DECISION": virtualController.executeCommand(new GameCommandEngineDone(clientModel.getName())); break;
                case "SHIELD_DECISION": virtualController.executeCommand(new GameCommandShieldDone(clientModel.getName())); break;
                case "WARZONE_DECISION":
                    virtualController.executeCommand(new GameCommandEngineDone(clientModel.getName()));
                    virtualController.executeCommand(new GameCommandCannonDone(clientModel.getName()));
                    break;
            }
        }
        if (input.equals("n")) {
            showNextShip();
            return;
        }
        super.handleInput(input);
    }

    /**
     * Disposes of resources held by the scene when it is no longer active.
     * This method unsubscribes all event listeners to prevent memory leaks.
     */
    @Override
    public void dispose() {
        clientModel.getEventDispatcher().unsubscribe(CurrentCardEvent.class, currentCardEventHandler);
        clientModel.getEventDispatcher().unsubscribe(InfoEvent.class, infoEventHandler);
        clientModel.getPlayerByName(clientModel.getName()).getShip().getEventDispatcher().unsubscribe(AvailableBoxesEvent.class, availableBoxesEventHandler);
        // Dispose of child scenes if they manage their own resources
        if (board != null) {
            board.dispose();
        }
        for (ShipScene ship : ships) {
            if (ship != null) {
                ship.dispose();
            }
        }
        super.dispose();
    }

    /**
     * Initializes the small help indicator displayed at the bottom right.
     * This element is not focusable.
     */
    private void initHelpIndicator() {
        String helpText = "TAB: Switch | ?: Help";
        int indicatorWidth = helpText.length() + 5;
        int indicatorHeight = 3;

        int posX = dimX - indicatorWidth - 10;
        int posY = dimY - indicatorHeight - 5;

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
                new TUIRect(dimX / 2 - 30, dimY/2 - 12, 75, 29, TUIBuffer.FG_CYAN, TUIBuffer.BG_BLACK, true),
                "COMMANDS LEGEND",
                TUIBuffer.FG_CYAN
        );

        helpDialog = new TUITextDecorator(helpElement, helpText, 2, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_CYAN);
    }

    /**
     * Initializes the detailed card dialog that appears when 'c' is pressed.
     * The dialog is not added to the scene initially; it's added and focused
     * when needed.
     */
    protected void initCardDialog() {
        int cardDialogWidth = 65;
        int cardDialogHeight = 25;
        TUIElement helpElement = new TUITitleDecorator(
                new TUIRect(dimX / 2 - cardDialogWidth/2, dimY/2 - cardDialogHeight/2, cardDialogWidth, cardDialogHeight, TUIBuffer.FG_MAGENTA, TUIBuffer.BG_BLACK, true),
                "CARD COMMANDS",
                TUIBuffer.FG_MAGENTA
        );

        helpDialog = new TUITextDecorator(helpElement, getCardText(), 2, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_MAGENTA);
    }


    /**
     * Defines the static text content for the help dialog, listing various commands
     * relevant to the PlayCard scene.
     */
    private void setHelpText() {
        helpText = "c - Show card info\n" +
                "p - Play drawn card\n" +
                "o - Confirm for that power\n\n\n" +

                "TILE COMMANDS:\n" +

                "CABIN:\n" +
                "  4 - Remove crew\n\n" +

                "CARGOHOLD / RESTRICTED CARGOHOLD:\n" +
                "  1 - Add box\n" +
                "  2 - Remove box\n" +
                "  3 - Select as source for box switch\n" +
                "  SELECT - Confirm destination for box switch\n\n" +

                "BATTERY COMPONENT:\n" +
                "  2 - Activate connected system (double cannon / engine / shield)\n" +
                "      or remove 1 battery if no system selected\n\n" +

                "DOUBLE CANNON:\n" +
                "  SELECT - Mark this tile to be activated (requires battery)\n\n" +

                "DOUBLE ENGINE:\n" +
                "  SELECT - Mark this tile to be activated (requires battery)\n\n" +

                "SHIELD GENERATOR:\n" +
                "  SELECT - Mark this tile to be activated (requires battery)\n\n\n" +

                "? - Show this help\n" +
                "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";
    }


    /**
     * Dynamically generates card-specific command text for the help dialog.
     *
     * @return A string containing card-specific commands, or a space if none apply.
     */
    private String getCardText() {
        if(currentCard != null) {
            if (currentCard.getText().toUpperCase().contains("PLANETS")) {
                return "PLANETS\n" +
                        "- Choose a planet to pick up goods\n" +
                        "- Costs flight days (number in corner)\n" +
                        "- Leader chooses first\n" +
                        "- Only one rocket per planet\n\n" +
                        "LEGEND\n" +
                        " ■ : cargo\n" +
                        " ▼ # : # day to lose\n\n" +
                        "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";

            } else if (currentCard.getText().toUpperCase().contains("ABANDONED SHIP")) {
                return "ABANDONED SHIP\n" +
                        "- Only one player can use it\n" +
                        "- Give up crew for cosmic credits\n" +
                        "- Costs flight days\n" +
                        "- Leader decides first\n\n" +
                        "LEGEND\n" +
                        " ×ʘ-ʘ # : # human crew members to lose\n" +
                        " ▼ # : # day to lose\n" +
                        " $ # : # credits to gain\n\n" +
                        "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";

            } else if (currentCard.getText().toUpperCase().contains("ABANDONED STATION")) {
                return "ABANDONED STATION\n" +
                        "- Need minimum crew to dock\n" +
                        "- Only one player can use it\n" +
                        "- Load indicated goods\n" +
                        "- No crew lost\n\n" +
                        "LEGEND\n" +
                        " # top left : min crew needed\n" +
                        " ■ : cargo\n" +
                        " ▼ # : # day to lose\n\n"+
                        "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";

            } else if (currentCard.getText().toUpperCase().contains("SMUGGLERS")) {
                return "SMUGGLERS\n" +
                        "- Attack all players in order\n" +
                        "- Cannon strength vs enemy strength\n" +
                        "- If you lose: take penalties on card\n" +
                        "- If you win: get rewards\n\n" +
                        "LEGEND\n" +
                        " # top left : min cannon power needed\n" +
                        " ×■ # : # cargo to lose (if you lose)\n" +
                        " ▼ # : # day to lose\n" +
                        " ■ : cargo\n\n" +
                        "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";


            } else if (currentCard.getText().toUpperCase().contains("OPEN SPACE")) {
                return "OPEN SPACE\n" +
                        "- Each player can gain flight days\n" +
                        "- Declare engine strength in order\n" +
                        "- Spend batteries for double engines\n" +
                        "- Move forward immediately\n\n" +
                        "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";

            } else if (currentCard.getText().toUpperCase().contains("METEORIC SWARM")) {
                if (clientModel.getLevel() == 0) {
                    return "METEORIC SWARM\n" +
                            "- Leader rolls 2 dice per meteor\n" +
                            "- Small meteors: hit exposed connectors only\n" +
                            "- Can be stopped by shields (1 battery)\n" +
                            "- Large meteors: damage any component\n" +
                            "- Only stopped by cannons in same column\n" +
                            "- If hit: component destroyed\n\n" +
                            "LEGEND\n" +
                            " ☄\uFE0F : small meteorite\n" +
                            " ☄\uFE0F☄\uFE0F : big meteorite\n" +
                            " ↓ : from above\n" +
                            " → : from the left\n" +
                            " ← : from the right\n" +
                            " ↑ : from below\n\n" +
                            "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";

                } else {
                    return "METEORIC SWARM\n" +
                            "- Leader rolls 2 dice per meteor\n" +
                            "- Small meteors: hit exposed connectors only\n" +
                            "- Can be stopped by shields (1 battery)\n" +
                            "- Large meteors: can come from any direction\n" +
                            "- Front: cannon in same column\n" +
                            "- Side/rear: cannon in same/adjacent row/column\n" +
                            "- If hit: component destroyed\n\n" +
                            "LEGEND\n" +
                            " ☄\uFE0F : small meteorite\n" +
                            " ☄\uFE0F☄\uFE0F : big meteorite\n" +
                            " ↓ : from above\n" +
                            " → : from the left\n" +
                            " ← : from the right\n" +
                            " ↑ : from below\n\n" +
                            "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";
                }

            } else if (currentCard.getText().toUpperCase().contains("COMBAT ZONE")) {
                return "COMBAT ZONE\n" +
                        "- 1st test: fewest crew loses 3 flight days\n" +
                        "- 2nd test: weakest engines lose 2 crew members\n" +
                        "- 3rd test: weakest cannons take fire\n" +
                        "- Ties: only farthest ahead takes penalty\n\n" +
                        "LEGEND\n" +
                        " ↓ xxx : fewest xxx\n" +
                        " ▼ # : # day to lose\n" +
                        " ×ʘ-ʘ # : # crew members to lose\n" +
                        " ×■ # : # cargo to lose\n" +
                        " ☄\uFE0F : small shot\n" +
                        " ☄\uFE0F☄\uFE0F : big shot\n" +
                        " ↓ : from above\n" +
                        " → : from the left\n" +
                        " ← : from the right\n" +
                        " ↑ : from below\n\n" +
                        "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";


            } else if (currentCard.getText().toUpperCase().contains("STARDUST")) {
                return "STARDUST\n" +
                        "- Each exposed connector costs 1 flight day\n" +
                        "- Count each connector only once\n" +
                        "- Players move back in reverse order\n\n" +
                        "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";

            } else if (currentCard.getText().toUpperCase().contains("SLAVERS")) {
                return "SLAVERS\n" +
                        "- If they defeat you: give up crew\n" +
                        "- You choose which humans/aliens\n" +
                        "- Combat like other enemies\n\n" +
                        "LEGEND\n" +
                        " # top left : min cannon power needed\n" +
                        " ▼ # : # day to lose\n" +
                        " $ # : # credits to gain\n" +
                        " × ʘ-ʘ # : # human crew members to lose\n\n" +
                        "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";

            } else if (currentCard.getText().toUpperCase().contains("PIRATES")) {
                return "PIRATES\n" +
                        "- If they defeat you: take cannon fire\n" +
                        "- First defeated rolls dice for all\n" +
                        "- Light fire: stopped by shields\n" +
                        "- Heavy fire: cannot be stopped\n\n" +
                        "LEGEND\n" +
                        " # top left : min cannon power needed\n" +
                        " ☄\uFE0F : small shot\n" +
                        " ☄\uFE0F☄\uFE0F : big shot\n" +
                        " ↓ : from above\n" +
                        " → : from the left\n" +
                        " ← : from the right\n" +
                        " ↑ : from below\n" +
                        " ▼ # : # day to lose\n" +
                        " $ # : # credits to gain\n\n" +
                        "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";


            } else if (currentCard.getText().toUpperCase().contains("EPIDEMIC")) {
                return "EPIDEMIC\n" +
                        "- Remove 1 crew from each occupied cabin\n" +
                        "- Only if cabin connects to another occupied cabin\n" +
                        "- Build separate cabins to avoid this\n\n" +
                        "LEGEND\n" +
                        " × ʘ-ʘ # : # human crew members to lose\n" +
                        " × ¤-¤ # : # alien members to lose\n\n" +
                        "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";


            } else if (currentCard.getText().toUpperCase().contains("SABOTAGE")) {
                return "SABOTAGE\n" +
                        "- Hits ship with smallest crew\n" +
                        "- If tied: only farthest ahead\n" +
                        "- Roll 2 dice for column and 2 for row\n" +
                        "- Maximum 3 attempts to hit\n\n" +
                        "! - Close this dialog (I know it would be easier with ESC but in this way you read it ;)";

            }

            return " ";
        }

        return " ";
    }

    /**
     * Cycles through the list of {@link ShipScene}s, removing the currently displayed
     * ship and adding the next one to the scene. This allows the player to view
     * other players' ships during the Play Card phase.
     */
    private void showNextShip() {
        ViewTUI.runLater(() -> {
            ViewTUI.printInfo("SHOW NEXT SHIP REQUESTED WITH SHOWEDSHIPS = " + showedShips);
            if(showedShips == ships.size() -1) {
                removeElement(ships.get(showedShips));
                showedShips = 0;
                addElement(ships.get(showedShips));
            }
            else {
                removeElement(ships.get(showedShips));
                showedShips++;
                addElement(ships.get(showedShips));
            }
        });
    }

    /**
     * Displays the visual representation of two dice values on the TUI.
     * <p>
     * This method first removes any existing dice display, then calculates the appropriate
     * position to center the new dice display in the interface.
     * It constructs a textual representation of the dice using the {@code createDiceDisplay} method.
     * </p>
     *
     * @param firstDice  the value of the first die (typically between 1 and 6)
     * @param secondDice the value of the second die (typically between 1 and 6)
     */
    private void displayDiceValues(int firstDice, int secondDice) {
        removeDiceDisplay();

        int diceWidth = 30;  // Increased width for two dice side by side
        int diceHeight = 7;  // Height for dice representation
        int centerX = (getWidth() - diceWidth) / 2;
        int topY = 4;

        String diceText = createDiceDisplay(firstDice, secondDice);
        TUITextDecorator diceDisplay = new TUITextDecorator(
                new TUIRect(centerX, topY, diceWidth, diceHeight,
                        TUIBuffer.FG_BLACK, TUIBuffer.BG_BLACK, true),
                diceText,
                0, 0,  // No centering offset, we handle positioning in createDiceDisplay
                TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK
        );

        diceDisplay.setIsFocusable(false);
        addElement(diceDisplay);

        this.currentDiceDisplay = diceDisplay;
    }

    /**
     * Creates a visual representation of two dice with dots based on their values
     * @param firstDice Value of first dice (1-6)
     * @param secondDice Value of second dice (1-6)
     * @return String representation of both dice
     */
    private String createDiceDisplay(int firstDice, int secondDice) {
        String[] firstDiceLines = createSingleDice(firstDice);
        String[] secondDiceLines = createSingleDice(secondDice);

        StringBuilder result = new StringBuilder();

        // Combine both dice side by side
        for (int i = 0; i < firstDiceLines.length; i++) {
            if (i > 0) result.append("\n");
            result.append(firstDiceLines[i]).append("  ").append(secondDiceLines[i]);
        }

        return result.toString();
    }

    /**
     * Creates a single dice representation with dots
     * @param value Dice value (1-6)
     * @return Array of strings representing each line of the dice
     */
    private String[] createSingleDice(int value) {
        String[] lines = new String[5];

        switch (value) {
            case 1:
                lines[0] = "┌───────────┐";
                lines[1] = "│           │";
                lines[2] = "│     ●     │";
                lines[3] = "│           │";
                lines[4] = "└───────────┘";
                break;
            case 2:
                lines[0] = "┌───────────┐";
                lines[1] = "│  ●        │";
                lines[2] = "│           │";
                lines[3] = "│        ●  │";
                lines[4] = "└───────────┘";
                break;
            case 3:
                lines[0] = "┌───────────┐";
                lines[1] = "│  ●        │";
                lines[2] = "│     ●     │";
                lines[3] = "│        ●  │";
                lines[4] = "└───────────┘";
                break;
            case 4:
                lines[0] = "┌───────────┐";
                lines[1] = "│  ●     ●  │";
                lines[2] = "│           │";
                lines[3] = "│  ●     ●  │";
                lines[4] = "└───────────┘";
                break;
            case 5:
                lines[0] = "┌───────────┐";
                lines[1] = "│  ●     ●  │";
                lines[2] = "│     ●     │";
                lines[3] = "│  ●     ●  │";
                lines[4] = "└───────────┘";
                break;
            case 6:
                lines[0] = "┌───────────┐";
                lines[1] = "│  ●     ●  │";
                lines[2] = "│  ●     ●  │";
                lines[3] = "│  ●     ●  │";
                lines[4] = "└───────────┘";
                break;
            default:
                lines[0] = "┌───────────┐";
                lines[1] = "│           │";
                lines[2] = "│     ?     │";
                lines[3] = "│           │";
                lines[4] = "└───────────┘";
                break;
        }

        return lines;
    }

    /**
     * Removes the current dice display from the scene
     */
    private void removeDiceDisplay() {
        if (currentDiceDisplay != null) {
            removeElement(currentDiceDisplay);
            currentDiceDisplay = null;
        }
    }
}