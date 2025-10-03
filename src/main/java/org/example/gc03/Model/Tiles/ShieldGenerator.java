package org.example.gc03.Model.Tiles;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Orientation;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;

/**
 * Represents a Shield Generator tile
 * <p>
 * This tile can be added or removed from a ship and is tracked via the ship’s internal {@code Isomorphism<ShieldGenerator, Position>}.
 * A shield generator can protect parts of the ship from small meteors and small shoots
 * approaching from the direction where the covered angle of the shield is present.
 * </p>
 * <p>
 * The tile also provides graphical representation through a symbol and a color code.
 * </p>
 * <p>
 * Each shield generator covers two adjacent directions, depending on its rotation:
 * <ul>
 *     <li>TOP orientation → covers TOP and RIGHT</li>
 *     <li>RIGHT orientation → covers RIGHT and BOTTOM</li>
 *     <li>BOTTOM orientation → covers BOTTOM and LEFT</li>
 *     <li>LEFT orientation → covers LEFT and TOP</li>
 * </ul>
 *
 * <p><strong>Activation:</strong> To be used, this shield must be activated by spending a battery.</p>
 *
 * <p><strong>Example usage:</strong></p>
 * <pre>
 *     ShieldGenerator shieldGenerator = new ShieldGenerator(top, right, bottom, left, 0);
 *     Position pos = new Position(1, 2);
 *     shieldGenerator.addToShip(pos, ship);
 *     shieldGenerator.use();          //
 *     shieldGenerator.getStatus(); //true
 *     shieldGenerator.reset();
 *     shieldGenerator.getStatus(); //false
 * </pre>
 *
 * @see org.example.gc03.Model.Junction
 * @see org.example.gc03.utils.Position
 * @see org.example.gc03.Model.Ships.Ship
 * @see org.example.gc03.Model.Tiles.BatteryComponent
 */
public class ShieldGenerator extends Tile{
    /**
     * Indicates whether this {@code ShieldGenerator} is currently active.
     * True if the shield has been activated (via {@link #use()}); false otherwise.
     */
    private boolean isActive;

    /**
     * Constructs a Shield Generator with the given junctions and image's id.
     * The shield generator is initially inactive.
     *
     * @param top      the junction on the top side
     * @param right    the junction on the right side
     * @param bottom   the junction on the bottom side
     * @param left     the junction on the left side
     * @param ID       the id of the image representing this tile
     */
    public ShieldGenerator(Junction top, Junction right, Junction bottom, Junction left, int ID) {
        super(top, right, bottom, left, ID);
    }

    /**
     * Adds this {@code ShieldGenerator} tile to the given ship at the specified position.
     * <p>
     * This method first invokes the superclass implementation to add the tile to the ship at the specified position.
     * Then, it registers the tile in the ship's {@code Isomorphism<ShieldGenerator, Position>} isomorphism,
     * which allows the ship to track the locations of all its shield generator.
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
        s.addShieldGenerator(this, p);
    }

    /**
     * Removes this {@code ShieldGenerator} tile from the given ship.
     * <p>
     * This method first calls the superclass implementation to remove the tile from the ship.
     * Then, it removes the tile from the ship's {@code Isomorphism<ShieldGenerator, Position>} isomorphism,
     * ensuring the ship no longer tracks this shield generator.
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
        s.removeShieldGenerator(this);
    }

    /**
     * Activates this {@code ShieldGenerator}.
     * <p>
     * This method sets the shield generator as active. It assumes that one unit of energy
     * has already been consumed from a {@link ShieldGenerator}.
     * </p>
     * <p><strong>Note:</strong> This method does not check or consume a battery—it must be handled externally.</p>
     */
    public void use(){
        isActive = true;
    }

    /**
     * Resets this {@code ShieldGenerator} to its inactive state.
     * <p>
     * After each use, the shield generator should be reset and reactivated using a battery to be reused.
     * </p>
     */
    public void reset(){
        isActive = false;
    }

    /**
     * Returns the current activation status of this {@code ShieldGenerator}.
     *
     * @return {@code true} if the shield generator is active, {@code false} otherwise
     */
    public boolean getStatus(){
        return isActive;
    }

    /**
     * Checks if this shield protects the ship from a small meteor or a small shoot coming from the given direction.
     * <p>
     * The coverage is based on the tile's orientation. Each orientation corresponds
     * to two adjacent shield angles.
     *
     * @param meteoriteOrientation the direction from which the meteor or the shoot is coming
     * @return true if the shield protects against that direction, false otherwise
     */
    public boolean doesShieldCover(Orientation meteoriteOrientation) {       //because every shield is initialized covering top and right sides, we'll know in every moment which side is covered by a shield ony by looking at his orientation. In fact, the orientation parameter it's a rotation indicator of the tile.
        if(getOrientation().equals(Orientation.TOP)){
            return meteoriteOrientation == Orientation.TOP || meteoriteOrientation == Orientation.RIGHT;
        }
        if(getOrientation().equals(Orientation.LEFT)){
            return meteoriteOrientation == Orientation.RIGHT || meteoriteOrientation == Orientation.BOTTOM;
        }
        if(getOrientation().equals(Orientation.BOTTOM)){
            return meteoriteOrientation == Orientation.BOTTOM || meteoriteOrientation == Orientation.LEFT;
        }
        if(getOrientation().equals(Orientation.RIGHT)){
            return meteoriteOrientation == Orientation.LEFT || meteoriteOrientation == Orientation.TOP;
        }
        return false; //never reached
    }

    /**
     * Returns the symbol used to represent {@code ShieldGenerator} tiles.
     *
     * @return a string symbol representing the shield generator tile
     */
    public String getTileSymbol(){
        return "\uD83D\uDEE1";
    }

    /**
     * Returns the terminal color code used to represent {@code ShieldGenerator} tiles.
     *
     * @return a string representing the shield generator's terminal color
     */
    public String getTileColor(){
        return "\u001B[38;5;46m";
    }

    /**
     * Returns the name to represent {@code ShieldGenerator} tiles.
     *
     * @return a string representing the shield generator's name
     */
    public String getTileName(){
        return "      SHIELD       ";
    }
}
