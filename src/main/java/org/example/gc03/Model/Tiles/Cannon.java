package org.example.gc03.Model.Tiles;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Orientation;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;

/**
 * Represents a {@code Cannon} tile.
 * <p>
 * This tile can be added or removed from a ship and is tracked via the ship’s internal {@code Isomorphism<Cannon, Position>}.
 * A cannon tile can destroy meteors approaching from the direction where a {@link Junction#CANNON} is present.
 * </p>
 *
 * <p><strong>Example usage:</strong></p>
 * <pre>
 *     Cannon cannon = new Cannon(top, right, bottom, left, 0);
 *     Position pos = new Position(1, 2);
 *     cannon.addToShip(pos, ship);
 *     boolean destroys = cannon.doesDestroyMeteor(Orientation.TOP); // true if top junction is a CANNON
 * </pre>
 *
 * @see Junction
 * @see Position
 * @see Ship
 * @see org.example.gc03.utils.Isomorphism
 */
public class Cannon extends Tile{

    /**
     * Constructs a Cannon with the given junctions and id.
     *
     * @param top      the junction on the top side
     * @param right    the junction on the right side
     * @param bottom   the junction on the bottom side
     * @param left     the junction on the left side
     * @param id       the id of the image representing this tile
     */
    public Cannon(Junction top, Junction right, Junction bottom, Junction left, int id){
        super(top, right, bottom, left, id);
    }

    /**
     * Adds this {@code Cannon} tile to the given ship at the specified position.
     * <p>
     * This method first invokes the superclass implementation to add the tile to the ship at the specified position.
     * Then, it registers the tile in the ship's {@code Isomorphism<Cannon, Position>} isomorphism,
     * which allows the ship to track the locations of all its cannons.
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
        s.addCannon(this, p);
    }

    /**
     * Removes this {@code Cannon} tile from the given ship.
     * <p>
     * This method first calls the superclass implementation to remove the tile from the ship.
     * Then, it removes the tile from the ship's {@code Isomorphism<Cannon, Position>} isomorphism,
     * ensuring the ship no longer tracks this cannon.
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
        s.removeCannon(this);
    }

    /**
     * Determines whether this cannon can destroy a small meteor approaching from the specified direction.
     * <p>
     * A small meteor is destroyed if the cannon has a {@link Junction#CANNON} on the side from which the meteor comes.
     * </p>
     *
     * @param meteoriteOrientation the direction from which the meteor is approaching
     * @return {@code true} if the cannon has a {@code CANNON} junction on that side; {@code false} otherwise
     */
    public boolean doesDestroyMeteor(Orientation meteoriteOrientation){
        if(meteoriteOrientation.equals(Orientation.TOP))
            return getTopSide().equals(Junction.CANNON);
        else if(meteoriteOrientation.equals(Orientation.RIGHT))
            return getRightSide().equals(Junction.CANNON);
        else if(meteoriteOrientation.equals(Orientation.BOTTOM))
            return getBottomSide().equals(Junction.CANNON);
        else /*if(meteoriteOrientation.equals(Orientation.LEFT))*/
            return getLeftSide().equals(Junction.CANNON);
    }

    /**
     * Returns the symbol used to represent {@code Cannon} tiles.
     *
     * @return a string symbol representing the cannon tile
     */
    public String getTileSymbol(){
        return "\uD83D\uDD2B";
    }

    /**
     * Returns the terminal color code used to represent {@code Cannon} and {@code DoubleCannon} tiles.
     *
     * @return a string representing the cannon's terminal color
     */
    public String getTileColor(){
        return "\u001B[38;5;201m";
    }


    /**
     * Returns the name to represent {@code Cannon} and {@code DoubleCannon} tiles.
     *
     * @return a string representing the cannon's name
     */
    public String getTileName(){
        return "      CANNON       ";
    }
}
