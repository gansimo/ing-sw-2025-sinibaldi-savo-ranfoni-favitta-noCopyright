package org.example.gc03.Model.Tiles;

import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;

import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;

/**
 * Represents a battery component tile.
 * <p>
 * This tile can be added or removed from a ship and is tracked via the ship’s internal {@code Isomorphism<BatteryComponent, Position>}.
 * This tile can store and provide a limited number of battery charges. Each call to {@link #consumeBattery()}
 * decreases the number of available batteries. Once all batteries are consumed, attempting to consume again will
 * throw an {@link IllegalStateException}.
 * </p>
 *
 * <p>
 * The tile also provides graphical representation through a symbol and a color code.
 * </p>
 *
 * <p><strong>Example usage:</strong></p>
 * <pre>
 *     BatteryComponent battery = new BatteryComponent(top, right, bottom, left, 2, 0);
 *     battery.consumeBattery(); // now 1 remaining
 *     int left = battery.getRemainingBatteries(); // returns 1
 * </pre>
 *
 * @see Tile
 * @see Ship
 * @see Position
 * @see org.example.gc03.utils.Isomorphism
 */
public class BatteryComponent extends Tile {
    /** The number of battery charges. */
    int batteries;

    /**
     * Constructs a new {@code BatteryComponent} with the specified junctions, battery count, and id.
     *
     * @param top      the junction on the top side
     * @param right    the junction on the right side
     * @param bottom   the junction on the bottom side
     * @param left     the junction on the left side
     * @param batteries the number of battery charges initially stored in this component
     * @param ID       the id of the image representing this tile
     */
    public BatteryComponent(Junction top, Junction right, Junction bottom, Junction left, int batteries, int ID) {
        super(top, right, bottom, left, ID);
        this.batteries = batteries;
    }

    /**
     * Returns the number of remaining batteries.
     *
     * @return the number of remaining battery charges
     */
    public int getRemainingBatteries(){
        return batteries;
    }

    /**
     * Consumes one battery charge from the component.
     *
     * @throws IllegalStateException if no batteries are left to consume
     */
    public void consumeBattery() throws IllegalStateException {
        if(batteries == 0) {
            throw new IllegalStateException("Batteries slot is empty!");
        }
        batteries -= 1;
    }

    /**
     * Adds this {@code BatteryComponent} tile to the given ship at the specified position.
     * <p>
     * This method first invokes the superclass implementation to add the tile to the ship at the specified position.
     * Then, it registers the tile in the ship's {@code Isomorphism<BatteryComponent, Position>} isomorphism,
     * which allows the ship to track the locations of all its battery components.
     * </p>
     *
     * @param p the position on the ship grid where the tile should be added
     * @param s the ship to which this tile is being added
     * @throws InvalidArgumentException if the specified position is not valid
     * @throws InvalidArgumentException if the arguments are not consistent with the Isomorphism's constraints
     * @see Ship#addTile(Tile, Position)
     * @see org.example.gc03.utils.Isomorphism
     */
    @Override
    public void addToShip(Position p, Ship s) throws InvalidArgumentException, InvalidArgumentException {
        super.addToShip(p, s);
        s.addBatteryComponent(this, p);
    }

    /**
     * Removes this {@code BatteryComponent} tile from the given ship.
     * <p>
     * This method first calls the superclass implementation to remove the tile from the ship.
     * Then, it removes the tile from the ship's {@code Isomorphism<BatteryComponent, Position>} isomorphism,
     * ensuring the ship no longer tracks this battery component.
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
        s.removeBatteryComponent(this);
    }

    /**
     * Returns the symbol used to represent {@code BatteryComponent} tiles.
     *
     * @return a string symbol representing the battery tile
     */
    public String getTileSymbol(){
        return "\uD83D\uDD0B ";
    }

    /**
     * Returns the terminal color code used to represent {@code BatteryComponent} tiles.
     *
     * @return a string representing the battery's terminal color
     */
    public String getTileColor(){
        return "\u001B[38;5;28m";
    }

    /**
     * Returns the name to represent {@code BatteryComponent} tiles.
     *
     * @return a string representing the battery component's name
     */
    public String getTileName(){
        return "      BATTERY      ";
    }


}