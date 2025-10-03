package org.example.gc03.Client.ClientModels;

import javafx.application.Platform;
import org.example.gc03.Client.ClientModelHelpers.*;
import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Events.*;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Orientation;
import org.example.gc03.utils.Position;

import java.util.*;

/**
 * {@code ClientModelTUI} extends {@link ClientModel} and provides a specific implementation
 * for the Text User Interface (TUI) client. It manages the game state, player information,
 * and handles events related to the TUI, dispatching them to relevant components.
 */
public class ClientModelTUI extends ClientModel {
    /**The event dispatcher responsible for publishing TUI-specific events.*/
    private final TUIEventDispatcher eventDispatcher = new TUIEventDispatcher();
    /** A list of available games that the client can join.*/
    private List<ClientAvailableGame> availableGames;
    /** The current level of the game. Initialized to -1, indicating no level set yet.*/
    private int level;
    /** A list of all game tiles.*/
    private List<ClientTile> tiles;
    /** A list of all game cards.*/
    private List<ClientCard> cards;
    /** The name of the current player.*/
    private String playerName;
    /** The color assigned to the current player.*/
    private Color color;
    /** A list of tiles that have been revealed during gameplay.*/
    private List<ClientTile> revealedTiles;
    /** The state of the match */
    private String state;


    /**
     * Constructs a new {@code ClientModelTUI}.
     * Initializes available games, revealed tiles, loads tiles from a JSON file,
     * and loads cards from another JSON file. The game level is initially set to -1.
     */
    public ClientModelTUI() {
        this.availableGames = new ArrayList<>();
        this.revealedTiles = new ArrayList<>();
        this.tiles = ClientTileBuilder.build("/org/example/gc03/tiles.json");
        this.cards = ClientCardBuilder.build("/org/example/gc03/cardsT.json", 0);
        this.level = -1;
    }

    /**
     * Returns the {@link TUIEventDispatcher} associated with this client model.
     *
     * @return The TUI event dispatcher.
     */
    public TUIEventDispatcher getEventDispatcher() {
        return eventDispatcher;
    }

    /**
     * Sets the player's name and color upon successful game joining.
     * Publishes a {@link JoinSuccessEvent} to notify the TUI.
     *
     * @param playerName The name of the player.
     * @param color      The color assigned to the player.
     */
    public void setJoinSuccess(String playerName, Color color) {
        this.playerName = playerName;
        this.color = color;
        ViewTUI.printInfo("[CLIENT MODEL] GAME JOINED SUCCESSFULLY");
        eventDispatcher.publish(new JoinSuccessEvent());
    }

    /**
     * Publishes an {@link ErrorEvent} with the given title and message.
     * This method is an override from {@link ClientModel}.
     *
     * @param title   The title of the error.
     * @param message The error message.
     */
    @Override
    public void setError(String title, String message) {
        if(uuid != null && message.contains("If you want to resume this match use the saved id")) {
            message += "\n" + uuid;
        }

        eventDispatcher.publish(new ErrorEvent(title, message));
    }

    /**
     * Publishes an {@link InfoEvent} with the given title and message.
     * This method is an override from {@link ClientModel}.
     *
     * @param title   The title of the information.
     * @param message The information message.
     */
    @Override
    public void setInfo(String title, String message) {
        eventDispatcher.publish(new InfoEvent(title, message));
    }

    /**
     * Updates the current game state (phase) and publishes a {@link ChangePhaseEvent}.
     *
     * @param state The new state/phase of the game.
     */
    public void updateState(String state) {
        this.state = state;
        eventDispatcher.publish(new ChangePhaseEvent(state));
    }

    /**
     * Get the state of the match
     */
    public String getState() {
        return state;
    }

    /**
     * Placeholder method for gaining credits.
     * This method is an override from {@link ClientModel}.
     *
     * @param credits The number of credits gained.
     */
    @Override
    public void gainCredits(int credits) {
        getPlayerByName(playerName).getShip().getEventDispatcher().publish(new CreditsEvent(credits));
    }

    /**
     * Placeholder method for setting cards.
     * This method is an override from {@link ClientModel}.
     *
     * @param cards A list of card IDs.
     */
    @Override
    public void setCards(List<Integer> cards) {
        // This method does nothing, as cards are managed by ClientCardBuilder and updated via setCard
    }

    /**
     * Returns the list of client cards.
     * This method is an override from {@link ClientModel}.
     *
     * @return A list of {@link ClientCard} objects.
     */
    @Override
    public List<ClientCard> getCards() {
        return cards;
    }

