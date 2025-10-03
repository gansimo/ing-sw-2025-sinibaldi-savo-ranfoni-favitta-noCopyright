package org.example.gc03.Client.Views.TUI.Scenes;

import org.example.gc03.Client.ClientModelHelpers.ClientPlayer;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITextDecorator;
import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.example.gc03.Client.Views.TUI.Components.TUIRect;
import org.example.gc03.Client.Views.TUI.Components.TUIScene;
import org.example.gc03.Client.Views.TUI.Events.AddedTileEvent;
import org.example.gc03.Client.Views.TUI.Events.BoardUpdateEvent;
import org.example.gc03.Client.Views.TUI.Events.RotateTileEvent;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.Client.ClientModels.ClientModelTUI;
import org.example.gc03.Client.VirtualControllers.VirtualController;
import org.example.gc03.utils.Position;

import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The {@code BoardScene} represents the main game board in the Text User Interface (TUI).
 * It displays the board positions, the current location of players, and allows for navigation
 * and interaction with the board.
 * <p>
 * This scene extends {@link TUIScene} and dynamically creates a grid of {@link TUITextDecorator}
 * elements to represent each board position. It subscribes to {@link BoardUpdateEvent}s to
 * reflect player movements on the board.
 * </p>
 */
public class BoardScene extends TUIScene {
    private TUITextDecorator[] board;
    private ClientModelTUI clientModel;
    private Position lastFocus;
    private int totalPositions;
    private Map<String, Integer> playersBoardPos;
    private int terminalWidth;
    private int terminalHeight;
    private int tileWidth, tileHeight;
    int width, height;

    private Consumer<BoardUpdateEvent> boardUpdateEventHandler; // Stored for unsubscription

    /**
     * Constructs a new {@code BoardScene}.
     * Initializes the board layout based on the game level, creates board position tiles,
     * and subscribes to board update events to track player movements.
     *
     * @param xOff The x-offset of the board scene's top-left corner.
     * @param yOff The y-offset of the board scene's top-left corner.
     * @param boardWidth The width of the board display area.
     * @param boardHeight The height of the board display area.
     * @param tileWidth The calculated width for individual board tiles.
     * @param tileHeight The calculated height for individual board tiles.
     * @param clientModel The client-side model providing game state.
     * @param terminalWidth The current width of the terminal.
     * @param terminalHeight The current height of the terminal.
     */
    public BoardScene(int xOff, int yOff, int boardWidth, int boardHeight, int tileWidth, int tileHeight, ClientModelTUI clientModel, int terminalWidth, int terminalHeight) {
        super(xOff, yOff, boardWidth, boardHeight);
        this.clientModel = clientModel;

        this.tileWidth = tileWidth;
        this.tileHeight = tileHeight;

        this.width = boardWidth;
        this.height = boardHeight;

        this.terminalWidth = terminalWidth;
        this.terminalHeight = terminalHeight;
        this.playersBoardPos = new HashMap<>();

        for (ClientPlayer player : clientModel.getPlayers()) {
            playersBoardPos.put(player.getName(), player.getBoardPosition());
        }

        if(clientModel.getLevel() == 0){
            this.totalPositions = 18;
            lastFocus = new Position(0, 0);
            initTutorialBoard();
        } else if (clientModel.getLevel() == 1) {
            this.totalPositions = 24;
            lastFocus = new Position(0, 0);
            initSecondLevelBoard();
        }

        boardUpdateEventHandler = event -> {
            ViewTUI.runLater(() -> {
                String playerName = event.playerName;
                Integer oldPosition = playersBoardPos.get(playerName);
                if (oldPosition != -1 ) {
                    board[mapToAnticlockwiseIndex(oldPosition)].setBackground(TUIBuffer.BG_BLACK);
                }

                int newPosition = event.position;
                playersBoardPos.put(event.playerName, newPosition);

                if(newPosition == -1){
                    board[mapToAnticlockwiseIndex(newPosition)].setBackground(TUIBuffer.BG_BLACK);
                } else {
                    board[mapToAnticlockwiseIndex(newPosition)].setBackground(getPlayerShortColor(playerName));
                }

            });
        };
        clientModel.getEventDispatcher().subscribe(BoardUpdateEvent.class, boardUpdateEventHandler);
    }

