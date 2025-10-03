package org.example.gc03.Client.Views.TUI.Scenes;
import org.example.gc03.Client.ClientModelHelpers.ClientCard;
import org.example.gc03.Client.ClientModelHelpers.ClientPlayer;
import org.example.gc03.Client.ClientModels.*;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUIFormDecorator;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITextDecorator;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITitleDecorator;
import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.example.gc03.Client.Views.TUI.Components.TUIRect;
import org.example.gc03.Client.Views.TUI.Components.TUIScene;
import org.example.gc03.Client.Views.TUI.Events.ChangePhaseEvent;
import org.example.gc03.Client.Views.TUI.Events.CurrentCardEvent;
import org.example.gc03.Client.Views.TUI.Events.ErrorEvent;
import org.example.gc03.Client.Views.TUI.Events.LookAtDeckEvent;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.Client.VirtualControllers.VirtualController;
import org.example.gc03.Controller.GameCommands.GameCommandAbandonGame;
import org.example.gc03.Controller.GameCommands.GameCommandLookAtDeck;
import org.jline.terminal.Terminal;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * The {@code LookAtBoardScene} represents the game phase where players can view
 * the main game board and interact with game decks. It displays the central game board,
 * the top card of the main deck, and, for Level 1 games, provides interactive decks
 * at the bottom of the screen to view cards. A right-side panel dynamically shows
 * cards from a selected deck.
 * <p>
 * This scene extends {@link TUIScene} and manages the display and interaction
 * with board and card-related UI elements.
 * </p>
 */
public class LookAtBoardScene extends TUIScene {
    private ClientModelTUI clientModel;
    private VirtualController virtualController;
    private final Terminal terminal;
    private BoardScene boardScene; // The main game board display

    private int xDivisions;
    private int dimX ;
    private int dimY;
    private float ratio;

    private TUITextDecorator topCard; // Displays the top card of the main deck
    private TUITextDecorator[] bottomCards; // Array for interactive deck indicators at the bottom
    private TUITextDecorator[] rightPanelCards; // Array for displaying cards from a selected deck
    private int realTileWidth; // Calculated width for a single board tile
    private int realTileHeight; // Calculated height for a single board tile
    private int realBoardWidth; // Calculated width for the main board display
    private int realBoardHeight; // Calculated height for the main board display
    private int boardX; // X-coordinate for the main board's position
    private int boardY; // Y-coordinate for the main board's position
    private int cardHeight; // Calculated height for deck cards
    private int cardWidth; // Calculated width for deck cards
    short deckColor; // Color for deck-related elements
    String helpText; // Content for the help dialog

    private TUITextDecorator helpDialog; // The help dialog component
    private TUIElement helpIndicator; // The small indicator for help access
    private TUITextDecorator abandonButton;
    private TUIFormDecorator abandonDialog;

    // Event Consumers/Handlers (stored as fields for proper unsubscription)
    private Consumer<ErrorEvent> errorEventHandler;
    private Consumer<LookAtDeckEvent> lookAtDeckEventHandler;

