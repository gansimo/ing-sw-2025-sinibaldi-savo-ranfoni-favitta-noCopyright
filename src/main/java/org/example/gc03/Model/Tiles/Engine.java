package org.example.gc03.Model.Tiles;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;

/**
 * Represents a {@code Engine} tile.
 * <p>
 * This tile can be added or removed from a ship and is tracked via the ship’s internal {@code Isomorphism<Engine, Position>}.
 * </p>
 *
 * <p>
 * The tile also provides graphical representation through a symbol and a color code.
 * </p>
 *
 * <p><strong>Example usage:</strong></p>
 * <pre>
 *     Engine engine = new Engine(top, right, bottom, left, 0);
 *     Position pos = new Position(1, 2);
 *     engine.addToShip(pos, ship);
 * </pre>
 *
 * @see org.example.gc03.Model.Junction
 * @see org.example.gc03.utils.Position
 * @see org.example.gc03.Model.Ships.Ship
 * @see org.example.gc03.utils.Isomorphism
 */
public class Engine extends Tile{

    /**
     * Constructs an Engine with the given junctions and id of the image.
     *
     * @param top      the junction on the top side
     * @param right    the junction on the right side
     * @param bottom   the junction on the bottom side
     * @param left     the junction on the left side
     * @param id       the id of the image representing this tile
     */
    public Engine(Junction top, Junction right, Junction bottom, Junction left, int id){
        super(top, right, bottom, left, id);
    }

    /**
     * Adds this {@code Engine} tile to the given ship at the specified position.
     * <p>
     * This method first invokes the superclass implementation to add the tile to the ship at the specified position.
     * Then, it registers the tile in the ship's {@code Isomorphism<Engine, Position>} isomorphism,
     * which allows the ship to track the locations of all its engines.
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
        s.addEngine(this, p);
    }

    /**
     * Removes this {@code Engine} tile from the given ship.
     * <p>
     * This method first calls the superclass implementation to remove the tile from the ship.
     * Then, it removes the tile from the ship's {@code Isomorphism<Engine, Position>} isomorphism,
     * ensuring the ship no longer tracks this engine.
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
        s.removeEngine(this);
    }

    /**
     * Returns the symbol used to represent {@code Engine} tiles.
     *
     * @return a string symbol representing the engine tile
     */
    public String getTileSymbol(){
        return "🚀";
    }

    /**
     * Returns the terminal color code used to represent {@code Engine} and {@code DoubleEngine} tiles.
     *
     * @return a string representing the engine's terminal color
     */
    public String getTileColor(){
        return "\u001B[38;5;94m";
    }

    /**
     * Returns the name to represent {@code Engine} tiles.
     *
     * @return a string representing the engine's name
     */
    public String getTileName(){
        return "      ENGINE       ";
    }
}
