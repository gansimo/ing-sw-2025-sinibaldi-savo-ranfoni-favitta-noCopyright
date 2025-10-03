package org.example.gc03.Client.ClientModels;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.beans.property.BooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import org.example.gc03.Client.ClientModelHelpers.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Orientation;
import org.example.gc03.utils.Isomorphism;
import org.example.gc03.utils.Position;

/**
 * JavaFX-based implementation of ClientModel that provides observable properties
 * and UI data binding for the graphical user interface.
 *
 * <p>This class implements the Singleton pattern and extends ClientModel to provide
 * JavaFX-specific functionality including observable properties, observable lists,
 * and Platform.runLater() calls to ensure thread-safe UI updates.</p>
 */

public class ClientModelGUI extends ClientModel {

    /** instance of the clientModel*/
    private static ClientModelGUI instance;

    /** observableList of SimpleStringProperty to update lobby*/
    private final ObservableList<StringProperty> playerProperties = FXCollections.observableArrayList(
            new SimpleStringProperty("Name: Color:"),
            new SimpleStringProperty("Name: Color:"),
            new SimpleStringProperty("Name: Color:"),
            new SimpleStringProperty("Name: Color:")
    );
    private SimpleBooleanProperty gameStarted;
    private ClientBoard clientBoard;
    private BooleanProperty updateBoard;
    private int level;
    private StringProperty errorMsg = new SimpleStringProperty("NoMessage");
    private String errorTitle;
    private String uuid;
    private StringProperty info = new SimpleStringProperty("NoInfo");
    private String infoTitle;
    private List<Integer> cardsID;
    private ObservableList<ClientTile> revealedTiles;
    private List<ClientCard> cards;
    private List<ClientTile> tiles;
    private int numPlayers;
    private ClientTile lastAddedTile;
    private ObservableList<Position> subShipRadices;
    private ObservableList<ClientAvailableGame> availGames;
    private BooleanProperty hourglassStarted;
    private SimpleBooleanProperty canLookTheDeck;
    private int period;
    private SimpleIntegerProperty currentCardID;
    private SimpleStringProperty playerName;
    private String playerUsername;
    private ObjectProperty<Color> color;
    private SimpleStringProperty state;
    private ObservableList<BoxType> availableBoxes;
    private boolean isPlanets;
    private boolean isDecisionCard;
    private List<String> decisionCards;
    private SimpleIntegerProperty credits;
    private SimpleIntegerProperty firstDice;
    private SimpleIntegerProperty secondDice;
    private SimpleIntegerProperty numOfDestroyed;

    /**
     * ClientModelGUI constructor with init of tiles, cards, popups and
     * all the other attributes
     */
    public ClientModelGUI() {
        super();
        this.state = new SimpleStringProperty("SHIP");
        this.period = -1;
        this.errorTitle = "Error";
        this.infoTitle = "Info";
        this.uuid = "noUuid";
        this.credits = new SimpleIntegerProperty(0);
        this.updateBoard = new SimpleBooleanProperty(false);
        this.hourglassStarted = new SimpleBooleanProperty(false);
        this.gameStarted = new SimpleBooleanProperty(false);
        this.canLookTheDeck = new SimpleBooleanProperty(false);
        this.revealedTiles = FXCollections.observableArrayList();
        this.tiles = ClientTileBuilder.build("/org/example/gc03/tiles.json");
        this.cards = ClientCardBuilder.build("/org/example/gc03/cardsT.json", 0);
        this.subShipRadices = FXCollections.observableArrayList();
        this.availGames = FXCollections.observableArrayList();
        currentCardID = new SimpleIntegerProperty(-1);
        this.playerName = new SimpleStringProperty(null);
        this.color = new SimpleObjectProperty<>(null);
        this.state = new SimpleStringProperty(null);
        this.availableBoxes = FXCollections.observableArrayList();
        this.isPlanets = false;
        this.isDecisionCard = false;
        //PIRATI, SCHIAVISTI, STAZIONE ABBANDONATA, NAVE ABBANDONATA, CONTRABBANDIERI
        this.decisionCards = List.of("PIRATI", "SHIAVISTI", "STAZIONE ABBANDONATA", "NAVE ABBANDONATA", "CONTRABBANDIERI");
        this.firstDice = new SimpleIntegerProperty(-1);
        this.secondDice = new SimpleIntegerProperty(-1);
        this.numOfDestroyed = new SimpleIntegerProperty(0);
    }

