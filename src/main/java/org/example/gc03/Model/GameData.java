package org.example.gc03.Model;

//import org.example.gc03.Client.ClientCommands.ClientCommandUpdateBoard;
import org.example.gc03.Client.ClientCommands.ClientCommand;
import org.example.gc03.Client.ClientCommands.ClientCommandShowError;
import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateBoard;
import org.example.gc03.Model.Save.GameSaver;
import org.example.gc03.Model.Boards.Board;
import org.example.gc03.Model.Boards.SecondLevelBoard;
import org.example.gc03.Model.Boards.TutorialBoard;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Cards.CardBuilder;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.Model.Tiles.TileBuilder;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core game data management class that handles all game state information including players,
 * cards, tiles, game board, and game flow control.
 *
 * <p>This class serves as the central repository for game state and provides methods to:
 * <ul>
 *   <li>Initialize and configure games at different levels</li>
 *   <li>Manage player collections and their states</li>
 *   <li>Handle card decks and tile management</li>
 *   <li>Control game flow and turn management</li>
 *   <li>Provide game persistence through GameSaver</li>
 * </ul>
 *
 * <p>The class supports multiple game levels:
 * <ul>
 *   <li>Level 0: Tutorial mode with unlimited time</li>
 *   <li>Level 1: Standard game with time constraints and multiple card decks</li>
 * </ul>
 *
 */
public class GameData{
    /** List of players in the current game, ordered by play sequence */
    protected List<Player> players;

    /** List of cards currently in play */
    protected List<Card> cards;

    /** Game timer and time management system */
    protected Hourglass hourglass;

    /** Array of card decks for multi-level gameplay */
    protected List<Card>[] decks;

    /** Collection of tiles not yet revealed to players */
    protected List<Tile> hiddenTiles;

    /** Collection of tiles that have been revealed during gameplay */
    protected List<Tile> revealedTiles;

    /** The current game board instance */
    protected Board gameBoard;

    /** Current game difficulty level */
    protected int level;

    /** Total number of players in the game */
    protected int numOfPlayers;

    /** Unique identifier for this game session */
    protected UUID uuid;

    /** Game state persistence manager */
    protected GameSaver gameSaver;

    /** Flag indicating whether the game has been started */
    private boolean isStarted;

    /** Random seed used for deterministic randomization */
    private long seed;

    /** Dice instance for random number generation */
    private Dice dice;

    /**
     * Creates a new GameData instance with automatically generated seed.
     *
     * <p>This constructor initializes a new game with current system time as the random seed,
     * ensuring different game experiences while maintaining reproducibility for reloading.
     *
     * @param level the game difficulty level (0 for tutorial, 1 for standard game)
     * @param numOfPlayers the total number of players expected in this game
     * @param uuid unique identifier for this game session
     * @param gameSaver persistence manager for saving/loading game state
     */
    public GameData(int level, int numOfPlayers, UUID uuid, GameSaver gameSaver) {
        long seed = System.currentTimeMillis();
        this.isStarted = false;
        init(level, numOfPlayers, uuid, gameSaver, seed, new Dice(seed), 0, 0);
    }

    /**
     * Creates a GameData instance from saved game state.
     *
     * <p>This constructor is used when restoring a previously saved game,
     * allowing continuation of gameplay with preserved random state and timer information.
     *
     * @param level the game difficulty level
     * @param numOfPlayers the total number of players in the game
     * @param uuid unique identifier for this game session
     * @param gameSaver persistence manager for game state
     * @param seed the random seed used in the original game
     * @param dice the dice instance with preserved state
     * @param hourglassUsages number of times the hourglass has been used
     * @param remainSeconds remaining seconds on the game timer
     */
    public GameData(int level, int numOfPlayers, UUID uuid, GameSaver gameSaver, long seed, Dice dice, int hourglassUsages, int remainSeconds) {
        init(level, numOfPlayers, uuid, gameSaver, seed, dice, hourglassUsages, remainSeconds);
    }