    /**
     * Updates the alien type at a specific position on a player's ship.
     * Publishes a {@link CrewEvent} if the tile is found.
     * This method is an override from {@link ClientModel}.
     *
     * @param position  The position where the alien is updated.
     * @param alienType The new type of alien.
     * @param playerName The name of the player whose ship is being updated.
     */
    @Override
    public void updateAlien(Position position, AlienType alienType, String playerName) {
        ViewTUI.printInfo("ALIEN UPDATE CLIENTMODEL");
        int col = position.getY();
        if(level == 0){
            col++;
        }
        ClientTile cabin = getPlayerByName(playerName).getShip().getTile(position.getX(), col);
        if(cabin != null && alienType != null) {
            cabin.setAlien(alienType);
            getPlayerByName(playerName).getShip().getEventDispatcher().publish(new CrewEvent(new Position(position.getX(), col), cabin));

        }
    }

    @Override
    public void updateHumans(Position position, int numberOfHumans, String playerName) {
        int col = position.getY();
        if(level == 0){
            col++;
        }
        ClientTile cabin = getPlayerByName(playerName).getShip().getTile(position.getX(), col);
        if(cabin != null) {
            cabin.setHumanCrew(numberOfHumans);
            getPlayerByName(playerName).getShip().getEventDispatcher().publish(new CrewEvent(new Position(position.getX(), col), cabin));

        }
    }

    /**
     * Updates the number of batteries at a specific position on a player's ship.
     * Publishes an {@link UpdateBatteriesEvent} if the tile is found.
     * This method is an override from {@link ClientModel}.
     *
     * @param position  The position where the batteries are updated.
     * @param batteries The new number of batteries.
     * @param playerName The name of the player whose ship is being updated.
     */
    @Override
    public void updateBatteries(Position position, int batteries, String playerName) {
        int col = position.getY();
        if(level == 0){
            col++;
        }
        ClientTile batteryComponent = getPlayerByName(playerName).getShip().getTile(position.getX(), col);
        if(batteryComponent != null) {
            batteryComponent.updateBatteries(batteries);
            getPlayerByName(playerName).getShip().getEventDispatcher().publish(new UpdateBatteriesEvent(new Position(position.getX(), col), batteryComponent));
        }
    }

    /**
     * Updates the boxes at a specific position on a player's ship.
     * Publishes a {@link BoxEvent} if the tile is found.
     * This method is an override from {@link ClientModel}.
     *
     * @param position   The position where the boxes are updated.
     * @param b          An array of {@link BoxType} representing the new boxes.
     * @param playerName The name of the player whose ship is being updated.
     */
    @Override
    public void updateBoxes(Position position, BoxType[] b, String playerName) {
        int col = position.getY();
        if(level == 0){
            col++;
        }
        ClientTile cargoHold = getPlayerByName(playerName).getShip().getTile(position.getX(), col);
        if(cargoHold != null) {
            cargoHold.setBox(b);
            getPlayerByName(playerName).getShip().getEventDispatcher().publish(new BoxEvent(new Position(position.getX(), col), cargoHold));
        }
    }

    /**
     * Updates the list of available games. Iterates through the provided game strings,
     * parses them into {@link ClientAvailableGame} objects, and adds them to the list.
     * Publishes an {@link AvailableGamesUpdatedEvent}.
     * This method is an override from {@link ClientModel}.
     *
     * @param games A set of strings, each representing an available game.
     */
    @Override
    public void updateGames(Set<String> games) {
        for(String game : games) {
            this.availableGames.add(parseGameInfo(game));
        }
        eventDispatcher.publish(new AvailableGamesUpdatedEvent(this.availableGames));
    }

    /**
     * Starts the hourglass timer by publishing an {@link HourglassEvent}.
     * This method is an override from {@link ClientModel}.
     */
    /*HOURGLASS*/
    @Override
    public void startHourglass() {
        eventDispatcher.publish(new HourglassEvent());
    }

    /**
     * Sets the period for the hourglass timer and publishes an {@link HourglassEvent}
     * with the period converted to milliseconds.
     * This method is an override from {@link ClientModel}.
     *
     * @param period The period in seconds.
     */
    @Override
    public void setPeriod(int period) {
        eventDispatcher.publish(new HourglassEvent(period * 1000));
    }

    /**
     * Returns the current hourglass period. Currently returns 0.
     * This method is an override from {@link ClientModel}.
     *
     * @return The hourglass period (currently 0).
     */
    @Override
    public int getHourglassPeriod() {
        return 0;
    }

