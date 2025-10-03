package org.example.gc03.Model.Ships;

import org.example.gc03.Model.Color;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Orientation;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Tiles.Cabin;
import org.example.gc03.Model.Tiles.Tile;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Represents a simplified version of a Ship used for tutorial fly
 * A {@code TutorialShip} is a 5x5 grid with specific positions disabled for tile placement.
 * It initializes with a colored central cabin depending on the player's {@link Color}.
 *
 * <p>Only basic functionality is enabled, with restrictions on alien placement and benched tiles.
 */
public class TutorialShip extends Ship {

    /**
     * Constructs a new {@code TutorialShip} for the specified player color.
     * The ship has predefined unavailable positions and places a universal cabin at the center (2,2).
     *
     * @param color the color of the player; determines the ID of the starting cabin tile.
     */
    public TutorialShip(Color color){
        super(5, 5);
        notAvailablePositions = Set.of(new Position(0, 0), new Position(0, 1), new Position(0, 3), new Position(0, 4),
                                       new Position(1, 0), new Position(1, 4),
                                       new Position(4, 2));


            if (color == Color.RED) {
                Tile startCabin = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 153);
                try {
                    startCabin.addToShip(new Position(2, 2), this);
                }catch (Exception e){
                    System.out.println("Not reachable!!");
                }
            } else if (color == Color.YELLOW) {
                Tile startCabin = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 154);
                try{
                    startCabin.addToShip(new Position(2,2),this);
                }catch (Exception e){
                    System.out.println("Not reachable!!");
                }
            } else if (color == Color.GREEN) {
                Tile startCabin = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 155);
                try {
                    startCabin.addToShip(new Position(2, 2), this);
                }catch (Exception e){
                    System.out.println("Not reachable!!");
                }
            } else if (color == Color.BLUE) {
                Tile startCabin = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 156);
                try {
                    startCabin.addToShip(new Position(2, 2), this);
                }catch (Exception e){
                    System.out.println("Not reachable!!");
                }
            }

        tiles[2][2].setColor(color);
    }

    /**
     * Handles a big meteorite attack on the ship.
     * <ul>
     *     <li>If the attack comes from the top, the standard big meteorite behavior is applied.</li>
     *     <li>Otherwise, the first hittable tile in the given orientation is removed.</li>
     * </ul>
     *
     * @param orientation the direction from which the meteorite attacks.
     * @param dicePosition the column/row index (depending on orientation) targeted by the meteorite.
     * @return {@code true} if the meteorite was blocked or had no effect; {@code false} otherwise.
     */
    @Override
    public boolean bigMeteoriteAttack(Orientation orientation, int dicePosition) {

        if (orientation==(Orientation.TOP)) {
            return super.bigMeteoriteAttack(orientation, dicePosition);
        } else {
            return super.removeFirstFound(orientation, dicePosition);
        }
    }

    /**
     * Adds a tile to the tutorial ship if it meets placement constraints:
     * <ul>
     *     <li>Position is within bounds and not marked as unavailable.</li>
     *     <li>Position is empty.</li>
     *     <li>Position is adjacent to at least one already-placed tile (except the central cabin).</li>
     * </ul>
     *
     * @param tile the tile to be added.
     * @param position the position where the tile is to be placed.
     * @throws InvalidArgumentException if the position is invalid or isolated.
     */
    public void addTile(Tile tile, Position position) throws InvalidArgumentException {
        if(!(isNotAvailablePos(position)) && !(indexOutOfBound(position.getX(), position.getY())) && tiles[position.getX()][position.getY()] == null) {
            if(!position.equals(new Position(2,2)) && (indexOutOfBound(position.getX()+1, position.getY()) || tiles[position.getX()+1][position.getY()] == null) &&
                    (indexOutOfBound(position.getX()-1, position.getY()) || tiles[position.getX()-1][position.getY()] == null) &&
                    (indexOutOfBound(position.getX(), position.getY()+1) || tiles[position.getX()][position.getY()+1] == null) &&
                    (indexOutOfBound(position.getX(), position.getY()-1) || tiles[position.getX()][position.getY()-1] == null)) {
                throw new InvalidArgumentException("The tile must be added near the ship");
            }
            tiles[position.getX()][position.getY()] = tile;
            return;
        }
        throw new InvalidArgumentException("Invalid Position!");
    }

    @Override
    public void displayShip(){
        int numRows = tiles.length;
        int numCols = tiles[0].length;
        String reset = "\u001B[0m";
        StringBuilder sb = new StringBuilder();

        sb.append("\n\n---------------------------------------------------\n");
        for(int row = 0; row < numRows; row++) {
            for(int subRow = 0; subRow < 3; subRow++) {
                for(int col = 0; col < numCols; col++) {
                    Tile tile = tiles[row][col];
                    Position pos = new Position(row, col);
                    if(col == 0){
                        sb.append("|");
                    }
                    if(tile!=null) {
                        String center = tile.getTileSymbol();
                        String color = tile.getTileColor();
                        int top = tile.getTopSide().getJunctionConnectors();
                        int right = tile.getRightSide().getJunctionConnectors();
                        int bottom = tile.getBottomSide().getJunctionConnectors();
                        int left = tile.getLeftSide().getJunctionConnectors();


                        switch (subRow) {
                            case 0:
                                sb.append("    ").append(color).append(top).append(reset).append("    ").append("|");
                                break;
                            case 1:
                                if(col%2 != 0){
                                    sb.append(color).append(left).append("  ").append(center).append("   ").append(right).append(reset).append("|");
                                }
                                else {
                                    sb.append(color).append(left).append("  ").append(center).append("  ").append(right).append(reset).append("|");
                                }
                                break;
                            case 2:
                                sb.append("    ").append(color).append(bottom).append(reset).append("    ").append("|");
                                break;
                        }
                    }

                    else{
                        switch (subRow) {
                            case 0:
                                sb.append("   ").append("   ").append("   ").append("|");
                                break;
                            case 1:
                                if(notAvailablePositions.contains(pos)){
                                    sb.append("   ");
                                    if(col%2 != 0){
                                        sb.append("❌");
                                    }
                                    else {
                                        sb.append(" ❌");
                                    }
                                    sb.append("   ").append("|");
                                } else {
                                    sb.append("   ").append("   ").append("   ").append("|");
                                }
                                break;
                            case 2:
                                sb.append("   ").append("   ").append("   ").append("|");
                                break;
                        }
                    }
                }
                sb.append("\n");
            }
            sb.append("---------------------------------------------------\n");
        }
        sb.append("\n\n");
        System.out.print(sb.toString());
    }

    /**
     * Does nothing, as the tutorial ship does not have bench for tiles.
     *
     * @param i ignored index.
     */
    @Override
    public void removeFromBench(int i){}

    /**
     * Returns an empty list since the tutorial ship does not use benched tiles.
     *
     * @return an empty list.
     */
    @Override
    public List<Tile> getBenchedTiles(){
        return new ArrayList<>();
    }

    /**
     * Throws an exception since yellow aliens are not allowed on the tutorial ship.
     *
     * @param bool unused flag.
     * @throws InvalidArgumentException always thrown.
     */
    @Override
    public void setYellowAlien(boolean bool) throws InvalidArgumentException {
        throw new InvalidArgumentException("Player cannot put a yellow alien in tutorial ship!");
    }

    /**
     * Throws an exception since purple aliens are not allowed on the tutorial ship.
     *
     * @param bool unused flag.
     * @throws InvalidArgumentException always thrown.
     */
    @Override
    public void setPurpleAlien(boolean bool) throws InvalidArgumentException {
        throw new InvalidArgumentException("Player cannot put a purple alien in tutorial ship!");
    }

}