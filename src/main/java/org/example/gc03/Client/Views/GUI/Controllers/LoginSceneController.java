package org.example.gc03.Client.Views.GUI.Controllers;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.gc03.Client.ClientModelHelpers.ClientAvailableGame;
import org.example.gc03.Client.ClientModels.ClientModelGUI;
import org.example.gc03.Client.Views.GUI.ViewGUI;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.layout.*;
import org.example.gc03.Model.Color;

import java.io.IOException;
import java.net.URL;
import java.rmi.RemoteException;
import java.util.*;

/**
 * Controller for the Login Scene, handling user interactions for starting new games,
 * joining existing games, or loading saved games. It manages the display of available
 * games and user input for game creation and participation.
 */
public class LoginSceneController extends BaseController implements Initializable {

    /** FlowPane container for displaying available games for new players.*/
    @FXML private FlowPane gamesContainer;
    /** FlowPane container for displaying available loadable games.*/
    @FXML private FlowPane gamesLoadContainer;
    /** Map to store game cards for available games, keyed by UUID.*/
    private Map<UUID, VBox> gameCardMap = new HashMap<>();
    /** Map to store game cards for loadable games, keyed by UUID.*/
    private Map<UUID, VBox> gameLoadCardMap = new HashMap<>();
    /** The currently selected ClientAvailableGame.*/
    private ClientAvailableGame selectedGame;
    /** Button to join a selected game.*/
    public Button joinGameButton;
    /** HBox containing join game elements.*/
    public HBox joinGame;
    /** ComboBox for selecting available game UUIDs (not actively used as cards are preferred).*/
    @FXML public ComboBox<UUID> games;
    /** TextField for the player's nickname when starting a new game.*/
    @FXML private TextField playerNickname;
    /** ComboBox for selecting the number of players for a new game.*/
    @FXML private ComboBox<Integer> numPlays;
    /** Reference to the main GUI view instance.*/
    private ViewGUI gui;

    /** TextField for the player's nickname when loading a game.*/
    @FXML private TextField playerNameLoad;
    /** TextField for the UUID of the game to load.*/
    @FXML private TextField uuidLoad;

    /** Button to start a new game.*/
    @FXML private Button startGameButton;
    /** Button to load or join a saved game.*/
    @FXML private Button LoadSavedGameButton;
    /** Label for displaying login input messages.*/
    @FXML private Label loginInput;

    /** ComboBox for selecting the game level (tutorial or normal).*/
    @FXML private ComboBox<String> levels;

    /** ComboBox for selecting the player's color for a new game.*/
    @FXML private ComboBox<String> colors;

    /** The root BorderPane of the scene.*/
    @FXML private BorderPane borderPane;
    /** TextField for the player's nickname when joining an existing game.*/
    @FXML private TextField joinPlayerNickname;
    /** ComboBox for selecting the player's color when joining an existing game.*/
    @FXML private ComboBox<String> joinColors;
    /** ListView for displaying available games (not actively used as FlowPane with cards is preferred).*/
    private ListView<ClientAvailableGame> availGamesListView;
    /** Reference to the client model for GUI interactions.*/
    private ClientModelGUI clientModel;

    /** Listener for join success events.*/
    private ChangeListener<String> joinSuccessListener;
    /** Listener for game started events (not explicitly used in snippet).*/
    private ChangeListener<Boolean> gameStartedListener;

    /** The primary stage of the application.*/
    private Stage mainStage;

    /**
     * Initializes the scene, setting up UI components, listeners, and refreshing game lists.
     * This method is automatically called after the FXML file has been loaded.
     * @param url The location used to resolve relative paths for the root object, or null if the location is not known.
     * @param resources The resources used to localize the root object, or null if the root object was not localized.
     */
    @Override
    public void initialize(URL url, ResourceBundle resources) {
        this.gui = ViewGUI.getInstance();
        this.selectedGame = null;
        clientModel = ClientModelGUI.getInstance();
        inizializeComponents();
        setupJoinFormListeners();
        setupGameListListener();
        refreshAllGameCards();
        showErrorInit();
        setUpServerCommandListeners();
    }