    /**
     * Constructs a new {@code LookAtBoardScene}.
     * Initializes the scene's layout, calculates dimensions for the board and cards,
     * creates the main game board component, and sets up interactive elements for
     * decks and a help system. Subscribes to relevant client model events.
     *
     * @param clientModel The client-side model providing game state and event dispatching.
     * @param terminal The JLine {@link Terminal} instance.
     * @param vc The {@link VirtualController} for sending game commands.
     * @param x The x-coordinate of the scene's top-left corner.
     * @param y The y-coordinate of the scene's top-left corner.
     * @param width The width of the scene.
     * @param height The height of the scene.
     */
    public LookAtBoardScene(ClientModelTUI clientModel, Terminal terminal, VirtualController vc, int x, int y, int width, int height) {
        super(x, y, width, height);
        this.clientModel = clientModel;
        this.terminal = terminal;
        this.virtualController = vc;
        this.abandonButton = abandonButton;
        this.abandonDialog = abandonDialog;
        this.xDivisions = 6;
        this.dimX = (terminal.getWidth()/xDivisions)/2*4/5; // Used for general tile/card sizing
        this.ratio = (float) 5/16;
        this.dimY = (int)(terminal.getHeight()/(xDivisions*ratio))/2*4/5;

        // X-offset for board position based on game level (board size)
        int xOffset;
        if(clientModel.getLevel() == 0){
            xOffset = (terminal.getWidth() - (terminal.getWidth()/xDivisions)*5)/2; // Level 0 uses a 5-unit width base for calculation
        } else {
            xOffset = (terminal.getWidth() - (terminal.getWidth()/xDivisions)*3)/2; // Level 1 uses a 3-unit width base for calculation
        }
        int yOffset = 3*terminal.getWidth()/20; // Y-offset for board position

        calculateBoardDimensions(); // Calculate actual pixel dimensions for board and tiles
        calculateBoardPosition();   // Calculate absolute position for the board

        initHelpIndicator(); // Initialize the help indicator
        setHelpText();       // Define the help text content
        initHelpDialog();    // Initialize the help dialog component

        // Set deck color based on game level
        if(clientModel.getLevel() == 1) {
            deckColor = TUIBuffer.FG_MAGENTA;
        }else{
            deckColor = TUIBuffer.FG_BLUE;
        }

        // Initialize the main BoardScene component
        this.boardScene = new BoardScene(boardX, boardY, realBoardWidth, realBoardHeight, realTileWidth, realTileHeight, clientModel, terminal.getWidth(), terminal.getHeight());
        addElement(this.boardScene); // Add the board to the scene
        boardScene.setIsFocusable(false);

        initTopCard(); // Initialize display for the top card of the main deck
        if (clientModel.getLevel() == 1) {
            initBottomCards(); // Initialize interactive bottom decks for Level 1
        }

        // Subscribe to ErrorEvent for displaying error messages
        errorEventHandler = event -> {
            showError(event.title, event.message);
        };
        clientModel.getEventDispatcher().subscribe(ErrorEvent.class, errorEventHandler);

        this.rightPanelCards = new TUITextDecorator[3]; // Initialize array for right panel cards

        // Calculate dimensions for right panel cards
        this.cardWidth = Math.max(realTileWidth, (realTileHeight*7)/2);
        this.cardHeight = Math.max(realTileHeight * 2, ((realTileHeight*7)/2)-3);//(realTileWidth*4)/5);

        // Calculate position for right panel cards
        int panelX = boardX + realBoardWidth + 40; // Position to the right of the main board
        int startY = 4;
        int cardSpacing = 2;
        for(int i = 0; i<3; i++) {
            int cardY = startY + i * (cardHeight + cardSpacing);
            rightPanelCards[i] = new TUITextDecorator(new TUIRect(panelX, cardY, cardWidth, cardHeight, deckColor, TUIBuffer.BG_BLACK, false), "", 1, 1);
            // These cards are created but not added to the scene until `showRightPanelCards` is called by `LookAtDeckEvent`.
        }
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
     * Calculates the pixel dimensions for individual board tiles and the overall board display.
     * Dimensions are adjusted based on terminal size and game level to ensure reasonable sizing.
     */
    private void calculateBoardDimensions() {
        int availableWidth = terminal.getWidth() - 20; // Available width for board, considering margins
        int availableHeight = terminal.getHeight() - 10; // Available height for board, considering margins

        if (clientModel.getLevel() == 0) {
            realTileWidth = Math.max(8, availableWidth / 10); // Min 8, or 1/10th of available width
            realTileHeight = Math.max(4, availableHeight / 8); // Min 4, or 1/8th of available height
            realBoardWidth = 6 * realTileWidth; // Board is 6 tiles wide
            realBoardHeight = 3 * realTileHeight; // Board is 3 tiles high
        } else {
            realTileWidth = Math.max(6, availableWidth / 12); // Min 6, or 1/12th of available width
            realTileHeight = Math.max(3, availableHeight / 10); // Min 3, or 1/10th of available height
            realBoardWidth = 8 * realTileWidth; // Board is 8 tiles wide
            realBoardHeight = 4 * realTileHeight; // Board is 4 tiles high
        }

        realTileWidth = Math.min(realTileWidth, 20); // Cap tile width
        realTileHeight = Math.min(realTileHeight, 8); // Cap tile height
    }

    /**
     * Calculates the absolute top-left position for the main game board on the terminal.
     */
    private void calculateBoardPosition() {
        boardX = (terminal.getWidth() - realBoardWidth) / 2 - 50;
        boardY = (terminal.getHeight() - realBoardHeight) / 2;

        boardX = Math.max(10, boardX);
        boardY = Math.max(10, boardY);
    }

    /**
     * Initializes the display for the top card of the main deck. This card is not interactive.
     */
    private void initTopCard() {
        int cardWidth = realTileWidth*2;
        int cardHeight = realTileHeight*2;

        int cardX = boardX + (realBoardWidth - cardWidth) / 2;
        int cardY = Math.max(2, boardY - cardHeight - 15);

        topCard = new TUITextDecorator(
                new TUIRect(cardX, cardY, cardWidth, cardHeight, deckColor, TUIBuffer.BG_BLACK, false),
                "TOP CARD", cardWidth/2 - 4, cardHeight/2
        );
        topCard.setIsFocusable(false);
        addElement(topCard);
    }

    /**
     * Initializes the interactive deck indicators at the bottom of the screen for Level 1 games.
     * These elements represent individual decks that players can look into.
     */
    private void initBottomCards() {
        bottomCards = new TUITextDecorator[3];

        int cardWidth = (realTileHeight*7)/2;
        int cardHeight = cardWidth - 3;

        int cardSpacing = 10;
        int totalCardsWidth = (3 * cardWidth) + (2 * cardSpacing);

        int startX = boardX + (realBoardWidth - totalCardsWidth) / 2;
        int cardY = boardY + realBoardHeight + realTileHeight/2;

        for (int i = 0; i < 3; i++) {
            int cardX = startX + i * (cardWidth + cardSpacing);

            bottomCards[i] = new TUITextDecorator(
                    new TUIRect(cardX, cardY, cardWidth, cardHeight, deckColor, TUIBuffer.BG_BLACK, false),
                    "DECK " + (i + 1), cardWidth/2 - 3, cardHeight/2
            );

            final int deckNumber = i + 1;
            bottomCards[i].setOnSelect(() -> {
                showRightPanelCards(deckNumber);
                ViewTUI.printInfo("Selected bottom deck: " + deckNumber);
                virtualController.executeCommand(new GameCommandLookAtDeck(clientModel.getName(), deckNumber));
            });
            addElement(bottomCards[i]);
        }

        lookAtDeckEventHandler = event -> {
            for(int i = 0; i < 3; i++) {
                removeElement(rightPanelCards[i]);
            }
            if(event.canLook) {
                for (int i = 0; i < 3; i++) {
                    addElement(rightPanelCards[i]);
                }
            }
        };
        clientModel.getEventDispatcher().subscribe(LookAtDeckEvent.class, lookAtDeckEventHandler);
    }

    /**
     * Displays cards from a specified deck in the right-side panel.
     * It retrieves card data from the client model and updates the text decorators
     * in the `rightPanelCards` array.
     *
     * @param deckNumber The number of the deck to show cards from (1-indexed).
     */
    private void showRightPanelCards(int deckNumber) {
        List<Integer> deckToShowCards = clientModel.getDeck(deckNumber);
        List<ClientCard> deckToShowCardsList = new ArrayList<>();

        for(int i = 0; i < deckToShowCards.size(); i++){
            deckToShowCardsList.add(clientModel.getCards().get(deckToShowCards.get(i)));
        }

        for (int i = 0; i < 3; i++) {
            rightPanelCards[i].setText(deckToShowCardsList.get(i).getTuiRepresentation(cardWidth, cardHeight));
            rightPanelCards[i].setIsFocusable(false); // Displayed cards are not interactive here
        }
    }

    /**
     * Removes all cards from the right-side panel display.
     */
    private void removeRightPanelCards() {
        if (rightPanelCards != null) {
            for (TUITextDecorator card : rightPanelCards) {
                removeElement(card);
            }
        }
    }

    /**
     * Disposes of resources held by the scene when it is no longer active.
     * This method should unsubscribe all event listeners to prevent memory leaks.
     */
    @Override
    public void dispose() {
        clientModel.getEventDispatcher().unsubscribe(ErrorEvent.class, errorEventHandler);
        clientModel.getEventDispatcher().unsubscribe(LookAtDeckEvent.class, lookAtDeckEventHandler);
        super.dispose();
    }

    /**
     * Handles input specific to the LookAtBoardScene.
     * This includes showing/hiding the help dialog and transitioning phases (for debug).
     *
     * @param input The logical input string (e.g., "?", "x").
     */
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

        if(helpDialog != null && helpDialog.getIsFocused()){
            if (input.equals("!")) {
                helpDialog.leaveFocus();
                removeElement(helpDialog);
                setIsFocused(false);
                focus();
            }
            return;
        }

        if(input.equals("?")){
            try{
                addElement(this.helpDialog);
                this.focus(helpDialog);
            }catch (Exception e){
                showError("Error", "Could not show help dialog");
            }
            return;
        }

        if(input.equals("x")){
            removeElement(helpDialog);
            removeRightPanelCards();
            clientModel.getEventDispatcher().publish(new ChangePhaseEvent("SHIP"));
        }
        super.handleInput(input);
    }

