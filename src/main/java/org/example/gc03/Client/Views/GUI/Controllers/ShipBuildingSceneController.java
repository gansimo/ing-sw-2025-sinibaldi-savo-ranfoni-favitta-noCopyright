package org.example.gc03.Client.Views.GUI.Controllers;

import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.*;
import javafx.event.EventHandler;
import javafx.scene.*;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import javafx.animation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.transform.Rotate;
import org.example.gc03.Client.ClientModelHelpers.*;
import org.example.gc03.Client.ClientModels.ClientModelGUI;
import org.example.gc03.Client.Views.GUI.ViewGUI;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.Orientation;
import org.example.gc03.utils.Position;

import java.rmi.RemoteException;
import java.util.*;
import java.net.URL;

/**
 * Controller for the ShipBuilding Scene in the GUI, extending {@link BaseController} to provide
 * all the methods for ShipBuilding and following phases, each command which interacts with server
 * before updating the view waits for a server-response
 */
public class ShipBuildingSceneController extends BaseController implements Initializable {

    /** button of the GUI*/
    public Button remLastAddedButton;
    public Button discardButton;
    public Button pickHiddenButton;
    public Button rotLeftButton;
    public Button rotRightButton;
    public Button quitButton;
    @FXML private Button startHourglass;
    public Button crewDoneButton;
    public Button playCardButton;
    public Button setDecisionsDoneButton;
    public Button planetButton1;
    public Button planetButton2;
    public Button planetButton3;
    public Button planetButton4;

    public Button acceptRewardButton;
    public Button rejectRewardButton;

    @FXML public Button start1;
    @FXML public Button start2;
    @FXML public Button start3;
    @FXML public Button start4;
    @FXML private Button rulesButton;

    /** image View of the GUI*/
    @FXML private ImageView rulesImg;
    public ImageView firstDice;
    public ImageView secondDice;
    public ImageView currentCardImg;
    public ImageView tile22;
    public ImageView pickedTile;
    @FXML private ImageView hiddenDeck2;
    @FXML private ImageView hiddenDeck3;
    @FXML private ImageView hiddenDeck4;
    public ImageView shipImg;
    private List<ImageView> revealedCards;
    @FXML public ImageView boardImg;
    @FXML private ImageView hiddenDeck1;
    private ImageView imageViewDeckToReveal;


    /** image of the GUI*/
    private static Image draggedImage;
    private Image tileBackImage;
    private Image purpleAlienImage;
    private Image goldAlienImage;
    private Image cardBackImage1;
    private Image cardBackImage2;
    private Image humanCrewImage1;
    private Image[] creditsImages;

    /** pane of the GUI*/
    @FXML public ScrollPane revealedPane;
    @FXML private StackPane stackPane1;
    @FXML private StackPane stackPane2;
    @FXML private StackPane stackPane3;
    @FXML private StackPane stackPane4;
    @FXML private StackPane mainPane;
    @FXML public Pane rootContentPane;
    @FXML public Pane player2pane;
    @FXML public Pane player3pane;
    @FXML public Pane player4pane;
    @FXML public AnchorPane anchorPane;
    @FXML public GridPane revealedGrid;
    @FXML public GridPane benchGrid;
    @FXML private BorderPane borderPane;
    @FXML public GridPane shipGrid;
    @FXML private Pane boardPane;
    @FXML private StackPane rulesPopup;
    @FXML private VBox rulesPopupPanel;


    /** Label  of the GUI*/
    public Label destroyedLabel;
    public Label startInfo;
    public Label player2Label;
    public Label player3Label;
    public Label player4Label;
    @FXML private Label title;
    @FXML private Label rulesTitleLabel;
    @FXML private Label rulesMessageLabel;
    @FXML private Label timerLabel;

    private String shipPath;
    private String boardPath;

    /** Group */
    @FXML private Group credit1Group;
    @FXML private Group credit2Group;
    @FXML private Group credit5Group;
    @FXML private Group credit10Group;
    @FXML private Group credit50Group;
    private Group[] creditGroups;


    public HBox availableBoxesHBox;
    @FXML private Rectangle rectPickedTile;

    private static final DataFormat CUSTOM_IMAGE_DATA_FORMAT = new DataFormat("application/x-custom-image");



    private ObservableList<ClientTile> revealedTiles;
    private ObservableList<ClientTile> benchTiles;
    private Map<Integer, List<ImageView>> deckRevealedCards = new HashMap<>();
    private Map<Integer, Double> originalGridRotations = new HashMap<>();
    private ObservableMap<Position, AlienType> aliens;
    private ObservableMap<Position, Integer> humans;
    private ObservableMap<Position, Integer> batteries;
    private ObservableMap<Position, BoxType[]> boxes;
    private SimpleIntegerProperty currentCardID;
    private SimpleIntegerProperty lastThrownSecondDice;
    private SimpleIntegerProperty numOfDestroyed;
    private ObservableList<BoxType> availableBoxes;
    private ObservableList<Position> subShipsRadices;


    /** basic type*/
    private boolean hasToFlip = false;
    private int currentlyRevealedDeck = -1;
    private boolean isAnyDeckRevealed = false;
    List<Button> planetButtons;
    private Map<Group, Integer> credits;
    private boolean checkCredit;
    private boolean firstTimeCrew;
    private int deckIndexToReveal;
    private double remainingSeconds;
    private int totalSeconds;
    private final double TRANSLATION_AMOUNT_Y = 1000.0;
    private final Duration ANIMATION_DURATION = Duration.millis(250);
    private boolean watchingBoard;
    private final Map<Position, Rectangle> currentHighlightRectangles = new HashMap<>();
    private List<String> typesOfDecisions;
    private Integer lastDraggedBoxIndex;
    private Integer lastDroppedBoxIndex;
    private Position lastCargoDropped;
    private Position lastCargoDragged;
    private Position lastSelectedBatteryPos;
    private Position lastSelectedTileToActivatePos;

    private EventHandler<MouseEvent> currentOutsideClickHandler;
    private Timeline countdownTimer;
    @FXML private ProgressBar progressBar;


    private Map<String, ImageView> playerMarkers; //used to get immediately the imageView of the player's marker

    /**used to store the position of the players, so that when an update arrives we have:
        -  CLIENT BOARD: Map<String, ImageView> playerMarkers in the CLIENT BOARD which is updated
        -  CLIENT MODEL: a BooleanProperty in the clientModel is updated
        -  SHIP BUILDING CONTROLLER: listening on the booleanProperty, understands that there was
                                     a change, so goes to see the change in the ClientBoard, makes the transition and updates its own playersPositions Map
    */
    private Map<String, Integer> playersPositions;
    private int lastTypeOfDecision;

    private ViewGUI gui;
    private ClientModelGUI clientModel;

    /**
     * Initial method called right after the load of the scene
     *
     * @param url
     * The location used to resolve relative paths for the root object, or
     * {@code null} if the location is not known.
     *
     * @param resources
     * The resources used to localize the root object, or {@code null} if
     * the root object was not localized.
     */
    @Override
    public void initialize(URL url, ResourceBundle resources) {
        gui = ViewGUI.getInstance();
        this.clientModel = ClientModelGUI.getInstance();
        firstTimeCrew = true;
        loadImages();
        inizializeRulesPopup();
        inizializeCredits();
        planetButtonInit();
        setupPerspectiveCamera();
        setUpHourglassListener();
        inizializeBoard();
        inizializeStateListener();
        defaultViewShipBuilding();
        addLookAtDeckListener();
        errorAndInfoInit();
        decisionInit();

        this.revealedCards = new ArrayList<>();
        this.imageViewDeckToReveal = new ImageView();

        ClientPlayer currentPlayer = clientModel.getPlayerByName(gui.getNicknameChosen());
        if(currentPlayer != null) {
            tileInit();
            makeDraggable(pickedTile);
            shipInit();
            crewInit();
            batteryAndBoxInit();
            cardInit();
            diceInit();

            // Load deck images after everything else is initialized
            Platform.runLater(() -> {
                //SETUP DEI DECK
                setBoardShipImages();
                creditsListenerInit();
                inizializeHidden(hiddenDeck1, 0);
                inizializeHidden(hiddenDeck2, 1);
                inizializeHidden(hiddenDeck3, 2);
                inizializeHidden(hiddenDeck4, 3);
                //setVisibilityDeck(false);
            });
        }else {
            System.err.println("CRITICAL ERROR: Current player '" + gui.getNicknameChosen() + "' not found in ClientModelGUI during ShipBuildingScene initialization.");
            Platform.runLater(() -> {
                showErrorPopup("Error", "Player data not found. Please try logging in again." );
            });
        }
    }

    /**
     * Used to inizialize planet buttons
     */
    private void planetButtonInit(){
        planetButton1.setVisible(false);
        planetButton2.setVisible(false);
        planetButton3.setVisible(false);
        planetButton4.setVisible(false);
        planetButtons = new ArrayList<>();
        planetButtons.add(planetButton1);
        planetButtons.add(planetButton2);
        planetButtons.add(planetButton3);
        planetButtons.add(planetButton4);
        planetButton1.setCursor(Cursor.HAND);
        planetButton2.setCursor(Cursor.HAND);
        planetButton3.setCursor(Cursor.HAND);
        planetButton4.setCursor(Cursor.HAND);
    }

    /**
     * method to inizialize the tiles, it sets the backImage and add listener
     * to the pickedTile and revealedTiles
     */
    private void tileInit(){
        pickedTile.setImage(tileBackImage);
        clientModel.getPlayerByName(gui.getNicknameChosen()).getPickedTileObservable().addListener(new ChangeListener() {
            @Override
            public void changed(ObservableValue observable, Object oldValue, Object newValue) {
                System.out.println("[TILE CHANGED]");
                ClientTile tile = (ClientTile) newValue;
                if (tile.getTileID() == -1){
                    pickedTile.setImage(tileBackImage);
                    return;
                }

                String imageBackPath = getClass().getResource(tile.getPath()).toExternalForm();
                Image frontTileImage = new Image(imageBackPath);

                if(hasToFlip){
                    performFlipAnimation(pickedTile, frontTileImage);
                    hasToFlip = false;
                }else{
                    pickedTile.setImage(frontTileImage);
                    applyRotationWithoutAnimation(tile.getOrientation());
                }


            }
        });

        revealedTiles = clientModel.getRevealedTiles();
        revealedTiles.addListener(new ListChangeListener<ClientTile>() {
            @Override
            public void onChanged(Change<? extends ClientTile> change) {
                updateGridPaneCompletely(revealedTiles);
            }

        });

        numOfDestroyed = clientModel.getNumOfDestroyed();
        numOfDestroyed.addListener((observable, oldValue, newValue) -> {
            destroyedLabel.setText("Destroyed tiles: " + String.valueOf(newValue));
        });

    }

    /**
     * simple method to inizialize decisions' components
     */
    private void decisionInit(){
        availableBoxesHBox.setSpacing(10);
        typesOfDecisions = new ArrayList<>();
        typesOfDecisions.add("cannon");
        typesOfDecisions.add("engine");
        typesOfDecisions.add("shield");
        lastTypeOfDecision = 0;
        lastSelectedTileToActivatePos = new Position(-1, -1);
        lastSelectedBatteryPos = new Position(-1, -1);
    }

    /**
     * Method to inizialize ship's components:
     * <ul>
     *  <li>ship of the player</li>
     *  <li>ship of other players</li>
     *  <li>bench of the ship</li>
     *  <li>subships radices</li>
     *  </ul>
     */
    private void shipInit(){
        List<ObservableClientTile> ship = clientModel.getPlayerByName(gui.getNicknameChosen()).getShip().getTiles();
        int currentIndex = 0;
        for(Node node : shipGrid.getChildren()) {
            ImageView tileImg;
            try {
                tileImg = (ImageView) node;
                makeDroppable(tileImg);
                makeLeftClickableToRemove(tileImg);
                Integer row = GridPane.getRowIndex(node);
                Integer col = GridPane.getColumnIndex(node);
                int currentRow = (row == null) ? 0 : row;
                int currentColumn = (col == null) ? 0 : col;

                int index = currentRow * 7 + currentColumn;
                ObservableClientTile tile = ship.get(index);


                if (index < 35) {
                    tile.addListener(new ChangeListener() {
                        @Override
                        public void changed(ObservableValue observable, Object oldValue, Object newValue) {
                            ClientTile tile = (ClientTile) newValue;
                            if (tile.getTileID() == -1) {
                                ((ImageView) node).setImage(null);
                                return;
                            }
                            String imageBackPath = getClass().getResource(tile.getPath()).toExternalForm();
                            Image frontTileImage = new Image(imageBackPath);
                            ((ImageView) node).setImage(frontTileImage);
                            if(tile.getOrientation().equals(Orientation.TOP))
                                node.setRotate(0);
                            if(tile.getOrientation().equals(Orientation.RIGHT))
                                node.setRotate(-90);
                            if(tile.getOrientation().equals(Orientation.BOTTOM))
                                node.setRotate(-180);
                            if(tile.getOrientation().equals(Orientation.LEFT))
                                node.setRotate(-270);
                        }
                    });
                }
            }catch (ClassCastException e){}

            currentIndex++;
        }

        //BENCH
        for(Node node : benchGrid.getChildren()) {
            ImageView tileImg;
            try {
                tileImg = (ImageView) node;
                makeDroppableBench(tileImg);

                Integer row = GridPane.getRowIndex(node);
                Integer col = GridPane.getColumnIndex(node);
                int currentRow = (row == null) ? 0 : row;
                int currentColumn = (col == null) ? 0 : col;

                int index = currentColumn;
                makeClickableBench(tileImg, index);
                ObservableClientTile tile = clientModel.getPlayerByName(gui.getNicknameChosen()).getBenchedTiles().get(index);
                if (index < 2) {
                    tile.addListener(new ChangeListener() {
                        @Override
                        public void changed(ObservableValue observable, Object oldValue, Object newValue) {
                            ClientTile tile = (ClientTile) newValue;
                            if (tile.getTileID() == -1) {
                                ((ImageView) node).setImage(null);
                                return;
                            }
                            String imageBackPath = getClass().getResource(tile.getPath()).toExternalForm();
                            Image frontTileImage = new Image(imageBackPath);
                            ((ImageView) node).setImage(frontTileImage);
                            if(tile.getOrientation().equals(Orientation.TOP))
                                node.setRotate(0);
                            if(tile.getOrientation().equals(Orientation.RIGHT))
                                node.setRotate(-90);
                            if(tile.getOrientation().equals(Orientation.BOTTOM))
                                node.setRotate(-180);
                            if(tile.getOrientation().equals(Orientation.LEFT))
                                node.setRotate(-270);
                        }
                    });
                }
            }catch (ClassCastException e){}
        }

        //SUBSHIPS
        subShipsRadices = clientModel.getSubShips();

        subShipsRadices.addListener((ListChangeListener<Position>) _ -> {
            Map<Position, Integer> newHighlightPositionsMap = new HashMap<>();
            if(subShipsRadices.size() > 1) {
                for (int i = 0; i < subShipsRadices.size(); i++) {
                    Position pos = new Position(subShipsRadices.get(i).getX(), subShipsRadices.get(i).getY());
                    newHighlightPositionsMap.put(pos, i);
                }
            }

            List<Position> positionsToRemove = new ArrayList<>(currentHighlightRectangles.keySet());
            for (Position posToRemove : positionsToRemove) {
                Rectangle rectNode = currentHighlightRectangles.remove(posToRemove);
                if (rectNode != null) {
                    shipGrid.getChildren().remove(rectNode);
                }
            }


            for (Map.Entry<Position, Integer> entry : newHighlightPositionsMap.entrySet()) {
                Position pos = entry.getKey();
                int listIndex = entry.getValue();
                Rectangle highlightRect = new Rectangle();

                highlightRect.setStroke(Color.YELLOW);
                highlightRect.setStrokeWidth(2.5);
                highlightRect.setFill(Color.TRANSPARENT);
                highlightRect.setMouseTransparent(false);

                updateHighlightRectangle(highlightRect, pos, listIndex);

                shipGrid.getChildren().add(highlightRect);
                Integer colPos = clientModel.getLevel() == 0 ? pos.getY() + 1 : pos.getY();
                GridPane.setRowIndex(highlightRect, pos.getX());
                GridPane.setColumnIndex(highlightRect, colPos);
                highlightRect.setWidth(100);
                highlightRect.setHeight(100);
                currentHighlightRectangles.put(pos, highlightRect);
            }
        });

        //OTHER SHIPS
        double x = 1100.0;
        double y = -900.0;
        List<ClientPlayer> playersForShips = new ArrayList<>(clientModel.getPlayers());
        List<Node> results;
        for(ClientPlayer p : playersForShips){
            if(p.getName().equals(gui.getNicknameChosen())){
                playersForShips.remove(p);
                break;
            }
        }

        double shipWidth = 756.0 * 0.4; // scaleFactor is 0.4
        double labelOffset = 20.0;

        if(playersForShips.size()==3){
            results = generateShipLayout(x, y+500, 0.4, this.shipPath, playersForShips.get(2).getName());
            player4pane.getChildren().addAll(results);
            player4Label.setText("Ship of: " + playersForShips.get(2).getName());
            player4Label.setVisible(true);
            player4Label.setLayoutX(x + shipWidth + labelOffset); // Right of the ship
            player4Label.setLayoutY(y+500 + 50);
            player4pane.getChildren().add(player4Label);
        }
        if(playersForShips.size()>=2){
            results = generateShipLayout(x, y+250, 0.4, this.shipPath, playersForShips.get(1).getName());
            player3pane.getChildren().addAll(results);
            player3Label.setText("Ship of: " + playersForShips.get(1).getName());
            player3Label.setVisible(true);
            player3Label.setLayoutX(x + shipWidth + labelOffset); // Right of the ship
            player3Label.setLayoutY(y+250 + 50);
            player3pane.getChildren().add(player3Label);
        }
        if(playersForShips.size()>=1){
            results = generateShipLayout(x, y, 0.4, this.shipPath, playersForShips.get(0).getName());
            player2pane.getChildren().addAll(results);
            player2Label.setText("Ship of: " + playersForShips.get(0).getName());
            player2Label.setVisible(true);
            player2Label.setLayoutX(x + shipWidth + labelOffset); // Right of the ship
            player2Label.setLayoutY(y + 50);
            player2pane.getChildren().add(player2Label);
        }

        int ri, co;
        ri = 2;
        co = 3;

        for(ClientPlayer p : clientModel.getPlayers()){
            if(p.getColor().equals("RED"))
                p.getShip().setTile(ri, co, new ClientTile(153, "/org/example/gc03/tilesImgs/GT-new_tiles_16_for web52.jpg"));
            if(p.getColor().equals("YELLOW"))
                p.getShip().setTile(ri, co, new ClientTile(154, "/org/example/gc03/tilesImgs/GT-new_tiles_16_for web61.jpg"));
            if(p.getColor().equals("GREEN"))
                p.getShip().setTile(ri, co, new ClientTile(155, "/org/example/gc03/tilesImgs/GT-new_tiles_16_for web34.jpg"));
            if(p.getColor().equals("BLUE"))
                p.getShip().setTile(ri, co, new ClientTile(156, "/org/example/gc03/tilesImgs/GT-new_tiles_16_for web33.jpg"));
        }
    }