    /**
     * Internal initialization method that sets up the complete game state.
     *
     * <p>This method handles:
     * <ul>
     *   <li>Loading and shuffling cards based on game level</li>
     *   <li>Setting up appropriate game board (Tutorial or SecondLevel)</li>
     *   <li>Configuring timer constraints</li>
     *   <li>Initializing tile collections</li>
     *   <li>Setting up card decks for advanced levels</li>
     * </ul>
     *
     * @param level the game difficulty level
     * @param numOfPlayers total number of expected players
     * @param uuid unique game session identifier
     * @param gameSaver game state persistence manager
     * @param seed random seed for deterministic behavior
     * @param dice dice instance for random generation
     * @param hourglassUsages number of hourglass uses (for restored games)
     * @param remainSeconds remaining timer seconds (for restored games)
     */
    private void init(int level, int numOfPlayers, UUID uuid, GameSaver gameSaver, long seed, Dice dice, int hourglassUsages, int remainSeconds) {
        this.level = level;
        this.uuid = uuid;
        this.gameSaver = gameSaver;
        this.numOfPlayers = numOfPlayers;
        this.players = new ArrayList<>();
        this.seed = seed;
        this.dice = dice;
        Random sequence = new Random(this.seed);

        cards = CardBuilder.build("/org/example/gc03/cardsT.json", 0);
        Collections.shuffle(cards, sequence);
        hiddenTiles = TileBuilder.build("/org/example/gc03/tiles.json");
        Collections.shuffle(hiddenTiles, sequence);
        revealedTiles = new ArrayList<>();

        this.level = level;
        this.decks = new List[4];
        if(level == 0) {
            this.hourglass = new Hourglass(-1);
            gameBoard = new TutorialBoard();
        } else if (level == 1) {
            this.hourglass = new Hourglass(100, hourglassUsages, remainSeconds);

            List<Card> lvl1Cards = CardBuilder.build("/org/example/gc03/cardsL1.json", cards.size());
            lvl1Cards.addAll(cards);
            List<Card> lvl2Cards = CardBuilder.build("/org/example/gc03/cardsL2.json", lvl1Cards.size());

            /*Card abandonedShip = lvl1Cards.get(10);
            Card abandonedStation = lvl2Cards.get(3);
            Card contrabbandieri = lvl2Cards.get(1);
            Card meteoriteTest = lvl2Cards.get(7);
            Card warZone = lvl2Cards.get(17);
            Card schiavisti = lvl2Cards.get(2);
            Card pirati = lvl1Cards.get(0);
            Card epidemia = lvl2Cards.get(12);
            Card polvereStellare = lvl2Cards.get(16);
            Card planets = lvl2Cards.get(8);
            Card openSpace = lvl2Cards.get(13);

            //Card planets2 = lvl2Cards.get(9);
            //Card planets3 = lvl2Cards.get(10);*/

            Collections.shuffle(lvl1Cards, sequence);
            Collections.shuffle(lvl2Cards, sequence);
            this.decks = new List[4];
            cards.clear();
            for (int i = 0; i < 4; i++) {
                decks[i] = new ArrayList<>();
                decks[i].add(lvl2Cards.removeFirst());
                decks[i].add(lvl2Cards.removeFirst());
                decks[i].add(lvl1Cards.removeFirst());
                cards.addAll(decks[i]);
            }
            while(cards.getFirst().getLevel() != this.level) {
                Collections.shuffle(cards, sequence);
            }
            //cards.set(0, planets);
            //cards.set(1, openSpace);
            /*cards.set(2, meteoriteTest3);
            cards.set(3, meteoriteTest4);
            //cards.set(3, contrabbandieri);
            cards.set(5, schiavisti);
            cards.set(1, pirati);
            cards.set(7, meteoriteTest);
            //cards.set(2, epidemia);
            //cards.set(1, polvereStellare);
            //cards.set(0, warZone);
            cards.set(0, abandonedShip);
            cards.set(1, epidemia);*/
            gameBoard = new SecondLevelBoard();
        }
        this.hourglass.setSaver(gameSaver);
    }

    public long getSeed() {
        return seed;
    }

