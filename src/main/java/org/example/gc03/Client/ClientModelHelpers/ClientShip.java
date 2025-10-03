package org.example.gc03.Client.ClientModelHelpers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;
import org.example.gc03.Client.Views.TUI.Events.AddedTileEvent;
import org.example.gc03.Client.Views.TUI.Events.TUIEventDispatcher;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.Orientation;
import org.example.gc03.utils.Position;

import java.util.ArrayList;
import java.util.EventListener;
import java.util.List;

/**
 * Represents a client-side spaceship containing a grid of tiles and various game entities.
 * The ship maintains a 7x5 grid (35 tiles total) and tracks the placement of aliens, humans,
 * batteries, and boxes on the ship. This class provides observable properties for real-time
 * UI updates and event dispatching for tile placement actions.
 *
 */
public class ClientShip {
    /** List of observable tiles representing the ship's 7x5 grid (35 tiles total) */
    private List<ObservableClientTile> tiles;

    /** The most recently added tile, wrapped in an observable for UI binding */
    private ObservableClientTile lastAddedTile;

    /** Position where the last tile was added */
    private Position lastAddedPosition;

    /** Observable map tracking alien positions and types on the ship */
    private ObservableMap<Position, AlienType> aliens;

    /** Observable map tracking human positions and quantities on the ship */
    private ObservableMap<Position, Integer> humans;

    /** Observable map tracking battery positions and quantities on the ship */
    private ObservableMap<Position, Integer> batteries;

    /** Observable map tracking box positions and types on the ship */
    private ObservableMap<Position, BoxType[]> boxes;

    /** Event dispatcher for publishing tile-related events to the TUI */
    private TUIEventDispatcher eventDispatcher;

    /**
     * Constructs a new ClientShip with an empty 7x5 grid.
     * Initializes all tiles as blank tiles with ID -1 and path "x".
     * Sets up observable maps for tracking game entities and creates
     * an event dispatcher for TUI communication.
     */
    public ClientShip(){
        this.eventDispatcher = new TUIEventDispatcher();
        tiles = new ArrayList<>();
        for(int i = 0; i < 35; i++){
            ObservableClientTile blankTile = new ObservableClientTile( new ClientTile(-1, "x"));
            tiles.add(blankTile);
        }

        ClientTile baseTile = new ClientTile(-1, "x");
        lastAddedTile = new ObservableClientTile(new ClientTile(-1, "x"));
        aliens = FXCollections.observableHashMap();
        humans = FXCollections.observableHashMap();
        batteries = FXCollections.observableHashMap();
        boxes = FXCollections.observableHashMap();
    }

    /**
     * Gets the event dispatcher used for publishing TUI events.
     *
     * @return the TUI event dispatcher
     */
    public TUIEventDispatcher getEventDispatcher() {
        return eventDispatcher;
    }

    /**
     * Gets the observable wrapper for the last added tile.
     * This can be used for UI binding to react to tile placement changes.
     *
     * @return the observable last added tile
     */
    public ObservableClientTile getLastAddedTile(){
        return lastAddedTile;
    }

    /**
     * Gets the position where the last tile was added.
     *
     * @return the position of the last added tile, or null if no tile has been added
     */
    public Position getLastAddedPos(){
        return lastAddedPosition;
    }

    /**
     * Places a tile at the specified grid position and updates tracking variables.
     * Publishes an AddedTileEvent to notify listeners of the tile placement.
     *
     * @param r the row index
     * @param c the column index
     * @param tile the tile to place at the specified position
     * @throws IndexOutOfBoundsException if row or column indices are invalid
     */
    public void setTile(int r, int c, ClientTile tile){
        lastAddedPosition = new Position(r, c);
        int index = 7 * r + c;
        tiles.get(index).setClientTile(tile);
        lastAddedTile.setClientTile(tile);
        eventDispatcher.publish(new AddedTileEvent(r, c, tile));
    }

    /**
     * Retrieves the tile at the specified grid position.
     *
     * @param r the row index
     * @param c the column index
     * @return the tile at the specified position
     * @throws IndexOutOfBoundsException if row or column indices are invalid
     */
    public ClientTile getTile(int r, int c){
        int index = 7 * r + c;
        ClientTile tile = tiles.get(index).getValue();
        return tile;
    }