    /**
     * Gets the singleton instance of ClientModelGUI.
     *
     * @return the singleton instance, creating it if it doesn't exist
     */
    public static ClientModelGUI getInstance() {
        if(instance == null) {
            instance = new ClientModelGUI();
        }
        return instance;
    }

    //AVAILABLE GAMES SECTION

    /**
     * Updates the list of available games from the provided set of game information.
     * Parses each game's JSON data and adds valid games to the available games list.
     * All UI updates are performed on the JavaFX Application Thread.
     *
     * @param games set of JSON strings containing game information
     */
    public void updateGames(Set<String> games) {
        Platform.runLater(() -> {
            this.clearAvailableGames();
            for (String gameInfoJson : games) {
                System.out.println("[INFO][ClientModelGUI] avail game: " + gameInfoJson);
                try {
                    ClientAvailableGame game = parseGameInfo(gameInfoJson);
                    System.out.println("[INFO][ClientModelGUI] afterParsing isLoad: " + game.isLoadable());
                    this.addAvailableGame(game);
                } catch (Exception e) {
                    System.err.println("Error parsing game info: " + gameInfoJson);
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Clears all available games from the observable list.
     */
    private void clearAvailableGames() {
        availGames.clear();
    }

    /**
     * Adds a new available game to the observable list.
     *
     * @param availGames the ClientAvailableGame to add
     */
    private void addAvailableGame(ClientAvailableGame availGames){
        this.availGames.add(availGames);

    }

    /**
     * Gets the observable list of available games.
     *
     * @return observable list of ClientAvailableGame objects
     */
    public ObservableList<ClientAvailableGame> getAvailGames(){
        return availGames;
    }

    /**
     * Gets the number of players in the current game.
     *
     * @return the number of players
     */
    public int getNumPlayers() {
        return numPlayers;
    }

    /**
     * Sets the successful join information for the current player.
     * Updates the player name and color properties.
     * PlayerName and Color are observableProperty
     *
     * @param playerName the name of the player who joined successfully
     * @param color the color assigned to the player
     */
    public void setJoinSuccess(String playerName, Color color){
        this.playerName.set(playerName);
        this.playerUsername = playerName;
        this.color.set(color);
    }

    /**
     * Gets the observable property for the player's name.
     *
     * @return StringProperty containing the player's name
     */
    public StringProperty getPlayernameProperty(){
        return playerName;
    }


    /**
     * Adds the player to the players list and updates the player properties display.
     *
     * @param playerName the name of the player
     * @param color the color assigned to the player
     * @param level the game level
     */
    public void setPlayer(String playerName, String color, int level) {
        players.add(new ClientPlayer(playerName, color));
        Platform.runLater(() -> {
            int index = 0;

            boolean foundSlot = false;

            for (StringProperty property : playerProperties) {
                if (property.getValue().equals("Name: Color:")) {
                    foundSlot = true;
                    break;
                }
                index++;
            }

            if (foundSlot && index < playerProperties.size()) {
                playerProperties.get(index).setValue("Name: " + playerName + ", Color: " + color);
            } else {
                System.err.println("Nessuno slot vuoto disponibile per: " + playerName);
            }
            setLevel(level);
        });
        if(getPlayerByName(playerName) == null){
            ClientPlayer p = new ClientPlayer(playerName, color);
            players.add(p);
        }
    }

    /**
     * Gets the StringProperty for a specific player slot in the UI, method
     * used to update the lobby
     *
     * @param index the index of the player slot (0-3) (max num of players = 4)
     * @return StringProperty for the specified player slot, or null if index is invalid
     */
    public StringProperty playerProperty(int index) {
        if (index >= 0 && index < playerProperties.size()) {
            return playerProperties.get(index);
        }
        return null;
    }

    /**
     * Sets the game started state and updates the UI accordingly.
     *
     * @param value true if the game has started, false otherwise
     */
    public void setGameStarted(boolean value){
        Platform.runLater(() -> {
            this.gameStarted.set(value);
        });
    }

    /**
     * Gets the observable property for the game started state.
     *
     * @return BooleanProperty indicating whether the game has started
     */
    public BooleanProperty getGameStarted(){
        return this.gameStarted;
    }

    /**
     * Sets the current card by ID. Currently not implemented.
     *
     * @param id the ID of the card to set
     */
    public void setCard(int id){}


    /**
     * Loads level-specific cards and creates the client board based on the level.
     *
     * @param level the game level to set (1 for advanced, other values for basic)
     */
    public void setLevel(int level) {
        this.level = level;
        if(level == 1){
            Platform.runLater(() -> {
                List<ClientCard> lvl1Cards = ClientCardBuilder.build("/org/example/gc03/cardsL1.json", cards.size());
                this.cards.addAll(lvl1Cards);
                List<ClientCard> lvl2Cards = ClientCardBuilder.build("/org/example/gc03/cardsL2.json", cards.size());
                this.cards.addAll(lvl2Cards);
                System.out.println("[INFO][ClientModelGUI] cardsSize: "+ cards.size());}
            );
            
            this.clientBoard = new ClientBoard(level, 24);
        }
        else{
            this.clientBoard = new ClientBoard(level, 18);
        }
    }

    /**
     * Gets the current game level.
     *
     * @return the current game level
     */
    public int getLevel() {
        return level;
    }


    /**
     * Sets the picked tile for a specific player with the given orientation.
     *
     * @param pickedTileID the ID of the picked tile (-1 for no tile)
     * @param senderName the name of the player who picked the tile
     * @param orientation the orientation of the picked tile
     */
    public void setPickedTile(int pickedTileID, String senderName, Orientation orientation) {
        Platform.runLater(() -> {
            if(pickedTileID == -1){
                getPlayerByName(senderName).setPickedTile(new ClientTile(-1, "x"));
                return;
            }
            ClientTile selectedTile = new ClientTile(pickedTileID ,tiles.get(pickedTileID).getPath());
            selectedTile.setOrientation(orientation);
            selectedTile.setType(tiles.get(pickedTileID).getType());
            getPlayerByName(senderName).setPickedTile(selectedTile);
        });

    }

    //INFO AND ERROR SECTION

    /**
     * Sets an error message to be displayed in the UI.
     * as long as the message is updated, the error is shown
     *
     * @param title the title of the error message
     * @param message the error message content
     */
    public void setError(String title, String message) {
        Platform.runLater(() -> {
            //System.out.println("updating error");
            this.errorTitle = title;
            errorMsg.set(message);

        });
    }

    /**
     * Gets the title of the current error message.
     *
     * @return the error title
     */
    public String getErrorTitle(){
        return errorTitle;
    }

    /**
     * Gets the observable property for error messages.
     *
     * @return StringProperty containing the current error message
     */
    public StringProperty getError() {
        return errorMsg;
    }

    /**
     * Sets an informational message to be displayed in the UI.
     *
     * @param title the title of the information message
     * @param message the information message content
     */
    public void setInfo(String title, String message) {
        Platform.runLater(() -> {
            System.out.println("updating info");
            this.infoTitle = title;
            info.set(message);


        });
    }

    /**
     * Gets the observable property for informational messages.
     *
     * @return StringProperty containing the current info message
     */
    public StringProperty getInfo(){
        return info;
    }

    /**
     * Gets the title of the current informational message.
     *
     * @return the info message title
     */
    public String getInfoTitle(){
        return infoTitle;
    }

    //CREDITS

    /**
     * Adds credits to the player's current credit total.
     *
     * @param credits the number of credits to add
     */
    public void gainCredits(int credits){
        Platform.runLater(() -> {
            this.credits.set(this.credits.get() + credits);
        });
    }

    /**
     * Gets the observable property for the player's credits.
     *
     * @return SimpleIntegerProperty containing the player's credits
     */
    public SimpleIntegerProperty getCredits(){return this.credits;}

    /**
     * Sets whether the player can look at the deck.
     *
     * @param b true if the player can look at the deck, false otherwise
     */
    public void setCanLookTheDeck(boolean b) {
        this.canLookTheDeck.set(b);
    }

    /**
     * Gets the observable property for deck viewing permission.
     *
     * @return SimpleBooleanProperty indicating if the player can look at the deck
     */
    public SimpleBooleanProperty getCanLookTheDeck() {
        return canLookTheDeck;
    }

    /**
     * Sets the player's hand of cards.
     *
     * @param cards list of card IDs representing the player's cards
     */
    public void setCards(List<Integer> cards) {
        this.cardsID = cards;

    }

    /**
     * Gets the image path for a card at the specified index.
     *
     * @param index the index of the card
     * @return the image path for the card
     */
    public String getImagePath(int index){
        //System.out.println("[INFO][ClientModelGUI] getImagePath of cards with size: " + cards.size());
        String imgPath = cards.get(index).getImgPath();
        //System.out.println(imgPath);
        return imgPath;
    }

    /**
     * Gets the list of all client cards.
     *
     * @return list of ClientCard objects
     */
    public List<ClientCard> getCards(){
        return cards;
    }


    /**
     * Sets a benched tile for a specific player at the given index.
     * Handles special logic for tile rearrangement when removing tiles.
     *
     * @param benchedTileID the ID of the benched tile (-1 for empty slot)
     * @param index the bench position index
     * @param senderName the name of the player who benched the tile
     * @param orientation the orientation of the tile
     */
    public void setBenchedTile(int benchedTileID, int index, String senderName, Orientation orientation) {
        Platform.runLater(() -> {
            ClientTile selectedTile;
            if(benchedTileID == -1){
                selectedTile = new ClientTile(-1, "x");
                selectedTile.setOrientation(orientation);
            }
            else {
                selectedTile = new ClientTile(benchedTileID, tiles.get(benchedTileID).getPath());
                selectedTile.setOrientation(orientation);
                selectedTile.setType(tiles.get(benchedTileID).getType());
            }
            List<ObservableClientTile> bench = getPlayerByName(senderName).getBenchedTiles();
            if(index == 0 && benchedTileID == -1 && bench.get(1).getValue().getTileID() != -1) {
                ClientTile tile = new ClientTile(bench.get(1).getValue().getTileID(), bench.get(1).getValue().getPath());
                tile.setType(bench.get(1).getValue().getType());
                bench.get(0).setClientTile(tile);
                bench.get(1).setClientTile(new ClientTile(-1, "x"));
            }
            else
                getPlayerByName(senderName).getBenchedTiles().get(index).setClientTile(selectedTile);
        });
    }

    /**
     * Sets a revealed tile at the specified index with the given orientation.
     *
     * @param revealedTileID the ID of the revealed tile
     * @param index the index position for the revealed tile
     * @param orientation the orientation of the tile
     */
    // FIXME REMOVE INDEX PARAMETER
    public void setRevealedTile(int revealedTileID, int index, Orientation orientation){
        Platform.runLater(() -> {
            ClientTile selectedTile = new ClientTile(revealedTileID ,tiles.get(revealedTileID).getPath());
            selectedTile.setType(tiles.get(revealedTileID).getType());
            selectedTile.setOrientation(orientation);
            if(index >= revealedTiles.size()){
                revealedTiles.add(selectedTile);
            }
            else
                revealedTiles.set(index, selectedTile);
        });

    }

    /**
     * Removes a revealed tile from the specified index if it matches the given ID.
     *
     * @param revealedTileID the ID of the tile to remove
     * @param index the index position to remove from
     */
    public void removeRevealedTile(int revealedTileID, int index) {
        Platform.runLater(() -> {
            if(getRevealedTiles().get(index).getTileID() == revealedTileID) {
                getRevealedTiles().remove(index);
            }
        });
    }

    /**
     * Places a tile on the player's ship at the specified position.
     *
     * @param row the row position on the ship
     * @param col the column position on the ship
     * @param tileID the ID of the tile to place (-1 for empty)
     * @param senderName the name of the player placing the tile
     * @param orientation the orientation of the tile
     */
    public void setShipTile(int row, int col, int tileID, String senderName, Orientation orientation) {
        Platform.runLater(() -> {
            int column = col;
            if(level == 0){
                column++;
            }
            ClientTile selectedTile;
            if(tileID == -1){
                selectedTile = new ClientTile(-1, "x");
                selectedTile.setOrientation(orientation);
            }
            else {
                selectedTile = new ClientTile(tileID, tiles.get(tileID).getPath());
                selectedTile.setOrientation(orientation);
                selectedTile.setType(tiles.get(tileID).getType());
            }
            getPlayerByName(senderName).getShip().setTile(row, column, selectedTile);
            //getPlayerByName(senderName).getShip().setLastAddedTile(selectedTile);

        });
    }

    /**
     * Rotates a tile for the specified player, either on the ship or in hand.
     *
     * @param senderName the name of the player rotating the tile
     * @param isPlaced whether the tile is already placed on the ship
     * @param orientation the new orientation of the tile
     */
    public void rotateTile(String senderName, boolean isPlaced, Orientation orientation){
        Platform.runLater(() -> {
            if(isPlaced){
                //it means that the tile has already been added to the ship so we have to take it directly from the ship
                this.getPlayerByName(senderName).getShip().setOrientation(orientation);

            }else{
                //it means that is in the hand of the player
                this.getPlayerByName(senderName).setOrientation(orientation); //we set the new orientation
            }
        });

    }

    //BOARD
    /**
     * Updates a player's position on the game board.
     *
     * @param playerName the name of the player to update
     * @param position the new board position
     */
    public void updateBoardPosition(String playerName, int position){
        Platform.runLater(() -> {
            this.clientBoard.updateBoardPosition(playerName, position);
            this.updateBoard.set(true);
        });
    }

    /**
     * Gets the observable property for board updates.
     *
     * @return BooleanProperty indicating when the board should be updated
     */
    public BooleanProperty getUpdateBoardProperty(){
        return updateBoard;
    }

    /**
     * Sets the board update property state.
     *
     * @param updateBoard true to trigger a board update, false otherwise
     */
    public void setUpdateBoardProperty(boolean updateBoard){
        this.updateBoard.set(updateBoard);
    }

    /**
     * Gets the client board instance.
     *
     * @return the ClientBoard object
     */
    public ClientBoard getClientBoard(){return clientBoard;}


    //HOURGLASS
    /**
     * Starts the hourglass timer display.
     */
    public void startHourglass(){
        Platform.runLater(() -> {
            this.hourglassStarted.set(true);
        });

    }

    /**
     * Sets the period duration for the hourglass timer.
     *
     * @param period the period duration in appropriate time units
     */
    public void setPeriod(int period){
        this.period = period;
    }

    /**
     * Gets the current hourglass period duration.
     *
     * @return the hourglass period duration
     */
    public int getHourglassPeriod(){return period;}

    /**
     * Gets the observable property for the hourglass state.
     *
     * @return BooleanProperty indicating whether the hourglass is active
     */
    public BooleanProperty getHourglass(){
        return this.hourglassStarted;
    }

    /**
     * Gets the observable list of revealed tiles.
     *
     * @return ObservableList of revealed ClientTile objects
     */
    public ObservableList<ClientTile> getRevealedTiles(){
        return revealedTiles;
    }

    /**
     * Sets the sub-ship positions for a player.
     *
     * @param positions list of Position objects representing sub-ship radices
     * @param senderName the name of the player setting the sub-ships
     */
    public void setSubShips(List<Position> positions, String senderName) {
        Platform.runLater(() -> {
            subShipRadices.setAll(positions);
        });
    }

    /**
     * Gets the observable list of sub-ship positions.
     *
     * @return ObservableList of Position objects
     */
    public ObservableList<Position> getSubShips(){
        return subShipRadices;
    }

    /**
     * Updates alien information at the specified position for a player.
     *
     * @param position the position of the alien
     * @param alienType the type of alien
     * @param senderName the name of the player associated with the alien
     */
    public void updateAlien(Position position, AlienType alienType, String senderName) {
        Platform.runLater(() -> {getPlayerByName(senderName).getShip().updateAlien(position, alienType);});

    }

    /**
     * Gets the observable map of aliens for a specific player.
     *
     * @param playerName the name of the player
     * @return ObservableMap mapping positions to alien types
     */
    public ObservableMap<Position, AlienType> getAliens(String playerName){
        return getPlayerByName(playerName).getShip().getAliens();
    }

    /**
     * Updates the number of humans at the specified position for a player.
     *
     * @param position the position to update
     * @param numberOfHumans the number of humans at this position
     * @param senderName the name of the player associated with the humans
     */
    public void updateHumans(Position position, int numberOfHumans, String senderName) {
        Platform.runLater(() -> {getPlayerByName(senderName).getShip().updateHumans(position, numberOfHumans);});
    }

    /**
     * Gets the observable map of humans for a specific player.
     *
     * @param playerName the name of the player
     * @return ObservableMap mapping positions to human counts
     */
    public ObservableMap<Position, Integer> getHumans(String playerName){
        return getPlayerByName(playerName).getShip().getHumans();
    }

    /**
     * Updates the number of batteries at the specified position for a player.
     *
     * @param position the position to update
     * @param numberOfBatteries the number of batteries at this position
     * @param senderName the name of the player associated with the batteries
     */
    public void updateBatteries(Position position, int numberOfBatteries, String senderName) {
        Platform.runLater(() -> {getPlayerByName(senderName).getShip().updateBatteries(position, numberOfBatteries);});
    }

    /**
     * Gets the observable map of batteries for a specific player.
     *
     * @param playerName the name of the player
     * @return ObservableMap mapping positions to battery counts
     */
    public ObservableMap<Position, Integer> getBatteries(String playerName){
        return getPlayerByName(playerName).getShip().getBatteries();
    }

    /**
     * Updates the boxes at the specified position for a player.
     *
     * @param position the position to update
     * @param boxes array of box types at this position
     * @param senderName the name of the player associated with the boxes
     */
    public void updateBoxes(Position position, BoxType[] boxes, String senderName) {
        Platform.runLater(() -> {getPlayerByName(senderName).getShip().updateBoxes(position, boxes);});
    }

    /**
     * Gets the observable map of boxes for a specific player.
     *
     * @param playerName the name of the player
     * @return ObservableMap mapping positions to box type arrays
     */
    public ObservableMap<Position,BoxType[]> getBoxes(String playerName){
        return getPlayerByName(playerName).getShip().getBoxes();
    }

    /**
     * Updates the list of available boxes for a player.
     * Only updates if the sender is the current player.
     *
     * @param availableBoxes list of available box types
     * @param senderName the name of the player whose available boxes are being updated
     */
    public void updateAvailableBoxes(List<BoxType> availableBoxes, String senderName) {
        Platform.runLater(() -> {
            if(senderName.equals(playerUsername)){
                this.availableBoxes.setAll(availableBoxes);
                System.out.println(this.availableBoxes);
            }
        });
    }

    /**
     * Gets the observable list of available box types.
     *
     * @return ObservableList of BoxType objects
     */
    public ObservableList<BoxType> getAvailableBoxes(){
        return availableBoxes;
    }

    /**
     * Updates the current card for a player and sets special card flags.
     * Determines if the card is a "PIANETI" card or/and a decision card.
     *
     * @param cardID the ID of the current card
     * @param senderName the name of the player whose card is being updated
     */
    public void updateCurrentCard(int cardID, String senderName) {
        Platform.runLater(() -> {
            isPlanets = cards.get(cardID).getName().equals("PIANETI");
            //PIRATI, SCHIAVISTI, STAZIONE ABBANDONATA, NAVE ABBANDONATA, CONTRABBANDIERI
            for(String cardName : decisionCards){
                isDecisionCard = cards.get(cardID).getName().equals(cardName);
                if(isDecisionCard){
                    break;
                }
            }
            currentCardID.setValue(cardID);
        });
    }

    /**
     * Checks if the current card is a "PIANETI" (planets) card.
     *
     * @return true if the current card is a planets card, false otherwise
     */
    public boolean getIsPlanets(){
        return isPlanets;
    }

    /**
     * Checks if the current card is a decision card requiring player input.
     *
     * @return true if the current card is a decision card, false otherwise
     */
    public boolean getIsDecisionCard(){
        return isDecisionCard;
    }

    /**
     * Gets the observable property for the current card ID.
     *
     * @return SimpleIntegerProperty containing the current card ID
     */
    public SimpleIntegerProperty getCurrentCardID() {
        return currentCardID;
    }

    /**
     * Updates the current game state so that the gui can change visibility's items
     *
     * @param state the new game state string
     */
    public void updateState(String state) {
        Platform.runLater(() -> {
            this.state.setValue(state);
        });
    }

    /**
     * Gets the observable property for the game state.
     *
     * @return SimpleStringProperty containing the current game state
     */
    public SimpleStringProperty getState() {
        return state;
    }



    //DICE
    /**
     * Sets the values for both dice.
     *
     * @param firstDiceValue the value of the first dice
     * @param secondDiceValue the value of the second dice
     */
    public void setDiceValues(int firstDiceValue, int secondDiceValue) {
        Platform.runLater(() -> {
            firstDice.setValue(firstDiceValue);
            secondDice.setValue(secondDiceValue);
        });
    }

    /**
     * Gets the observable property for the second dice value.
     *
     * @return SimpleIntegerProperty containing the second dice value
     */
    public SimpleIntegerProperty getSecondDiceValue() {
        return secondDice;
    }

    /**
     * Gets the current value of the first die.
     *
     * @return the first die value
     */
    public int getFirstDiceValue() {
        return firstDice.getValue();
    }

    /**
     * Updates the number of destroyed items for a player.
     * Only updates if the sender is the current player.
     *
     * @param destroyed the number of destroyed items
     * @param senderName the name of the player whose destroyed count is being updated
     */
    public void updateDestroyed(int destroyed, String senderName) {
        Platform.runLater(() -> {
            if(senderName.equals(playerUsername)) {
                numOfDestroyed.setValue(destroyed);
            }
        });
    }

    /**
     * Gets the observable property for the number of destroyed items.
     *
     * @return SimpleIntegerProperty containing the number of destroyed items
     */
    public SimpleIntegerProperty getNumOfDestroyed() {
        return numOfDestroyed;
    }



}