    /**
     * Returns the main {@link BoardScene} component managed by this scene.
     * This allows other scenes (e.g., PlayCardScene) to interact with the board display.
     *
     * @return The {@link BoardScene} instance.
     */
    public BoardScene getBoardScene() {
        return boardScene;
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
                new TUIRect(terminal.getWidth() / 2 - 30, terminal.getHeight()/2 - 18, 75, 36, TUIBuffer.FG_CYAN, TUIBuffer.BG_BLACK, true),
                "COMMANDS LEGEND",
                TUIBuffer.FG_CYAN
        );

        helpDialog = new TUITextDecorator(helpElement, helpText, 2, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_CYAN);
    }

    /**
     * Defines the static text content for the help dialog, listing various commands
     * relevant to the LookAtBoard scene.
     */
    private void setHelpText(){
        helpText = "x - Change scene to ship building\n\n" +
                "DECK NAVIGATION:\n" +
                "TAB - Switch Deck" +
                "ENTER - Open selected deck\n\n\n" +

                "LEGEND:\n" +
                "CYAN board position - Available starting point\n" +
                "Color X board position - Occupied by player which color is X\n\n" +

                "CARD SYMBOLS:\n" +
                "■ : cargo\n" +
                "▼ # : # day to lose\n" +
                "$ # : # credits to gain\n" +
                "# top left : min crew needed / min cannon power needed\n" +
                "×■ # : # cargo to lose\n" +
                "☄️ : small meteorite / small shot\n" +
                "☄️☄️ : big meteorite / big shot\n" +
                "↓ : from above / fewest xxx\n" +
                "→ : from the left\n" +
                "← : from the right\n" +
                "↑ : from below\n" +
                "×ʘ-ʘ # : # crew members to lose\n" +
                "×¤-¤ # : # alien members to lose\n" +
                "↓ xxx : fewest xxx\n\n\n" +




                "? - Show this help\n" +
                "! - Close this dialog (I know it would be easier with ESC but in this\nway you read it ;)";
    }
}