    /**
     * Initializes the 18-position board layout for game level 0 (tutorial).
     * It creates {@link TUITextDecorator} instances for each board tile and
     * adds them to the scene.
     */
    private void initTutorialBoard() {
        this.board = new TUITextDecorator[18];

        int boardX = (terminalWidth - width) / 2 - 30;
        int boardY = (terminalHeight - height) / 2 ;

        boardX = Math.max(10, boardX);
        boardY = Math.max(10, boardY);

        int startX = boardX;
        int startY = boardY;

        for (int i = 0; i < 6; i++) {
            int posX = startX + (i) * tileWidth;
            int posY = startY;
            board[i] = createBoardTile(posX, posY, i);
        }

        for (int i = 0; i < 3; i++) {
            int posX = startX + 6 * tileWidth;
            int posY = startY + (i) * tileHeight;
            board[6 + i] = createBoardTile(posX, posY, 6 + i);
        }

        for (int i = 0; i < 6; i++) {
            int posX = startX + (6 - i) * tileWidth;
            int posY = startY + 3 * tileHeight;
            board[9 + i] = createBoardTile(posX, posY, 9 + i);
        }

        for (int i = 0; i < 3; i++) {
            int posX = startX;
            int posY = startY + (3 - i) * tileHeight;
            board[15 + i] = createBoardTile(posX, posY, 15 + i);
        }
    }

    /**
     * Initializes the 24-position board layout for game level 1.
     * It creates {@link TUITextDecorator} instances for each board tile and
     * adds them to the scene.
     */
    private void initSecondLevelBoard() {
        this.board = new TUITextDecorator[24];

        int boardX = (terminalWidth - width) / 2 - 30;
        int boardY = (terminalHeight - height) / 2 - 7;

        boardX = Math.max(10, boardX);
        boardY = Math.max(10, boardY);

        int startX = boardX;
        int startY = boardY;

        for (int i = 0; i < 8; i++) {
            int posX = startX + i * tileWidth;
            int posY = startY;
            board[i] = createBoardTile(posX, posY, i);
        }

        for (int i = 0; i < 4; i++) {
            int posX = startX + 8 * tileWidth;
            int posY = startY + (i) * tileHeight;
            board[8 + i] = createBoardTile(posX, posY, 8 + i);
        }

        for (int i = 0; i < 8; i++) {
            int posX = startX + (8 - i) * tileWidth;
            int posY = startY + 4 * tileHeight;
            board[12 + i] = createBoardTile(posX, posY, 12 + i);
        }

        for (int i = 0; i < 4; i++) {
            int posX = startX;
            int posY = startY + (4 - i) * tileHeight;
            board[20 + i] = createBoardTile(posX, posY, 20 + i);
        }
    }

    /**
     * Creates and configures a single {@link TUITextDecorator} for a board position.
     * It sets its position, dimensions, default colors, and a selection callback.
     *
     * @param posX The x-coordinate of the tile.
     * @param posY The y-coordinate of the tile.
     * @param boardPosition The logical board position index (clockwise).
     * @return The created {@link TUITextDecorator} for the board tile.
     */
    private TUITextDecorator createBoardTile(int posX, int posY, int boardPosition) {
        boardPosition = mapToAnticlockwiseIndex(boardPosition);

        TUITextDecorator board = new TUITextDecorator(
                new TUIRect(posX, posY,     tileWidth, tileHeight, TUIBuffer.FG_WHITE, getPositionShort(boardPosition), false),
                String.valueOf(boardPosition), 1, 1
        );
        addElement(board);

        int finalBoardPosition = boardPosition;

        board.setOnSelect(() -> {
            clientModel.updateBoardPosition(clientModel.getName(), finalBoardPosition);
        });

        return board;
    }

    /**
     * Retrieves the color of the player currently occupying a specific board position.
     *
     * @param boardPosition The board position to check.
     * @return The color string of the player, or {@code null} if no player is on that position.
     */
    private String getPlayerColorAtPosition(int boardPosition) {
        for (ClientPlayer player : clientModel.getPlayers()) {
            Integer playerPos = playersBoardPos.get(player.getName());
            if (playerPos != null && playerPos == boardPosition) {
                return player.getColor();
            }
        }
        return null;
    }

