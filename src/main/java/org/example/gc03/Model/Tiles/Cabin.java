package org.example.gc03.Model.Tiles;

import org.example.gc03.Model.AlienType;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;

/**
 * Represents a Cabin tile.
 * <p>
 * This tile can be added or removed from a ship and is tracked via the ship’s internal
 * {@code Isomorphism<Cabin, Position>}.
 * A cabin can host either human crew members or a single alien (yellow or purple), but can only contain one alien
 * or two humans at a time.
 * </p>
 * <p>
 * A ship can have at most one yellow alien and one purple alien across all cabins.
 * Attempting to add a duplicate alien type will result in a {@link InvalidArgumentException} exception.
 *
 * The crew count depends on the current occupants. Human crew can be reduced via the {@link #loseCrew(Ship)} method.
 * </p>
 *
 * <p>
 * The tile also provides graphical representation through a symbol and a color code.
 * </p>
 *
 * <p><strong>Example usage:</strong></p>
 * <pre>
 *     Cabin cabin = new Cabin(top, right, bottom, left, 0);
 *
 *     // Set 2 human crew
 *     cabin.setHumanCrew(ship);
 *     int crew = cabin.getCrew(); // returns 2
 *
 *     // Replace with a yellow alien (if allowed by ship)
 *     try {
 *         cabin.setYellowAlien(ship);
 *     } catch (NoRightLifeSupportSystem e) {
 *         System.out.println("Cannot place yellow alien: no life support nearby or already present on ship.");
 *     }
 *
 *     // Switch back to humans (will remove the alien from the ship)
 *     cabin.setHumanCrew(ship);
 * </pre>
 *
 * @see Tile
 * @see Ship
 * @see AlienType
 */
public class Cabin extends Tile{
    /** Number of human crew members currently in the cabin. */
    private int HumanCrew;
    /** Indicates whether the cabin currently hosts a yellow alien. */
    private boolean yellowAlien;
    /** Indicates whether the cabin currently hosts a purple alien. */
    private boolean purpleAlien;
    /** The color associated with the cabin tile, if it is a main-cabin. */
    private Color color;

    /**
     * Constructs a Cabin with the given junctions and id of the image.
     * The cabin is  initially empty.
     *
     * @param top      the junction on the top side
     * @param right    the junction on the right side
     * @param bottom   the junction on the bottom side
     * @param left     the junction on the left side
     * @param ID       the id of the image representing this tile.
     */
    public Cabin(Junction top, Junction right, Junction bottom, Junction left, int ID){
        super(top, right, bottom, left, ID);
        HumanCrew = 2;
    }

    /**
     * Adds this {@code Cabin} tile to the given ship at the specified position.
     * <p>
     * This method first invokes the superclass implementation to add the tile to the ship at the specified position.
     * Then, it registers the tile in the ship's {@code Isomorphism<Cabin, Position>} isomorphism,
     * which allows the ship to track the locations of all its cabins.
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
        s.addCabin(this, p);
    }

    /**
     * Removes this {@code Cabin} tile from the given ship.
     * <p>
     * This method first calls the superclass implementation to remove the tile from the ship.
     * Then, it removes the tile from the ship's {@code Isomorphism<Cabin, Position>} isomorphism,
     * ensuring the ship no longer tracks this cabin.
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
        s.removeCabin(this);
        if(this.yellowAlien){
            try {
                s.setYellowAlien(false);
            }catch (InvalidArgumentException e){
                System.out.println("not reachable, alien attribute is always false in tutorial ships");
            }
        }
        if(this.purpleAlien){
            try {
                s.setPurpleAlien(false);
            }catch (InvalidArgumentException e){
                System.out.println("not reachable, alien attribute is always false in tutorial ships");
            }
        }
    }

    /**
     * Returns the number of crew members.
     *
     * @return the number of crew members
     */
    public int getCrew(){
        if (yellowAlien || purpleAlien){
            return 1;
        }
        return HumanCrew;
    }

    /**
     * Returns the number of human crew members only.
     *
     * @return the number of human crew members
     */
    public int getHumanCrew(){
        return HumanCrew;
    }


    /**
     * Sets the cabin to contain two human crew members, removing any existing alien.
     * <p>
     * If the cabin previously hosted a yellow or purple alien, it updates the ship
     * accordingly to reflect the alien's removal (ensuring the alien of that type can later be reused elsewhere).
     * </p>
     *
     * @param s the {@link Ship} instance where the cabin is in.
     */
    public void setHumanCrew(Ship s){
        if(this.yellowAlien){
            try {
                s.setYellowAlien(false);
            }catch (InvalidArgumentException e){
                System.out.println("not reachable, alien attribute is always false in tutorial ships");
            }
        }
        if(this.purpleAlien){
            try {
                s.setPurpleAlien(false);
            }catch (InvalidArgumentException e){
                System.out.println("not reachable, alien attribute is always false in tutorial ships");
            }
        }
        this.HumanCrew = 2;
        this.yellowAlien = false;
        this.purpleAlien = false;
    }

