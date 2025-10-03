package org.example.gc03.Client.ClientModelHelpers;

import javafx.beans.InvalidationListener;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableObjectValue;
import javafx.beans.value.ObservableValue;
import javafx.beans.value.ObservableValueBase;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.gc03.Model.Orientation;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a client-side player in the game, containing all player-specific data
 * including tiles, ship, position, and observable properties for UI binding.
 * <p>
 * This class serves as a model for player representation on the client side,
 * providing observable properties that can be bound to JavaFX UI components
 * for real-time updates.
 * </p>
 */
public class ClientPlayer {
    /** The player's name */
    private String name;

    /** The player's color identifier */
    private String color;

    /** The currently picked/selected tile wrapped in an observable */
    private ObservableClientTile pickedTile;

    /** List of tiles on the player's bench */
    private List<ObservableClientTile> bench;

    /** The player's ship */
    private ClientShip ship;

    /** The player's position on the game board (-1 indicates no position) */
    private int boardPosition = -1;

    /**
     * Constructs a new ClientPlayer with the specified name and color.
     * Initializes the bench with 2 blank tiles, creates a new ship,
     * and sets up the picked tile as a blank tile.
     *
     * @param name the player's display name
     * @param color the player's color identifier
     */
    public ClientPlayer(String name, String color) {
        this.name = name;
        this.color = color;
        this.bench = new ArrayList<>();
        for(int i = 0; i < 2; i++){
            ObservableClientTile blankTile = new ObservableClientTile( new ClientTile(-1, "x"));
            bench.add(blankTile);
        }
        this.ship = new ClientShip();
        this.pickedTile = new ObservableClientTile(new ClientTile(-1, "x"));
    }

    /**
     * Gets the player's name.
     *
     * @return the player's display name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the player's position on the game board.
     *
     * @param boardPosition the new board position (-1 for no position)
     */
    public void setBoardPosition(int boardPosition) {
        this.boardPosition = boardPosition;
    }

    /**
     * Gets the player's current position on the game board.
     *
     * @return the board position (-1 if no position assigned)
     */
    public int getBoardPosition() {
        return boardPosition;
    }

    /**
     * Sets the player's currently picked tile. This updates the observable
     * picked tile which will notify any listeners of the change.
     *
     * @param tile the new tile to be picked
     */
    public void setPickedTile(ClientTile tile) {
        pickedTile.setClientTile(tile);
    }

    /**
     * Gets the currently picked tile.
     *
     * @return the current picked tile, or null if no tile is picked
     */
    public ClientTile getPickedTile() {
        return pickedTile.getValue();
    }

    /**
     * Gets the player's color identifier.
     *
     * @return the player's color
     */
    public String getColor() {
        return color;
    }

    /**
     * Sets the orientation of the currently picked tile. Creates a new tile
     * with the same ID and path but with the specified orientation.
     *
     * @param orientation the new orientation to apply to the picked tile
     */
    public void setOrientation(Orientation orientation) {
        ClientTile oldTile = getPickedTile();

        ClientTile newTile = new ClientTile(oldTile.getTileID(), oldTile.getPath());
        newTile.setOrientation(orientation);
        newTile.setType(oldTile.getType());
        setPickedTile(newTile);
    }

    /**
     * Gets the observable wrapper for the picked tile. This is used
     * for binding to UI components that need to react to tile changes.
     *
     * @return the observable picked tile wrapper
     */
    public ObservableClientTile getPickedTileObservable() {
        return pickedTile;
    }

    /**
     * Sets a tile at the specified bench position.
     *
     * @param benchedTile the tile to place on the bench
     * @param index the bench position index
     */
    /*public void setBenchedTile(ClientTile benchedTile, int index) {
        this.bench.set(index, benchedTile);
    }*/

    /**
     * Gets the player's ship object.
     *
     * @return the player's ship
     */
    public ClientShip getShip() {
        return ship;
    }

    /**
     * Gets the list of tiles currently on the player's bench.
     * The bench typically contains backup or reserve tiles.
     *
     * @return a list of observable tiles on the bench
     */
    public List<ObservableClientTile> getBenchedTiles() {
        return bench;
    }
}