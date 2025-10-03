package org.example.gc03.Client.Views.GUI.Controllers;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base controller providing common functionality for managing various types of pop-up messages
 * within a JavaFX application, including error, information, and confirmation dialogs.
 * It handles the visibility and animation (fade and scale transitions) of these pop-ups.
 */
public abstract class BaseController {

    // ERROR POP-UP ELEMENTS
    /** The root StackPane for the error pop-up, controlling its overall visibility and layout.*/
    @FXML protected StackPane errorPopup;
    /** The VBox panel within the error pop-up, containing the specific error details.*/
    @FXML protected VBox errorPopupPanel;
    /** The Label displaying the title of the error message. */
    @FXML protected Label errorTitleLabel;
    /** The Label displaying the detailed error message.*/
    @FXML protected Label errorMessageLabel;
    /** The Button used to close the error pop-up.*/
    @FXML protected Button errorButton;
    /**
     * A TextField used to display a UUID for the error, typically for debugging or logging purposes.
     * Initialized to an empty TextField.
     */
    @FXML protected TextField errorUuid = new TextField();

    // INFO POP-UP ELEMENTS
    /** The root StackPane for the information pop-up, controlling its overall visibility and layout.*/
    @FXML protected StackPane infoPopup;
    /** The VBox panel within the information pop-up, containing the specific info details.*/
    @FXML protected VBox infoPopupPanel;
    /** The Label displaying the title of the information message.*/
    @FXML protected Label infoTitleLabel;
    /** The Label displaying the detailed information message.*/
    @FXML protected Label infoMessageLabel;
    /** The Button used to close the information pop-up.*/
    @FXML protected Button infoButton;

    // CONFIRMATION POP-UP ELEMENTS
    /** The root StackPane for the confirmation pop-up, controlling its overall visibility and layout*/
    @FXML protected StackPane confirmPopup;
    /** The VBox panel within the confirmation pop-up, containing the confirmation details.*/
    @FXML protected VBox confirmPopupPanel;
    /** The Label displaying the title of the confirmation message.*/
    @FXML protected Label confirmTitleLabel;
    /** The Label displaying the detailed confirmation message.*/
    @FXML protected Label confirmMessageLabel;
    /** The Button used to confirm the choice*/
    @FXML protected Button confirmButton;
    /** The Button used to close the confirmation pop-up.*/
    @FXML protected Button cancelButton;

    /**
     * A {@link Runnable} that holds the action to be executed if the user confirms an action
     * within the confirmation pop-up.
     */
    protected Runnable confirmAction;

    /** A list to keep track of all active animations, allowing them to be stopped if necessary.*/
    private List<Animation> activeAnimations = new ArrayList<>();


    // ERROR HANDLING

    /**
     * Displays a simple error pop-up with a given title and message.
     * The UUID field is hidden in this version.
     *
     * @param title   The title to be displayed on the error pop-up.
     * @param message The main message content of the error.
     */
    public void showErrorPopup(String title, String message){
        errorTitleLabel.setText(title);
        errorMessageLabel.setText(message);

        // Setting visibility now
        errorPopup.setVisible(true);
        errorPopup.toFront();
        errorUuid.setVisible(false);
        errorUuid.setManaged(false); // Does not take up space in layout

        animatePopup(errorPopupPanel, errorPopup);
    }

    /**
     * Displays an extended error pop-up with a given title, message, and the unique ID of the game.
     * The UUID field is made visible and uneditable, used to display the uuid of the game
     * in case the server crashes
     *
     * @param title   The title to be displayed on the error pop-up.
     * @param message The main message content of the error.
     * @param uuid    the unique identifier of the game
     */
    public void showErrorPopup(String title, String message, String uuid){
        errorPopupPanel.setMinHeight(350);
        errorPopupPanel.setMaxHeight(350);
        errorUuid.setManaged(true); // Takes up space in layout
        errorUuid.setVisible(true);
        errorTitleLabel.setText(title);
        errorMessageLabel.setText(message);
        errorUuid.setText(uuid);
        errorUuid.setEditable(false); // Make UUID field non-editable
        errorUuid.setFocusTraversable(false); // Prevent keyboard focus
        errorUuid.setContextMenu(null); // Disable context menu (copy/paste)
        errorUuid.setStyle("-fx-highlight-fill: #0078D4; -fx-highlight-text-fill: white;"); // Style for selection

        // Setting visibility now
        errorPopup.setVisible(true);
        errorPopup.toFront();

        animatePopup(errorPopupPanel, errorPopup);
    }

