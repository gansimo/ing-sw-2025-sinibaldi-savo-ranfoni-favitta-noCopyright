package org.example.gc03.Model.Tiles;

import org.example.gc03.Model.Boxes.*;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;

/**
 * Represents a {@code RestrictedCargoHold} tile.
 * <p>
 * This class extends {@link CargoHold}, inheriting the ability to store boxes of various types up to a fixed capacity.
 * However, unlike a regular cargo hold, it restricts storage by disallowing red boxes ({@link BoxType#RED}).
 * </p>
 * <p>
 * This tile can be added to or removed from a ship and is tracked via the ship’s internal
 * {@code Isomorphism<RestrictedCargoHold, Position>}.
 * </p>
 * <p>
 * This tile also provides graphical representation through a symbol and a specific color code.
 * </p>
 *
 * <p><strong>Box restriction:</strong> Only non-red boxes can be stored in this type of cargo hold.</p>
 *
 * <p><strong>Example usage:</strong></p>
 * <pre>
 *     RestrictedCargoHold restrictedCargo = new RestrictedCargoHold(top, right, bottom, left, 2, 0);
 *     Position pos = new Position(0, 3);
 *     restrictedCargo.addToShip(pos, ship);
 *     Box blueBox = new Box(BoxType.BLUE);
 *     restrictedCargo.addBox(blueBox); // OK
 *     Box redBox = new Box(BoxType.RED);
 *     restrictedCargo.addBox(redBox); // throws InvalidArgumentException
 * </pre>
 *
 * @see org.example.gc03.Model.Junction
 * @see org.example.gc03.utils.Position
 * @see org.example.gc03.Model.Ships.Ship
 * @see org.example.gc03.Model.Tiles.CargoHold
 * @see org.example.gc03.Model.Boxes.Box
 * @see org.example.gc03.Model.Boxes.BoxType
 */
public class RestrictedCargoHold extends CargoHold{

    /**
     * Constructs a new {@code RestrictedCargoHold} tile with the specified junctions, capacity and image's id.
     *
     * @param top      the junction on the top side
     * @param right    the junction on the right side
     * @param bottom   the junction on the bottom side
     * @param left     the junction on the left side
     * @param size     the number of boxes this cargo hold can store
     * @param id       the id of the image representing this tile
     */
    public RestrictedCargoHold(Junction top, Junction right, Junction bottom, Junction left, int size, int id){
        super(top, right, bottom, left, size, id);
    }

    /**
     * Adds a box to this {@code RestrictedCargoHold}.
     * <p>
     * This method overrides the base {@link CargoHold#addBox(Box)} to enforce a restriction:
     * boxes of type {@link BoxType#RED} are not allowed and will result in an exception.
     * </p>
     *
     * @param box the {@link Box} to add
     * @throws CapacityException if the cargo hold has no empty slots
     * @throws InvalidArgumentException if the box is of type {@code RED}
     * @see CargoHold#addBox(Box)
     * @see BoxType
     */
    @Override
    public void addBox(Box box) throws CapacityException, InvalidArgumentException {
        // check whether the box is red or not
        if(box.getType() == BoxType.RED){
            throw new InvalidArgumentException("Cannot add a red box to a restricted cargo!");
        }
        super.addBox(box);
    }

    /**
     * Adds this {@code RestrictedCargoHold} tile to the given ship at the specified position.
     * <p>
     * This method first invokes the superclass implementation to add the tile to the ship at the specified position.
     * Then, it registers the tile in the ship's {@code Isomorphism<RestrictedCargoHold, Position>} isomorphism,
     * which allows the ship to track the locations of all its restricted cargo holds.
     * </p>
     * <p>
     * When added to a ship, it also removes itself from the generic cargo hold list to ensure
     * restricted cargo holds are managed independently.
     * </p>
     *
     * @param p the position on the ship grid where the tile should be added
     * @param s the ship to which this tile is being added
     * @throws InvalidArgumentException if the specified position is not valid or if the arguments are not consistent with the Isomorphism's constraints
     * @see CargoHold#addToShip(Position, Ship)
     * @see Ship#addTile(Tile, Position)
     * @see org.example.gc03.utils.Isomorphism
     */
    @Override
    public void addToShip(Position p, Ship s) throws InvalidArgumentException {
        super.addToShip(p, s);
        s.addRestrictedCargoHold(this, p);
        s.removeCargoHold(this);
    }

    /**
     * Removes this {@code RestrictedCargoHold} tile from the given ship.
     * <p>
     * This method first calls the superclass implementation to remove the tile from the ship.
     * Then, it removes the tile from the ship's {@code Isomorphism<RestrictedCargoHold, Position>} isomorphism,
     * ensuring the ship no longer tracks this restricted cargo hold.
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
        s.removeRestrictedCargoHold(this);
    }

    /**
     * Returns the terminal color code used to represent {@code RestrictedCargoHold} tiles.
     *
     * @return a string representing the restricted cargo hold's terminal color
     */
    public String getTileColor(){
        return "\u001B[38;5;117m";
    }

}