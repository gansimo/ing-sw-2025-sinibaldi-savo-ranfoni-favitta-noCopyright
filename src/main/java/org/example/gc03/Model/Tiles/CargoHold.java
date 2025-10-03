package org.example.gc03.Model.Tiles;


import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.Model.Boxes.*;


/**
 * Represents a cargo hold tile.
 * <p>
 * This tile can be added or removed from a ship and is tracked via the ship’s internal {@code Isomorphism<CargoHold, Position>}.
 * A {@code CargoHold} tile can store {@link Box} objects and has a fixed capacity defined at creation.
 * </p>
 * <p>
 * The tile also provides graphical representation through a symbol and a color code.
 * </p>
 * <p><strong>Example usage:</strong></p>
 * <pre>
 *     CargoHold cargoHold = new CargoHold(top, right, bottom, left, 3, 0);
 *     Position pos = new Position(2, 1);
 *     cargoHold.addToShip(pos, ship);
 *     Box redBox = new RedBox();
 *     cargoHold.addBox(redBox);
 *     boolean full = cargoHold.isFull(); // false
 *     cargoHold.removeBox(0);
 * </pre>
 *
 * @see org.example.gc03.Model.Junction
 * @see org.example.gc03.utils.Position
 * @see org.example.gc03.Model.Ships.Ship
 * @see org.example.gc03.Model.Boxes
 */
public class CargoHold extends Tile{
    /**
     * Array of boxes currently stored in the cargo hold.
     * <p>
     * Each slot in the array can contain a {@link Box} or be {@code null} if empty.
     * </p>
     */
    private Box[] boxes;

    /**
     * Constructs a new {@code CargoHold} tile with the specified junctions, capacity and id.
     *
     * @param top      the junction on the top side
     * @param right    the junction on the right side
     * @param bottom   the junction on the bottom side
     * @param left     the junction on the left side
     * @param size     the number of boxes this cargo hold can store
     * @param id       the id of the image representing this tile
     */
    public CargoHold(Junction top, Junction right, Junction bottom, Junction left, int size, int id){
        super(top, right, bottom, left, id);
        boxes = new Box[size];
    }


    /**
     * Adds this {@code CargoHold} tile to the given ship at the specified position.
     * <p>
     * This method first invokes the superclass implementation to add the tile to the ship at the specified position.
     * Then, it registers the tile in the ship's {@code Isomorphism<CargoHold, Position>} isomorphism,
     * which allows the ship to track the locations of all its cargo holds.
     * </p>
     *
     * @param p the position on the ship grid where the tile should be added
     * @param s the ship to which this tile is being added
     * @throws InvalidArgumentException if the position is not valid or if arguments are not consistent with the Isomorphism's constraints
     * @see Ship#addTile(Tile, Position)
     * @see org.example.gc03.utils.Isomorphism
     */
    @Override
    public void addToShip(Position p, Ship s) throws InvalidArgumentException {
        super.addToShip(p, s);
        s.addCargoHold(this, p);
    }


    /**
     * Removes this {@code CargoHold} tile from the given ship.
     * <p>
     * This method first calls the superclass implementation to remove the tile from the ship.
     * Then, it removes the tile from the ship's {@code Isomorphism<CargoHold, Position>} isomorphism,
     * ensuring the ship no longer tracks this cargo hold.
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
        s.removeCargoHold(this);
    }

    /**
     * Returns the array of boxes currently stored in this cargo hold.
     *
     * @return an array of {@link Box} objects
     */
    public Box[] getBoxes() {
        return boxes;
    }


    /**
     * Returns {@code true} if the cargo hold is full, i.e., all slots are occupied.
     *
     * @return {@code true} if full, {@code false} otherwise
     */
    public boolean isFull() {
        for (Box box : boxes) {
            if (box == null) {
                return false;
            }
        }
        return true;
    }

    /**
     * Adds a box to the first available slot in the cargo hold.
     *
     * @param box the {@link Box} to be added
     * @throws CapacityException if the cargo hold is already full
     * @throws InvalidArgumentException if the box is not valid for the cargo hold (threw by the {@code RestrictedCargoHold} subclass)
     */
    public void addBox(Box box) throws CapacityException, InvalidArgumentException {
        if(this.isFull()){
            throw new CapacityException("Cargo is full!");
        }

        for (int i = 0; i < boxes.length; i++) {
            if (boxes[i] == null) {
                boxes[i] = box;
                return;
            }
        }
    }

    /**
     * Removes and returns the box at the specified index.
     *
     * @param index the position in the array to remove from
     * @return the {@link Box} that was removed
     * @throws InvalidArgumentException if the index is out of bounds or the slot is empty
     */
    public Box removeBox(int index) throws InvalidArgumentException {
        if(index < 0 || index >= boxes.length || boxes[index] == null) {
            throw new InvalidArgumentException("Invalid index!");
        }
        Box toRemove = boxes[index];
        boxes[index] = null;
        return toRemove;
    }

    /**
     * Returns the symbol used to represent {@code CargoHold} and {@code RestrictedCargoHold} tiles.
     *
     * @return a string symbol representing the cargo hold tile
     */
    public String getTileSymbol(){
        return "\uD83D\uDCE6";
    }

    /**
     * Returns the terminal color code used to represent {@code CargoHold} tiles.
     *
     * @return a string representing the cargo hold's terminal color
     */
    public String getTileColor(){
        return "\u001B[38;5;218m";
    }

    /**
     * Returns the name to represent {@code CargoHold} tiles.
     *
     * @return a string representing the cargo hold's name
     */
    public String getTileName(){
        return "     CARGOHOLD     ";
    }

    /**
     * Calculates the total cargo hold points by summing the value of each non-null box it contains.
     *
     * @return the total cargo hold points
     */
    public int getCargoHoldPoints(){
        int points = 0;
        for(int i = 0; i < boxes.length; i++){
            if(boxes[i]!=null){
                points += boxes[i].getValue();
            }
        }
        return points;
    }
}