    /**
     * Sets whether the player can look at the deck and publishes a {@link LookAtDeckEvent}.
     * This method is an override from {@link ClientModel}.
     *
     * @param b True if the player can look at the deck, false otherwise.
     */
    /*LOOK AT DECK*/
    @Override
    public void setCanLookTheDeck(boolean b) {
        eventDispatcher.publish(new LookAtDeckEvent(b));
    }

    /**
     * Method for setting dice values.
     * This method is an override from {@link ClientModel}.
     *
     * @param firstDiceValue  The value of the first dice
     * @param secondDiceValue The value of the second dice
     */
    @Override
    public void setDiceValues(int firstDiceValue, int secondDiceValue) {
        eventDispatcher.publish(new DiceEvent(firstDiceValue, secondDiceValue));
    }

    /**
     * Updates the available boxes and publishes an {@link AvailableBoxesEvent}.
     * This method is an override from {@link ClientModel}.
     *
     * @param boxes      A list of available {@link BoxType} objects.
     * @param senderName The name of the sender.
     */
    @Override
    public void updateAvailableBoxes(List<BoxType> boxes, String senderName) {
        getPlayerByName(senderName).getShip().getEventDispatcher().publish(new AvailableBoxesEvent(boxes));
    }

    /**
     * Updates the number of destroyed tiles.
     * This method is an override from {@link ClientModel}.
     *
     * @param destroyed  The number of destroyed items.
     * @param senderName The name of the sender.
     */
    @Override
    public void updateDestroyed(int destroyed, String senderName) {
        getPlayerByName(senderName).getShip().getEventDispatcher().publish(new DestroyedTilesEvent(destroyed));
    }

    /**
     * Sets up a new player in the client model. If the game level hasn't been set yet,
     * it initializes the cards based on the provided level. Adds the new player to the
     * list of players and publishes a {@link LobbyUpdateEvent}.
     *
     * @param playerName The name of the player.
     * @param color      The color string for the player.
     * @param level      The game level.
     */
    public void setPlayer(String playerName, String color, int level){
        if(this.level == -1){
            this.level = level;
            initCards();
        }
        players.add(new ClientPlayer(playerName, color));
        eventDispatcher.publish(new LobbyUpdateEvent(players));
    }

    /**
     * Initializes the game cards based on the current {@code level}.
     * If the level is 1, it loads cards from specific JSON files for level 1 and level 2,
     * and initializes the three card decks as empty lists.
     */
    private void initCards() {
        ViewTUI.printInfo("cards initialization");
        if(level == 1) { // Assuming level 1 implies loading all cards for the game
            List<ClientCard> lvl1Cards = ClientCardBuilder.build("/org/example/gc03/cardsL1.json", cards.size());
            cards.addAll(lvl1Cards);
            List<ClientCard> lvl2Cards = ClientCardBuilder.build("/org/example/gc03/cardsL2.json", cards.size());
            cards.addAll(lvl2Cards);
        }
    }

    /**
     * Sets the game started status and publishes a {@link GameStartedEvent} with the current level.
     *
     * @param value True if the game has started, false otherwise.
     */
    public void setGameStarted(boolean value){
        ViewTUI.printInfo("[CLIENT MODEL] GAME STARTED");
        eventDispatcher.publish(new GameStartedEvent(this.level));
    }

    /**
     * Sets the current card by its ID and publishes a {@link CurrentCardEvent}.
     *
     * @param clientCardID The ID of the card to be set as current.
     */
    public void setCard(int clientCardID){
        eventDispatcher.publish(new CurrentCardEvent(cards.get(clientCardID)));
    }

    /**
     * Placeholder method for setting the game level. Currently does nothing as the level is
     * set during player initialization.
     * This method is an override from {@link ClientModel}.
     *
     * @param level The game level.
     */
    @Override
    public void setLevel(int level){}

    /**
     * Returns the current game level.
     * This method is an override from {@link ClientModel}.
     *
     * @return The current game level.
     */
    @Override
    public int getLevel(){
        return level;
    }