    /**
     * Displays an information pop-up with a given title and message.
     *
     * @param title   The title to be displayed on the info pop-up.
     * @param message The main message content of the information.
     */
    public void showInfoPopup(String title, String message){
        infoTitleLabel.setText(title);
        infoMessageLabel.setText(message);

        // Setting visibility now
        infoPopup.setVisible(true);
        infoPopup.toFront();

        animatePopup(infoPopupPanel, infoPopup);
    }

    /**
     * Hides the information pop-up with a fade-out and scale-down animation.
     * The pop-up becomes invisible once the animation completes.
     */
    public void hideInfoPopup(){
        // Fade from opacity 1 to 0
        FadeTransition ft = new FadeTransition(Duration.millis(500), infoPopup);
        ft.setFromValue(1);
        ft.setToValue(0);

        // Scale from 1 to 0.7
        ScaleTransition st = new ScaleTransition(Duration.millis(500), infoPopupPanel);
        st.setFromX(1);
        st.setToX(0.7);
        st.setFromY(1);
        st.setToY(0.7);

        // Playing the transition together
        ParallelTransition pt = new ParallelTransition(ft, st);
        pt.setOnFinished(event -> {
            infoPopup.setVisible(false); // Resetting the visibility to false
            activeAnimations.remove(pt); // Remove animation from active list
        });
        pt.play();
    }

    /**
     * Hides the error pop-up with a fade-out and scale-down animation.
     * The pop-up becomes invisible once the animation completes.
     */
    public void hideErrorPopup(){
        // Fade from opacity 1 to 0
        FadeTransition ft = new FadeTransition(Duration.millis(500), errorPopup);
        ft.setFromValue(1);
        ft.setToValue(0);

        // Scale from 1 to 0.7
        ScaleTransition st = new ScaleTransition(Duration.millis(500), errorPopupPanel);
        st.setFromX(1);
        st.setToX(0.7);
        st.setFromY(1);
        st.setToY(0.7);

        // Playing the transition together
        ParallelTransition pt = new ParallelTransition(ft, st);
        pt.setOnFinished(event -> {
            errorPopup.setVisible(false); // Resetting the visibility to false
            activeAnimations.remove(pt); // Remove animation from active list
        });
        pt.play();
    }

    /**
     * Animates the appearance of a pop-up with a fade-in and scale-up effect.
     * The pop-up panel scales from 0.7 to 1, and the pop-up fades from 0 opacity to 1.
     *
     * @param panel The VBox panel within the pop-up that will be scaled.
     * @param popup The StackPane root of the pop-up that will be faded.
     */
    private void animatePopup(VBox panel, StackPane popup){
        panel.setScaleX(0.7);
        panel.setScaleY(0.7);
        popup.setOpacity(0);

        // Fade from opacity 0 to 1
        FadeTransition ft = new FadeTransition(Duration.millis(500), popup);
        ft.setFromValue(0);
        ft.setToValue(1);

        // Scale from 0.7 to 1
        ScaleTransition st = new ScaleTransition(Duration.millis(500), panel);
        st.setFromX(0.7);
        st.setToX(1);
        st.setFromY(0.7);
        st.setToY(1);

        // Playing the transition together
        ParallelTransition pt = new ParallelTransition(ft, st);
        activeAnimations.add(pt); // Add animation to active list

        pt.setOnFinished(event -> {
            activeAnimations.remove(pt); // Remove animation from active list upon completion
        });
        pt.play();
    }