    /**
     * Returns all cards and decks in the current game.
     *
     * <p>The returned array structure depends on the game level:
     * <ul>
     *   <li>Level 0 (Tutorial): Returns array with single element containing all cards</li>
     *   <li>Level 1: Returns array where first element is all cards, remaining elements are individual decks</li>
     * </ul>
     *
     * @return array of card lists where index 0 contains all cards, indices 1-4 contain individual decks (level 1+ only)
     */
    public List<Card>[] getCardsAndDecks(){
        List<Card>[] res;
        if(level == 0) {
            //there are no decks, only cards
            res = new List[1];
            res[0] = this.cards;
        }else{
            //first List is the array of all the cards, the other are the decks
            res = new List[5];
            res[0] = this.cards;
            for(int i=1; i<5; i++){
                res[i] = this.decks[i-1];
            }
        }
        return res;
    }

    /**
     * Gets the unique identifier for this game session.
     *
     * @return the UUID assigned to this game instance
     */
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Gets the hourglass timer instance for this game.
     *
     * @return the Hourglass object managing game timing
     */
    public Hourglass getHourglass() {
        return hourglass;
    }

    /**
     * Gets all players in the game regardless of their current state.
     *
     * @return immutable list of all players in the game
     */
    public List<Player> getAllPlayers() {
        return players;
    }

    /**
     * Gets only the players who are still alive in the game.
     *
     * @return filtered list containing only living players
     */
    public List<Player> getAlivePlayers() {
        return players.stream().filter(player -> player.isAlive()).collect(Collectors.toList());
    }

    /**
     * Gets players who haven't completed their current turn.
     *
     * @return filtered list of players who still need to complete their turn
     */
    public List<Player> getTurnPlayers() {
        return players.stream().filter(player -> !player.isTurnDone()).collect(Collectors.toList());
    }

    /**
     * Gets the current collection of cards in play.
     *
     * @return list of cards currently active in the game
     */
    public List<Card> getCards() {
        return cards;
    }

    /**
     * Gets the game state persistence manager.
     *
     * @return the GameSaver instance handling save/load operations
     */
    public GameSaver getGameSaver() {
        return gameSaver;
    }

    /**
     * Gets the collection of tiles that haven't been revealed to players.
     *
     * @return list of hidden tiles available for gameplay
     */
    public List<Tile> getHiddenTiles() {
        return hiddenTiles;
    }

    /**
     * Gets the collection of tiles that have been revealed during gameplay.
     *
     * @return list of tiles that players have discovered
     */
    public List<Tile> getRevealedTiles() {
        return revealedTiles;
    }

    /**
     * Gets the current game board instance.
     *
     * @return the Board object representing the game playing field
     */
    public Board getGameBoard() {
        return gameBoard;
    }

    /**
     * Gets the current game difficulty level.
     *
     * @return integer representing the game level (0 for tutorial, 1+ for standard levels)
     */
    public int getLevel() {
        return level;
    }

    /**
     * Gets the total number of players configured for this match.
     *
     * @return the expected number of players for this game session
     */
    public int getMatchNumOfPlayers() {
        return numOfPlayers;
    }

    /**
     * Finds a player by their username.
     *
     * @param username the username to search for
     * @return the Player object with the matching username
     * @throws ResourceNotFoundException if no player with the given username exists
     */
    public Player getPlayerByName(String username) throws ResourceNotFoundException {
        for(Player player: players){
            if(player.getUsername().equals(username)){
                return player;
            }
        }
        throw new ResourceNotFoundException("");
    }

    /**
     * Adds a new player to the game and sets up command notification.
     *
     * <p>This method registers the player with the command notification system
     * so they receive updates about game state changes.
     *
     * @param player the Player object to add to the game
     */
    public void addPlayer(Player player){
        player.addCommandHandler(this::commandNotifier);
        players.add(player);
    }