    /**
     * Inizialize crew and alien's listeners
     */
    private void crewInit(){
        aliens = clientModel.getAliens(gui.getNicknameChosen());
        aliens.addListener((MapChangeListener<? super Position, ? super AlienType>) _ -> {
            Platform.runLater(() -> {
                        List<Node> nodes = shipGrid.getChildren();
                        Iterator<Node> iterator = nodes.iterator();
                        while (iterator.hasNext()) {
                            Node node = iterator.next();

                            try {
                                ImageView nodeImageView = (ImageView) node;
                                if("alien".equals(nodeImageView.getUserData())){
                                    iterator.remove();
                                }
                            } catch (ClassCastException e) {
                                //i was not a circle :( or imageView
                            }
                        }



                        for(Map.Entry<Position, AlienType> entry : aliens.entrySet()) {
                            Position pos = entry.getKey();
                            AlienType alienType = entry.getValue();

                            Image alienImage = (alienType.equals(AlienType.PURPLE))?purpleAlienImage: goldAlienImage;
                            ImageView alienImageView = new ImageView(alienImage);
                            alienImageView.setFitWidth(33);
                            alienImageView.setFitHeight(33);
                            alienImageView.setPreserveRatio(true);
                            alienImageView.setMouseTransparent(true);
                            alienImageView.setUserData("alien");

                            shipGrid.getChildren().add(alienImageView);
                            Integer colPos = clientModel.getLevel() == 0 ? pos.getY() + 1 : pos.getY();
                            GridPane.setRowIndex(alienImageView, pos.getX());
                            GridPane.setColumnIndex(alienImageView, colPos);
                            GridPane.setHalignment(alienImageView, HPos.CENTER);
                            GridPane.setValignment(alienImageView, VPos.CENTER);
                            alienImageView.toFront();
                            alienImageView.setViewOrder(-1000); //because negative values are rendered on top

                        }
                    }
            );
        });

        humans = clientModel.getHumans(gui.getNicknameChosen());

        humans.addListener((MapChangeListener<? super Position, ? super Integer>) _ -> {
            Platform.runLater(() -> {
                        List<Node> nodes = shipGrid.getChildren();
                        Iterator<Node> iterator = nodes.iterator();
                        while (iterator.hasNext()) {
                            Node node = iterator.next();

                            try {
                                ImageView nodeImageView = (ImageView) node;
                                if("human".equals(nodeImageView.getUserData())){
                                    iterator.remove();
                                }
                            } catch (ClassCastException e) {
                                //i was not a circle :(
                            }

                            try {
                                HBox twoHumansContainer = (HBox) node;
                                if("humans_container".equals(twoHumansContainer.getUserData())){
                                    iterator.remove();
                                }
                                //iterator.remove();
                            } catch (ClassCastException e) {
                                //i was not a hbx :(
                            }
                        }

                        for(Map.Entry<Position, Integer> entry : humans.entrySet()) {
                            Position pos = entry.getKey();
                            Integer numOfHumans = entry.getValue();
                            Integer colPos = clientModel.getLevel() == 0 ? pos.getY() + 1 : pos.getY();
                            if(numOfHumans == 1) {
                                ImageView humanImageView = new ImageView(humanCrewImage1);
                                humanImageView.setFitWidth(40);
                                humanImageView.setFitHeight(40);
                                humanImageView.setPreserveRatio(true);
                                humanImageView.setMouseTransparent(true);
                                humanImageView.setUserData("human"); //to identify human images for removal

                                shipGrid.getChildren().add(humanImageView);

                                GridPane.setRowIndex(humanImageView, pos.getX());
                                GridPane.setColumnIndex(humanImageView, colPos);
                                GridPane.setHalignment(humanImageView, HPos.CENTER);
                                GridPane.setValignment(humanImageView, VPos.CENTER);
                                humanImageView.setViewOrder(-1000);
                            }
                            else if(numOfHumans == 2) {
                                ImageView humanImageView1 = new ImageView(humanCrewImage1);
                                ImageView humanImageView2 = new ImageView(humanCrewImage1);
                                humanImageView1.setFitWidth(33);
                                humanImageView1.setFitHeight(33);
                                humanImageView1.setPreserveRatio(true);
                                humanImageView1.setMouseTransparent(true);

                                humanImageView2.setFitWidth(33);
                                humanImageView2.setFitHeight(33);
                                humanImageView2.setPreserveRatio(true);
                                humanImageView2.setMouseTransparent(true);

                                HBox container = new HBox();
                                container.setMouseTransparent(true);
                                container.setSpacing(5);
                                container.setAlignment(Pos.CENTER);
                                container.setUserData("humans_container");
                                container.getChildren().addAll(humanImageView1, humanImageView2);

                                shipGrid.getChildren().add(container);
                                GridPane.setRowIndex(container, pos.getX());
                                GridPane.setColumnIndex(container, colPos);
                                GridPane.setHalignment(container, HPos.CENTER);
                                GridPane.setValignment(container, VPos.CENTER);
                                humanImageView1.setViewOrder(-1000);
                                humanImageView2.setViewOrder(-1000);

                            }
                        }
                    }
            );
        });

    }

    /**
     * method used to inizialize batteries and boxes' listeners with their callbacks
     */
    private void batteryAndBoxInit(){
        batteries = clientModel.getBatteries(gui.getNicknameChosen());
        batteries.addListener((MapChangeListener<? super Position, ? super Integer>) _ -> {
            Platform.runLater(() -> {
                        List<Node> nodes = shipGrid.getChildren();
                        Iterator<Node> iterator = nodes.iterator();
                        while (iterator.hasNext()) {
                            Node node = iterator.next();
                            try {
                                HBox battContainer = (HBox) node;
                                if("batteries_container".equals(battContainer.getUserData())){
                                    iterator.remove();
                                }
                                //iterator.remove();
                            } catch (ClassCastException e) {
                                //i was not a hbx :(
                            }
                        }

                        for(Map.Entry<Position, Integer> entry : batteries.entrySet()) {
                            Position pos = entry.getKey();
                            Integer numOfBatteries = entry.getValue();
                            Integer colPos = clientModel.getLevel() == 0 ? pos.getY() + 1 : pos.getY();

                            Rectangle rect1 = new Rectangle(10, 20);
                            Rectangle rect2 = new Rectangle(10, 20);
                            Rectangle rect3 = new Rectangle(10, 20);
                            rect1.setFill(Color.LIGHTGREEN);
                            rect1.setStroke(Color.BLACK);
                            rect2.setFill(Color.LIGHTGREEN);
                            rect2.setStroke(Color.BLACK);
                            rect3.setFill(Color.LIGHTGREEN);
                            rect3.setStroke(Color.BLACK);
                            makeBatteryDraggable(rect1);
                            makeBatteryDraggable(rect2);
                            makeBatteryDraggable(rect3);

                            HBox container = new HBox();
                            container.setAlignment(Pos.CENTER);
                            container.setUserData("batteries_container");

                            shipGrid.getChildren().add(container);
                            GridPane.setRowIndex(container, pos.getX());
                            GridPane.setColumnIndex(container, colPos);

                            GridPane.setHalignment(container, HPos.CENTER);
                            GridPane.setValignment(container, VPos.CENTER);

                            Orientation orientation = clientModel.getPlayerByName(gui.getNicknameChosen()).getShip().getTile(pos.getX(), pos.getY()).getOrientation();
                            if(orientation.equals(Orientation.LEFT) || orientation.equals(Orientation.RIGHT)){
                                container.setRotate(90);
                            }
                            if(numOfBatteries == 1) {
                                container.getChildren().addAll(rect1);
                            }
                            if(numOfBatteries == 2) {
                                container.setSpacing(5);
                                container.getChildren().addAll(rect1, rect2);
                            }
                            else if(numOfBatteries == 3) {
                                container.setSpacing(6);
                                container.getChildren().addAll(rect1, rect2, rect3);
                            }
                        }
                    }
            );
        });

        boxes = clientModel.getBoxes(gui.getNicknameChosen());
        boxes.addListener((MapChangeListener<? super Position, ? super BoxType[]>) _ -> {
            Platform.runLater(() -> {
                        List<Node> nodes = shipGrid.getChildren();
                        Iterator<Node> iterator = nodes.iterator();
                        while (iterator.hasNext()) {
                            Node node = iterator.next();
                            try {
                                HBox battContainer = (HBox) node;
                                if("boxes_container".equals(battContainer.getUserData())){
                                    iterator.remove();
                                }
                                //iterator.remove();
                            } catch (ClassCastException e) {
                                //i was not a hbx :(
                            }
                        }

                        for(Map.Entry<Position, BoxType[]> entry : boxes.entrySet()) {
                            Position pos = entry.getKey();
                            BoxType[] currentBoxes = entry.getValue();
                            Integer colPos = clientModel.getLevel() == 0 ? pos.getY() + 1 : pos.getY();

                            HBox container = new HBox();
                            container.setAlignment(Pos.CENTER);
                            container.setUserData("boxes_container");

                            container.setOnDragOver(event -> {

                                    if (event.getGestureSource() != container && "box-node".equals(event.getDragboard().getString())) {
                                        event.acceptTransferModes(TransferMode.MOVE);
                                    }
                                    if (event.getGestureSource() != container && "box-node-available".equals(event.getDragboard().getString())) {
                                        event.acceptTransferModes(TransferMode.MOVE);
                                    }
                                    event.consume();

                            });

                            container.setOnDragDropped(event -> {
                                System.out.println("DROP DETECTED");
                                Dragboard db = event.getDragboard();
                                boolean success = false;

                                if (db.hasString() && db.getString().equals("box-node")) {
                                    Integer col = GridPane.getColumnIndex(container);
                                    Integer row = GridPane.getRowIndex(container);
                                    int c = col == null ? 0 : col;
                                    int r = row == null ? 0 : row;
                                    int colPoss = clientModel.getLevel() == 0 ? c-1 : c;

                                    lastCargoDropped = new Position(r, colPoss);

                                    Set<Integer> takenIndexes = new HashSet<>();
                                    for(Node node : container.getChildren()) {
                                        if(node instanceof Rectangle) {
                                            takenIndexes.add((Integer) node.getUserData());
                                        }
                                    }

                                    lastDroppedBoxIndex = -1;

                                    if (!takenIndexes.contains(2)) {
                                        lastDroppedBoxIndex = 2;
                                    }
                                    if (!takenIndexes.contains(1)) {
                                        lastDroppedBoxIndex = 1;
                                    }
                                    if (!takenIndexes.contains(0)) {
                                        lastDroppedBoxIndex = 0;
                                    }


                                    try {
                                        switchBoxes();
                                        success = true;
                                        System.out.println("DROP A BUON FINE");
                                    } catch (RemoteException e) {
                                        e.printStackTrace();
                                        // throw new RuntimeException(e);
                                    }
                                }

                                else if (db.hasString() && db.getString().equals("box-node-available")) {
                                    Integer col = GridPane.getColumnIndex(container);
                                    Integer row = GridPane.getRowIndex(container);
                                    int c = col == null ? 0 : col;
                                    int r = row == null ? 0 : row;
                                    int colPoss = clientModel.getLevel() == 0 ? c-1 : c;

                                    lastCargoDropped = new Position(r, colPoss);

                                    try {
                                        addBox();
                                        success = true;
                                        System.out.println("DROP A BUON FINE");
                                    } catch (RemoteException e) {
                                        e.printStackTrace();
                                        // throw new RuntimeException(e);
                                    }
                                }

                                event.setDropCompleted(success);
                                event.consume();
                            });

                            shipGrid.getChildren().add(container);
                            GridPane.setRowIndex(container, pos.getX());
                            GridPane.setColumnIndex(container, colPos);
                            GridPane.setHalignment(container, HPos.CENTER);
                            GridPane.setValignment(container, VPos.CENTER);

                            Integer i=0;
                            for(BoxType boxType : currentBoxes) {
                                if(boxType != null) {
                                    Color color = null;
                                    if (boxType.equals(BoxType.BLUE)) {
                                        color = Color.BLUE;
                                    } else if (boxType.equals(BoxType.RED)) {
                                        color = Color.RED;
                                    } else if (boxType.equals(BoxType.GREEN)) {
                                        color = Color.GREEN;
                                    } else if (boxType.equals(BoxType.YELLOW)) {
                                        color = Color.YELLOW;
                                    }
                                    Rectangle rect = new Rectangle(15, 15);
                                    rect.setFill(color);
                                    rect.setStroke(Color.BLACK);
                                    rect.setUserData(i);
                                    makeBoxDraggable(rect);
                                    container.getChildren().add(rect);
                                }
                                i++;
                            }
                        }
                    }
            );
        });

        availableBoxes = clientModel.getAvailableBoxes();
        availableBoxes.addListener((ListChangeListener<? super BoxType>) _ -> {
            Platform.runLater(() -> {
                availableBoxesHBox.getChildren().clear();

                for(BoxType boxType : availableBoxes) {
                    Rectangle rect1 = new Rectangle(20, 20);
                    Color color = null;

                    if(boxType.equals(BoxType.BLUE)){
                        color = Color.BLUE;
                    }else if(boxType.equals(BoxType.RED)){
                        color = Color.RED;
                    }else if(boxType.equals(BoxType.GREEN)){
                        color = Color.GREEN;
                    }else if(boxType.equals(BoxType.YELLOW)){
                        color = Color.YELLOW;
                    }

                    rect1.setFill(color);
                    rect1.setUserData(availableBoxes.indexOf(boxType));
                    makeBoxDraggable(rect1);

                    availableBoxesHBox.getChildren().add(rect1);
                    System.out.println("UPDATE: " + boxType);
                }
            });
        });
    }