    /**
     * Sets the main stage for the controller.
     * @param stage The primary stage of the application.
     */
    public void setStage(Stage stage) {
        this.mainStage = stage;
    }

    /**
     * Cleans up all registered listeners to prevent memory leaks and ensure proper scene transitions.
     */
    private void cleanUpAllListeners(){
        if(joinSuccessListener!=null){
            try{
                clientModel.getPlayernameProperty().removeListener(joinSuccessListener);
            }catch (Exception e){
                e.printStackTrace();
            }
            joinSuccessListener = null;
        }
        if(gameStartedListener!=null){
            try{
                clientModel.getGameStarted().removeListener(gameStartedListener);
            }catch (Exception e){
                e.printStackTrace();
            }
            gameStartedListener = null;
        }
    }

    /**
     * Loads the Lobby scene onto the main stage. This method is called upon successful game join.
     * @param stage The primary stage to load the new scene onto.
     * @throws IOException If the FXML file for the lobby scene cannot be loaded.
     */
    public void loadLobbyScene(Stage stage) throws IOException {
        cleanUpAllListeners();

        URL fxmlUrl = getClass().getResource("/org/example/gc03/lobbyScene.fxml");
        if (fxmlUrl == null) {
            System.err.println("ERROR: the fxml of the login scene is not found.");
            showErrorPopup("Lobby Error", "ERROR loading the lobby!");
            return;
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent lobbyRoot = loader.load();
        LobbySceneController lobbySceneController = loader.getController();
        lobbySceneController.setStage(stage);

        gui.requestSceneChange(lobbyRoot, lobbySceneController, "Game Lobby", true); // Pass new scene, its controller, title, and fullscreen flag
    }

    /**
     * Sets up listeners for server commands, specifically for join success.
     * When a join success is received, it triggers the loading of the lobby scene.
     */
    private void setUpServerCommandListeners(){
        joinSuccessListener = new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                if(newValue != null && !newValue.equals(oldValue)){
                    System.out.println("[INFO][LoginSceneController] join success received for "+newValue);
                    Platform.runLater(() -> {
                        try{
                            loadLobbyScene(mainStage);
                        }catch (IOException e){
                            showErrorPopup("Scene loading Error", "Error loading lobby " + e.getMessage());
                        }
                    });
                }
            }
        };
        clientModel.getPlayernameProperty().addListener(joinSuccessListener);
    }

    /**
     * Handles the action of clicking the "Start Game" button.
     * It validates input fields, disables the button, and requests the GUI to start a new game.
     * @param event The ActionEvent triggered by the button click.
     * @throws IOException If an I/O error occurs during scene loading.
     */
    @FXML
    public void startGame(javafx.event.ActionEvent event) throws IOException {
        //System.out.println("[DEBUG] === START GAME BUTTON CLICKED ===");
        if(startGameButton != null && startGameButton.isDisabled()) {
            System.out.println("[DEBUG] Start button is DISABLED!");
            return;
        }
        int num = getNumPlayers();
        int lvl = getLevel();
        String color = getColor();
        String nickname = getPlayerNickname();


        if (num==-1 || lvl==-1 || color.isEmpty() || nickname==null || nickname.trim().isEmpty()) {
            showErrorPopup("Login Error", "Missing fields!");
        }
        else {
            try {
                startGameButton.setDisable(true);
                gui.startNewGame(num, lvl, color, nickname);
            } catch (Exception e) {
                startGameButton.setDisable(false);
                e.printStackTrace();
                showErrorPopup("Lobby Error", "Error during start game: " + e.getMessage());
            }
        }
    }

    /**
     * Handles the action of clicking the "Join Game" button.
     * It validates input fields, disables the button, and requests the GUI to join an existing game.
     * @param event The ActionEvent triggered by the button click.
     * @throws IOException If an I/O error occurs during scene loading.
     */
    @FXML
    public void joinGame(javafx.event.ActionEvent event) throws IOException {
        //System.out.println("[DEBUG] === JOIN GAME BUTTON CLICKED ===");
        if(joinGameButton != null && joinGameButton.isDisabled()) {
            System.out.println("[DEBUG] Join button is DISABLED!");
            return;
        }

        String color = getJoinColor();
        String nickname = getJoinPlayerNickname();
        UUID gameID = getGameID();

        if (color.isEmpty() || nickname==null || nickname.trim().isEmpty() || gameID == null) {
            showErrorPopup("Login Error", "Missing fields or no game selected!");
        }
        else {
            try {
                joinGameButton.setDisable(true);
                gui.joinGame(gameID, color, nickname);
            } catch (Exception e) {
                joinGameButton.setDisable(false);
                e.printStackTrace();
                showErrorPopup("Login Error", "Error: " + e.getMessage());
            }
        }
    }

    /**
     * Sets up a listener for error messages from the client model.
     * When an error is received, it displays a popup and re-enables game buttons.
     */
    private void showErrorInit() {
        clientModel.getError().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observableValue, String oldValue, String newValue) {
                if(!newValue.equals("NoMessage")){
                    showErrorPopup(clientModel.getErrorTitle(), newValue);
                    clientModel.setError("NoTitle", "NoMessage"); // Reset error state
                    Platform.runLater(() -> {
                        if(startGameButton != null){ startGameButton.setDisable(false);}
                        if(joinGameButton != null){ joinGameButton.setDisable(false);}
                    });
                }
            }
        });
    }

    /**
     * Sets up listeners for the join game form fields (nickname and color).
     * These listeners trigger an update to the join button's enabled state.
     */
    private void setupJoinFormListeners() {
        // Add listener to nickname field
        if(joinPlayerNickname != null) {
            joinPlayerNickname.textProperty().addListener((observable, oldValue, newValue) -> {
                updateJoinButtonState();
            });
        }

        // Add listener to color selection
        if(joinColors != null) {
            joinColors.valueProperty().addListener((observable, oldValue, newValue) -> {
                updateJoinButtonState();
            });
        }
    }

    /**
     * Sets up a listener for changes in the list of available games from the client model.
     * This listener updates the UI by adding, removing, or refreshing game cards.
     */
    private void setupGameListListener() {
        if(clientModel.getAvailGames()!=null) {
            clientModel.getAvailGames().addListener((ListChangeListener<ClientAvailableGame>) change ->{
                Platform.runLater(() -> {
                    while (change.next()) {
                        if(change.wasAdded()){
                            for(ClientAvailableGame game: change.getAddedSubList()) {
                                addGameCard(game);
                                System.out.println("[INFO][LoginSceneController] Added game: " + game.isLoadable());
                            }
                        }
                        if(change.wasRemoved()){
                            for(ClientAvailableGame game: change.getRemoved()) {
                                removeGameCard(game);
                            }
                        }
                        if(change.wasUpdated()){
                            refreshAllGameCards();
                        }
                    }
                });
            });
        }
    }

    /**
     * Adds a game card to the appropriate container (either for new games or loadable games).
     * @param game The ClientAvailableGame object to add a card for.
     */
    private void addGameCard(ClientAvailableGame game) {
        VBox gameCard = createGameCard(game);
        if(!game.isLoadable() && gamesContainer != null) {
            System.out.println("[DEBUG] in if " + game.isLoadable());
            try {
                gameCardMap.put(game.getUuid(), gameCard);
                gamesContainer.getChildren().add(gameCard);
            }catch (Exception e){
                e.printStackTrace();
            }
        }else if (game.isLoadable() && gamesLoadContainer != null) {
            System.out.println("[DEBUG] in else if " + game.isLoadable());
            try{
                gameLoadCardMap.put(game.getUuid(), gameCard);
                gamesLoadContainer.getChildren().add(gameCard);
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    /**
     * Removes a game card from the games container.
     * @param game The ClientAvailableGame object whose card should be removed.
     */
    private void removeGameCard(ClientAvailableGame game) {
        if(gamesContainer != null) {
            VBox gameCard = gameCardMap.remove(game.getUuid());
            if(gameCard != null) {
                gamesContainer.getChildren().remove(gameCard);
            }
        }
        // Also remove from loadable games container if it exists there
        if(gamesLoadContainer != null) {
            VBox gameCard = gameLoadCardMap.remove(game.getUuid());
            if(gameCard != null) {
                gamesLoadContainer.getChildren().remove(gameCard);
            }
        }
    }

    /**
     * Creates a visual VBox game card for a given ClientAvailableGame.
     * This card displays game information like level, number of players, and joined players with their colors.
     * It also sets up mouse click, enter, and exit events for visual feedback.
     * @param game The ClientAvailableGame object for which to create the card.
     * @return A VBox representing the game card.
     */
    private VBox createGameCard(ClientAvailableGame game) {
        System.out.println("[INFO][ClientCommandUpdateAvailableGames] game: " + game.getUuid() + "with level: " + game.getLevel() + " and numberOfPlayers joined :" + game.getNumPlayersJoined());
        System.out.println("[INFO] number playersAndColors " + game.getPlayersAndColors().defaultSize());
        VBox gamecard = new VBox(4);

        int baseHeight = 80;
        int playerRowHeight = 15;
        int numPlayers = game.getPlayersAndColors().defaultSize();
        int dynamichHeight = baseHeight + (numPlayers * playerRowHeight);
        gamecard.setPrefSize(150, dynamichHeight);
        gamecard.setMaxSize(150, Region.USE_COMPUTED_SIZE);

        // Card styling
        gamecard.setStyle(
                "-fx-border-color: #cccccc; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 6; " +
                        "-fx-background-color: #fffac4; " +
                        "-fx-background-radius: 6; " +
                        "-fx-cursor: hand; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 2, 0, 0, 1);"
        );
        gamecard.setAlignment(Pos.TOP_LEFT);
        gamecard.setPadding(new Insets(8));

        //game level
        Label level;
        if(game.getLevel() == 0){
            level = new Label("tutorial level flight");
        }else{
            level = new Label("second level flight");
        }

        level.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: black;");

        //playersinfo
        Label players = new Label("Players: "+ game.getNumPlayersJoined()+"/"+game.getNumOfPlayers());
        players.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: black;");

        //playersAndColors
        VBox playersBox = new VBox(1);
        //playersBox.setMaxHeight(50); // This might crop content if too many players

        for(Map.Entry<String, Color> entry: game.getPlayersAndColors().entrySet()) {
            HBox playerRow = new HBox(5);
            playerRow.setAlignment(Pos.CENTER_LEFT);

            String playerInfo = entry.getKey() + " ◉ " + entry.getValue().toString().toLowerCase();
            Label playerLabel = new Label(playerInfo);

            String baseStyle = "-fx-font-size: 10px; -fx-font-weight: bold;";

            // The following two lines seem redundant as playerInfo and playerLabel already contain key.
            // Label playerName = new Label("name: " + entry.getKey().toString());
            // playerName.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: black;");

            if(entry.getValue().toString().equals("RED")) {
                playerLabel.setStyle(baseStyle + "-fx-text-fill: rgb(255, 0, 0);");
            }else if(entry.getValue().toString().equals("BLUE")) {
                playerLabel.setStyle(baseStyle + "-fx-text-fill: rgb(6,46,138);");
            }else if(entry.getValue().toString().equals("GREEN")) {
                playerLabel.setStyle(baseStyle + "-fx-text-fill: rgb(0,115,12);");
            }else if(entry.getValue().toString().equals("YELLOW")) {
                playerLabel.setStyle(baseStyle + "-fx-text-fill: rgb(200,188,0);");
            }else {
                playerLabel.setStyle(baseStyle + "-fx-text-fill: black;");
            }

            playerRow.getChildren().add(playerLabel);
            playersBox.getChildren().add(playerRow);

        }

        gamecard.setOnMouseClicked(event -> {
            // Check if this card is already selected. If so, deselect it.
            if (selectedGame != null && selectedGame.getUuid().equals(game.getUuid())) {
                LoadSavedGameButton.setText("load game");
                clearGameSelection();
            } else {
                selectedGame(game, gamecard);
                if(gamesLoadContainer.getChildren().contains(gamecard)) {
                    LoadSavedGameButton.setText("join game");
                }
            }
        });
        gamecard.setOnMouseEntered(event -> {
            if (selectedGame != game) { // Only change style if not the currently selected game
                gamecard.setStyle(
                        "-fx-border-color: #062e8a; " +
                                "-fx-border-width: 1; " +
                                "-fx-border-radius: 6; " +
                                "-fx-background-color: #a7daa1; " +
                                "-fx-background-radius: 6; " +
                                "-fx-cursor: hand; " +
                                "-fx-effect: dropshadow(three-pass-box, rgb(6,46,138), 3, 0, 0, 1);"
                );
            }
        });

        gamecard.setOnMouseExited(event -> {
            if (selectedGame != game) { // Only change style if not the currently selected game
                gamecard.setStyle(
                        "-fx-border-color: #cccccc; " + // Changed to original border color from comment.
                                "-fx-border-width: 1; " +
                                "-fx-border-radius: 6; " +
                                "-fx-background-color: #fffac4; " +
                                "-fx-background-radius: 6; " +
                                "-fx-cursor: hand; " +
                                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 2, 0, 0, 1);"
                );

            }
        });
        gamecard.getChildren().addAll(level, players, playersBox);
        return gamecard;
    }

    /**
     * Handles the selection of a game card. It clears any previous selection,
     * updates the style of the newly selected card, and adjusts UI elements
     * based on whether the game is loadable or joinable.
     * @param game The ClientAvailableGame that was selected.
     * @param gamecard The VBox representing the selected game card.
     */
    private void selectedGame(ClientAvailableGame game, VBox gamecard) {
        clearGameSelection(); // Clear previous selection styling
        selectedGame = game;
        gamecard.setStyle(
                "-fx-border-color: #ff0000; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 6; " +
                        "-fx-background-color: #a7daa1; " +
                        "-fx-background-radius: 6; " +
                        "-fx-cursor: hand; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(74,144,226,0.3), 4, 0, 0, 1);"
        );
        if(selectedGame.isLoadable()){
            uuidLoad.setDisable(true); // If it's a loadable game, UUID text field is disabled as it's implied by selection.
        }else{
            uuidLoad.setDisable(false); // If it's a joinable game, ensure UUID field is enabled in case user wants to type
            // Update available colors based on what's already taken
            updateAvailableColors(game);
            // Enable join button if conditions are met
            updateJoinButtonState();
        }
    }

    /**
     * Clears the visual selection state of all game cards, reverting their styles to default.
     */
    private void clearGameSelection() {
        // Reset all cards to default style in both maps
        for (VBox card : gameCardMap.values()) {
            card.setStyle(
                    "-fx-border-color: #cccccc; " +
                            "-fx-border-width: 1; " +
                            "-fx-border-radius: 6; " +
                            "-fx-background-color: #fffac4; " + // Original background color
                            "-fx-background-radius: 6; " +
                            "-fx-cursor: hand; " +
                            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 2, 0, 0, 1);"
            );
        }
        for (VBox card : gameLoadCardMap.values()) {
            card.setStyle(
                    "-fx-border-color: #cccccc; " +
                            "-fx-border-width: 1; " +
                            "-fx-border-radius: 6; " +
                            "-fx-background-color: #fffac4; " + // Original background color
                            "-fx-background-radius: 6; " +
                            "-fx-cursor: hand; " +
                            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 2, 0, 0, 1);"
            );
        }
        selectedGame = null;
        restoreColors(); // Restore all colors when no game is selected
        uuidLoad.setDisable(false); // Enable uuidLoad field when no game is selected.
        updateJoinButtonState(); // Update join button state after clearing selection
    }

    /**
     * Updates the available colors in the join game ComboBox based on colors already taken in the selected game.
     * @param game The ClientAvailableGame from which to determine used colors.
     */
    private void updateAvailableColors(ClientAvailableGame game) {
        if(joinColors == null){return;}
        joinColors.getItems().clear();
        Set<Color> usedColors = new HashSet<>();
        if(game.getPlayersAndColors()!=null){
            for(Map.Entry<String, Color> entry: game.getPlayersAndColors().entrySet()){
                usedColors.add(entry.getValue());
            }
        }
        Color[] allColors = {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE};
        for(Color color: allColors){
            if(!usedColors.contains(color)){
                joinColors.getItems().add(color.toString().toUpperCase());
            }
        }
        joinColors.setValue(null); // Clear current selection in the ComboBox
    }

    /**
     * Restores all possible colors to the join game ComboBox. This is typically called
     * when no game is selected or when a selected game is deselected.
     */
    private void restoreColors(){
        if(joinColors == null){return;}
        joinColors.getItems().clear();
        Color[] allColors = {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE};
        for(Color color: allColors){
            joinColors.getItems().add(color.toString().toUpperCase());
        }
        joinColors.setValue(null); // Clear current selection in the ComboBox
    }

    /**
     * Updates the enabled state of the "Join Game" button.
     * The button is enabled only if a game is selected, a nickname is entered, and a color is chosen.
     */
    public void updateJoinButtonState() {
        if(joinGameButton == null){return;}
        boolean playerJoin = selectedGame!=null && !selectedGame.isLoadable() && // Only enable if it's a joinable game
                joinPlayerNickname!=null &&
                !joinPlayerNickname.getText().trim().isEmpty() &&
                joinColors!=null && joinColors.getValue()!=null;

        joinGameButton.setDisable(!playerJoin);
    }

    /**
     * Retrieves the nickname entered in the join game nickname TextField.
     * @return The player nickname for joining a game.
     */
    public String getJoinPlayerNickname() {
        return joinPlayerNickname.getText();
    }

    /**
     * Retrieves the selected color from the join game ComboBox.
     * @return The selected color as a String, or an empty string if nothing is selected.
     */
    public String getJoinColor() {
        if(joinColors.getValue() != null) {
            return joinColors.getValue();
        }else{
            return "";
        }
    }

    /**
     * Retrieves the nickname entered in the start game nickname TextField.
     * @return The player nickname for starting a new game.
     */
    public String getPlayerNickname() {
        return playerNickname.getText();
    }

    /**
     * Retrieves the UUID of the currently selected game.
     * @return The UUID of the selected game, or null if no game is selected.
     */
    public UUID getGameID() {
        if(selectedGame != null){
            return selectedGame.getUuid();
        }else{
            showErrorPopup("Login error", "No game selected!");
            return null;
        }
    }

    /**
     * Retrieves the selected number of players from the ComboBox.
     * @return The number of players, or -1 if nothing is selected.
     */
    public int getNumPlayers(){
        if (numPlays.getValue() != null)
            return numPlays.getValue();
        else
            return -1;
    }

    /**
     * Retrieves the selected game level from the ComboBox.
     * @return 0 for "tutorial", 1 for "normal", or -1 if nothing is selected.
     */
    public int getLevel(){
        if (levels.getValue() != null)
            return levels.getValue().equals("tutorial") ? 0 : 1;
        else
            return -1;
    }

    /**
     * Retrieves the selected color from the new game color ComboBox.
     * @return The selected color as a String, or an empty string if nothing is selected.
     */
    public String getColor(){
        if (colors.getValue() != null)
            return colors.getValue();
        else
            return "";
    }

    /**
     * Refreshes all game cards displayed in both the available games and loadable games containers.
     * This involves clearing existing cards and repopulating them based on the current client model data.
     */
    private void refreshAllGameCards(){
        if(gamesContainer != null){
            gamesContainer.getChildren().clear();
            gameCardMap.clear();
        }
        if(gamesLoadContainer != null){
            gamesLoadContainer.getChildren().clear();
            gameLoadCardMap.clear();
        }
        if(clientModel!=null && clientModel.getAvailGames()!=null){
            for(ClientAvailableGame game: clientModel.getAvailGames()) {
                addGameCard(game);
                System.out.println("gioco: " + game.isLoadable());
            }
        }
    }

    /**
     * Retrieves the nickname entered in the load game nickname TextField.
     * @return The player nickname for loading a game.
     */
    public String getLoadPlayerNickname() {
        return playerNameLoad.getText();
    }

    /**
     * Retrieves the UUID entered in the load game UUID TextField.
     * @return The UUID as a String.
     */
    public String getUuid() {
        return uuidLoad.getText();
    }


    /**
     * Handles the action of clicking the "Load Saved Game" button.
     * It retrieves the nickname and UUID (either from selected card or text field),
     * and requests the GUI to load or join a saved game.
     * @param event The ActionEvent triggered by the button click.
     * @throws RemoteException If a remote communication error occurs.
     */
    @FXML
    public void loadGame(javafx.event.ActionEvent event) throws RemoteException {
        System.out.println("[INFO][GameCommandLoadGame] load Game click");
        if(LoadSavedGameButton != null && LoadSavedGameButton.isDisabled()) {
            System.out.println("[DEBUG] Load button is DISABLED!");
            return;
        }

        else {
            String nickname = getLoadPlayerNickname();

            String uuidString;

            if(selectedGame == null){
                uuidString = getUuid();
            }else{
                uuidString = selectedGame.getUuid().toString();
            }

            if (nickname == null || nickname.trim().isEmpty() || uuidString == null || uuidString.trim().isEmpty()) {
                showErrorPopup("Load error", "Missing nickname or game UUID for loading!");
                return;
            }
            try {
                UUID uuid = UUID.fromString(uuidString);
                System.out.println("[INFO][GameCommandLoadGame] load Game UUID: " + uuid + "nickname: " + nickname);
                if(selectedGame == null){
                    gui.loadGame(uuid, nickname);
                } else {
                    gui.joinGameForLoad(uuid, nickname);
                }

            } catch (IllegalArgumentException e) {
                showErrorPopup("Invalid UUID", "The entered UUID is not a valid format.");
            }
            catch (Exception e) {
                e.printStackTrace();
                showErrorPopup("Load Game Error", "Error during load game: " + e.getMessage());
            }
        }
    }

    /**
     * Initializes the UI components of the login scene, setting prompt texts and populating ComboBoxes.
     */
    private void inizializeComponents(){
        loginInput.setText("");
        loginInput.setPrefWidth(900);
        playerNickname.setPromptText("Enter your nickname");

        numPlays.setPrefWidth(200);
        numPlays.setPromptText("Choose number of players");
        numPlays.getItems().addAll(1, 2, 3, 4); // Already Integer literals, no cast needed.


        levels.setPrefWidth(200);
        levels.setPromptText("Choose level");
        levels.getItems().addAll("tutorial", "normal");


        colors.setPrefWidth(200);
        colors.setPromptText("Choose color");
        colors.getItems().addAll("RED", "BLUE", "GREEN", "YELLOW");

        joinPlayerNickname.setPromptText("Enter your nickname");
        joinColors.setPrefWidth(200);
        joinColors.setPromptText("Choose color");
        joinColors.getItems().addAll("RED", "BLUE", "GREEN", "YELLOW");

        //games.setPromptText("Choose game"); // This ComboBox is less prominent now due to game cards.

        availGamesListView = new ListView<>(clientModel.getAvailGames()); // This ListView is not used for display.

        //setupResponsiveBehavior(); // This method is not called within `initialize` in the snippet.
        if(gamesContainer != null) {
            gamesContainer.getChildren().clear();
        }
    }
}