    /**
     * Sets the last added tile without updating its position.
     * This method is used when updating tile properties without changing placement.
     *
     * @param selectedTile the tile to set as the last added tile
     */
    public void setLastAddedTile(ClientTile selectedTile){
        this.lastAddedTile.setClientTile(selectedTile);
    }

    /**
     * Gets the complete list of observable tiles representing the ship's grid.
     * The list contains 35 tiles in row-major order.
     *
     * @return the list of all observable tiles on the ship
     */
    public List<ObservableClientTile> getTiles(){
        return tiles;
    }

    /**
     * Sets the orientation of the last added tile for TUI display purposes.
     * This method directly modifies the existing tile object.
     *
     * @param orientation the new orientation to apply
     */
    public void setOrientationTUI(Orientation orientation){
        ClientTile tile = lastAddedTile.getValue();
        tile.setOrientation(orientation);
    }

    /**
     * Sets the orientation of the last added tile by creating a new tile instance.
     * Updates all matching tiles in the grid with the new orientation.
     * This method ensures immutability by creating new tile objects.
     *
     * @param orientation the new orientation to apply to matching tiles
     */
    public void setOrientation(Orientation orientation){
        ClientTile oldTile = lastAddedTile.getValue();
        ClientTile newTile = new ClientTile(oldTile.getTileID(), oldTile.getPath());
        newTile.setOrientation(orientation);
        newTile.setType(oldTile.getType());
        for(ObservableClientTile tile : tiles){
            if(tile.getValue().getTileID() == (oldTile.getTileID())){
                tile.setClientTile(newTile);
            }
        }
    }

    /**
     * Updates the alien at the specified position. If alienType is null,
     * removes any alien at that position. Also removes any humans at the
     * same position since aliens and humans cannot coexist.
     * This operation is performed on the JavaFX Application Thread.
     *
     * @param position the position to update
     * @param alienType the type of alien to place, or null to remove
     */
    public void updateAlien(Position position, AlienType alienType){
        Platform.runLater(() -> {
            if(alienType != null){
                aliens.put(position, alienType);
                humans.remove(position);
            }
            else{
                aliens.remove(position);
            }
        });
    }

    /**
     * Gets the observable map of aliens on the ship.
     *
     * @return observable map where keys are positions and values are alien types
     */
    public ObservableMap<Position, AlienType> getAliens() {
        return aliens;
    }

    /**
     * Updates the number of humans at the specified position.
     * Removes any aliens at the same position since aliens and humans cannot coexist.
     * This operation is performed on the JavaFX Application Thread.
     *
     * @param position the position to update
     * @param numberOfHumans the number of humans to place at the position
     */
    public void updateHumans(Position position, int numberOfHumans){
        Platform.runLater(() -> {
            humans.put(position, numberOfHumans);
            aliens.remove(position);
            if(numberOfHumans == 0){
                humans.remove(position);
            }
        });
    }

    /**
     * Gets the observable map of humans on the ship.
     *
     * @return observable map where keys are positions and values are human counts
     */
    public ObservableMap<Position, Integer> getHumans() {
        return humans;
    }

    /**
     * Updates the number of batteries at the specified position.
     * This operation is performed on the JavaFX Application Thread.
     *
     * @param position the position to update
     * @param numberOfBatteries the number of batteries to place at the position
     */
    public void updateBatteries(Position position, int numberOfBatteries){
        Platform.runLater(() -> {
            batteries.put(position, numberOfBatteries);
            if(numberOfBatteries == 0){
                batteries.remove(position);
            }
        });
    }

    /**
     * Gets the observable map of batteries on the ship.
     *
     * @return observable map where keys are positions and values are battery counts
     */
    public ObservableMap<Position, Integer> getBatteries() {
        return batteries;
    }

    /**
     * Updates the boxes at the specified position.
     * This operation is performed on the JavaFX Application Thread.
     *
     * @param position the position to update
     * @param boxesList array of box types to place at the position
     */
    public void updateBoxes(Position position, BoxType[] boxesList){
        Platform.runLater(() -> {
            boxes.put(position, boxesList);
            boolean empty = true;
            for(BoxType box : boxesList){
                if(box != null){
                    empty = false;
                }
            }
            if(empty){
                boxes.remove(position);
            }
        });
    }

    /**
     * Gets the observable map of boxes on the ship.
     *
     * @return observable map where keys are positions and values are box type arrays
     */
    public ObservableMap<Position, BoxType[]> getBoxes() {
        return boxes;
    }
}