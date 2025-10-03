package org.example.gc03.Client.Views.GUI.Controllers;

import javafx.beans.binding.Bindings;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.gc03.Client.ClientModels.ClientModelGUI;
import org.example.gc03.Client.Views.GUI.ViewGUI;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the Lobby Scene in the GUI, extending {@link BaseController} to provide
 * common pop-up functionality. This controller manages the display of connected players
 * and handles the transition to the ship building scene when the game starts.
 */
public class LobbySceneController extends BaseController {
    /** Reference to the main GUI view instance.*/
    private ViewGUI gui;
    /** Reference to the client-side model, holding game state and data.*/
    private ClientModelGUI clientModel;
    /** A flag to prevent multiple transitions to the next scene.*/
    private boolean isTransitioning = false;

    /** The current JavaFX Stage associated with this scene.*/
    private Stage currentStage;

    /** The root BorderPane for the Lobby Scene.*/
    @FXML private BorderPane borderPane;
    /** Label displaying the header message, typically "Connected players: ".*/
    @FXML private Label headerLabel;
    /** Label for displaying information about player 1.*/
    @FXML private Label playerLabel1;
    /** Label for displaying information about player 2 */
    @FXML private Label playerLabel2;
    /** Label for displaying information about player 3.*/
    @FXML private Label playerLabel3;
    /** Label for displaying information about player 4.*/
    @FXML private Label playerLabel4;

    /** A list containing all player Labels for easier iteration and management.*/
    private List<Label> playerLabels;
    /** A ChangeListener for monitoring the game started property in the client model.*/
    private ChangeListener<Boolean> gameStartedListener;

    /**
     * Sets the JavaFX Stage for this controller. This is typically called after the FXML is loaded.
     * @param stage The primary stage for this scene.
     */
    public void setStage(Stage stage){
        this.currentStage = stage;
    }


    /**
     * Initializes the controller after its root element has been completely processed.
     * This method is automatically called by FXMLLoader.
     * It sets up GUI element references, initializes player labels, and configures listeners
     * for game state changes and error messages.
     */
    @FXML
    public void initialize(){
        this.gui = ViewGUI.getInstance();
        this.clientModel = ClientModelGUI.getInstance();

        if(headerLabel!=null){
            headerLabel.setText("Connected players: ");
        }
        this.playerLabels = new ArrayList<>();
        this.playerLabels.add(playerLabel1);
        this.playerLabels.add(playerLabel2);
        this.playerLabels.add(playerLabel3);
        this.playerLabels.add(playerLabel4);

        for(int i=0; i<playerLabels.size(); i++){
            setUpPlayerLabel(playerLabels.get(i), i);
        }
        showErrorInit();
        setUpServerCommandListener();
    }

    /**
     * Sets up a listener for the `gameStarted` property in the client model.
     * If the game has already started, it immediately transitions to the ship building scene.
     * Otherwise, it adds a listener that triggers the transition when the game state changes to true.
     */
    private void setUpServerCommandListener() {
        if(clientModel.getGameStarted().getValue()){
            //it has already been updated
            System.out.println("[INFO][LobbySceneController] already started ");
            goToShipBuildingScene();
        }else {
            gameStartedListener = new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
                    if (newValue != null && newValue) {
                        System.out.println("[INFO][LobbySceneController] starting game " + newValue);
                        goToShipBuildingScene();
                    }
                }
            };
            clientModel.getGameStarted().addListener(gameStartedListener);
        }

    }

    /**
     * Initializes the error listener to display pop-up errors from the client model.
     * When an error message is received (not "NoMessage"), it displays the error pop-up
     * using the {@link BaseController#showErrorPopup(String, String)} method and then
     * resets the error state in the client model.
     */
    private void showErrorInit() {
        clientModel.getError().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observableValue, String oldValue, String newValue) {
                if(!newValue.equals("NoMessage")){
                    showErrorPopup(clientModel.getErrorTitle(), newValue);

                    clientModel.setError("NoTitle", "NoMessage");
                }
            }
        });
    }

    /**
     * Configures a single player label, binding its text property to the corresponding
     * player's data in the client model and controlling its visibility.
     * The label becomes visible if the player's name is not the default "Name: Color:",
     * is not empty, and is not null.
     *
     * @param label The {@link Label} component for a player.
     * @param index The index of the player (0-3) to bind to the client model's player properties.
     */
    public void setUpPlayerLabel(Label label, int index){
        label.textProperty().bind(Bindings.concat("Player " + (index+1) + ": ", clientModel.playerProperty(index)));
        label.visibleProperty().bind(
                clientModel.playerProperty(index).isNotEqualTo("Name: Color:")
                        .and(clientModel.playerProperty(index).isNotEmpty())
                        .and(clientModel.playerProperty(index).isNotNull())
        );

        label.managedProperty().bind(label.visibleProperty());

        clientModel.playerProperty(index).addListener((observable, oldValue, newValue) -> {
            // Optional: Add specific logic for when a player's data changes
        });

    }

    /**
     * Initiates the transition from the Lobby Scene to the Ship Building Scene.
     * It prevents multiple concurrent transitions and handles the loading of the new FXML,
     * setting up the new scene, and requesting a scene change through the {@link ViewGUI}.
     * Error handling is included for FXML loading issues.
     */
    public void goToShipBuildingScene() {
        if (isTransitioning) {
            System.out.println("Already transitioning to ship building scene, skipping...");
            return; // Prevent multiple transitions
        }

        if (borderPane == null) {
            isTransitioning = false;
            System.err.println("BorderPane null!");
            return;
        }
        isTransitioning = true;
        try {
            cleanUpListeners(); // Clean up listeners before transitioning
            Stage stage = currentStage;
            if(stage == null){
                System.err.println("[ERROR] Stage null!");
            }
            URL fxmlURL = getClass().getResource("/org/example/gc03/shipBuildingSceneI.fxml");
            if (fxmlURL == null) {
                System.err.println("Errore: Impossibile trovare il file FXML della ShipBuilding.");
                isTransitioning = false; // Reset flag on error
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlURL);
            Parent shipBuildingRoot = loader.load();
            ShipBuildingSceneController controller = loader.getController();

            gui.requestSceneChange(shipBuildingRoot, controller, "Build your ship!", true);
        } catch (IOException e) {
            System.err.println("Errore durante il caricamento della scena di costruzione nave:");
            e.printStackTrace();
            isTransitioning = false; // Reset flag on error
        } catch (Exception e) {
            e.printStackTrace();
            isTransitioning = false; // Reset flag on error
        }

    }

    /**
     * Cleans up listeners and animations associated with this controller.
     * Specifically, it removes the {@link #gameStartedListener} to prevent memory leaks
     * and calls {@link BaseController#stopAllAnimations()} to stop any ongoing pop-up animations.
     */
    private void cleanUpListeners(){
        if(gameStartedListener!=null){
            try{
                clientModel.getGameStarted().removeListener(gameStartedListener);
            }catch (Exception e){
                //e.printStackTrace();
            }
            gameStartedListener = null; // Dereference the listener
        }
        stopAllAnimations(); // Stop any animations from the BaseController
    }
}