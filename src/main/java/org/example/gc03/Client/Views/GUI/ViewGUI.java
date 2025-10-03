package org.example.gc03.Client.Views.GUI;

import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.example.gc03.Client.Views.View;
import org.example.gc03.Client.VirtualControllers.VirtualController;
import org.example.gc03.Controller.GameCommands.*;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Game;
import org.example.gc03.utils.Position;
import java.io.IOException;
import java.rmi.RemoteException;
import java.util.UUID;

/**
 * Implements the {@link View} interface for the Graphical User Interface (GUI) client.
 * This class is responsible for sending user actions as {@link GameCommand} objects to the
 * {@link VirtualController} and managing scene changes within the JavaFX application.
 * It follows the Singleton pattern to ensure only one instance exists.
 */
public class  ViewGUI implements View {
    /** The virtual controller responsible for processing game commands.*/
    private VirtualController virtualController;
    /** The thread on which the JavaFX application runs.*/
    private Thread GUIthread;
    /** Reference to the main GUI application class.*/
    private GUIMain guiMain;
    /** The nickname chosen by the current player.*/
    private String nickname;

    /** Singleton instance of ViewGUI.*/
    private static ViewGUI instance;

    /**
     * Constructs a new ViewGUI instance and starts the JavaFX application on a new thread.
     */
    public ViewGUI() {
        this.GUIthread = new Thread(() -> GUIMain.launchApp(this));
        GUIthread.start();

    }

    /**
     * Returns the singleton instance of ViewGUI. If no instance exists, a new one is created.
     * @return The singleton instance of ViewGUI.
     */
    public static ViewGUI getInstance() {
        if(instance == null) {
            instance = new ViewGUI();
        }
        return instance;
    }

    /**
     * Sends a command to the virtual controller to start the hourglass for a given sender.
     * @param sendername The name of the player who started the hourglass.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void startHourglass(String sendername) throws RemoteException {
        this.virtualController.executeCommand(new GameCommandStartHourglass(sendername));
        System.out.println("[INFO][ViewGUI] the player " + sendername + " has started the hourglass");
    }

    @Override
    public void signalPlayerDisconnected(VirtualController virtualController){}

    /**
     * Sets the virtual controller for this GUI view.
     * @param virtualController The VirtualController instance to be used.
     */
    @Override
    public void setVirtualController(VirtualController virtualController) {
        this.virtualController = virtualController;
    }

    /**
     * Sets the main GUI application instance. This is called by GUIMain once it's initialized.
     * @param guiMain The GUIMain instance.
     */
    public void setGuiMain(GUIMain guiMain) {
        this.guiMain = guiMain;
    }

    /**
     * Requests a scene change within the main GUI application.
     * @param newSceneRoot The root node of the new scene.
     * @param controller The controller associated with the new scene.
     * @param title The title for the stage.
     * @param fullScreen A boolean indicating whether the new scene should be fullscreen.
     */
    public void requestSceneChange(Parent newSceneRoot, Object controller, String title, boolean fullScreen) {
        if(guiMain != null) {
            guiMain.changeScene(newSceneRoot, controller, title, fullScreen);
        }else{
            System.err.println("[ViewGUI] Error: guiMain is null. Cannot change scene.");
        }

    }

    /**
     * Placeholder method for launching the view used in the TUI
     */
    public void launchVIEW(){}


    /**
     * Notifies the client that the server is unreachable. (Currently not implemented for GUI specific actions).
     */
    @Override
    public void notifyServerUnreachable() {
        // Implementation for GUI-specific server unreachable handling (e.g., showing an error popup)
    }

    /**
     * Sets the chosen nickname for the current player and registers it with the virtual controller.
     * @param nickname The chosen nickname.
     */
    public void nicknameChosen(String nickname) {
        this.nickname = nickname;
        virtualController.setNickname(nickname);
    }

    /**
     * Retrieves the nickname chosen by the current player.
     * @return The chosen nickname.
     */
    public String getNicknameChosen() {
        return this.nickname;
    }