    /**
     * Inizializes cards and the associated callback
     */
    private void cardInit(){
        currentCardID = clientModel.getCurrentCardID();
        currentCardID.addListener((observable, oldValue, newValue) -> {
            String imgPath = clientModel.getImagePath(newValue.intValue());
            String imageBckPath = getClass().getResource(imgPath).toExternalForm();
            if(newValue.intValue() == -1) {
                currentCardImg.setImage(null);
            }
            else {
                currentCardImg.setImage(new Image(imageBckPath));
                String name = clientModel.getCards().get(currentCardID.get()).getName();
                //System.out.println("Current name: " + name);

                DropShadow shadow = new DropShadow();
                shadow.setRadius(10);
                shadow.setOffsetX(0);
                shadow.setOffsetY(0);
                shadow.setColor(Color.color(1.0, 0.0, 0.0, 0.7));
                currentCardImg.setEffect(shadow);
                setBackgroundForCard(name);
                if(clientModel.getIsPlanets()){
                    int numOfPlanets = clientModel.getCards().get(currentCardID.getValue()).getNumOfPlanets();
                    for (int i = 0; i < planetButtons.size(); i++) {
                        planetButtons.get(i).setVisible(i < numOfPlanets);
                    }
                    availableBoxesHBox.setVisible(true);
                }else{
                    planetButton1.setVisible(false);
                    planetButton2.setVisible(false);
                    planetButton3.setVisible(false);
                    planetButton4.setVisible(false);
                    //availableBoxesHBox.setVisible(false);
                }

                if(clientModel.getIsDecisionCard()){
                    acceptRewardButton.setVisible(true);
                    rejectRewardButton.setVisible(true);
                }else{
                    acceptRewardButton.setVisible(false);
                    rejectRewardButton.setVisible(false);
                }
            }
        });
    }

    /**
     * dice's initialization
     */
    private void diceInit(){
        lastThrownSecondDice = clientModel.getSecondDiceValue();
        lastThrownSecondDice.addListener((observable, oldValue, newValue) -> {
            int lastThrownFirstDice = clientModel.getFirstDiceValue();
            String firstDiceString = String.valueOf(lastThrownFirstDice);
            int secondDiceInt = lastThrownSecondDice.getValue();
            String secondDiceString = String.valueOf(secondDiceInt);
            if(lastThrownFirstDice > 0) {
                String imgPath = "/org/example/gc03/gameImages/" + firstDiceString + ".png";
                String imageBckPath1 = getClass().getResource(imgPath).toExternalForm();
                imgPath = "/org/example/gc03/gameImages/" + secondDiceString + ".png";
                System.out.println(imgPath);
                String imageBckPath2 = getClass().getResource(imgPath).toExternalForm();

                firstDice.setImage(new Image(imageBckPath1));
                secondDice.setImage(new Image(imageBckPath2));
            }
            if(lastThrownFirstDice < 1 || lastThrownSecondDice.getValue() < 1) {
                firstDice.setImage(null);
                secondDice.setImage(null);
            }
        });
    }


    /**
     * sets the shipImages based on the level and also the background images of the card
     */
    private void setBoardShipImages(){
        String backgroundPath;
        if (clientModel.getLevel() == 0) {
            backgroundPath = getClass().getResource("/org/example/gc03/gameImages/FirstLevelBackground.jpeg").toExternalForm();
        } else {
            backgroundPath = getClass().getResource("/org/example/gc03/gameImages/SecondLevelBackground.png").toExternalForm();
        }
        setBackground(backgroundPath);

        String imageBackPath = getClass().getResource(this.shipPath).toExternalForm();
        Image shipIMG = new Image(imageBackPath);
        shipImg.setImage(shipIMG);

        imageBackPath = getClass().getResource(this.boardPath).toExternalForm();
        Image boardIMG = new Image(imageBackPath);
        boardImg.setImage(boardIMG);
    }

    /**
     * this method is used to set the background in different phase of the game
     * @param url of the image to load as background
     */
    public void setBackground(String url) {
        if (mainPane != null) {
            //debugBorderPaneState();
            System.out.println("url of background: " + url);
            Image image = new Image(url);
            if (image.isError()) {
                System.err.println("Error loading background image: " + url);
                setBackgroundWithCSS(url);
                return;
            }
            Platform.runLater(() -> {
                try {
                    Scene scene = mainPane.getScene();
                    if (scene != null) {
                        mainPane.prefWidthProperty().bind(scene.widthProperty());
                        mainPane.prefHeightProperty().bind(scene.heightProperty());
                    }else{
                        mainPane.setPrefSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
                    }
                    BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, false, true);
                    BackgroundImage backgroundImage = new BackgroundImage(image, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
                    Background background = new Background(backgroundImage);
                    mainPane.setBackground(background);

                    if (mainPane.getBackground() != null) {
                        System.out.println("Background images count: " + mainPane.getBackground().getImages().size());
                    }

                    System.out.println("Background set successfully using BackgroundImage");
                } catch (Exception e) {
                    System.err.println("[ERROR] Error setting background for level ");
                    setBackgroundWithCSS(url);
                }
            });
        }
    }