    /**
     * Stops all currently active animations managed by this controller.
     * This is useful for preventing animations from continuing if the view is no longer active
     * or being changed.
     */
    public void stopAllAnimations(){
        System.out.println("[BaseController] Stopping " + activeAnimations.size() + " active animations.");
        List<Animation> animationToStop = new ArrayList<>(activeAnimations); // Create a copy to avoid ConcurrentModificationException
        animationToStop.forEach(Animation::stop); // Stop each animation
        activeAnimations.clear(); // Clear the list of active animations
    }

    // Confirmation popup

    /**
     * Displays a confirmation pop-up with a given title and message.
     * It also sets a {@link Runnable} action that will be executed if the user clicks "Yes".
     *
     * @param title     The title to be displayed on the confirmation pop-up.
     * @param message   The main message content of the confirmation.
     * @param onConfirm The {@link Runnable} action to be executed if the user confirms.
     */
    public void showConfirmationPopup(String title, String message, Runnable onConfirm){
        confirmTitleLabel.setText(title);
        confirmMessageLabel.setText(message);
        this.confirmAction = onConfirm; // Store the action
        confirmPopup.setVisible(true);
        confirmPopup.toFront(); // Bring the popup to the front
        animateConfirmationPopup(); // Animate its appearance
    }

    /**
     * Hides the confirmation pop-up with a fade-out and scale-down animation.
     * The pop-up becomes invisible once the animation completes.
     */
    public void hideConfirmationPopup(){
        // Fade from opacity 1 to 0
        FadeTransition ft = new FadeTransition(Duration.millis(500), confirmPopup);
        ft.setFromValue(1);
        ft.setToValue(0);

        // Scale from 1 to 0.7
        ScaleTransition st = new ScaleTransition(Duration.millis(500), confirmPopupPanel);
        st.setFromX(1);
        st.setToX(0.7);
        st.setFromY(1);
        st.setToY(0.7);

        // Playing the transition together
        ParallelTransition pt = new ParallelTransition(ft, st);
        pt.setOnFinished(event -> {
            confirmPopup.setVisible(false); // Resetting the visibility to false
            activeAnimations.remove(pt); // Remove animation from active list
        });
        pt.play();
    }

    /**
     * Animates the appearance of the confirmation pop-up with a fade-in and scale-up effect.
     * The pop-up panel scales from 0.7 to 1, and the pop-up fades from 0 opacity to 1.
     */
    private void animateConfirmationPopup(){
        confirmPopupPanel.setScaleX(0.7);
        confirmPopupPanel.setScaleY(0.7);
        confirmPopup.setOpacity(0);

        // Fade from opacity 0 to 1
        FadeTransition ft = new FadeTransition(Duration.millis(500), confirmPopup);
        ft.setFromValue(0);
        ft.setToValue(1);

        // Scale from 0.7 to 1
        ScaleTransition st = new ScaleTransition(Duration.millis(500), confirmPopupPanel);
        st.setFromX(0.7);
        st.setToX(1);
        st.setFromY(0.7);
        st.setToY(1);

        // Playing the transition together
        ParallelTransition pt = new ParallelTransition(ft, st);
        activeAnimations.add(pt); // Add animation to active list

        pt.setOnFinished(event -> {
            activeAnimations.remove(pt); // Remove animation from active list upon completion
        });

        pt.play();
    }

    /**
     * Handles the action when the "Yes" button is clicked on the confirmation pop-up.
     * It hides the pop-up and then executes the confirmAction if it is not null.
     */
    public void onYesClicked(){
        hideConfirmationPopup();
        if(confirmAction != null){
            confirmAction.run(); // Execute the stored action
            confirmAction = null; // Clear the action after execution
        }
    }

    /**
     * Handles the action when the "Cancel" button is clicked on the confirmation pop-up.
     * It hides the pop-up and clears any stored confirmAction without executing it.
     */
    public void onCancelClicked(){
        hideConfirmationPopup();
        confirmAction = null; // Clear the action without executing it
    }
}
