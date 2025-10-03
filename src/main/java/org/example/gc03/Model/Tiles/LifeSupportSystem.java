package org.example.gc03.Model.Tiles;

import org.example.gc03.Model.AlienType;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;

/**
 * Represents a life support system tile.
 * <p>
 * This tile can be added or removed from a ship and is tracked via the ship’s internal {@code Isomorphism<LifeSupportSystem, Position>}.
 * This tile allows adjacent cabins to be populated by aliens of a specific type.
 * </p>
 *
 * <p>
 * The tile also provides graphical representation through a symbol and a color code.
 * </p>
 *
 * <p><strong>Example usage:</strong></p>
 * <pre>
 *     LifeSupportSystem lifeSupportSystem = new LifeSupportSystem(top, right, bottom, left, AlienType.PURPLE, 0);
 *     lifeSupportSystem.getType(); // returns AlienType.PURPLE
 * </pre>
 *
 * @see org.example.gc03.Model.Tiles.Tile
 * @see org.example.gc03.Model.Ships.Ship
 * @see org.example.gc03.utils.Position
 * @see org.example.gc03.utils.Isomorphism
 */
public class LifeSupportSystem extends Tile{
    /** The type of alien that can populate a cabin adjacent to this module */
    AlienType type;

    /**
     * Constructs a new {@code LifeSupportSystem} with the specified junctions, alien type and image's id.
     *
     * @param top      the junction on the top side
     * @param right    the junction on the right side
     * @param bottom   the junction on the bottom side
     * @param left     the junction on the left side
     * @param type     The type of alien that can populate a cabin adjacent to this module
     * @param id       the id of the image representing this tile
     */
    public LifeSupportSystem(Junction top, Junction right, Junction bottom, Junction left, AlienType type, int id){
        super(top, right, bottom, left, id);
        this.type = type;
    }

    /**
     * Adds this {@code LifeSupportSystem} tile to the given ship at the specified position.
     * <p>
     * This method first invokes the superclass implementation to add the tile to the ship at the specified position.
     * Then, it registers the tile in the ship's {@code Isomorphism<LifeSupportSystem, Position>} isomorphism,
     * which allows the ship to track the locations of all its life support systems.
     * </p>
     *
     * @param p the position on the ship grid where the tile should be added
     * @param s the ship to which this tile is being added
     * @throws InvalidArgumentException if the specified position is not valid or if the arguments are not consistent with the Isomorphism's constraints
     * @see Ship#addTile(Tile, Position)
     * @see org.example.gc03.utils.Isomorphism
     */
    @Override
    public void addToShip(Position p, Ship s) throws InvalidArgumentException {
        super.addToShip(p, s);
        s.addLifeSupportSystem(this, p);
    }

    /**
     * Removes this {@code LifeSupportSystem} tile from the given ship.
     * <p>
     * This method first calls the superclass implementation to remove the tile from the ship.
     * Then, it removes the tile from the ship's {@code Isomorphism<LifeSupportSystem, Position>} isomorphism,
     * ensuring the ship no longer tracks this life support system.
     * </p>
     *
     * @param s the ship from which this tile should be removed
     * @throws ResourceNotFoundException if the tile is not currently part of the specified ship
     * @see Ship#removeTile(Tile)
     * @see org.example.gc03.utils.Isomorphism
     */
    @Override
    public void removeFromShip(Ship s) throws ResourceNotFoundException {
        super.removeFromShip(s);
        s.removeLifeSupportSystem(this);
    }

    /**
     * Returns the symbol used to represent {@code LifeSupportSystem} tiles.
     *
     * @return a string symbol representing the life support system tile
     */
    public String getTileSymbol(){
        return "⚛";
    }

    /**
     * Returns the terminal color code used to represent {@code LifeSupportSystem} tiles.
     *
     * @return a string representing the life support system's terminal color
     */
    public String getTileColor(){
        if(type == AlienType.YELLOW){
            return "\u001B[38;5;220m";
        }
        else{
            return "\u001B[38;5;93m";
        }
    }

    /**
     * Returns the alien type of this life support system, the one that can populate a cabin adjacent to this module.
     *
     * @return the alien type
     */
    public AlienType getType(){
        return type;
    }

    /**
     * Returns the name to represent {@code LifeSupportSystem} tiles.
     *
     * @return a string representing the life support system's name
     */
    public String getTileName(){
        return " LIFESUPPORTSYSTEM ";
    }

}