    /**
     * Determines the background color for a board position based on whether a player
     * is currently on it or if it's a special space (e.g., a "start" or "card" space).
     *
     * @param boardPosition The board position index (anticlockwise).
     * @return The short value representing the background color.
     */
    private short getPositionShort(int boardPosition) {
        String playerColor = getPlayerColorAtPosition(boardPosition);
        if (playerColor != null) {
            return getShortColor(playerColor);
        }

        if(boardPosition == 0 || boardPosition == 3 ||
                (clientModel.getLevel() == 0 && (boardPosition == 2 || boardPosition == 4)) ||
                (clientModel.getLevel() == 1 && (boardPosition == 5 || boardPosition == 6))) {
            return TUIBuffer.BG_CYAN;
        }

        return TUIBuffer.BG_BLACK;
    }

    /**
     * Retrieves the short color code for a given player's name.
     *
     * @param playerName The name of the player.
     * @return The short value representing the player's background color, or white if not found.
     */
    private short getPlayerShortColor(String playerName) {
        for (ClientPlayer player : clientModel.getPlayers()) {
            if (player.getName().equals(playerName)) {
                return getShortColor(player.getColor());
            }
        }
        return getShortColor(" ");
    }

    /**
     * Converts a color name string to its corresponding TUIBuffer short color code.
     *
     * @param color The color name (e.g., "RED", "BLUE").
     * @return The short value representing the background color.
     */
    private short getShortColor(String color){
        color = color.toUpperCase();

        return switch (color) {
            case "RED" -> TUIBuffer.BG_RED;
            case "YELLOW" -> TUIBuffer.BG_YELLOW;
            case "GREEN" -> TUIBuffer.BG_GREEN;
            case "BLUE" -> TUIBuffer.BG_BLUE;
            default -> TUIBuffer.BG_WHITE;
        };
    }

    /**
     * Maps a clockwise board index from the game model to an anticlockwise index
     * for display on the TUI. The mapping varies by game level.
     *
     * @param clockwiseIndex The clockwise index from the game model.
     * @return The corresponding anticlockwise display index.
     */
    private int mapToAnticlockwiseIndex(int clockwiseIndex) {
        if(clientModel.getLevel() == 0) {
            return Math.floorMod(3 - clockwiseIndex, 18);
        }
        else if (clientModel.getLevel() == 1) {
            return Math.floorMod(4 - clockwiseIndex, 24);
        }
        return (clockwiseIndex);
    }

    /**
     * Maps an anticlockwise display index back to a clockwise board index for the game model.
     * The mapping varies by game level.
     *
     * @param anticlockwiseIndex The anticlockwise display index.
     * @return The corresponding clockwise model index.
     */
    private int mapToClockwiseIndex(int anticlockwiseIndex) {
        if (clientModel.getLevel() == 0) {
            return Math.floorMod(3 - anticlockwiseIndex, 18);
        } else if (clientModel.getLevel() == 1) {
            return Math.floorMod(4 - anticlockwiseIndex, 24);
        }
        return anticlockwiseIndex;
    }

    /**
     * Sets focus to this `BoardScene`. It focuses the board tile at the `lastFocus` position.
     */
    public void focus() {
        this.setIsFocused(true);
        if (board[lastFocus.getX()] != null) {
            board[lastFocus.getX()].focus();
        }
    }

    /**
     * Removes focus from this `BoardScene`. It removes focus from the board tile at the `lastFocus` position.
     */
    public void leaveFocus() {
        this.setIsFocused(false);
        if (board[lastFocus.getX()] != null) {
            board[lastFocus.getX()].leaveFocus();
        }
    }