    /**
     * Sets the picked tile for a specific player. If {@code pickedTileID} is -1,
     * it resets the picked tile. Publishes a {@link PickedTileEvent} or {@link ResetPickedEvent}.
     * This method is an override from {@link ClientModel}.
     *
     * @param pickedTileID The ID of the picked tile, or -1 to reset.
     * @param senderName   The name of the player who picked the tile.
     * @param orientation  The orientation of the picked tile.
     */
    @Override
    public void setPickedTile(int pickedTileID, String senderName, Orientation orientation) {
        if(senderName.equals(playerName)) {
            if (pickedTileID != -1) {
                // Set the orientation of the tile before setting it as picked
                ClientTile pickedTile = tiles.get(pickedTileID);
                pickedTile.setOrientation(orientation);
                getPlayerByName(senderName).setPickedTile(pickedTile);
                eventDispatcher.publish(new PickedTileEvent(getPlayerByName(senderName).getPickedTile()));
            } else {
                eventDispatcher.publish(new ResetPickedEvent());
            }

        }
    }

    /**
     * Sets a benched tile for the current player's ship at a given index.
     * If {@code benchedTileID} is -1, it clears the benched tile at that index.
     * Publishes a {@link BenchEvent}.
     * This method is an override from {@link ClientModel}.
     *
     * @param benchedTileID The ID of the benched tile, or -1 to clear.
     * @param index         The index in the bench where the tile is placed.
     * @param senderName    The name of the player benching the tile.
     * @param orientation   The orientation of the benched tile.
     */
    @Override
    public void setBenchedTile(int benchedTileID, int index, String senderName, Orientation orientation) {
        if(benchedTileID != -1) {
            ClientTile benched = tiles.get(benchedTileID);
            benched.setOrientation(orientation);
            getPlayerByName(playerName).getShip().getEventDispatcher().publish(new BenchEvent(benched, index));
        }
        else {
            getPlayerByName(playerName).getShip().getEventDispatcher().publish(new BenchEvent(null, index));
        }

    }

    /**
     * Sets a revealed tile at a given index. Adds the tile to the {@code revealedTiles} list.
     * Publishes a {@link RevealedTileEvent}.
     * This method is an override from {@link ClientModel}.
     *
     * @param revealedTileID The ID of the revealed tile, or -1 if no tile is revealed.
     * @param index          The index where the tile is revealed.
     * @param orientation    The orientation of the revealed tile.
     */
    @Override
    public void setRevealedTile(int revealedTileID, int index, Orientation orientation) {
        if(revealedTileID != -1) {
            ClientTile revealed = tiles.get(revealedTileID);
            revealed.setOrientation(orientation);
            revealedTiles.add(revealed);
            eventDispatcher.publish(new RevealedTileEvent(revealed, index));
        }
    }

    /**
     * Removes a revealed tile at a specific index by publishing a {@link RevealedTileEvent}
     * with a null tile.
     * This method is an override from {@link ClientModel}.
     *
     * @param revealedTileID The ID of the tile to be removed (unused in this implementation).
     * @param index          The index from which the tile is removed.
     */
    @Override
    public void removeRevealedTile(int revealedTileID, int index) {
        // The revealedTileID parameter is not used here, as the action is based on index.
        eventDispatcher.publish(new RevealedTileEvent(null, index));
    }

    /**
     * Sets a tile on a player's ship at the specified row and column.
     * If {@code tileID} is -1, it clears the tile at that position.
     * Adjusts the column for level 0 games. Publishes an {@link AddedTileEvent} and a {@link ResetPickedEvent}.
     *
     * @param row         The row where the tile is to be placed.
     * @param col         The column where the tile is to be placed.
     * @param tileID      The ID of the tile to be placed, or -1 to clear.
     * @param senderName  The name of the player whose ship is being updated.
     * @param orientation The orientation of the tile.
     */
    public void setShipTile(int row, int col, int tileID, String senderName, Orientation orientation){
        if(level == 0){ // Special adjustment for level 0 game, likely related to ship layout
            col++;
        }
        if(tileID != -1) {
            ClientTile picked = tiles.get(tileID);
            picked.setOrientation(orientation);
            getPlayerByName(senderName).getShip().setTile(row, col, picked);
            //eventDispatcher.publish(new AddedTileEvent(row, col, picked));
        }
        else{
            getPlayerByName(senderName).getShip().setTile(row, col, null);
            //eventDispatcher.publish(new AddedTileEvent(row, col, null));
        }
        if(senderName.equals(playerName)){
            eventDispatcher.publish(new ResetPickedEvent());
        }

    }

    /**
     * Sets the sub-ship radices (root positions) for a player's ship.
     * Publishes a {@link SubShipEvent}.
     * This method is an override from {@link ClientModel}.
     *
     * @param radices    A list of {@link Position} objects representing the sub-ship radices.
     * @param senderName The name of the player whose sub-ships are being set.
     */
    @Override
    public void setSubShips(List<Position> radices, String senderName) {
        getPlayerByName(senderName).getShip().getEventDispatcher().publish(new SubShipEvent(radices));
    }

