package org.example.gc03.Client.Views.GUI;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.example.gc03.Client.Views.GUI.Controllers.LoginSceneController;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * The main class for the GUI application, extending javafx.application.Application.
 * This class manages the primary stage, scene changes, and acts as a central point
 * for GUI-related operations.
 */
public class GUIMain extends Application {
    /** references to the mainStage*/
    private Stage mainStage;
    /** reference to viewGui set when GUI starts*/
    private static ViewGUI viewGUI;
    /** reference to the current visible scene*/
    private Scene currentScene;
    /**
     * A map to store associations between {@link Scene} objects and their corresponding controllers.
     */
    public Map<Scene, Object> sceneControllerMap = new HashMap<>();
    /**
     * The controller for the login scene.
     */
    LoginSceneController loginSceneController;

    /**
     * The entry point for the JavaFX application. This method is called after the
     * application has been launched.
     *
     * @param stage The primary stage for this application, onto which the application scene can be set.
     * The first scene will be set here.
     * @throws IOException If an error occurs during application startup.
     */
    @Override
    public void start(Stage stage) throws IOException {
        this.mainStage = stage;
        if (viewGUI != null) {
            viewGUI.setGuiMain(this);
        } else {
            System.err.println("Warning: ViewGUI instance not set before starting GUIMain. This might cause issues.");
        }
        goToFirstScene();
    }

    /**
     * The standard main method that launches the JavaFX application.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        launch();
    }

    /**
     * Launches the JavaFX application with a given {@code ViewGUI} instance.
     * This method is intended to be called from a non-JavaFX thread to start the GUI,
     * in fact it is called from ViewGUI (which extends View) right after its initialization
     *
     * @param viewGUIinstance The {@link ViewGUI} instance to be associated with this GUI application.
     */
    public static void launchApp(ViewGUI viewGUIinstance) {
        viewGUI = viewGUIinstance;
        Application.launch(GUIMain.class);
    }

    /**
     * Loads the initial scene (loginScene.fxml) and sets it on the main stage.
     * It also initializes the loginSceneController.
     *
     * @throws IOException If the FXML file cannot be loaded.
     */
    public void goToFirstScene() throws IOException {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("/org/example/gc03/loginScene.fxml"));
        Parent root = loader.load();
        loginSceneController = loader.getController();
        currentScene = new Scene(root);
        mainStage.setScene(currentScene);
        mainStage.setTitle("Galaxy Trucker");
        mainStage.show();
        mainStage.setFullScreen(true);
        loginSceneController.setStage(this.mainStage);
    }

    /**
     * Changes the current scene displayed on the main stage. This method ensures
     * that scene changes and stage updates are performed on the JavaFX Application Thread.
     *
     * @param newRoot   The new  Scene root to be displayed.
     * @param controller The controller associated with the new scene.
     * @param title      The title to set for the main stage.
     * @param fullscreen A boolean indicating whether the stage should be set to fullscreen.
     */
    public void changeScene(Parent newRoot, Object controller, String title, boolean fullscreen) {
        try {
            if (currentScene != null) {
                Platform.runLater(() -> {
                    currentScene.setRoot(newRoot);
                    this.sceneControllerMap.put(currentScene, controller);
                    this.mainStage.setTitle(title);
                    if (fullscreen && !this.mainStage.isFullScreen()) {
                        this.mainStage.setFullScreen(true);
                    } else if (!fullscreen && this.mainStage.isFullScreen()) {
                        this.mainStage.setFullScreen(false);
                    }
                });
            } else {
                System.err.println("Error: currentScene is null in changeScene. Initialize it first in start().");
            }

        } catch (Exception e) {
            System.err.println("ERROR during queued scene root change or full screen setup: " + e.getMessage());
            e.printStackTrace();
        }
    }
}