    /**
     * This method sets the listeners for error and info popup so that they are shown each time
     * a new value is set from the server
     */
    private void errorAndInfoInit(){
        System.out.println("client model uuid is " + clientModel.getUuid());
        clientModel.getError().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observableValue, String oldValue, String newValue) {
                if(!newValue.equals("NoMessage")){
                    //System.out.println("with id "+ clientModel.getWithId());
                    if(!clientModel.getWithId()){
                        showErrorPopup(clientModel.getErrorTitle(), newValue);
                    }else {
                        //System.out.println("With id  uuid : " + clientModel.getUuid());
                        showErrorPopup(clientModel.getErrorTitle(), newValue, clientModel.getUuid());
                    }
                    clientModel.setError("NoTitle", "NoMessage");
                }
            }
        });

        clientModel.getInfo().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observableValue, String oldValue, String newValue) {
                if(!newValue.equals("NoInfo")){
                    showInfoPopup(clientModel.getInfoTitle(), newValue);
                    clientModel.setInfo("NoTitle", "NoInfo");
                }
            }
        });
    }


    /**
     * alternative way to set the background
     * @param url
     */
    private void setBackgroundWithCSS(String url) {
        try{
            String cssUrl = "url('" + url + "')";
            System.out.println(cssUrl);
            String style = "-fx-background-image: " + cssUrl + ";" +
                    "-fx-background-size: cover;" +
                    "-fx-background-repeat: no-repeat;" +
                    "-fx-background-position: center center;";
            borderPane.setStyle(style);
            System.out.println("Background set using CSS fallback");
        }catch (Exception e) {
            System.err.println("CSS fallback also failed: " + e.getMessage());
            //e.printStackTrace();
        }
    }

    /**
     * sets the hourglass listener, each time getHourglass() turns true, the progress bar is started with the period
     * set in the clientModel
     */
    private void setUpHourglassListener() {
        startHourglass.toFront();
        if (clientModel.getHourglass() != null) {
            clientModel.getHourglass().addListener((observable, oldValue, newValue) -> {
                if(newValue){
                    Platform.runLater(() -> {
                        if(clientModel.getHourglassPeriod() <= 0){
                            //it means that it's time to pass to the next phase of the game
                            stopTimer();
                            this.progressBar.setVisible(false);
                            this.timerLabel.setVisible(false);
                            this.startHourglass.setVisible(false);
                        }else{
                            startTimer(clientModel.getHourglassPeriod());
                            clientModel.getHourglass().set(false); //resetting
                        }

                    });
                }
            });
        }
    }

    /**
     * starts the timer of the hourglass
     *
     * @param hourglassPeriod number of seconds
     */
    private void startTimer(int hourglassPeriod){
        if(hourglassPeriod <0){
            //tutorial level
            return;
        }
        if(countdownTimer!=null){
            //stopping an existing timer
            countdownTimer.stop();
        }

        //setting initial values
        remainingSeconds = hourglassPeriod;
        totalSeconds = hourglassPeriod;

        countdownTimer = new Timeline(
                new KeyFrame(Duration.millis(100), event -> {
                    remainingSeconds-=0.1;
                    //updating the visibility
                    updateCountDownDisplay();
                    updateProgressLine();

                    //checking countdown
                    if(remainingSeconds <= 0){
                        remainingSeconds = 0;
                        countdownTimer.stop();
                        onCountdownFinished();
                    }

                })

        );
        countdownTimer.setCycleCount(Timeline.INDEFINITE);
        countdownTimer.play();

        updateCountDownDisplay();
        updateProgressLine();

    }

    /**
     * every 0.1 second the label is updated
     */
    private void updateCountDownDisplay(){
        String time = formatTime(remainingSeconds);
        if(timerLabel != null){
            timerLabel.setText(time);
        }
    }

    /**
     * every 0.1 second the progress bar is updated so that
     * is fluent the progress line
     */
    private void updateProgressLine(){
        if(progressBar != null){
            double progress = (double) remainingSeconds/totalSeconds;
            progressBar.setProgress(progress);
            //System.out.println("Progress: " + progress + ", Remaining: " + remainingSeconds + ", Total: " + totalSeconds);
        }
    }

    /**
     * method which handles when the timer finishes
     */
    private void onCountdownFinished(){
        if(progressBar != null){
            progressBar.setProgress(0.0);
        }
        if(timerLabel != null){
            timerLabel.setText("00:00");
        }
    }

    /**
     * restarts the hourglass calling the server
     * @throws RemoteException
     */
    @FXML
    private void restartHourglass() throws RemoteException {
        gui.startHourglass(gui.getNicknameChosen());
    }

    /**
     * calculates minutes and seconds from a total second so that they can be displayed
     * @param totalSeconds
     * @return
     */
    private String formatTime(double totalSeconds){
        int minutes = ((int)totalSeconds % 3600) / 60;
        int seconds = (int)totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * stops the timer
     */
    private void stopTimer(){
        if(countdownTimer != null){
            countdownTimer.stop();
        }
    }

    /**
     * Initializes the game board and sets up listeners to update player positions.
     */
    private void inizializeBoard(){
        //Board initialization
        this.playerMarkers = new HashMap<>();
        this.playersPositions = new HashMap<>();
        watchingBoard = false;
        //binding markers container to board position for transitions
        this.player2Label = new Label();
        this.player3Label = new Label();
        this.player4Label = new Label();
        if(clientModel.getClientBoard()!=null){
            clientModel.getUpdateBoardProperty().addListener((observable, oldValue, newValue) -> {
                if(newValue){ //something has changed in the board
                    Platform.runLater(() -> {
                        System.out.println("new change of the board");
                        if(playersPositions.isEmpty() || playersPositions.size()< clientModel.getPlayers().size()){
                            //it means that we firstly have to set the initial position
                            for(Map.Entry<String, Integer> entry : clientModel.getClientBoard().getPlayersPositions().entrySet()){
                                if(!playersPositions.containsKey(entry.getKey())){
                                    setMarker(entry.getValue(), entry.getKey());
                                }
                            }
                        }else{
                            try {
                                Set<String> playerNames = new HashSet<>(playersPositions.keySet());
                                for (String playerName : playerNames) {
                                    int newPos = clientModel.getClientBoard().getPlayersPositions().get(playerName);
                                    int oldPos = playersPositions.get(playerName);
                                    //this is the case in which there is a simple update of the position
                                    System.out.println("Player " + playerName + " changed from " + oldPos + " to " + newPos);
                                    //there was a change for that player
                                    updatePosWithTrans(playerName, oldPos, newPos);
                                    if(newPos != oldPos){
                                        playersPositions.remove(playerName);
                                        playersPositions.put(playerName, newPos); //updating the local map
                                    }
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }
                        }

                        clientModel.setUpdateBoardProperty(false); //resetting
                    });
                }
            });
        }
    }

    /**
     * Updates the player's marker position with animation transition.
     *
     * @param playerName The name of the player.
     * @param oldPos The previous position index.
     * @param newPos The new position index.
     */
    private void updatePosWithTrans(String playerName, int oldPos, int newPos){
        ImageView marker = playerMarkers.get(playerName);
        if(marker == null){
            System.out.println("Player " + playerName + " not found.");
            return;
        }
        //System.out.println("[DEBUG] Player " + playerName + " changed to " + newPos);

        ClientBoardPosition oldPosition = clientModel.getClientBoard().getBoardPos()[oldPos];
        ClientBoardPosition newPosition = clientModel.getClientBoard().getBoardPos()[newPos];

        marker.setVisible(true);
        double deltaX = newPosition.getX() - oldPosition.getX();
        double deltaY = newPosition.getY() - oldPosition.getY();
        double newRotation = newPosition.getRotation();

        TranslateTransition translateTransition = new TranslateTransition(Duration.millis(800), marker);
        translateTransition.setByX(deltaX);
        translateTransition.setByY(deltaY);

        RotateTransition rotateTransition = new RotateTransition(Duration.millis(800), marker);
        rotateTransition.setToAngle(newRotation);

        ParallelTransition parallelTransition = new ParallelTransition(translateTransition, rotateTransition);
        parallelTransition.setOnFinished(event -> {
            marker.setLayoutX(newPosition.getX());
            marker.setLayoutY(newPosition.getY());
            marker.setRotate(newPosition.getRotation());
            marker.setTranslateX(0);
            marker.setTranslateY(0);
        });

        parallelTransition.play();

    }

    /**
     * Places a marker on the board for a given player.
     *
     * @param pos The position index on the board.
     * @param playerName The name of the player.
     */
    private void setMarker(int pos, String playerName){
        ImageView marker = playerMarkers.get(playerName);
        if(marker == null){
            //if the player has not set his marker yet
            //System.out.println("Player " + playerName + " has to be added");
            marker = new ImageView();
            ClientPlayer player = clientModel.getPlayerByName(playerName);
            marker.setImage(getImagePosition(player.getColor()));
            marker.setFitWidth(45);
            marker.setFitHeight(45);
            marker.setUserData(playerName);
            marker.setPreserveRatio(true);
            boardPane.getChildren().add(marker);
            playerMarkers.put(playerName, marker);
            playersPositions.put(playerName, pos); //adding the playerPos

        }
        ClientBoardPosition boardPosOfPlayer = clientModel.getClientBoard().getBoardPos()[pos];
        marker.setLayoutX(boardPosOfPlayer.getX()); //centering the marker
        marker.setLayoutY(boardPosOfPlayer.getY());
        marker.setRotate(boardPosOfPlayer.getRotation());
        marker.setVisible(true);
        marker.toFront();
    }

    /**
     * Removes a player's marker from the board.
     *
     * @param playerName The name of the player whose marker is to be removed.
     */
    public void removePlayerMarker(String playerName){
        ImageView marker = playerMarkers.remove(playerName);
        if(boardPane != null){
            boardPane.getChildren().remove(marker);
        }
    }

    /**
     * Retrieves the image corresponding to the given color.
     *
     * @param color The color string (e.g., "RED", "BLUE").
     * @return The Image object for the player's marker.
     */
    private Image getImagePosition(String color){
        Image marker = null;
        switch(color){
            case "RED":
                marker = new Image(getClass().getResourceAsStream("/org/example/gc03/gameImages/red.png"));
                break;
            case "YELLOW":
                marker = new Image(getClass().getResourceAsStream("/org/example/gc03/gameImages/yellow.png"));
                break;
            case "GREEN":
                marker = new Image(getClass().getResourceAsStream("/org/example/gc03/gameImages/green.png"));
                break;
            case "BLUE":
                marker = new Image(getClass().getResourceAsStream("/org/example/gc03/gameImages/blue.png"));
                break;
        }
        return marker;
    }

    /**
     * Completely refreshes and updates the revealed grid pane with the given tiles.
     *
     * @param tiles The list of tiles to display in the grid.
     */
    private void updateGridPaneCompletely(List<ClientTile> tiles) {
        revealedGrid.getChildren().clear();
        revealedGrid.getColumnConstraints().clear();
        if (revealedGrid.getRowConstraints().isEmpty()) {
            RowConstraints rc = new RowConstraints();
            rc.setMinHeight(10.0);
            rc.setPrefHeight(30.0);
            rc.setVgrow(Priority.SOMETIMES);
            revealedGrid.getRowConstraints().add(rc);
        }

        int currentColumn = 0;
        double imageWidth = 90.0;
        double horizontalMargin = 10.0;
        double columnWidthUserRequest = 100.0;

        for (ClientTile tile : tiles) {
            ImageView imgView = new ImageView();
            try {
                String imgBackPath = getClass().getResource(tile.getPath()).toExternalForm();
                Image img = new Image(imgBackPath);
                imgView.setImage(img);
                makeClickable(imgView, currentColumn);
                if(tile.getOrientation().equals(Orientation.TOP))
                    imgView.setRotate(0);
                if(tile.getOrientation().equals(Orientation.RIGHT))
                    imgView.setRotate(-90);
                if(tile.getOrientation().equals(Orientation.BOTTOM))
                    imgView.setRotate(-180);
                if(tile.getOrientation().equals(Orientation.LEFT))
                    imgView.setRotate(-270);

            } catch (NullPointerException | IllegalArgumentException e) {
                System.err.println("Errore nel caricamento dell'immagine per la tile: " + tile.getPath() + " - " + e.getMessage());
            }

            imgView.setFitHeight(90.0);
            imgView.setFitWidth(imageWidth); // 90.0
            imgView.setPickOnBounds(true);
            imgView.setPreserveRatio(true);

            revealedGrid.add(imgView, currentColumn, 0);

            Insets insets = new Insets(horizontalMargin, horizontalMargin, horizontalMargin, horizontalMargin);
            GridPane.setMargin(imgView, insets);

            ColumnConstraints cc = new ColumnConstraints();
            cc.setPrefWidth(columnWidthUserRequest);
            cc.setMinWidth(10.0);
            cc.setHgrow(Priority.SOMETIMES);
            revealedGrid.getColumnConstraints().add(cc);

            currentColumn++;
        }

        double newTotalWidth = tiles.size() * columnWidthUserRequest;

        anchorPane.setPrefWidth(newTotalWidth);

        revealedGrid.setPrefWidth(newTotalWidth);

    }

    /**
     * Applies rotation to the picked tile without animation.
     *
     * @param orientation The orientation to apply.
     */
    private void applyRotationWithoutAnimation(Orientation orientation) {
        pickedTile.setRotationAxis(Rotate.Z_AXIS);

        if(orientation.equals(Orientation.TOP))
            pickedTile.setRotate(0);
        if(orientation.equals(Orientation.RIGHT))
            pickedTile.setRotate(-90);
        if(orientation.equals(Orientation.BOTTOM))
            pickedTile.setRotate(-180);
        if(orientation.equals(Orientation.LEFT))
            pickedTile.setRotate(-270);

    }

    /**
     * Picks a hidden tile from the deck.
     *
     * @throws RemoteException if remote communication fails.
     */
    @FXML
    public void pickHiddenTile() throws RemoteException {
        ClientTile currentPickedTile = clientModel.getPlayerByName(gui.getNicknameChosen()).getPickedTile();
        if(currentPickedTile != null && currentPickedTile.getTileID() != -1) {
            //it doesn't do anything if the player has already picked a tile and is not the back of the tile
            System.out.println("[INFO]: statement unreachable");
            gui.pickHiddenTile();
            return;
        }
        pickedTile.setImage(tileBackImage);
        pickedTile.setRotate(0);
        hasToFlip = true; //because we want to 3D rotate only when picking a new tile
        gui.pickHiddenTile();

    }

    /**
     * Picks a revealed tile by index calling the server.
     *
     * @param index The index of the tile to pick.
     * @throws RemoteException if remote communication fails.
     */
    public void pickRevealedTile(int index) throws RemoteException {
        gui.pickRevealedTile(index);
    }

    /**
     * Picks a tile from the bench calling the server.
     *
     * @param index The index of the tile to pick from the bench.
     * @throws RemoteException if remote communication fails.
     */
    public void pickFromBench(int index) throws RemoteException {
        gui.pickFromBench(index);
    }

    /**
     * Removes the last added tile from the player’s board calling the server.
     *
     * @throws RemoteException if remote communication fails.
     */
    public void removeLastAddedTile() throws RemoteException {
        gui.removeLastAddedTile();
    }

    /**
     * Sets the crew placement as done calling the server.
     *
     * @throws RemoteException if remote communication fails.
     */
    public void setCrewDone() throws RemoteException {
        gui.setCrewDone();
    }

    /**
     * Plays the drawn card calling the server.
     *
     * @throws RemoteException if remote communication fails.
     */
    public void playDrawnCard() throws RemoteException {
        gui.playDrawnCard();
    }

    /**
     * Adds a tile to the specified position on the player's board calling the server.
     *
     * @param row The row index.
     * @param col The column index.
     * @throws RemoteException if remote communication fails.
     */
    public void addTile(int row, int col) throws RemoteException {
        gui.addTile(row, col);
    }

    /**
     * Discards the currently picked tile calling the server.
     *
     * @throws RemoteException if remote communication fails.
     */
    public void discardTile() throws RemoteException {
        gui.discardTile();
    }

    /**
     * Puts the picked tile into the bench calling the server.
     *
     * @throws RemoteException if remote communication fails.
     */
    public void putInBench() throws RemoteException {
        gui.putInBench();
    }

    /**
     * Rotates the picked tile to the left side
     * @throws RemoteException if remote communication fails.
     */
    public void rotateLeft() throws RemoteException {
        gui.rotateLeft();
    }

    /**
     * Rotates the picked tile to the right side
     *
     * @throws RemoteException if remote communication fails.
     */
    public void rotateRight() throws RemoteException {
        gui.rotateRight();
    }

    /**
     * Notifies the server that all the player’s activation decisions have been made.
     *
     * @throws RemoteException If communication with the server fails.
     */
    public void setAllDecisionsDone() throws RemoteException {
        gui.setAllDecisionsDone(clientModel.getState().get());
    }

    /**
     * Sends a command to the server to add a cargo box at the last known dropped position.
     *
     * @throws RemoteException If communication with the server fails.
     */

    public void addBox() throws RemoteException {
        gui.addBox(lastCargoDropped, lastDraggedBoxIndex);
    }

    /**
     * Sends a command to the server to remove a cargo box from the last known dragged position.
     *
     * @throws RemoteException If communication with the server fails.
     */
    public void removeBox() throws RemoteException {
        gui.removeBox(lastCargoDragged, lastDraggedBoxIndex);
    }

    /**
     * Sends a command to the server to switch two cargo boxes between dragged and dropped positions.
     *
     * @throws RemoteException If communication with the server fails.
     */
    public void switchBoxes() throws RemoteException {
        gui.switchBoxes(lastCargoDragged, lastDraggedBoxIndex, lastCargoDropped, lastDroppedBoxIndex);
    }

    /**
     * Sends a request to the server to sell a battery located at the last selected position.
     *
     * @throws RemoteException If communication with the server fails.
     */
    public void sellBattery() throws RemoteException {
        gui.sellBattery(lastSelectedBatteryPos);
    }


    /**
     * Makes an ImageView clickable to allow tile selection from the revealed tiles.
     *
     * @param imgView the ImageView representing a revealed tile
     * @param index the index of the revealed tile
     */
    private void makeClickable(ImageView imgView, int index){
        imgView.setOnMouseClicked(event -> {
            if (imgView.getImage() == null) {
                event.consume();
                return;
            }

            try {
                pickRevealedTile(index);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }

        });
    }

    /**
     * Makes an ImageView clickable to allow tile selection from the bench.
     *
     * @param imgView the ImageView representing a tile on the bench
     * @param index the index of the tile on the bench
     */
    private void makeClickableBench(ImageView imgView, int index){
        imgView.setOnMouseClicked(event -> {
            if (imgView.getImage() == null) {
                event.consume();
                return;
            }

            try {
                pickFromBench(index);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }

        });
    }

    /**
     * Sets up all the drop targets for drag-and-drop interactions.
     * Should only be called once during GUI initialization.
     */
    public void setupDropTargets() {
        System.out.println("Configurazione delle celle di destinazione (chiamata una sola volta)...");

        currentCardImg.addEventHandler(DragEvent.DRAG_OVER, event -> {
            if (event.getGestureSource() != currentCardImg && event.getDragboard().getString().equals("box-node")) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            if (event.getGestureSource() != currentCardImg && event.getDragboard().getString().equals("battery-node")) {
                event.acceptTransferModes(TransferMode.MOVE);
            }

            event.consume();
        });

        currentCardImg.addEventHandler(DragEvent.DRAG_DROPPED, event -> {
            System.out.println("DROP DETECTED (handler unico)");
            Dragboard db = event.getDragboard();
            boolean success = false;

            if (db.hasString() && db.getString().equals("box-node")) {
                try {
                    removeBox();
                    success = true;
                    System.out.println("DROP A BUON FINE");
                } catch (RemoteException e) {
                    e.printStackTrace();
                    // throw new RuntimeException(e);
                }
            }

            if (db.hasString() && db.getString().equals("battery-node")) {
                try {
                    sellBattery();
                    success = true;
                    System.out.println("DROP A BUON FINE");
                } catch (RemoteException e) {
                    e.printStackTrace();
                    // throw new RuntimeException(e);
                }
            }

            event.setDropCompleted(success);
            event.consume();
        });

        for (Node cell : shipGrid.getChildren()) {
            if (cell instanceof ImageView) {

                cell.addEventHandler(DragEvent.DRAG_OVER, event -> {
                    if (event.getGestureSource() != cell && event.getDragboard().getString().equals("battery-node")) {
                        event.acceptTransferModes(TransferMode.MOVE);
                    }
                    if (event.getGestureSource() != cell && event.getDragboard().getString().equals("box-node")) {
                        event.acceptTransferModes(TransferMode.MOVE);
                    }
                    if (event.getGestureSource() != cell && event.getDragboard().getString().equals("box-node-available")) {
                        event.acceptTransferModes(TransferMode.MOVE);
                    }
                    event.consume();
                });

                // Handler per quando il drag viene rilasciato sulla cella
                cell.addEventHandler(DragEvent.DRAG_DROPPED, event -> {
                    System.out.println("DROP DETECTED (handler unico)");
                    Dragboard db = event.getDragboard();
                    boolean success = false;

                    if (db.hasString() && db.getString().equals("battery-node")) {
                        Integer col = GridPane.getColumnIndex(cell);
                        Integer row = GridPane.getRowIndex(cell);
                        int c = col == null ? 0 : col;
                        int r = row == null ? 0 : row;
                        int colPos = clientModel.getLevel() == 0 ? c-1 : c;

                        lastSelectedTileToActivatePos = new Position(r, colPos);

                        try {
                            sendActivateDecision(); // <-- Questa ora verrà chiamata UNA SOLA VOLTA
                            success = true;
                            System.out.println("DROP A BUON FINE");
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                    }

                    if (db.hasString() && db.getString().equals("box-node-available")) {
                        Integer col = GridPane.getColumnIndex(cell);
                        Integer row = GridPane.getRowIndex(cell);
                        int c = col == null ? 0 : col;
                        int r = row == null ? 0 : row;
                        int colPos = clientModel.getLevel() == 0 ? c-1 : c;

                        lastCargoDropped = new Position(r, colPos);

                        try {
                            addBox();
                            success = true;
                            System.out.println("DROP A BUON FINE");
                        } catch (RemoteException e) {
                            e.printStackTrace();
                            // throw new RuntimeException(e);
                        }
                    }

                    else if (db.hasString() && db.getString().equals("box-node")) {
                        Integer col = GridPane.getColumnIndex(cell);
                        Integer row = GridPane.getRowIndex(cell);
                        int c = col == null ? 0 : col;
                        int r = row == null ? 0 : row;
                        int colPos = clientModel.getLevel() == 0 ? c-1 : c;

                        lastCargoDropped = new Position(r, colPos);
                        lastDroppedBoxIndex = 0;

                        try {
                            switchBoxes();
                            success = true;
                            System.out.println("DROP A BUON FINE");
                        } catch (RemoteException e) {
                            e.printStackTrace();
                            // throw new RuntimeException(e);
                        }
                    }

                    event.setDropCompleted(success);
                    event.consume();
                });
            }
        }
    }

    /**
     * Makes a battery rectangle draggable and prepares its dragboard content.
     *
     * @param source the Rectangle representing the battery
     */
    public void makeBatteryDraggable(final Rectangle source) {
        source.setOnDragDetected(event -> {
            System.out.println("Drag Detected sul rettangolo!");
            Dragboard db = source.startDragAndDrop(TransferMode.MOVE);
            WritableImage snapshot = source.snapshot(null, null);
            db.setDragView(snapshot);

            HBox batteryBox = new HBox();

            try{
                batteryBox = (HBox) source.getParent();
            }catch (ClassCastException e){
                //i was not an HBox :(
            }

            Integer startCol = GridPane.getColumnIndex(batteryBox);
            Integer startRow = GridPane.getRowIndex(batteryBox);
            int col = startCol == null ? 0 : startCol;
            int row = startRow == null ? 0 : startRow;
            int colPos = clientModel.getLevel() == 0 ? col-1 : col;
            lastSelectedBatteryPos = new Position(row, colPos);

            ClipboardContent content = new ClipboardContent();
            content.putString("battery-node");
            db.setContent(content);

            source.setOpacity(0.5);
            event.consume();
        });

        source.setOnDragDone(event -> {
            source.setOpacity(1.0);
            if (event.getTransferMode() == TransferMode.MOVE) {
                System.out.println("Drag Done: Spostamento completato.");
            } else {
                System.out.println("Drag Done: Spostamento fallito.");
            }
            event.consume();
        });
    }

    /**
     * Makes a box rectangle draggable and prepares its dragboard content.
     *
     * @param source the Rectangle representing the box
     */
    public void makeBoxDraggable(final Rectangle source) {
        source.setOnDragDetected(event -> {
            System.out.println("Drag Detected sul rettangolo!");
            Dragboard db = source.startDragAndDrop(TransferMode.MOVE);
            WritableImage snapshot = source.snapshot(null, null);
            db.setDragView(snapshot);


            lastDraggedBoxIndex = (Integer) source.getUserData();

            HBox boxContainer = (HBox) source.getParent();
            Integer col = GridPane.getColumnIndex(boxContainer);
            Integer row = GridPane.getRowIndex(boxContainer);
            int c = col == null ? 0 : col;
            int r = row == null ? 0 : row;
            int colPos = clientModel.getLevel() == 0 ? c-1 : c;
            lastCargoDragged = new Position(r, colPos);

            ClipboardContent content = new ClipboardContent();
            if(boxContainer.getUserData() != null && boxContainer.getUserData().equals("boxes_container")){
                content.putString("box-node");
            }
            else {
                content.putString("box-node-available");
            }
            db.setContent(content);

            source.setOpacity(0.5);
            event.consume();
        });

        source.setOnDragDone(event -> {
            source.setOpacity(1.0);
            if (event.getTransferMode() == TransferMode.MOVE) {
                System.out.println("Drag Done: Spostamento completato.");
            } else {
                System.out.println("Drag Done: Spostamento fallito.");
            }
            event.consume();
        });

        source.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;

            if (db.hasString() && db.getString().equals("box-node")) {
                HBox boxContainer = (HBox) source.getParent();
                Integer col = GridPane.getColumnIndex(boxContainer);
                Integer row = GridPane.getRowIndex(boxContainer);
                int c = col == null ? 0 : col;
                int r = row == null ? 0 : row;
                int colPos = clientModel.getLevel() == 0 ? c-1 : c;

                lastCargoDropped = new Position(r, colPos);
                lastDroppedBoxIndex = (Integer) source.getUserData();

                try {
                    switchBoxes();
                    success = true;
                    System.out.println("DROP A BUON FINE");
                } catch (RemoteException e) {
                    e.printStackTrace();
                    // throw new RuntimeException(e);
                }
            }

            event.setDropCompleted(success);
            event.consume();
        });
    }

    /**
     * Makes an ImageView draggable by configuring drag detection and completion behavior.
     *
     * @param imageView the ImageView to make draggable
     */
    private void makeDraggable(ImageView imageView) {
        imageView.setOnDragDetected(event -> {
            if (imageView.getImage() == null) {
                event.consume();
                return;
            }

            Dragboard db = imageView.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();

            draggedImage = imageView.getImage();
            content.put(CUSTOM_IMAGE_DATA_FORMAT, "dragging_image");
            db.setContent(content);

            WritableImage snapshot = imageView.snapshot(null, null);
            db.setDragView(snapshot, snapshot.getWidth(), snapshot.getHeight());
            imageView.setOpacity(0.5);

            System.out.println("Drag Detected su: " + imageView.getImage().toString().substring(0,20) + "...");
            event.consume();
        });

        imageView.setOnDragDone(event -> {
            imageView.setOpacity(1.0);

            if (event.getTransferMode() == TransferMode.MOVE) {
                System.out.println("Drag Done: Immagine mossa da sorgente.");
            } else {
                System.out.println("Drag Done: Trasferimento non completato o non MOVE.");
            }
            draggedImage = null;
            event.consume();
        });
    }

    /**
     * Configures left-click, middle-click, and right-click actions for a grid ImageView.
     * Used for removing or setting aliens/humans in the grid.
     *
     * @param targetView the ImageView in the grid
     */

    private void makeLeftClickableToRemove(ImageView targetView) {
        targetView.setOnMouseClicked(event -> {
            Integer c = GridPane.getColumnIndex(targetView);
            Integer r = GridPane.getRowIndex(targetView);

            if(c == null)
                c = 0;
            if(r == null)
                r = 0;

            if(clientModel.getLevel() == 0)
                c -= 1;

            if(event.getButton() == MouseButton.PRIMARY){
                try {
                    gui.removeTile(r, c);
                    gui.setAlien(r, c, AlienType.PURPLE);
                    gui.removeCrew(r, c, 1);
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }

            if(event.getButton() == MouseButton.MIDDLE){
                try {
                    gui.setHuman(r, c);
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }

            if(event.getButton() == MouseButton.SECONDARY){
                try {
                    gui.setAlien(r, c, AlienType.YELLOW);
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    /**
     * Makes an ImageView droppable for tiles being dragged from the source.
     *
     * @param targetView the ImageView acting as a drop target
     */
    private void makeDroppable(ImageView targetView) {
        targetView.setOnDragOver(event -> {
            if (event.getGestureSource() != targetView &&
                    event.getDragboard().hasContent(CUSTOM_IMAGE_DATA_FORMAT)) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        targetView.setOnDragEntered(event -> {
            if (event.getGestureSource() != targetView &&
                    event.getDragboard().hasContent(CUSTOM_IMAGE_DATA_FORMAT)) {
                targetView.setStyle("-fx-border-color: green; -fx-border-width: 2;");
            }
            event.consume();
        });

        targetView.setOnDragExited(event -> {
            targetView.setStyle("");
            event.consume();
        });

        targetView.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasContent(CUSTOM_IMAGE_DATA_FORMAT) && draggedImage != null) {
                // Azioni da eseguire al rilascio:
                Integer c = GridPane.getColumnIndex(targetView);
                Integer r = GridPane.getRowIndex(targetView);

                if(c == null)
                    c = 0;
                if(r == null)
                    r = 0;

                try {
                    if(clientModel.getLevel() == 0)
                        addTile(r, c-1);
                    else
                        addTile(r, c);
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }

                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }

    /**
     * Makes an ImageView on the bench droppable for tiles being dragged from the source.
     *
     * @param targetView the ImageView on the bench acting as a drop target
     */
    private void makeDroppableBench(ImageView targetView) {
        targetView.setOnDragOver(event -> {
            if (event.getGestureSource() != targetView &&
                    event.getDragboard().hasContent(CUSTOM_IMAGE_DATA_FORMAT)) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        targetView.setOnDragEntered(event -> {
            if (event.getGestureSource() != targetView &&
                    event.getDragboard().hasContent(CUSTOM_IMAGE_DATA_FORMAT)) {
                targetView.setStyle("-fx-border-color: green; -fx-border-width: 2;");
            }
            event.consume();
        });

        targetView.setOnDragExited(event -> {
            targetView.setStyle("");
            event.consume();
        });

        targetView.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasContent(CUSTOM_IMAGE_DATA_FORMAT) && draggedImage != null) {
                Integer c = GridPane.getColumnIndex(targetView);
                Integer r = GridPane.getRowIndex(targetView);

                if(c == null)
                    c = 0;
                if(r == null)
                    r = 0;

                try {
                    putInBench();
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }

                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }

    /**
     * Sets up a PerspectiveCamera for 3D effects on the picked tile.
     * The camera is applied when the scene property becomes available.
     */
    private void setupPerspectiveCamera(){
        pickedTile.sceneProperty().addListener((observable, oldValue, newValue) -> {
            if(newValue!=null){
                newValue.setCamera(new PerspectiveCamera());
            }
        });
    }

    /**
     * Loads various images used throughout the GUI, such as tiles, cards, aliens, and humans.
     * Uses different paths based on the current game level.
     */
    private void loadImages(){
        try{

            this.shipPath = (clientModel.getLevel() == 0) ? "/org/example/gc03/boardsImgs/cardboard-1.jpg" : "/org/example/gc03/boardsImgs/cardboard-1b.jpg";
            this.boardPath = (clientModel.getLevel() == 0) ? "/org/example/gc03/boardsImgs/cardboard-3.png" : "/org/example/gc03/boardsImgs/cardboard-5.png";
            tileBackImage = new Image(getClass().getResourceAsStream("/org/example/gc03/tilesImgs/GT-new_tiles_16_for web157.jpg"));
            cardBackImage1 = new Image(getClass().getResourceAsStream("/org/example/gc03/cardsImgs/GT-cards_I_IT_0121.jpg"));
            cardBackImage2 = new Image(getClass().getResourceAsStream("/org/example/gc03/cardsImgs/GT-cards_II_IT_0121.jpg"));


            goldAlienImage = new Image(getClass().getResourceAsStream("/org/example/gc03/gameImages/goldAlien.png"));
            purpleAlienImage = new Image(getClass().getResourceAsStream("/org/example/gc03/gameImages/purpleAlien.png"));
            humanCrewImage1 = new Image(getClass().getResourceAsStream("/org/example/gc03/gameImages/humanCrew.png"));

        }catch(Exception e){
            System.out.println("Error loading some images");
            e.printStackTrace();
        }
    }

    /**
     * Initializes listeners for credit updates and mouse click events on credit groups.
     * Handles credit value changes and displays popups with credit information.
     */
    private void creditsListenerInit(){
        clientModel.getCredits().addListener((observableValue, oldValue, newValue) ->{
            int delta = newValue.intValue() - oldValue.intValue();
            System.out.println("delta: " + delta);
            gainCred(delta);
            this.checkCredit = false;
        });

        for(Group group: creditGroups){
            group.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
                int total = credits.get(group).intValue();
                showInfoPopup("Credit's info",   total + " credits of value: " + group.getUserData());

            });
        }
    }

    /**
     * Adds credit images to the GUI based on the amount of credits gained.
     *
     * @param deltaCredits the amount of credits gained
     */
    private void gainCred(int deltaCredits){
        if(deltaCredits == 0){
            return;
        }
        if(deltaCredits == 1){
            addImageView(0);
        }else if(deltaCredits == 2){
            addImageView(1);

        }else if(deltaCredits == 5) {
            addImageView(2);
        }else if(deltaCredits ==10){
            addImageView(3);
        }else if(deltaCredits ==50){
            addImageView(4);
        }else{
            splitDelta(deltaCredits);
        }
        if(!checkCredit){
            checkTotalCredits();
        }
    }

    /**
     * Splits the total credit delta into appropriate denominations recursively.
     *
     * @param deltaCredits the remaining amount to split
     */
    private void splitDelta(int deltaCredits){
        if(deltaCredits < 5){
            gainCred(2);
            gainCred(deltaCredits-2);
        }else{
            gainCred(5);
            gainCred(deltaCredits-5);
        }
    }

    /**
     * Recalculates and updates the total credits by grouping them into optimal denominations.
     * Prevents unnecessary checks if already done.
     */
    private void checkTotalCredits(){
        this.checkCredit = true; //we have already checked
        int total = getTotalCredits();
        if(total >= 50){
            removeAll();
            gainCred(50);
            gainCred(total-50);
        } else if (total >= 40){
            removeAll();
            for(int i = 0; i < 4; i++){
                gainCred(10);
            }
            gainCred(total-40);
        } else if (total >= 30) {
            removeAll();
            for(int i = 0; i < 3; i++){
                gainCred(10);
            }
            gainCred(total-30);
        } else if (total >= 20) {
            removeAll();
            for(int i = 0; i < 2; i++){
                gainCred(10);
            }
            gainCred(total-20);
        } else if(total > 10){
            removeAll();
            gainCred(10);
            gainCred(total-10);
        }
    }

    /**
     * Removes all credit images and resets credit values to zero.
     */
    private void removeAll(){
        for(Group group: creditGroups){
            if(group.getChildren().size() > 1) {
                group.getChildren().remove(1, group.getChildren().size());
            }
            credits.remove(group);
            credits.put(group, 0);
        }

    }


    /**
     * Calculates the total amount of credits currently displayed in the GUI.
     *
     * @return the total value of credits
     */
    private int getTotalCredits(){
        int sum = 0;
        for(int i = 0; i<creditGroups.length; i++){
            int val = (int) creditGroups[i].getUserData();
            sum+=credits.get(creditGroups[i]).intValue()*val;
        }
        return sum;
    }

    /**
     * Adds a visual credit image to the appropriate credit group and updates its count.
     *
     * @param index the index of the credit denomination
     */
    private void addImageView(int index){
        int n = credits.get(creditGroups[index]).intValue();
        ImageView iv = new ImageView(creditsImages[index]);
        iv.setFitWidth(167);
        iv.setFitHeight(78);
        iv.setPreserveRatio(true);
        iv.setTranslateY(-n * 8);
        iv.setTranslateX(n * 2);

        DropShadow shadow = new DropShadow();
        shadow.setRadius(5.0);
        shadow.setOffsetX(3.0);
        shadow.setOffsetY(3.0);
        shadow.setColor(Color.color(0.4, 0.5, 0.5));
        iv.setEffect(shadow);

        creditGroups[index].getChildren().add(iv);
        credits.put(creditGroups[index], n+1);

    }

    /**
     * Initializes credit images and groups, sets their values and default appearance.
     */
    private void inizializeCredits(){
        this.creditsImages = new Image[5];
        this.creditsImages[0] = new Image(getClass().getResourceAsStream("/org/example/gc03/boardsImgs/1Credits.png"));
        this.creditsImages[1] = new Image(getClass().getResourceAsStream("/org/example/gc03/boardsImgs/2Credits.png"));
        this.creditsImages[2] = new Image(getClass().getResourceAsStream("/org/example/gc03/boardsImgs/5Credits.png"));
        this.creditsImages[3] = new Image(getClass().getResourceAsStream("/org/example/gc03/boardsImgs/10Credits.png"));
        this.creditsImages[4] = new Image(getClass().getResourceAsStream("/org/example/gc03/boardsImgs/50Credits.png"));
        this.creditGroups = new Group[5];
        credit1Group.setUserData(1);
        credit2Group.setUserData(2);
        credit5Group.setUserData(5);
        credit10Group.setUserData(10);
        credit50Group.setUserData(50);
        this.creditGroups[0] = credit1Group;
        this.creditGroups[1] = credit2Group;
        this.creditGroups[2] = credit5Group;
        this.creditGroups[3] = credit10Group;
        this.creditGroups[4] = credit50Group;
        setColorCredits();
        this.credits = new HashMap<>();
        credits.put(credit1Group, 0);
        credits.put(credit2Group, 0);
        credits.put(credit5Group, 0);
        credits.put(credit10Group, 0);
        credits.put(credit50Group, 0);
    }

    /**
     * Sets the visibility of all credit groups.
     *
     * @param visibility whether the groups should be visible
     */
    private void setCreditsVisibility(boolean visibility){
        for(int i = 0; i < creditGroups.length; i++){
            creditGroups[i].setVisible(visibility);
        }
    }

    /**
     * Applies a greyscale color filter and reduced opacity to all credit images,
     * for a visually distinct "not owned" appearance.
     */
    private void setColorCredits(){
        ColorAdjust colorAdjust = new ColorAdjust();
        colorAdjust.setSaturation(-1);
        for(int i = 0; i < creditsImages.length; i++){
            ImageView image = new ImageView(creditsImages[i]);
            image.setEffect(colorAdjust);
            image.setOpacity(0.6);
            image.setFitWidth(167);
            image.setFitHeight(78);
            image.setPreserveRatio(true);
            creditGroups[i].getChildren().add(image);
        }


    }

    /**
     * Performs a 3D flip animation on a tile ImageView, switching from the back to the front image.
     *
     * @param targetView the ImageView to animate
     * @param frontImage the image to show after the flip
     */
    private void performFlipAnimation(ImageView targetView, Image frontImage){
        // Make sure we're starting from the back image
        if (targetView.getImage() != tileBackImage) {
            targetView.setImage(tileBackImage);
        }
        targetView.setRotationAxis(Rotate.Y_AXIS);
        targetView.setRotate(0);
        //first rotation from 0-180
        RotateTransition rotator1 = new RotateTransition(Duration.millis(500), targetView);
        rotator1.setAxis(Rotate.Y_AXIS);
        rotator1.setFromAngle(0);
        rotator1.setToAngle(90);
        rotator1.setInterpolator(Interpolator.LINEAR);
        rotator1.setCycleCount(1);

        //last rotation 180-360
        RotateTransition rotator2 = new RotateTransition(Duration.millis(500), targetView);
        rotator2.setAxis(Rotate.Y_AXIS);
        rotator2.setFromAngle(90);
        rotator2.setToAngle(180);
        rotator2.setInterpolator(Interpolator.LINEAR);
        rotator2.setCycleCount(1);

        // Chain the animations smoothly
        rotator1.setOnFinished(event -> {
            // Change the image at the midpoint
            targetView.setImage(frontImage);
            targetView.setScaleX(-1);

            // Immediately continue with the second half of the flip
            rotator2.play();
        });

        //it is resetted the axis for normal 2D rotation
        rotator2.setOnFinished(event -> {
            targetView.setRotationAxis(Rotate.Z_AXIS);
            targetView.setRotate(0);
            targetView.setScaleX(1);
        });
        // Start the first half of the rotation
        rotator1.play();
    }
    /**
     * Handles key press events for toggling the game board visibility
     * with animated transitions and visibility management.
     */
    @FXML
    private void handleKeyPress() {
        double deltaY = 0;
        boolean visibility;
        if(!watchingBoard) {
            visibility = true;
            deltaY = TRANSLATION_AMOUNT_Y;
        }
        else{
            deltaY = -TRANSLATION_AMOUNT_Y;
            visibility = false;
        }
        watchingBoard = !watchingBoard;

        TranslateTransition transition = new TranslateTransition(ANIMATION_DURATION, rootContentPane);
        transition.setOnFinished(event -> {
            setVisibilityDeck(visibility);
            if(clientModel.getState().getValue() != null && !clientModel.getState().getValue().equals("SHIP")){
                setVisibilityDeck(false);
            }
        });
        transition.setByY(deltaY);

        transition.play();
    }

    /**
     * Dynamically generates a ship layout composed of an image and a grid of tiles.
     * method used to visualize ships of other players
     *
     * @param initialLayoutX the X position for the ship image
     * @param initialLayoutY the Y position for the ship image
     * @param scaleFactor scaling factor for image and grid dimensions
     * @param shipPathToImg path to the background image for the ship
     * @param playerName the name of the player whose ship is to be displayed
     * @return a list containing the ship ImageView and the GridPane with tile ImageViews
     */
    public List<Node> generateShipLayout(double initialLayoutX, double initialLayoutY, double scaleFactor, String shipPathToImg, String playerName) {
        Pane rootPane = new Pane();

        ImageView shipImg = new ImageView();

        String imageBackPath = getClass().getResource(shipPathToImg).toExternalForm();
        Image shipIMG = new Image(imageBackPath);
        shipImg.setImage(shipIMG);

        shipImg.setFitHeight(548.0 * scaleFactor);
        shipImg.setFitWidth(756.0 * scaleFactor);
        shipImg.setLayoutX(initialLayoutX);
        shipImg.setLayoutY(initialLayoutY);
        shipImg.setPickOnBounds(true);
        shipImg.setPreserveRatio(true);
        GridPane shipGrid = new GridPane();
        shipGrid.setAlignment(Pos.CENTER);

        double originalShipImgLayoutX = 187.0;
        double originalShipImgLayoutY = 276.0;
        double originalShipGridLayoutX = 215.0;
        double originalShipGridLayoutY = 300.0;

        double offsetX = (originalShipGridLayoutX - originalShipImgLayoutX) * scaleFactor;
        double offsetY = (originalShipGridLayoutY - originalShipImgLayoutY) * scaleFactor;

        shipGrid.setLayoutX(initialLayoutX + offsetX);
        shipGrid.setLayoutY(initialLayoutY + offsetY);

        shipGrid.setMaxHeight(Double.NEGATIVE_INFINITY);
        shipGrid.setMaxWidth(Double.NEGATIVE_INFINITY);
        shipGrid.setMinHeight(Double.NEGATIVE_INFINITY);
        shipGrid.setMinWidth(Double.NEGATIVE_INFINITY);
        shipGrid.setPrefHeight(500.0 * scaleFactor);
        shipGrid.setPrefWidth(700.0 * scaleFactor);

        int numColumns = 7;
        for (int i = 0; i < numColumns; i++) {
            ColumnConstraints colConst = new ColumnConstraints();
            colConst.setHgrow(Priority.SOMETIMES);
            colConst.setMinWidth(10.0); // Valore fisso come da FXML
            colConst.setPrefWidth(100.0 * scaleFactor);
            shipGrid.getColumnConstraints().add(colConst);
        }

        int numRows = 5;
        for (int i = 0; i < numRows; i++) {
            RowConstraints rowConst = new RowConstraints();
            rowConst.setVgrow(Priority.SOMETIMES);
            rowConst.setMinHeight(10.0); // Valore fisso come da FXML
            rowConst.setPrefHeight(30.0 * scaleFactor);
            shipGrid.getRowConstraints().add(rowConst);
        }
        double cellImageViewFitHeight = 90.0 * scaleFactor;
        double cellImageViewFitWidth = 90.0 * scaleFactor;
        double marginValue = 10.0 * scaleFactor;
        Insets cellInsets = new Insets(marginValue, marginValue, marginValue, marginValue);

        for (int rowIndex = 0; rowIndex < numRows; rowIndex++) {
            for (int colIndex = 0; colIndex < numColumns; colIndex++) {
                ImageView cellImageView = new ImageView();
                cellImageView.setFitHeight(cellImageViewFitHeight);
                cellImageView.setFitWidth(cellImageViewFitWidth);
                cellImageView.setPickOnBounds(true);
                cellImageView.setPreserveRatio(true);

                GridPane.setHalignment(cellImageView, HPos.CENTER);
                GridPane.setValignment(cellImageView, VPos.CENTER);
                GridPane.setMargin(cellImageView, cellInsets);
                GridPane.setRowIndex(cellImageView, rowIndex);
                GridPane.setColumnIndex(cellImageView, colIndex);


                shipGrid.getChildren().add(cellImageView);
            }
        }


        List<ObservableClientTile> tiles = clientModel.getPlayerByName(playerName).getShip().getTiles();
        for(Node node : shipGrid.getChildren()) {
            try {
                Integer row = GridPane.getRowIndex(node);
                Integer col = GridPane.getColumnIndex(node);
                int currentRow = (row == null) ? 0 : row;
                int currentColumn = (col == null) ? 0 : col;

                int index = currentRow * 7 + currentColumn;
                ObservableClientTile tile = tiles.get(index);


                if (index < 35) {
                    tile.addListener(new ChangeListener() {
                        @Override
                        public void changed(ObservableValue observable, Object oldValue, Object newValue) {
                            ClientTile tile = (ClientTile) newValue;
                            if (tile.getTileID() == -1) {
                                ((ImageView) node).setImage(null);
                                return;
                            }
                            String imageBackPath = getClass().getResource(tile.getPath()).toExternalForm();
                            Image frontTileImage = new Image(imageBackPath);
                            ((ImageView) node).setImage(frontTileImage);
                            if(tile.getOrientation().equals(Orientation.TOP))
                                node.setRotate(0);
                            if(tile.getOrientation().equals(Orientation.RIGHT))
                                node.setRotate(-90);
                            if(tile.getOrientation().equals(Orientation.BOTTOM))
                                node.setRotate(-180);
                            if(tile.getOrientation().equals(Orientation.LEFT))
                                node.setRotate(-270);
                        }
                    });
                }
            }catch (ClassCastException e){}
        }

        initializeShipUpdatesForOtherPlayers(shipGrid, scaleFactor, playerName);

        return List.of(shipImg, shipGrid);
    }

    /**
     * Initializes a listener on the game state property from the client model.
     * Updates the GUI based on the new state, ensuring that only the relevant
     * components are shown for each game phase.
     */
    private void inizializeStateListener() {
        clientModel.getState().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observableValue, String oldValue, String newValue) {
                System.out.println("[INFO] State changed: oldValue=" + oldValue + ", newValue=" + newValue);
                switch(newValue.toUpperCase()){
                    case "CHECK":
                        //checkShipBuilding state
                        checkShipViewUpdate();
                        break;
                    case "CREW":
                        //setCrew state
                        setCrewViewUpdate();
                        break;
                    case "CARD":
                        //ship building state
                        setupDropTargets();
                        playCardViewUpdate();
                        break;
                    case "END":
                    default:
                        //default it does not do anything
                        break;
                }
            }
        });

    }

    /**
     * Sets up the default view when the ship building phase begins.
     * Hides irrelevant UI elements and prepares the layout for tile placement.
     */
    private void defaultViewShipBuilding(){
        availableBoxesHBox.setVisible(true);
        acceptRewardButton.setVisible(false);
        rejectRewardButton.setVisible(false);
        destroyedLabel.setVisible(false);
        title.setText("BUILD YOUR SHIP!");
        playCardButton.setVisible(false);
        crewDoneButton.setVisible(false);
        setDecisionsDoneButton.setVisible(false);
        setCreditsVisibility(false);
        setVisibilityDeck(false);

    }

    /**
     * Updates the GUI to reflect the "CHECK" state, where the user is reviewing their ship.
     * This includes hiding ship-building elements and showing destroyed tiles status
     */
    private void checkShipViewUpdate() {
        //removing from visibility unuseful elements of the previous phase
        title.setText("CHECKING SHIPS...");
        System.out.println("CHECK SHIP");
        rectPickedTile.setVisible(false);
        pickedTile.setVisible(false);
        setCreditsVisibility(false);
        revealedPane.setVisible(false);
        destroyedLabel.setVisible(true);

        //starting
        startInfo.setVisible(false);
        start1.setVisible(false);
        start2.setVisible(false);
        start3.setVisible(false);
        start4.setVisible(false);

        //button
        remLastAddedButton.setVisible(false);
        discardButton.setVisible(false);
        pickHiddenButton.setVisible(false);
        rotLeftButton.setVisible(false);
        rotRightButton.setVisible(false);
        playCardButton.setVisible(false);
        crewDoneButton.setVisible(false);
        //deck
        setVisibilityDeck(false);
        //hourglass
        startHourglass.setVisible(false);
        progressBar.setVisible(false);
    }

    /**
     * Updates the GUI to reflect the "CREW" state, prompting the user to select their crew.
     * Adjusts visibility of elements to allow crew-specific actions only.
     */
    private void setCrewViewUpdate() {
        title.setText("CHOOSE YOUR CREW");
        pickedTile.setVisible(false);
        setCreditsVisibility(false);
        revealedPane.setVisible(false);

        //starting
        startInfo.setVisible(false);
        start1.setVisible(false);
        start2.setVisible(false);
        start3.setVisible(false);
        start4.setVisible(false);

        //button
        remLastAddedButton.setVisible(false);
        discardButton.setVisible(false);
        pickHiddenButton.setVisible(false);
        rotLeftButton.setVisible(false);
        rotRightButton.setVisible(false);
        playCardButton.setVisible(false);
        crewDoneButton.setVisible(true);
        //deck
        setVisibilityDeck(false);
        //hourglass
        startHourglass.setVisible(false);
        progressBar.setVisible(false);
    }

    /**
     * Updates the GUI for the "CARD" state, where the user is allowed to play cards.
     * Shows relevant controls for decision-making and hides previous phase components.
     */
    private void playCardViewUpdate() {
        title.setText("PLAY CARD AND WIN!");
        setCreditsVisibility(true);
        pickedTile.setVisible(false);
        revealedPane.setVisible(false);
        setDecisionsDoneButton.setVisible(true);

        //starting
        startInfo.setVisible(false);
        start1.setVisible(false);
        start2.setVisible(false);
        start3.setVisible(false);
        start4.setVisible(false);

        //button
        remLastAddedButton.setVisible(false);
        discardButton.setVisible(false);
        pickHiddenButton.setVisible(false);
        rotLeftButton.setVisible(false);
        rotRightButton.setVisible(false);
        playCardButton.setVisible(true);
        crewDoneButton.setVisible(false);
        //deck
        setVisibilityDeck(false);
        //hourglass
        startHourglass.setVisible(false);
        progressBar.setVisible(false);
    }


    /**
     * Shows or hides the deck UI components based on the given visibility flag.
     *
     * @param visibility true to show deck components; false to hide them.
     */
    private void setVisibilityDeck(boolean visibility){
        hiddenDeck1.setVisible(visibility);
        hiddenDeck2.setVisible(visibility);
        hiddenDeck3.setVisible(visibility);
        hiddenDeck4.setVisible(visibility);
        stackPane1.setVisible(visibility);
        stackPane2.setVisible(visibility);
        stackPane3.setVisible(visibility);
        stackPane4.setVisible(visibility);
        if(visibility){
            hiddenDeck1.toFront();
            hiddenDeck2.toFront();
            hiddenDeck3.toFront();
            hiddenDeck4.toFront();
        }
    }
    /**
     * Initializes the behavior of a hidden deck slot, the back image is based on level:
     * <ul>
     *     <li> level 0: back of the card of first level</li>
     *     <li> level 1: back of the card of the first or second level, depends on the card</li>
     * </ul>
     *
     * @param imgView ImageView component representing a deck.
     * @param index Index of the deck in the model.
     */
    private void inizializeHidden(ImageView imgView, int index) {
        Image image = null;
        if(clientModel.getLevel()==1) {
            image = getBackImage(clientModel.getDeck(index).getFirst());
        }else if(clientModel.getLevel()==0) {
             image = cardBackImage1;
        }
        //Image image  = getBackImage(clientModel.getDeck(index).getFirst());
        imgView.setImage(image);
        deckRevealedCards.put(index, new ArrayList<>());
        imgView.setOnMouseClicked(event -> {
            try {
                if(imgView.getImage() == null){
                    event.consume();
                    return;
                }
                this.deckIndexToReveal = index;
                imageViewDeckToReveal = imgView;
                gui.lookAtDeck(index);
                event.consume();

            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }

        });
    }

    /**
     * Adds a listener to monitor when the server allows the player to look at a deck.
     * When triggered, it reveals the selected deck and resets the flag.
     */
    private void addLookAtDeckListener(){
        clientModel.getCanLookTheDeck().addListener(new ChangeListener<Boolean>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
                if(newValue){
                        Platform.runLater(() -> {
                            //the server has setted true, so we can look the decks
                            System.out.println("response: " + clientModel.getCanLookTheDeck().get());
                            revealDeck(deckIndexToReveal, imageViewDeckToReveal);

                            clientModel.setCanLookTheDeck(false); //resetting
                        });


                }
            }
        });
    }

    /**
     * Triggers the process to visually reveal a deck's contents with animations.
     * Prevents revealing multiple decks simultaneously.
     *
     * @param index Index of the deck to reveal.
     * @param imgView ImageView component representing the deck.
     */
    private void revealDeck(int index, ImageView imgView) {
        if(isAnyDeckRevealed){
            return; //do not allow revealing another deck
        }
        showDeck(index, imgView);

    }


    /**
     * Handles the full reveal animation for a specific deck. Cards flip and spread out
     * from the deck, with each card getting a flip animation.
     *
     * @param index Index of the deck being revealed.
     * @param originalImgView The original deck image view to be replaced during animation.
     */
    private void showDeck(int index, ImageView originalImgView) {
        System.out.println("showDeck: " + index);
        isAnyDeckRevealed = true;
        currentlyRevealedDeck = index;

        Pane parent = (Pane) originalImgView.getParent();
        GridPane parentGrid = (GridPane) parent.getParent();
        if(mainPane!=null){
            parentGrid.toFront();
        }
        if(!originalGridRotations.containsKey(index)){
            originalGridRotations.put(index, parentGrid.getRotate());
        }
        RotateTransition straightGridPane = new RotateTransition(Duration.millis(200), parentGrid);
        straightGridPane.setToAngle(0);
        straightGridPane.setInterpolator(Interpolator.EASE_OUT);
        straightGridPane.play();

        originalImgView.setVisible(false);

        List<ImageView> currentDeckCards = deckRevealedCards.get(index);
        currentDeckCards.clear(); //clear any existing cards

        List<Integer> deck = clientModel.getDeck(index);
        straightGridPane.setOnFinished(event -> {
            //creating animated cards for each card
            for(int i = 0; i<deck.size(); i++){
                ImageView animatedCard = new ImageView();
                int id = deck.get(i);
                animatedCard.setImage(getBackImage(id));
                animatedCard.setLayoutX(originalImgView.getLayoutX() + originalImgView.getFitWidth() / 2 - animatedCard.getFitWidth() / 2);
                animatedCard.setLayoutY(originalImgView.getLayoutY() + originalImgView.getFitHeight() / 2 - animatedCard.getFitHeight() / 2);
                animatedCard.setFitWidth(originalImgView.getFitWidth());
                animatedCard.setFitHeight(originalImgView.getFitHeight());
                animatedCard.setPickOnBounds(true);
                animatedCard.setPreserveRatio(true);
                animatedCard.setRotate(0);

                parent.getChildren().add(animatedCard);
                animatedCard.toFront();
                currentDeckCards.add(animatedCard);
            }
            System.out.println("SIZE CURRENT DECK: "+currentDeckCards.size());
            revealDeckCards(index, originalImgView);
        });

        straightGridPane.play();
        if(mainPane != null){
            EventHandler<MouseEvent> clickHandler = event->{
                boolean clickedOnRevealedCard = false;
                for(ImageView card : currentDeckCards){
                    if(card.getBoundsInParent().contains(event.getX(), event.getY())){
                        clickedOnRevealedCard = true;
                        break;
                    }
                }
                if(!clickedOnRevealedCard){
                    hideDeck(currentlyRevealedDeck, originalImgView);
                    mainPane.removeEventFilter(MouseEvent.MOUSE_CLICKED, this.currentOutsideClickHandler);
                    this.currentOutsideClickHandler = null;
                }
                event.consume();
            };
            this.currentOutsideClickHandler = clickHandler;
            mainPane.addEventFilter(MouseEvent.MOUSE_CLICKED, clickHandler);
        }
    }

    /**
     * Animates the flipping and spreading of individual cards in a deck.
     *
     * @param index Index of the revealed deck.
     * @param originalImgView ImageView of the original deck used for layout reference.
     */
    private void revealDeckCards(int index, ImageView originalImgView) {
        List<ImageView> currentDeckCards = deckRevealedCards.get(index);
        List<Integer> deck = clientModel.getDeck(index);
        Duration flipPartDuration = Duration.millis(300);
        Duration animationDuration = Duration.millis(600);
        ParallelTransition transition = new ParallelTransition();
        System.out.println("Cards to animate: " + currentDeckCards.size());
        double cardSpacing = 180; //distance between cards
        int i;
        for(i = 0; i < currentDeckCards.size(); i++){
            ImageView animatedCard = currentDeckCards.get(i);

            double offsetX = (i-1)*cardSpacing;
            double offsetY = 0; //spacing only horizzontalyy


            Timeline animation = new Timeline();
            animation.getKeyFrames().addAll(
                    new KeyFrame(Duration.ZERO, new KeyValue(animatedCard.translateXProperty(), 0)),
                    new KeyFrame(Duration.ZERO, new KeyValue(animatedCard.translateYProperty(), 0)),
                    new KeyFrame(animationDuration, new KeyValue(animatedCard.translateXProperty(), offsetX, Interpolator.EASE_OUT)),
                    new KeyFrame(animationDuration, new KeyValue(animatedCard.translateYProperty(), offsetY, Interpolator.EASE_OUT))
            );
            RotateTransition rotator1 = new RotateTransition(flipPartDuration, animatedCard);
            rotator1.setAxis(Rotate.Y_AXIS);
            rotator1.setFromAngle(0);
            rotator1.setToAngle(90);
            rotator1.setInterpolator(Interpolator.LINEAR);

            //last rotation 180-360
            RotateTransition rotator2 = new RotateTransition(flipPartDuration, animatedCard);
            rotator2.setAxis(Rotate.Y_AXIS);
            rotator2.setFromAngle(90);
            rotator2.setToAngle(180);
            rotator2.setInterpolator(Interpolator.LINEAR);

            // Chain the animations smoothly
            final int cardIndex = i;
            rotator1.setOnFinished(event -> {
                // Change the image at the midpoint
                int id = deck.get(cardIndex);
                try{
                    String imagePath = clientModel.getImagePath(id);
                    //String imagePath = clientModel.getCards().get(id).getImgPath();
                    Image image = new Image(getClass().getResource(imagePath).toExternalForm());
                    animatedCard.setImage(image);
                    animatedCard.setScaleX(-1); //flipping horizzontally to correct the image orientation
                    System.out.println("Flipped card " + cardIndex + " to front image: " + imagePath);
                }catch (Exception e){
                    System.out.println("Error loading card image");
                    e.printStackTrace();
                }
            });

            SequentialTransition flipAnimation = new SequentialTransition(rotator1, rotator2);
            ParallelTransition singleCardComposite = new ParallelTransition();
            singleCardComposite.getChildren().addAll(animation, flipAnimation);
            SequentialTransition delayedSingleCardAnimation = new SequentialTransition(
                    new PauseTransition(Duration.millis(cardIndex*200)),
                    singleCardComposite
            );
            transition.getChildren().add(delayedSingleCardAnimation);
        }
        transition.play();
    }

    /**
     * Reverses the deck reveal animation, flips cards back, and restores original state.
     *
     * @param index Index of the deck to hide.
     * @param originalImgView ImageView of the deck to be made visible again.
     */
    private void hideDeck(int index, ImageView originalImgView) {
        if(!isAnyDeckRevealed || currentlyRevealedDeck!=index){
            return;
        }
        List<ImageView> currentDeckCards = deckRevealedCards.get(index);
        Pane parent = (Pane) originalImgView.getParent();
        GridPane grid = (GridPane) parent.getParent();

        Double originalRotation = originalGridRotations.getOrDefault(index, 0.0);

        Duration duration = Duration.millis(800);
        ParallelTransition transition = new ParallelTransition();
        Image backImage = getBackImage(clientModel.getDeck(index).getFirst());
        int i;
        for(i = 0; i < currentDeckCards.size(); i++){
            ImageView animatedCard = currentDeckCards.get(i);

            Timeline animation = new Timeline();
            animation.getKeyFrames().addAll(
                    new KeyFrame(Duration.ZERO, new KeyValue(animatedCard.translateXProperty(), animatedCard.getTranslateX())),
                    new KeyFrame(Duration.ZERO, new KeyValue(animatedCard.translateYProperty(), animatedCard.getTranslateY())),
                    new KeyFrame(duration, new KeyValue(animatedCard.translateXProperty(), 0, Interpolator.EASE_IN)),
                    new KeyFrame(duration, new KeyValue(animatedCard.translateYProperty(), 0, Interpolator.EASE_IN))
            );
            RotateTransition rotator1 = new RotateTransition(Duration.millis(300), animatedCard);
            rotator1.setAxis(Rotate.Y_AXIS);
            rotator1.setFromAngle(180);
            rotator1.setToAngle(90);
            rotator1.setInterpolator(Interpolator.LINEAR);

            //last rotation 180-360
            RotateTransition rotator2 = new RotateTransition(Duration.millis(300), animatedCard);
            rotator2.setAxis(Rotate.Y_AXIS);
            rotator2.setFromAngle(90);
            rotator2.setToAngle(0);
            rotator2.setInterpolator(Interpolator.LINEAR);

            rotator1.setOnFinished(event -> {
                // Change the image at the midpoint
                animatedCard.setImage(backImage); //resetting the back image
                //resetImgView(index);
                animatedCard.setScaleX(1);

                rotator2.play();
            });

            SequentialTransition fullFlipTransition = new SequentialTransition(rotator1, rotator2);

            ParallelTransition singleCardCompositeAnimation = new ParallelTransition();
            singleCardCompositeAnimation.getChildren().addAll(animation, fullFlipTransition);

            SequentialTransition delayedSingleCardAnimation = new SequentialTransition(
                    new PauseTransition(Duration.millis((currentDeckCards.size() - i - 1) * 150)),
                    singleCardCompositeAnimation
            );
            transition.play();
        }

        // Sequence for hiding: cards animate back, THEN GridPane reverts rotation, THEN cleanup
        SequentialTransition hideSequence = new SequentialTransition();
        hideSequence.getChildren().add(transition); // First, the card animations

        // After cards are hidden, revert the GridPane's rotation
        RotateTransition revertGridPane = new RotateTransition(Duration.millis(300), grid);
        revertGridPane.setToAngle(originalRotation); // Revert to stored original angle
        revertGridPane.setInterpolator(Interpolator.EASE_OUT);
        hideSequence.getChildren().add(revertGridPane); // Then, the GridPane rotates back

        hideSequence.setOnFinished(event -> {
            // This block runs AFTER all animations (cards back, then GridPane reverts)
            for(ImageView animatedCard : currentDeckCards){
                parent.getChildren().remove(animatedCard);
            }
            currentDeckCards.clear();
            originalImgView.setVisible(true); // Show the original deck image again
            isAnyDeckRevealed = false;
            currentlyRevealedDeck = -1;

            // Clean up global click handler if used
            if (mainPane != null && this.currentOutsideClickHandler != null) {
                mainPane.removeEventFilter(MouseEvent.MOUSE_CLICKED, this.currentOutsideClickHandler);
                this.currentOutsideClickHandler = null;
            }
        });
        hideSequence.play();
    }

    /**
     * Returns the appropriate back image based on the card ID.
     *
     * @param id Card identifier.
     * @return Image object representing the card back.
     */
    private Image getBackImage(int id){
        String currentCardPath = clientModel.getImagePath(id);
        //String currentCardPath = clientModel.getCards().get(id).getImgPath();
        if(currentCardPath.contains("_I_")){
            return cardBackImage1;
        } else{
            return cardBackImage2;
        }
    }

    /**
     * Sets the background image for a card based on its name.
     * Different card types have different back designs to visually distinguish them.
     *
     * @param name The name of the card to determine its background image.
     */
    private void setBackgroundForCard(String name){
        if(name.equals("EPIDEMIA") ||  name.equals("PIOGGIA DI METEORITI") || name.equals("ZONA DI GUERRA")){
            setBackground(getClass().getResource("/org/example/gc03/gameImages/playCardBack1.png").toExternalForm());
        }else if(name.equals("PIRATI") || name.equals("CONTRABBANDIERI") || name.equals("SCHIAVISTI")){
            setBackground(getClass().getResource("/org/example/gc03/gameImages/playCardBack3.jpg").toExternalForm());
        }else{
            setBackground(getClass().getResource("/org/example/gc03/gameImages/playCardBack2.png").toExternalForm());
        }

    }


    /**
     * Handles the selection of a starting position during ship setup.
     * Parses the button's text to determine the selected position and
     * confirms the choice via a confirmation popup before finalizing it.
     *
     * @param event The action event triggered by clicking a starting position button.
     * @throws RemoteException If communication with the server fails.
     */
    @FXML
    public void startingPosClick(ActionEvent event) throws RemoteException {
        System.out.println("Starting position clicked! Number of players: " + clientModel.getNumPlayers());
        Button clickedButton = (Button) event.getSource();
        System.out.println("Button: " + clickedButton.getId() + ", Text: " + clickedButton.getText());
        String buttonText = clickedButton.getText();
        try {
            int buttonNumber = Integer.parseInt(buttonText);
            Runnable confirm = () ->{
                int equivalentStartingPos;
                switch (buttonNumber) {
                    case 1:
                        equivalentStartingPos = 0;
                        break;
                    case 2:
                        equivalentStartingPos = clientModel.getLevel() == 0 ? 2 : 3;
                        break;
                    case 3:
                        equivalentStartingPos = clientModel.getLevel() == 0 ? 3 : 5;
                        break;
                    case 4:
                        equivalentStartingPos = clientModel.getLevel() == 0 ? 4 : 6;
                        break;
                    default:
                        System.out.println("Bottone non riconosciuto");
                        return;
                }
                try {
                    gui.setShipDone(equivalentStartingPos);
                    //disableStart();
                } catch (RemoteException e) {
                    showErrorPopup("Error setting your position", e.getMessage());
                    return;
                }

            };
            showConfirmationPopup("Confirm your position", "Are you sure you want to choos your starting position? \n\n You will no longer be able to modify your ship", confirm);
        } catch (NumberFormatException e) {
            System.err.println("Errore: il testo del bottone non è un numero valido: " + buttonText);
            return;
        }

    }

    /**
     * Attaches a right-click event to a grid cell to enable sub-ship selection.
     * Stores the list index as user data and handles right-click detection.
     *
     * @param rect The rectangle shape representing a grid cell.
     * @param pos The position on the grid.
     * @param listIndex The index in the list associated with this cell.
     */
    private void updateHighlightRectangle(Rectangle rect, Position pos, int listIndex) {
        rect.setUserData(listIndex);

        rect.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            if (event.getButton() == MouseButton.SECONDARY) {
                Object userData = ((Node) event.getSource()).getUserData();
                if (userData instanceof Integer) {
                    int clickedListIndex = (Integer) userData;
                    int clickedRow = GridPane.getRowIndex((Node) event.getSource());
                    int clickedCol = GridPane.getColumnIndex((Node) event.getSource());

                    try {
                        handleCellRightClick(clickedRow, clickedCol, clickedListIndex);
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }
                }
                event.consume(); // Consuma l'evento per evitare ulteriore propagazione
            }
        });

        rect.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                try {
                    gui.removeTile(pos.getX(), pos.getY());
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
                event.consume(); // Consuma l'evento per evitare ulteriore propagazione
            }
        });
    }

    /**
     * Processes the right-click event on a grid cell and communicates the
     * sub-ship choice to the server.
     *
     * @param row The row index of the clicked cell.
     * @param column The column index of the clicked cell.
     * @param listIndex The index in the sub-ship list associated with the cell.
     * @throws RemoteException If communication with the server fails.
     */
    private void handleCellRightClick(int row, int column, int listIndex) throws RemoteException {
        System.out.println("Click destro sulla cella: Riga=" + row + ", Colonna=" + column + ", IndiceListaAssociato=" + listIndex);
        gui.chooseSubShip(listIndex);
    }

    /**
     * Sends an activation decision to the server for a tile previously selected by the player.
     * After sending the decision, it removes temporary highlight rectangles from the UI.
     *
     * @throws RemoteException If communication with the server fails.
     */
    @FXML
    private void sendActivateDecision() throws RemoteException {
        if(true){
            int col = lastSelectedTileToActivatePos.getY();
            if(clientModel.getLevel() == 0){
                col++;
            }
            ClientTile selectedTile = clientModel.getPlayerByName(gui.getNicknameChosen()).getShip().getTile(lastSelectedTileToActivatePos.getX(), col);
            System.out.println(lastSelectedTileToActivatePos + " " + lastSelectedBatteryPos);
            String type = selectedTile.getType();
            gui.sendActivateDecision(lastSelectedBatteryPos, lastSelectedTileToActivatePos, type);
        }
        List<Node> nodes = shipGrid.getChildren();
        Iterator<Node> iterator = nodes.iterator();
        while (iterator.hasNext()) {
            Node node = iterator.next();
            try {
                Rectangle lastTileActivated = (Rectangle) node;
                if("selectedTileToActivate".equals(lastTileActivated.getUserData()) || "selectedBattery".equals(lastTileActivated.getUserData())){
                    iterator.remove();
                }
            } catch (ClassCastException e) {
                //i was not a rect :(
            }
        }

        lastTypeOfDecision = 0;

    }



    /**
     * Handles player planet selection based on the button clicked.
     *
     * @param actionEvent The button click event.
     * @throws RemoteException If communication with the server fails.
     */
    public void choosePlanet(ActionEvent actionEvent) throws RemoteException {
        System.out.println("Choose planet clicked");
        Button button = (Button) actionEvent.getSource();
        System.out.println(button.getText());
        if(button.getText().equals("1")){
            gui.choosePlanet(0);
        }else if (button.getText().equals("2")){
            gui.choosePlanet(1);
        }else if (button.getText().equals("3")){
            gui.choosePlanet(2);
        }else if (button.getText().equals("4")){
            gui.choosePlanet(3);
        }
    }

    /**
     * Handles acceptance or rejection of a reward based on the button clicked.
     *
     * @param actionEvent The event triggered by a reward button click.
     * @throws RemoteException If communication with the server fails.
     */
    public void handleReward(ActionEvent actionEvent) throws RemoteException {
        Button button = (Button) actionEvent.getSource();
        if(button.getText().equals("Accept reward!")){
            gui.handleReward(true);
        }else if(button.getText().equals("Reject reward!")){
            gui.handleReward(false);
        }
    }

    /**
     * Initializes the rules popup component by placing a clickable rules icon
     * on the screen. When clicked, it opens the rules of the game.
     */
    private void inizializeRulesPopup(){
        Image rulImg = new Image(getClass().getResourceAsStream("/org/example/gc03/gameImages/rulesImage.png"));
        this.rulesImg = new ImageView(rulImg);
        this.rulesImg.setVisible(true);
        rulesImg.setLayoutX(50);
        rulesImg.setLayoutY(750);
        rulesImg.setFitWidth(100);
        rulesImg.setFitHeight(100);
        rulesImg.setPreserveRatio(true);
        rootContentPane.getChildren().add(rulesImg);
        rulesImg.setOnMouseClicked(event -> {
            System.out.println("click detected");
            if(rulesImg.getImage() == null){
                System.out.println("imageNull");
                event.consume();
                return;
            }
            showRulesPopup("GALAXY TRUCKER - Rules of the Game", getRules());
        });
    }

    /**
     * Returns a multi-phase instruction string that describes the complete gameplay
     * flow of the Galaxy Trucker game.
     *
     * @return Formatted multi-line string containing the game rules.
     */
    private String getRules() {
        return """
        >>> 🚀 GALAXY TRUCKER - SYSTEM PROTOCOLS ONLINE <<<

        [PHASE 1] 🛠️ SHIP BUILDING
        • Drag & drop ship tiles onto the grid.
        • Use button to rotate and discard tiles.

        [PHASE 2] 🔍 SHIP VALIDATION
        • System will auto-highlight invalid connections.
        • LEFT-CLICK to remove faulty tiles.
        • If a sub-ship is formed, LEFT-CLICK to select the one to keep.

        [PHASE 3] 👽CREW DEPLOYMENT
        • LEFT-CLICK  → Purple alien.
        • RIGHT-CLICK → Yellow alien.
        • MIDDLE-CLICK → Human crew.

        [PHASE 4] 🎮 MISSION EXECUTION
        • Use buttons to perform actions.
        • Drag batteries onto tiles to activate them.
        • Drag batteries or boxes on the card to lose them.
        • Drag boxes into cargo holds to store them.
        • Drag boxes into other boxes to switch them.
        • Press "Set All Decision Done" when ready.

        [PHASE 5] 🏆 FINAL SCORING
        •  Winners!

        >>> END OF TRANSMISSION – GOOD LUCK, TRUCKER! 🚀
    """;
    }

    /**
     * Displays the rules popup with the given title and message.
     * Brings the popup to the front and animates its appearance.
     *
     * @param title   The title to display in the popup.
     * @param message The message body to display in the popup.
     */
    public void showRulesPopup(String title, String message){
        rulesTitleLabel.setText(title);
        rulesMessageLabel.setText(message);

        //setting visibility now
        rulesPopup.setVisible(true);
        rulesPopup.toFront();

        animatePopup(rulesPopupPanel, rulesPopup);
    }

    /**
     * Hides the rules popup with a fade-and-shrink animation.
     * Once the animation is complete, the popup is made invisible.
     */
    public void hideRulesPopup(){
        //fade from opacity 0 to 1
        FadeTransition ft = new FadeTransition(Duration.millis(500), rulesPopup);
        ft.setFromValue(1);
        ft.setToValue(0);

        ScaleTransition st = new ScaleTransition(Duration.millis(500), rulesPopupPanel);
        st.setFromX(1);
        st.setToX(0.7);
        st.setFromY(1);
        st.setToY(0.7);

        //playing the transition toghether
        ParallelTransition pt = new ParallelTransition(ft, st);
        pt.setOnFinished(event -> {
            rulesPopup.setVisible(false); //resetting the visibility to false
        });
        pt.play();
    }

    /**
     * Plays a popup animation to scale and fade in the provided popup panel.
     *
     * @param panel The VBox panel containing the popup content.
     * @param popup The StackPane representing the popup container.
     */
    private void animatePopup(VBox panel, StackPane popup){
        panel.setScaleX(0.7);
        panel.setScaleY(0.7);
        popup.setOpacity(0);

        //fade from opacity 0 to 1
        FadeTransition ft = new FadeTransition(Duration.millis(500), popup);
        ft.setFromValue(0);
        ft.setToValue(1);

        ScaleTransition st = new ScaleTransition(Duration.millis(500), panel);
        st.setFromX(0.7);
        st.setToX(1);
        st.setFromY(0.7);
        st.setToY(1);

        //playing the transition toghether
        ParallelTransition pt = new ParallelTransition(ft, st);
        pt.play();
    }

    /**
     * Sets up listeners and UI bindings to reflect other players' ship state in real-time.
     * This includes aliens, humans, batteries, and cargo boxes.
     *
     * @param shipGrid    The GridPane representing the player's ship layout.
     * @param scaleFactor UI scale factor for rendering crew, batteries, and boxes.
     * @param playerName  The name of the player whose ship state is being observed.
     */
    private void initializeShipUpdatesForOtherPlayers(GridPane shipGrid, double scaleFactor, String playerName){
        ObservableMap<Position, AlienType> aliens = clientModel.getAliens(playerName);
        aliens.addListener((MapChangeListener<? super Position, ? super AlienType>) _ -> {
            Platform.runLater(() -> {
                        List<Node> nodes = shipGrid.getChildren();
                        Iterator<Node> iterator = nodes.iterator();
                        while (iterator.hasNext()) {
                            Node node = iterator.next();

                            try {
                                ImageView nodeImageView = (ImageView) node;
                                if("alien".equals(nodeImageView.getUserData())){
                                    iterator.remove();
                                }
                            } catch (ClassCastException e) {
                                //i was not a circle :( or imageView
                            }
                        }

                        for(Map.Entry<Position, AlienType> entry : aliens.entrySet()) {
                            Position pos = entry.getKey();
                            AlienType alienType = entry.getValue();

                            Image alienImage = (alienType.equals(AlienType.PURPLE))?purpleAlienImage: goldAlienImage;
                            ImageView alienImageView = new ImageView(alienImage);
                            alienImageView.setFitWidth(33*scaleFactor);
                            alienImageView.setFitHeight(33*scaleFactor);
                            alienImageView.setPreserveRatio(true);
                            alienImageView.setMouseTransparent(true);
                            alienImageView.setUserData("alien");

                            shipGrid.getChildren().add(alienImageView);
                            Integer colPos = clientModel.getLevel() == 0 ? pos.getY() + 1 : pos.getY();
                            GridPane.setRowIndex(alienImageView, pos.getX());
                            GridPane.setColumnIndex(alienImageView, colPos);
                            GridPane.setHalignment(alienImageView, HPos.CENTER);
                            GridPane.setValignment(alienImageView, VPos.CENTER);
                            alienImageView.toFront();
                            alienImageView.setViewOrder(-1000); //because negative values are rendered on top
                        }
                    }
            );
        });

        ObservableMap<Position, Integer> humans = clientModel.getHumans(playerName);

        humans.addListener((MapChangeListener<? super Position, ? super Integer>) _ -> {
            Platform.runLater(() -> {
                        List<Node> nodes = shipGrid.getChildren();
                        Iterator<Node> iterator = nodes.iterator();
                        while (iterator.hasNext()) {
                            Node node = iterator.next();

                            try {
                                ImageView nodeImageView = (ImageView) node;
                                if("human".equals(nodeImageView.getUserData())){
                                    iterator.remove();
                                }
                            } catch (ClassCastException e) {
                                //i was not a circle :(
                            }

                            try {
                                HBox twoHumansContainer = (HBox) node;
                                if("humans_container".equals(twoHumansContainer.getUserData())){
                                    iterator.remove();
                                }
                                //iterator.remove();
                            } catch (ClassCastException e) {
                                //i was not a hbx :(
                            }
                        }

                        for(Map.Entry<Position, Integer> entry : humans.entrySet()) {
                            Position pos = entry.getKey();
                            Integer numOfHumans = entry.getValue();
                            Integer colPos = clientModel.getLevel() == 0 ? pos.getY() + 1 : pos.getY();
                            if(numOfHumans == 1) {
                                ImageView humanImageView = new ImageView(humanCrewImage1);
                                humanImageView.setFitWidth(40*scaleFactor);
                                humanImageView.setFitHeight(40*scaleFactor);
                                humanImageView.setPreserveRatio(true);
                                humanImageView.setMouseTransparent(true);
                                humanImageView.setUserData("human"); //to identify human images for removal

                                shipGrid.getChildren().add(humanImageView);

                                GridPane.setRowIndex(humanImageView, pos.getX());
                                GridPane.setColumnIndex(humanImageView, colPos);
                                GridPane.setHalignment(humanImageView, HPos.CENTER);
                                GridPane.setValignment(humanImageView, VPos.CENTER);
                                humanImageView.setViewOrder(-1000);
                            }
                            else if(numOfHumans == 2) {
                                ImageView humanImageView1 = new ImageView(humanCrewImage1);
                                ImageView humanImageView2 = new ImageView(humanCrewImage1);
                                humanImageView1.setFitWidth(33*scaleFactor);
                                humanImageView1.setFitHeight(33*scaleFactor);
                                humanImageView1.setPreserveRatio(true);
                                humanImageView1.setMouseTransparent(true);

                                humanImageView2.setFitWidth(33*scaleFactor);
                                humanImageView2.setFitHeight(33*scaleFactor);
                                humanImageView2.setPreserveRatio(true);
                                humanImageView2.setMouseTransparent(true);

                                HBox container = new HBox();
                                container.setMouseTransparent(true);
                                container.setSpacing(5*scaleFactor);
                                container.setAlignment(Pos.CENTER);
                                container.setUserData("humans_container");
                                container.getChildren().addAll(humanImageView1, humanImageView2);

                                shipGrid.getChildren().add(container);
                                GridPane.setRowIndex(container, pos.getX());
                                GridPane.setColumnIndex(container, colPos);
                                GridPane.setHalignment(container, HPos.CENTER);
                                GridPane.setValignment(container, VPos.CENTER);
                                humanImageView1.setViewOrder(-1000);
                                humanImageView2.setViewOrder(-1000);


                            }
                        }
                    }
            );
        });
        //******** CREW INIT **********//

        //******** BATTERY BOX INIT **********//
        ObservableMap<Position, Integer> batteries = clientModel.getBatteries(playerName);
        batteries.addListener((MapChangeListener<? super Position, ? super Integer>) _ -> {
            Platform.runLater(() -> {
                        List<Node> nodes = shipGrid.getChildren();
                        Iterator<Node> iterator = nodes.iterator();
                        while (iterator.hasNext()) {
                            Node node = iterator.next();
                            try {
                                HBox battContainer = (HBox) node;
                                if("batteries_container".equals(battContainer.getUserData())){
                                    iterator.remove();
                                }
                                //iterator.remove();
                            } catch (ClassCastException e) {
                                //i was not a hbx :(
                            }
                        }

                        for(Map.Entry<Position, Integer> entry : batteries.entrySet()) {
                            Position pos = entry.getKey();
                            Integer numOfBatteries = entry.getValue();
                            Integer colPos = clientModel.getLevel() == 0 ? pos.getY() + 1 : pos.getY();

                            Rectangle rect1 = new Rectangle(10*scaleFactor, 20*scaleFactor);
                            Rectangle rect2 = new Rectangle(10*scaleFactor, 20*scaleFactor);
                            Rectangle rect3 = new Rectangle(10*scaleFactor, 20*scaleFactor);
                            rect1.setFill(Color.LIGHTGREEN);
                            rect1.setStroke(Color.BLACK);
                            rect2.setFill(Color.LIGHTGREEN);
                            rect2.setStroke(Color.BLACK);
                            rect3.setFill(Color.LIGHTGREEN);
                            rect3.setStroke(Color.BLACK);

                            HBox container = new HBox();
                            container.setAlignment(Pos.CENTER);
                            container.setUserData("batteries_container");

                            shipGrid.getChildren().add(container);
                            GridPane.setRowIndex(container, pos.getX());
                            GridPane.setColumnIndex(container, colPos);

                            GridPane.setHalignment(container, HPos.CENTER);
                            GridPane.setValignment(container, VPos.CENTER);

                            Orientation orientation = clientModel.getPlayerByName(playerName).getShip().getTile(pos.getX(), pos.getY()).getOrientation();
                            if(orientation.equals(Orientation.LEFT) || orientation.equals(Orientation.RIGHT)){
                                container.setRotate(90);
                            }
                            if(numOfBatteries == 1) {
                                container.getChildren().addAll(rect1);
                            }
                            if(numOfBatteries == 2) {
                                container.setSpacing(5*scaleFactor);
                                container.getChildren().addAll(rect1, rect2);
                            }
                            else if(numOfBatteries == 3) {
                                container.setSpacing(6*scaleFactor);
                                container.getChildren().addAll(rect1, rect2, rect3);
                            }
                        }
                    }
            );
        });

        ObservableMap<Position, BoxType[]> boxes = clientModel.getBoxes(playerName);
        boxes.addListener((MapChangeListener<? super Position, ? super BoxType[]>) _ -> {
            Platform.runLater(() -> {
                        List<Node> nodes = shipGrid.getChildren();
                        Iterator<Node> iterator = nodes.iterator();
                        while (iterator.hasNext()) {
                            Node node = iterator.next();
                            try {
                                HBox battContainer = (HBox) node;
                                if("boxes_container".equals(battContainer.getUserData())){
                                    iterator.remove();
                                }
                                //iterator.remove();
                            } catch (ClassCastException e) {
                                //i was not a hbx :(
                            }
                        }

                        for(Map.Entry<Position, BoxType[]> entry : boxes.entrySet()) {
                            Position pos = entry.getKey();
                            BoxType[] currentBoxes = entry.getValue();
                            Integer colPos = clientModel.getLevel() == 0 ? pos.getY() + 1 : pos.getY();

                            HBox container = new HBox();
                            container.setAlignment(Pos.CENTER);
                            container.setUserData("boxes_container");

                            shipGrid.getChildren().add(container);
                            GridPane.setRowIndex(container, pos.getX());
                            GridPane.setColumnIndex(container, colPos);
                            GridPane.setHalignment(container, HPos.CENTER);
                            GridPane.setValignment(container, VPos.CENTER);

                            Integer i=0;
                            for(BoxType boxType : currentBoxes) {
                                if(boxType != null) {
                                    Color color = null;
                                    if (boxType.equals(BoxType.BLUE)) {
                                        color = Color.BLUE;
                                    } else if (boxType.equals(BoxType.RED)) {
                                        color = Color.RED;
                                    } else if (boxType.equals(BoxType.GREEN)) {
                                        color = Color.GREEN;
                                    } else if (boxType.equals(BoxType.YELLOW)) {
                                        color = Color.YELLOW;
                                    }
                                    Rectangle rect = new Rectangle(15*scaleFactor, 15*scaleFactor);
                                    rect.setFill(color);
                                    rect.setStroke(Color.BLACK);
                                    rect.setUserData(i);
                                    container.getChildren().add(rect);
                                }
                                i++;
                            }
                        }
                    }
            );
        });
    }

    public void quitRace() throws RemoteException {
        Runnable confirm = () ->{
            try {
                gui.quitRace();
            } catch (RemoteException e) {
                showErrorPopup("Error quitting", e.getMessage());
            }
        };
        confirmButton.setText("Tell the Crew... Goodbye");
        cancelButton.setText("Back to Chaos");
        showConfirmationPopup("Abort Mission?", "Are you sure you want to quit the race?\n\n" +
                "Your crew might survive. Probably. Maybe.\n\n\n " +
                "(But your progress definitely won’t.) \n", confirm);
    }
}


