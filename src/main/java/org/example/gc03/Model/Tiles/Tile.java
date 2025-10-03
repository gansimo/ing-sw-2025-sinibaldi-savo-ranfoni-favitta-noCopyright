package org.example.gc03.Model.Tiles;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.utils.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract class representing a tile. A tile has an orientation and contains information about junctions on its sides.
 * Tiles can be added to and removed from a ship, rotated, and have an associated image.
 *
 * @see Junction ;
 * @see Orientation ;
 * @see Position ;
 * @see Ship ;
 */
public abstract class Tile{
    /** The orientation of the tile. */
    private Orientation orientation;
    /** List of junctions for the tile, ordered clockwise starting from the top. */
    private List<Junction> junctions;
    /** Path to the image associated with the tile. */
    private String imgPath;

    private int id;

    /**
     * Constructs a tile by specifying the junctions in clockwise order starting from the top
     * and sets the default orientation to {@code Orientation.TOP}.
     *
     * @param top       Junction on the top side of the tile.
     * @param right     Junction on the right side of the tile.
     * @param bottom    Junction on the bottom side of the tile.
     * @param left      Junction on the left side of the tile.
     * @param id        id of the image representing this tile.
     * @see Junction
     */
    public Tile(Junction top, Junction right, Junction bottom, Junction left, int id){
        junctions = new ArrayList<>();
        junctions.add(top);
        junctions.add(right);
        junctions.add(bottom);
        junctions.add(left);
        orientation = Orientation.TOP;
        this.id = id;
    }

    /**
     * Adds the tile to the ship at the specified position.
     *
     * @param p Position where the tile should be added.
     * @param s The ship to add the tile to.
     * @throws InvalidArgumentException If the position is invalid or if one of the arguments is invalid.
     * @see Ship#addTile(Tile, Position)
     */
    public void addToShip(Position p, Ship s) throws InvalidArgumentException {
        s.addTile(this, p);
    }

    /**
     * Removes the tile from the ship.
     *
     * @param s The ship from which to remove the tile.
     * @throws ResourceNotFoundException If the tile is not in the ship.
     * @see Ship#removeTile(Tile)
     */
    public void removeFromShip(Ship s) throws ResourceNotFoundException {
        s.removeTile(this);
    }

    /**
     * Returns the orientation of the tile.
     *
     * @return The orientation of the tile.
     */
    public Orientation getOrientation(){
        return orientation;
    }

    /**
     * Returns the junction on the top side of the tile based on its orientation.
     *
     * @return The top junction.
     */
    public Junction getTopSide(){
        return junctions.get(orientation.ordinal());
    }

    /**
     * Returns the junction on the right side of the tile based on its orientation.
     *
     * @return The right junction.
     */
    public Junction getRightSide(){
        return junctions.get((1+orientation.ordinal())%4);
    }

    /**
     * Returns the junction on the bottom side of the tile based on its orientation.
     *
     * @return The bottom junction.
     */
    public Junction getBottomSide(){
        return junctions.get((2+orientation.ordinal())%4);
    }

    /**
     * Returns the junction on the left side of the tile based on its orientation.
     *
     * @return The left junction.
     */
    public Junction getLeftSide(){
        return junctions.get((3+orientation.ordinal())%4);
    }

    /**
     * Rotates the tile to the left (counter-clockwise).
     */
    public void rotateLeft(){
        orientation = orientation.rotateLeft();
    }

    /**
     * Rotates the tile to the right (clockwise).
     */
    public void rotateRight(){
        orientation = orientation.rotateRight();
    }

    /**
     * Returns the path to the image associated with the tile.
     *
     * @return The image path.
     */
    public String getImgPath(){ return imgPath; }

    /**
     * Returns the symbol that represents the tile.
     * This method is implemented by subclasses.
     *
     * @return The symbol of the tile.
     */
    public abstract String getTileSymbol();

    /**
     * Returns the color associated with the tile.
     * This method is implemented by subclasses.
     *
     * @return The color of the tile.
     */
    public abstract String getTileColor();

    /**
     * Sets the color of the tile.
     * This method is implemented by {@code Cabin} subclass.
     *
     * @param color The color to set.
     */
    public void setColor(Color color){}

    /**
     * Returns extra content for the tile, if any.
     *
     * @return an empty string by default
     */
    public String getExtraContent() {
        return "";
    }

    /**
     * Returns the name to represent  tiles.
     *
     * @return a string representing the tile's name
     */
    public abstract String getTileName();

    /**
     * Returns the total cargo hold points for the cargo hold tile.
     *
     * @return 0 by default
     */
    public int getCargoHoldPoints(){
        return 0;
    }

    /**
     * Returns the ID of the image associated with the tile.
     *
     * @return the image ID of the tile
     */
    public int getId(){
        return id;
    }


}