    /**
     * Displays a general message to the user. (Currently prints to console).
     * @param message The message to display.
     */
    public void showMessage(String message) {
        System.out.println(message);
    }

    /**
     * Sends a command to the virtual controller to create a new game.
     * @param numberOfPlayers The desired number of players for the new game.
     * @param level The game level (0 for tutorial, 1 for normal).
     * @param color The chosen color for the player.
     * @param playerName The chosen nickname for the player.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void startNewGame(int numberOfPlayers, int level, String color, String playerName) throws RemoteException {
        Color selectedColor = Color.valueOf(color);
        virtualController.executeCommand(new GameCommandCreateGame(level, numberOfPlayers, playerName, selectedColor));
        nicknameChosen(playerName);
    }

    /**
     * Sends a command to the virtual controller to join an existing game.
     * @param gameId The UUID of the game to join.
     * @param color The chosen color for the player.
     * @param playerName The chosen nickname for the player.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void joinGame(UUID gameId, String color, String playerName) throws RemoteException {
        Color selectedColor = Color.valueOf(color);
        virtualController.executeCommand(new GameCommandJoinGame(playerName, selectedColor, gameId));
        nicknameChosen(playerName);
    }

    /**
     * Sends a command to the virtual controller to pick a hidden tile.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void pickHiddenTile() throws RemoteException {
        virtualController.executeCommand(new GameCommandPickHiddenTile(this.nickname));
    }

    /**
     * Sends a command to the virtual controller to pick a revealed tile.
     * @param index The index of the revealed tile to pick.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void pickRevealedTile(int index) throws RemoteException {
        virtualController.executeCommand(new GameCommandPickRevealedTile(this.nickname, index));
    }

    /**
     * Sends a command to the virtual controller to pick a tile from the bench.
     * @param index The index of the tile on the bench to pick.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void pickFromBench(int index) throws RemoteException {
        virtualController.executeCommand(new GameCommandPickFromBench(this.nickname, index));
    }

    /**
     * Sends a command to the virtual controller to remove the last added tile from the ship.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void removeLastAddedTile() throws RemoteException {
        virtualController.executeCommand(new GameCommandRemoveLastAddedTile(this.nickname));
    }

    /**
     * Sends a command to the virtual controller to look at a specific card in the deck.
     * @param index The index of the card in the deck to look at.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void lookAtDeck(int index) throws RemoteException {
        virtualController.executeCommand(new GameCommandLookAtDeck(this.nickname, index));
    }

    /**
     * Sends a command to the virtual controller to add a tile to the ship at a specified position.
     * @param row The row coordinate for the tile.
     * @param col The column coordinate for the tile.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void addTile(int row, int col) throws RemoteException {
        virtualController.executeCommand(new GameCommandAddTile(this.nickname, new Position(row, col)));
    }

    /**
     * Sends a command to the virtual controller to discard the current tile.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void discardTile() throws RemoteException {
        virtualController.executeCommand(new GameCommandDiscardTile(this.nickname));
    }

    /**
     * Sends a command to the virtual controller to put the current tile on the bench.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void putInBench() throws RemoteException {
        virtualController.executeCommand(new GameCommandPutInBench(this.nickname));
    }

    /**
     * Sends a command to the virtual controller to rotate the currently held tile left.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void rotateLeft() throws RemoteException {
        virtualController.executeCommand(new GameCommandRotateLeft(this.nickname));
    }

    /**
     * Sends a command to the virtual controller to rotate the currently held tile right.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void rotateRight() throws RemoteException {
        virtualController.executeCommand(new GameCommandRotateRight(this.nickname));
    }

    /**
     * Sends a command to the virtual controller to signal that the ship building phase is done for this player.
     * @param startingPos The starting position chosen by the player for the ship.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void setShipDone(int startingPos) throws RemoteException {
        virtualController.executeCommand(new GameCommandShipDone(this.nickname, startingPos));
    }

    /**
     * Sends a command to the virtual controller to signal that the crew placement is done for this player.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void setCrewDone() throws RemoteException {
        virtualController.executeCommand(new GameCommandCrewDone(this.nickname));
    }

    /**
     * Sends a command to the virtual controller to choose a sub-ship (e.g., in case of a specific tile).
     * @param index The index of the sub-ship to choose.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void chooseSubShip(int index) throws RemoteException {
        virtualController.executeCommand(new GameCommandChooseSubShip(this.nickname, index));
    }

    /**
     * Sends a command to the virtual controller to remove a tile from the ship at a specified position.
     * @param row The row coordinate of the tile to remove.
     * @param col The column coordinate of the tile to remove.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void removeTile(int row, int col) throws RemoteException {
        virtualController.executeCommand(new GameCommandRemoveTile(this.nickname, new Position(row, col)));
    }

    /**
     * Sends a command to the virtual controller to place an alien on the ship at a specified position.
     * @param row The row coordinate for the alien.
     * @param col The column coordinate for the alien.
     * @param alienType The type of alien to place.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void setAlien(int row, int col, AlienType alienType) throws RemoteException {
        virtualController.executeCommand(new GameCommandSetAlien(this.nickname, new Position(row, col), alienType));
        //System.out.println("alien click received: " + alienType);
    }

    /**
     * Sends a command to the virtual controller to place a human on the ship at a specified position.
     * @param row The row coordinate for the human.
     * @param col The column coordinate for the human.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void setHuman(int row, int col) throws RemoteException {
        virtualController.executeCommand(new GameCommandSetHuman(this.nickname, new Position(row, col)));
    }

    /**
     * Sends a command to the virtual controller to play a drawn event card.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void playDrawnCard() throws RemoteException {
        virtualController.executeCommand(new GameCommandPlayDrawnCard(this.nickname));
    }

    /**
     * Sends a command to the virtual controller to activate a decision (e.g., double cannon, double engine, shield).
     * @param batteryPos The position of the battery involved in the decision (if applicable).
     * @param tileToActivatePos The position of the tile to activate.
     * @param typeOfDecision A string indicating the type of decision (e.g., "DoubleCannon", "DoubleEngine", "ShieldGenerator").
     * @throws RemoteException If a remote communication error occurs.
     */
    public void sendActivateDecision(Position batteryPos, Position tileToActivatePos, String typeOfDecision) throws RemoteException {
        System.out.println("DECISION TYPE: " + typeOfDecision);
        if(typeOfDecision.equals("DoubleCannon")) {
            virtualController.executeCommand(new GameCommandActivateDoubleCannon(this.nickname, tileToActivatePos, batteryPos));
        }else if(typeOfDecision.equals("DoubleEngine")) {
            virtualController.executeCommand(new GameCommandActivateDoubleEngine(this.nickname, tileToActivatePos, batteryPos));
        }else if(typeOfDecision.equals("ShieldGenerator")) {
            virtualController.executeCommand(new GameCommandActivateShield(this.nickname, tileToActivatePos, batteryPos));
        }
    }