    /**
     * Handles input specific to the `BoardScene`, allowing navigation across board positions.
     *
     * @param input The logical input string (e.g., "w", "a", "s", "d" for movement).
     */
    public void handleInput(String input) {
        if (board[lastFocus.getX()] != null) {
            board[lastFocus.getX()].handleInput(input); // Delegate input to the currently focused tile
        }

        if (input.equals("w") || input.equals("a")) { // Move focus backward (anticlockwise)
            if (board[lastFocus.getX()] != null) {
                board[lastFocus.getX()].leaveFocus();
            }
            lastFocus = new Position((totalPositions + lastFocus.getX() - 1) % totalPositions, 0);
            ViewTUI.printInfo("Board focus moved to position: " + lastFocus.getX());
            if (board[lastFocus.getX()] != null) {
                board[lastFocus.getX()].focus();
            }
        }

        if (input.equals("s") || input.equals("d")) { // Move focus forward (clockwise)
            if (board[lastFocus.getX()] != null) {
                board[lastFocus.getX()].leaveFocus();
            }
            lastFocus = new Position((lastFocus.getX() + 1) % totalPositions, 0);
            ViewTUI.printInfo("Board focus moved to position: " + lastFocus.getX());
            if (board[lastFocus.getX()] != null) {
                board[lastFocus.getX()].focus();
            }
        }
    }

    /**
     * Disposes of resources held by the scene.
     * This method unsubscribes the {@link BoardUpdateEvent} listener to prevent memory leaks
     * when the scene is no longer active.
     */
    @Override
    public void dispose() {
        clientModel.getEventDispatcher().unsubscribe(BoardUpdateEvent.class, boardUpdateEventHandler);
        // Clean up board tiles' input callbacks
        if (board != null) {
            for (TUITextDecorator tile : board) {
                if (tile != null) {
                    tile.clearInputCallbacks();
                }
            }
        }
        super.dispose();
    }

    /**
     * Recalculates board dimensions based on current terminal size.
     * This method is intended to be called when the terminal dimensions change.
     */
    private void calculateBoardDimensions() {
        int availableWidth = terminalWidth - 40;
        int availableHeight = terminalHeight - 10;

        if (clientModel.getLevel() == 0) {
            tileWidth = Math.max(8, availableWidth / 8);
            tileHeight = Math.max(4, availableHeight / 10);
            width = 6 * tileWidth;
            height = 3 * tileHeight;
        } else {
            tileWidth = Math.max(6, availableWidth / 12);
            tileHeight = Math.max(3, availableHeight / 10);
            width = 8 * tileWidth;
            height = 4 * tileHeight;
        }

        tileWidth = Math.min(tileWidth, 20);
        tileHeight = Math.min(tileHeight, 8);
    }

    /**
     * Resizes the board scene when the terminal dimensions change.
     * This method clears the existing board elements, recalculates their positions
     * and dimensions, re-initializes the board, and restores player positions and focus.
     *
     * @param newTerminalWidth The new width of the terminal.
     * @param newTerminalHeight The new height of the terminal.
     */
    public void resizeBoardScene(int newTerminalWidth, int newTerminalHeight) {
        this.terminalWidth = newTerminalWidth;
        this.terminalHeight = newTerminalHeight;

        Position savedFocus = new Position(lastFocus.getX(), lastFocus.getY());

        if (board != null) {
            for (TUITextDecorator tile : board) {
                if (tile != null) {
                    removeElement(tile);
                }
            }
        }

        calculateBoardDimensions();

        if (clientModel.getLevel() == 0) {
            initTutorialBoard();
        } else if (clientModel.getLevel() == 1) {
            initSecondLevelBoard();
        }

        if (savedFocus.getX() < totalPositions && savedFocus.getX() >= 0) {
            lastFocus = savedFocus;
        } else {
            lastFocus = new Position(0, 0);
        }

        for (Map.Entry<String, Integer> entry : playersBoardPos.entrySet()) {
            String playerName = entry.getKey();
            Integer position = entry.getValue();
            if (position != null && position != -1) {
                int mappedPosition = mapToAnticlockwiseIndex(position);
                if (mappedPosition < board.length && board[mappedPosition] != null) {
                    board[mappedPosition].setBackground(getPlayerShortColor(playerName));
                }
            }
        }

        if (this.getIsFocused()) {
            if (board[lastFocus.getX()] != null) {
                board[lastFocus.getX()].focus();
            }
        }
    }
}