    /**
     * Replaces any crew or aliens with a yellow alien.
     * Only allowed if a yellow {@code LifeSupportSystem} is nearby and no yellow alien is already in the ship.
     *
     * @param s the ship in which the cabin is placed
     * @throws InvalidArgumentException if conditions are not met
     */
    public void setYellowAlien(Ship s) throws InvalidArgumentException {
        if(!(s.getYellowAlien()) && s.isRightLifeSupportSystemAround(this, AlienType.YELLOW) && color == null) {
            if(this.purpleAlien){
                s.setPurpleAlien(false);
            }
            s.setYellowAlien(true);
            this.yellowAlien = true;
            this.purpleAlien = false;
            this.HumanCrew = 0;
            return;
        }
        throw new InvalidArgumentException("Player cannot put a yellow alien in this cabin!");
    }

    /**
     * Replaces any crew or aliens with a purple alien.
     * Only allowed if a purple {@code LifeSupportSystem} is nearby and no purple alien is already in the ship.
     *
     * @param s the ship in which the cabin is placed
     * @throws InvalidArgumentException if conditions are not met
     */
    public void setPurpleAlien(Ship s) throws InvalidArgumentException {
        if(!(s.getPurpleAlien()) &&s.isRightLifeSupportSystemAround(this, AlienType.PURPLE) && color == null) {
            if(this.yellowAlien){
                s.setYellowAlien(false);
            }
            s.setPurpleAlien(true); //if tutorial ship, throws exception
            this.purpleAlien = true;
            this.yellowAlien = false;
            this.HumanCrew = 0;
            return;
        }
        throw new InvalidArgumentException("Player cannot put a purple alien in this cabin!");
    }

    /**
     * Reduces the number of crew members by 1.
     * <p>
     * If the cabin previously hosted a yellow or purple alien, it updates the ship
     * accordingly to reflect the alien's removal.
     * </p>
     *
     * @param s the {@link Ship} instance where the cabin is in.
     * @return 1 if someone was removed, 0 if the cabin was empty
     */
    public int loseCrew(Ship s) {
        if(this.HumanCrew > 0){
            this.HumanCrew--;
            return 1;
        }
        else if(this.purpleAlien){
            this.purpleAlien = false;
            try {
                s.setPurpleAlien(false);
            }catch (InvalidArgumentException e){
                System.out.println("not reachable, alien attribute is always false in tutorial ships");
            }
            return 1;
        }
        else if(this.yellowAlien){
            this.yellowAlien = false;
            try {
                s.setYellowAlien(false);
            }catch (InvalidArgumentException e){
                System.out.println("not reachable, alien attribute is always false in tutorial ships");
            }
            return 1;
        }
        return 0;
    }

    /**
     * Assigns a color to the main-cabin and sets the human crew to 2.
     *
     * @param color a string representing the color of the main-cabin (red, yellow, green or blu)
     */
    public void setColor(Color color){
        this.color = color;
        HumanCrew = 2;
    }

    /**
     * Returns the symbol used to represent the {@code Cabin} tile.
     *
     * @return a string symbol representing the cabin.
     */
    public String getTileSymbol(){
        if(color ==null){
            return "\uD83C\uDFE0";
        }
        else if(color == org.example.gc03.Model.Color.RED){
            return "\uD83D\uDD34";
        }
        else if(color == org.example.gc03.Model.Color.YELLOW){
            return "\uD83D\uDFE1";
        }
        else if(color == org.example.gc03.Model.Color.GREEN){
            return "\uD83D\uDFE2";
        }
        else /*if(color == Color.BLUE)*/{
            return "\uD83D\uDD35";
        }
    }

    /**
     *Method used to know what type of alien is in the cabin
     *
     * @return the AlienType of the cabin
     */
    public AlienType getAlien(){
        if(purpleAlien){
            return AlienType.PURPLE;
        }
        else if(yellowAlien){
            return AlienType.YELLOW;
        }
        else {
            return null;
        }
    }

    /**
     * Returns the terminal color code used to represent the {@code Cabin} tile.
     *
     * @return a string representing the cabin terminal color
     */
    public String getTileColor(){
        if(color ==null){
            return "\u001B[38;5;250m";
        }
        else if(color == org.example.gc03.Model.Color.RED){
            return "\u001B[38;5;196m";
        }
        else if(color == org.example.gc03.Model.Color.YELLOW){
            return "\u001B[38;5;226m";
        }
        else if(color == org.example.gc03.Model.Color.GREEN){
            return "\u001B[38;5;28m";
        }
        else /*if(color == Color.BLUE)*/{
            return "\u001B[38;5;27m";
        }
    }

    /**
     * Returns the name to represent {@code Cabin} tiles.
     *
     * @return a string representing the cabin's name
     */
    public String getTileName(){
        return "       CABIN       ";
    }
}