    /**
     * Sends a command to the virtual controller to load a saved game.
     * @param id The UUID of the game to load.
     * @param nickname The nickname of the player loading the game.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void loadGame(UUID id, String nickname) throws RemoteException {
        nicknameChosen(nickname);
        virtualController.executeCommand(new GameCommandLoadGame(nickname, id));
    }

    /**
     * Sends a command to the virtual controller to join a game that is being loaded.
     * This is typically used when a player joins an already existing loaded game session.
     * @param id The UUID of the game to join.
     * @param nickname The nickname of the player joining.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void joinGameForLoad(UUID id, String nickname) throws RemoteException {
        nicknameChosen(nickname);
        virtualController.executeCommand(new GameCommandJoinGame(nickname, null, id)); // Color is null as it's a join for a loaded game
    }

    /**
     * Sends commands to the virtual controller to signal that all decisions (cannon, engine, shield, cargo, planet)
     * are done for the current phase.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void setAllDecisionsDone(String gameState) throws RemoteException {
        if("CANNON_DECISION".equals(gameState)) {
            virtualController.executeCommand(new GameCommandCannonDone(this.nickname));
        }
        if("ENGINE_DECISION".equals(gameState)) {
            virtualController.executeCommand(new GameCommandEngineDone(this.nickname));
        }
        if("SHIELD_DECISION".equals(gameState)) {
            virtualController.executeCommand(new GameCommandShieldDone(this.nickname));
        }
        if("WARZONE_DECISION".equals(gameState)) {
            virtualController.executeCommand(new GameCommandEngineDone(this.nickname));
            virtualController.executeCommand(new GameCommandCannonDone(this.nickname));
        }
        virtualController.executeCommand(new GameCommandLoadCargoDone(this.nickname));
        virtualController.executeCommand(new GameCommandPlanetDecision(-1, this.nickname)); // -1 might indicate no planet chosen or decision passed*/
        //virtualController.executeCommand(new GameCommandDecisionsDone(this.nickname));
    }

    /**
     * Sends a command to the virtual controller to choose a planet for decision making.
     * @param index The index of the chosen planet.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void choosePlanet(int index) throws RemoteException {
        virtualController.executeCommand(new GameCommandPlanetDecision(index, this.nickname));
    }

    /**
     * Sends a command to the virtual controller to remove crew members from a specified position.
     * @param row The row coordinate of the crew position.
     * @param col The column coordinate of the crew position.
     * @param quantity The number of crew members to remove.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void removeCrew(int row, int col, int quantity) throws RemoteException {
        virtualController.executeCommand(new GameCommandRemoveCrew(this.nickname, new Position(row, col), quantity));
    }

    /**
     * Sends a command to the virtual controller to handle a reward decision (accept or decline).
     * @param decision A boolean indicating whether the reward is accepted (true) or declined (false).
     * @throws RemoteException If a remote communication error occurs.
     */
    public void handleReward(boolean decision) throws RemoteException {
        virtualController.executeCommand(new GameCommandSetGainReward(this.nickname, decision));
    }

    /**
     * Sends a command to the virtual controller to add a cargo box to a destination cargo bay.
     * @param destinationCargo The position of the cargo bay where the box should be added.
     * @param boxToAddIndex The index of the box to add.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void addBox(Position destinationCargo, Integer boxToAddIndex) throws RemoteException {
        virtualController.executeCommand(new GameCommandAddBox(this.nickname, destinationCargo, boxToAddIndex));
    }

    /**
     * Sends a command to the virtual controller to remove a cargo box from a source cargo bay.
     * @param sourceCargo The position of the cargo bay from where the box should be removed.
     * @param boxToRemoveIndex The index of the box to remove.
     * @throws RemoteException If a remote communication error occurs.
     */
    public void removeBox(Position sourceCargo, Integer boxToRemoveIndex) throws RemoteException {
        virtualController.executeCommand(new GameCommandRemoveBox(this.nickname, sourceCargo, boxToRemoveIndex));
    }

    /**
     * Sends a command to the virtual controller to switch cargo boxes between two positions.
     * @param sourceCargo The position of the source cargo bay.
     * @param sourceBoxIndex The index of the box in the source cargo bay.
     * @param targetCargo The position of the target cargo bay.
     * @param targetBoxIndex The index of the box in the target cargo bay.
     */
    public void switchBoxes(Position sourceCargo, Integer sourceBoxIndex, Position targetCargo, Integer targetBoxIndex){
        virtualController.executeCommand(new GameCommandSwitchBoxes(this.nickname, sourceCargo, sourceBoxIndex, targetCargo, targetBoxIndex));
    }

    /**
     * Sends a command to the virtual controller to sell a battery from a specified position.
     * @param batteryPos The position of the battery to sell.
     */
    public void sellBattery(Position batteryPos){
        virtualController.executeCommand(new GameCommandRemoveBatteries(this.nickname, batteryPos, 1));
    }

    /**
     * method used to quit the race
     * @throws RemoteException If a remote communication error occurs.
     */
    public void quitRace() throws RemoteException {
        virtualController.executeCommand(new GameCommandAbandonGame(this.nickname));
    }
}