package org.example.gc03.Model.Tiles;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;

/**
 * Represents a {@code DoubleCannon} tile.
 * <p>
 * This class extends {@link Cannon}, inheriting its behavior for meteor destruction and symbol representation.
 * In addition, it introduces activation logic specific to double cannons.
 * </p>
 * <p>
 * This tile can be added or removed from a ship and is tracked via the ship’s internal {@code Isomorphism<DoubleCannon, Position>}.
 * A {@code DoubleCannon} is a special type of cannon that can be toggled between an active and inactive state.
 * It requires a battery to be activated and is more powerful than a standard {@link Cannon}.
 * </p>
 *
 * <p><strong>Activation:</strong> To be used, this cannon must be activated by spending a battery.</p>
 *
 * <p><strong>Example usage:</strong></p>
 * <pre>
 *     DoubleCannon doubleCannon = new DoubleCannon(top, right, bottom, left, 0);
 *     Position pos = new Position(1, 2);
 *     doubleCannon.addToShip(pos, ship);
 *     doubleCannon.use();          //
 *     doubleCannon.getStatus(); //true
 *     doubleCannon.reset();
 *     doubleCannon.getStatus(); //false
 * </pre>
 *
 * @see Junction
 * @see Position
 * @see Ship
 * @see Cannon
 * @see BatteryComponent
 */
public class DoubleCannon extends Cannon{
    private boolean isActive;

    /**
     * Constructs a Double Cannon with the given junctions and id.
     * The double cannon is initially inactive.
     *
     * @param top      the junction on the top side
     * @param right    the junction on the right side
     * @param bottom   the junction on the bottom side
     * @param left     the junction on the left side
     * @param id       the id of the image representing this tile
     */
    public DoubleCannon(Junction top, Junction right, Junction bottom, Junction left, int id){
        super(top, right, bottom, left, id);
        isActive = false;
    }

    /**
     * Adds this {@code DoubleCannon} tile to the given ship at the specified position.
     * <p>
     * This method first invokes the superclass implementation to add the tile to the ship at the specified position.
     * Then, it registers the tile in the ship's {@code Isomorphism<DoubleCannon, Position>} isomorphism,
     * which allows the ship to track the locations of all its double cannons.
     * </p>
     *
     * @param p the position on the ship grid where the tile should be added
     * @param s the ship to which this tile is being added
     * @throws InvalidArgumentException if the specified position is not valid or if the arguments are not consistent with the Isomorphism's constraints
     * @see Cannon#addToShip(Position, Ship)
     * @see Ship#addTile(Tile, Position)
     * @see org.example.gc03.utils.Isomorphism
     */
    @Override
    public void addToShip(Position p, Ship s) throws InvalidArgumentException {
        super.addToShip(p, s);
        s.addDoubleCannon(this, p);
        s.removeCannon(this);
    }

    /**
     * Removes this {@code DoubleCannon} tile from the given ship.
     * <p>
     * This method first calls the superclass implementation to remove the tile from the ship.
     * Then, it removes the tile from the ship's {@code Isomorphism<DoubleCannon, Position>} isomorphism,
     * ensuring the ship no longer tracks this double cannon.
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
        s.removeDoubleCannon(this);
    }

    /**
     * Activates this {@code DoubleCannon}.
     * <p>
     * This method sets the cannon as active. It assumes that one unit of energy
     * has already been consumed from a {@link BatteryComponent}.
     * </p>
     * <p><strong>Note:</strong> This method does not check or consume a battery—it must be handled externally.</p>
     */
    public void use(){
        isActive = true;
    }

    /**
     * Resets this {@code DoubleCannon} to its inactive state.
     * <p>
     * After each use, the cannon should be reset and reactivated using a battery to be reused.
     * </p>
     */
    public void reset(){
        isActive = false;
    }

    /**
     * Returns the current activation status of this {@code DoubleCannon}.
     *
     * @return {@code true} if the cannon is active, {@code false} otherwise
     */
    public boolean getStatus(){
        return isActive;
    }

    /**
     * Returns the symbol used to represent {@code DoubleCannon} tiles.
     *
     * @return a string symbol representing the double cannon tile
     */
    public String getTileSymbol(){
        return "\uD83D\uDCA5";
    }

}