    /**
     * Rotates either a currently picked tile or a tile on the ship.
     * If {@code isPlaced} is false, it rotates the picked tile and publishes a {@link RotateTileEvent}.
     * If {@code isPlaced} is true, it rotates the last added tile on the player's ship and publishes
     * a {@link RotateTileEvent} with details of the rotated ship tile.
     *
     * @param senderName  The name of the player performing the rotation.
     * @param isPlaced    True if the tile is already placed on the ship, false if it's a picked tile.
     * @param orientation The new orientation for the tile.
     */
    public void rotateTile(String senderName, boolean isPlaced, Orientation orientation){
        if (!isPlaced){
            ClientTile picked = getPlayerByName(senderName).getPickedTile();
            if (picked != null) { // Ensure there is a picked tile before rotating
                picked.setOrientation(orientation);
                getPlayerByName(senderName).getShip().getEventDispatcher().publish(new RotateTileEvent(picked));
            }
        }
        else{
            // This assumes getPlayerByName().getShip().getLastAddedTile() returns a non-null value
            // and that getLastAddedPos() is correctly set.
            getPlayerByName(senderName).getShip().setOrientationTUI(orientation);
            getPlayerByName(senderName).getShip().getEventDispatcher().publish(new RotateTileEvent(getPlayerByName(senderName).getShip().getLastAddedTile().getValue(), getPlayerByName(senderName).getShip().getLastAddedPos().getX(), getPlayerByName(senderName).getShip().getLastAddedPos().getY()));
        }

    }

    /**
     * Updates a player's position on the game board and publishes a {@link BoardUpdateEvent}.
     *
     * @param playerName The name of the player whose board position is updated.
     * @param position   The new board position.
     */
    public void updateBoardPosition(String playerName, int position){
        getPlayerByName(playerName).setBoardPosition(position);

        eventDispatcher.publish(new BoardUpdateEvent(position, playerName));
    }

    /**
     * Returns the list of available games.
     *
     * @return A list of {@link ClientAvailableGame} objects.
     */
    public List<ClientAvailableGame> getAvailableGames() {
        return this.availableGames;
    }

    /**
     * Returns the name of the current player.
     *
     * @return The player's name.
     */
    public String getName() {
        return this.playerName;
    }

    /**
     * Returns the color assigned to the current player.
     *
     * @return The player's {@link Color}.
     */
    public Color getColor(){
        return color;
    }

    /**
     * Creates and returns a default "Cabin" tile that acts as a center tile.
     * This tile has four universal junctions and its color is determined by the player's color.
     *
     * @param playerName The name of the player for whom to get the center tile (used for color).
     * @return A {@link ClientTile} representing the center cabin.
     */
    public ClientTile getCenter(String playerName) {
        List<Junction> junctions = new ArrayList<>();
        junctions.add(Junction.UNIVERSAL);
        junctions.add(Junction.UNIVERSAL);
        junctions.add(Junction.UNIVERSAL);
        junctions.add(Junction.UNIVERSAL);
        // The tile ID is 0, empty string for path, "Cabin" for type, all universal junctions.
        // No alien, human crew, or boxes are set initially.
        return new ClientTile(0, "", "Cabin",  junctions,null, null, null, ClientTileBuilder.getTileColor("Cabin", true,  Color.valueOf(getPlayerByName(playerName).getColor())));
    }

    /**
     * Updates the current card displayed to the player.
     * Publishes a {@link CurrentCardEvent} if the card is found.
     *
     * @param currentCardID The ID of the card to set as current.
     * @param playerName    The name of the player (unused in this method's logic).
     */
    public void updateCurrentCard(int currentCardID, String playerName) {
        ClientCard card = cards.get(currentCardID);
        if(card != null) {
            eventDispatcher.publish(new CurrentCardEvent(card));
        }
    }



    /**
     * Returns the TUI buffer background color code corresponding to the player's color.
     *
     * @return A short integer representing the TUI background color.
     */
    public short getShortColor(){
        return switch (color) {
            case RED -> TUIBuffer.BG_RED;
            case YELLOW -> TUIBuffer.BG_YELLOW;
            case GREEN -> TUIBuffer.BG_GREEN;
            case BLUE -> TUIBuffer.BG_BLUE;
            default -> TUIBuffer.BG_WHITE;
        };
    }
}