    /**
     * Internal method that notifies all players of game state changes.
     *
     * <p>This method is used as a callback to broadcast commands to all active players
     * whenever a significant game event occurs.
     *
     * @param command the ClientCommand to broadcast to all players
     */
    private void commandNotifier(ClientCommand command) {
        for(Player player : getAllPlayers()){ // FIXME MAYBE getAlivePlayers
            player.notifyUpdate(command);
        }
    }

    /**
     * Updates a player's position and game state after their move.
     *
     * <p>This method handles:
     * <ul>
     *   <li>Moving living players on the board</li>
     *   <li>Processing dead players</li>
     *   <li>Notifying all players of position updates</li>
     *   <li>Resetting player movement deltas</li>
     * </ul>
     *
     * @param p the Player whose state needs to be updated
     * @return the first player in the updated player list (typically the next player to move)
     */
    public Player update(Player p) {
        if(p.isAlive()) {
            this.players = getGameBoard().movePlayers(getAlivePlayers().getFirst(), p, p.getDeltaDays());
            p.setDeltaDays(0);
            //updating the board in the client
            for(Player player: players){
                player.notifyUpdate(new ClientCommandUpdateBoard(p.getUsername(), gameBoard.getPlayerPos(p)));
            }
        }
        else{
            getGameBoard().addDeadPlayer(p);
            p.notifyUpdate(new ClientCommandShowInfo("Dead", "You are out of the race!"));
            for(Player player: players){
                player.notifyUpdate(new ClientCommandUpdateBoard(p.getUsername(), -1));
            }
        }

        return players.getFirst();
    }

    /**
     * Sets the hourglass event listener for timer notifications.
     *
     * @param hl the HourglassListener to receive timer events
     */
    public void setHourglassListener(HourglassListener hl){
        this.hourglass.setListener(hl);
    }

    /**
     * Adds a player to the game at a specific starting position on the board.
     *
     * <p>This method places the player at the specified board position and
     * updates the player order once all expected players have joined.
     *
     * @param player the Player to add to the game
     * @param startingPoint the board position where the player should start
     * @throws InvalidArgumentException if the starting point is invalid or player cannot be added
     */
    public void addPlayer(Player player, int startingPoint) throws InvalidArgumentException {
        List<Player> initialOrder = gameBoard.addPlayer(player, startingPoint);
        if(initialOrder.size() == numOfPlayers){
            players = initialOrder;
        }
    }

    /**
     * Displays the current state of the game board to the console.
     *
     * <p>This method is typically used for debugging or administrative purposes
     * to visualize the current board state.
     */
    public void displayBoard(){
        gameBoard.displayBoard();
    }

    /**
     * Checks if the game has been started.
     *
     * @return true if the game has begun, false if still in setup phase
     */
    public boolean isStarted(){
        return isStarted;
    }

    /**
     * Marks the game as started and begins gameplay.
     *
     * <p>Once called, players can begin making moves and the game timer
     * (if applicable) will begin counting down.
     */
    public void start(){
        isStarted = true;
    }

    /**
     * Handles player disconnection by updating their status and notifying other players.
     *
     * <p>When a player disconnects:
     * <ul>
     *   <li>Their in-game status is set to false</li>
     *   <li>All other players are notified of the disconnection</li>
     *   <li>The game UUID is provided for potential reconnection</li>
     * </ul>
     *
     * @param playerName the username of the player who disconnected
     */
    public void setPlayerDisconnected(String playerName) {
        for(Player player: players){
            if(player.getUsername().equals(playerName)){
                player.setInGame(false);
            }
            else{
                player.notifyUpdate(new ClientCommandShowError("Player disconnected", "Player: " + playerName + " is crashed! If you want to resume this match use the saved id:", uuid.toString()));
            }
        }
    }

    /**
     * Counts the number of currently disconnected players.
     *
     * @return the number of players who are not currently connected to the game
     */
    public int getNumberDisconnected() {
        int n = 0;
        for(Player player: players){
            if(!player.getInGame()){
                n++;
            }
        }
        return n;
    }

    /**
     * Gets the dice instance used for random number generation in this game.
     *
     * @return the Dice object managing random events
     */
    public Dice getDice() {
        return dice;
    }
}