package org.example.gc03.Model.Tiles;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;

/**
 * Represents a {@code DoubleEngine} tile.
 * <p>
 * This class extends {@link Engine}, inheriting its behavior for symbol representation.
 * In addition, it introduces activation logic specific to double engines.
 * </p>
 * <p>
 * This tile can be added or removed from a ship and is tracked via the ship’s internal {@code Isomorphism<DoubleEngine, Position>}.
 * A {@code DoubleEngine} is a special type of engine that can be toggled between an active and inactive state.
 * It requires a battery to be activated and is more powerful than a standard {@link Engine}.
 * </p>
 *
 * <p>
 * The tile also provides graphical representation through a symbol and a color code.
 * </p>
 *
 * <p><strong>Activation:</strong> To be used, this engine must be activated by spending a battery.</p>
 *
 * <p><strong>Example usage:</strong></p>
 * <pre>
 *     DoubleEngine doubleEngine = new DoubleEngine(top, right, bottom, left, 0);
 *     Position pos = new Position(1, 2);
 *     doubleEngine.addToShip(pos, ship);
 *     doubleEngine.use();          //
 *     doubleEngine.getStatus(); //true
 *     doubleEngine.reset();
 *     doubleEngine.getStatus(); //false
 * </pre>
 *
 * @see org.example.gc03.Model.Junction
 * @see org.example.gc03.utils.Position
 * @see org.example.gc03.Model.Ships.Ship
 * @see org.example.gc03.Model.Tiles.Engine
 * @see org.example.gc03.Model.Tiles.BatteryComponent
 */
public class DoubleEngine extends Engine {
    /**
     * Indicates whether this {@code DoubleEngine} is currently active.
     * True if the engine has been activated (via {@link #use()}); false otherwise.
     */
    private boolean isActive;

    /**
     * Constructs a Double Engine with the given junctions and id of the image.
     * The double engine is initially inactive.
     *
     * @param top      the junction on the top side
     * @param right    the junction on the right side
     * @param bottom   the junction on the bottom side
     * @param left     the junction on the left side
     * @param id       the id of the image representing this tile
     */
    public DoubleEngine(Junction top, Junction right, Junction bottom, Junction left, int id){
        super(top, right, bottom, left, id);
        isActive = false;
    }

    /**
     * Adds this {@code DoubleEngine} tile to the given ship at the specified position.
     * <p>
     * This method first invokes the superclass implementation to add the tile to the ship at the specified position.
     * Then, it registers the tile in the ship's {@code Isomorphism<DoubleEngine, Position>} isomorphism,
     * which allows the ship to track the locations of all its double engines.
     * </p>
     * <p>
     * When added to a ship, it also removes itself from the generic engine list to ensure
     * double engines are managed independently.
     * </p>
     *
     * @param p the position on the ship grid where the tile should be added
     * @param s the ship to which this tile is being added
     * @throws InvalidArgumentException if the specified position is not valid or if the arguments are not consistent with the Isomorphism's constraints
     * @see Engine#addToShip(Position, Ship)
     * @see Ship#addTile(Tile, Position)
     * @see org.example.gc03.utils.Isomorphism
     */
    @Override
    public void addToShip(Position p, Ship s) throws InvalidArgumentException {
        super.addToShip(p, s);
        s.addDoubleEngine(this, p);
        s.removeEngine(this);
    }

    /**
     * Removes this {@code DoubleEngine} tile from the given ship.
     * <p>
     * This method first calls the superclass implementation to remove the tile from the ship.
     * Then, it removes the tile from the ship's {@code Isomorphism<DoubleEngine, Position>} isomorphism,
     * ensuring the ship no longer tracks this double engine.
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
        s.removeDoubleEngine(this);
    }

    /**
     * Activates this {@code DoubleEngine}.
     * <p>
     * This method sets the engine as active. It assumes that one unit of energy
     * has already been consumed from a {@link BatteryComponent}.
     * </p>
     * <p><strong>Note:</strong> This method does not check or consume a battery—it must be handled externally.</p>
     */
    public void use(){
        isActive = true;
    }

    /**
     * Resets this {@code DoubleEngine} to its inactive state.
     * <p>
     * After each use, the engine should be reset and reactivated using a battery to be reused.
     * </p>
     */
    public void reset(){
        isActive = false;
    }

    /**
     * Returns the current activation status of this {@code DoubleEngine}.
     *
     * @return {@code true} if the engine is active, {@code false} otherwise
     */
    public boolean getStatus(){
        return isActive;
    }

    /**
     * Returns the symbol used to represent {@code DoubleEngine} tiles.
     *
     * @return a string symbol representing the double engine tile
     */
    public String getTileSymbol(){
        return "\uD83D\uDD27";
    }
}
