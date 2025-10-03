package org.example.gc03.Model.Ships;

import org.example.gc03.Model.Junction;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.Tiles.Cabin;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.utils.Position;

import java.util.Set;

/**
 * Represents a second-level ship in the game.
 * A second-level ship has a 5x7 grid with specific unavailable positions and
 * starts with a cabin tile placed at a central position depending on the ship color.
 */
public class SecondLevelShip extends Ship {

    /**
     * Constructs a SecondLevelShip of the specified color.
     *
     * @param color The color of the ship (RED, YELLOW, GREEN, BLUE).
     */
    public SecondLevelShip(Color color) {
        super(5, 7);
        notAvailablePositions = Set.of(
                new Position(0, 0), new Position(0, 1), new Position(0, 3), new Position(0, 5), new Position(0, 6),
                new Position(1, 0), new Position(1, 6),
                new Position(4, 3)
        );

        // Add the starting cabin tile at position (2,3)
        int cabinId = switch (color) {
            case RED -> 153;
            case YELLOW -> 154;
            case GREEN -> 155;
            case BLUE -> 156;
        };

        Tile startCabin = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, cabinId);
        try {
            startCabin.addToShip(new Position(2, 3), this);
        } catch (Exception e) {
            System.out.println("Not reachable!!");
        }

        tiles[2][3].setColor(color);
    }

    /**
     * Adds a tile to the ship at the given position.
     *
     * @param tile     The tile to be added.
     * @param position The position where the tile should be added.
     * @throws InvalidArgumentException If the position is unavailable, out of bounds, already occupied,
     *                                  or not adjacent to another tile.
     */
    public void addTile(Tile tile, Position position) throws InvalidArgumentException {
        if (!(isNotAvailablePos(position)) &&
                !(indexOutOfBound(position.getX(), position.getY())) &&
                tiles[position.getX()][position.getY()] == null) {

            if (!position.equals(new Position(2, 3)) &&
                    (indexOutOfBound(position.getX() + 1, position.getY()) || tiles[position.getX() + 1][position.getY()] == null) &&
                    (indexOutOfBound(position.getX() - 1, position.getY()) || tiles[position.getX() - 1][position.getY()] == null) &&
                    (indexOutOfBound(position.getX(), position.getY() + 1) || tiles[position.getX()][position.getY() + 1] == null) &&
                    (indexOutOfBound(position.getX(), position.getY() - 1) || tiles[position.getX()][position.getY() - 1] == null)) {
                throw new InvalidArgumentException("The tile must be added near the ship");
            }

            tiles[position.getX()][position.getY()] = tile;
            return;
        }

        throw new InvalidArgumentException("Invalid Position!");
    }

    /**
     * Checks if a double cannon on the left side of the ship (facing left)
     * in the specified row {@code r} can defend against a big meteorite attack.
     *
     * @param r the row index to check for a double cannon.
     * @return {@code true} if a right-facing double cannon is found that can defend
     *         against a meteorite from the left, {@code false} otherwise.
     */
    private boolean bigMeteoriteLeftAttackDCCheck(int r) {
        if (!indexOutOfBound(r, 0)) {
            int c = 0;
            while (c < tiles[r].length && !isRightDoubleCannonActive(Orientation.LEFT, r, c)) {
                c++;
            }
            return c != tiles[r].length;
        }
        return false;
    }

    /**
     * Checks if a single cannon on the left side of the ship
     * in the specified row {@code r} can defend against a big meteorite attack.
     *
     * @param r the row index to check for a left-facing single cannon.
     * @return {@code true} if a valid single cannon exists and is registered as active,
     *         {@code false} otherwise.
     */
    private boolean bigMeteoriteLeftAttackCCheck(int r) {
        if (!indexOutOfBound(r, 0)) {
            int c = 0;
            while (c < tiles[r].length && (tiles[r][c] == null ||
                    !(tiles[r][c].getLeftSide() == Junction.CANNON &&
                            getCannons().inverseContainsKey(new Position(r, c))))) {
                c++;
            }
            return c != tiles[r].length;
        }
        return false;
    }

    /**
     * Checks if a double cannon on the right side of the ship (facing right)
     * in the specified row {@code r} can defend against a big meteorite attack.
     *
     * @param r the row index to check for a double cannon.
     * @return {@code true} if a left-facing double cannon is found that can defend
     *         against a meteorite from the right, {@code false} otherwise.
     */
    private boolean bigMeteoriteRightAttackDCCheck(int r) {
        if (!indexOutOfBound(r, 0)) {
            int c = tiles[r].length - 1;
            while (c >= 0 && !isRightDoubleCannonActive(Orientation.RIGHT, r, c)) {
                c--;
            }
            return c != -1;
        }
        return false;
    }

    /**
     * Checks if a single cannon on the right side of the ship
     * in the specified row {@code r} can defend against a big meteorite attack.
     *
     * @param r the row index to check for a right-facing single cannon.
     * @return {@code true} if a valid single cannon exists and is registered as active,
     *         {@code false} otherwise.
     */
    private boolean bigMeteoriteRightAttackCCheck(int r) {
        if (!indexOutOfBound(r, 0)) {
            int c = tiles[r].length - 1;
            while (c >= 0 && (tiles[r][c] == null ||
                    !(tiles[r][c].getRightSide() == Junction.CANNON &&
                            getCannons().inverseContainsKey(new Position(r, c))))) {
                c--;
            }
            return c != -1;
        }
        return false;
    }

    /**
     * Handles a big meteorite attack on the ship.
     * Cannons or double cannons may defend based on the direction and row hit.
     *
     * @param orientation  The direction from which the meteorite comes.
     * @param dicePosition The dice roll determining which row/column is targeted.
     * @return true if a tile was removed, false if defended or out of bounds.
     */
    @Override
    public boolean bigMeteoriteAttack(Orientation orientation, int dicePosition) {
        int r, c;

        if (orientation == Orientation.TOP) {
            return super.bigMeteoriteAttack(orientation, dicePosition);
        } else if (orientation == Orientation.LEFT) {
            r = dicePosition - tiles.length;
            if (!indexOutOfBound(r, 0)) {
                boolean defended = false;
                for (int i = -1; i <= 1 && !defended; i++) {
                    defended = bigMeteoriteLeftAttackDCCheck(r + i);
                }
                for (int i = -1; i <= 1 && !defended; i++) {
                    defended = bigMeteoriteLeftAttackCCheck(r + i);
                }
                if (!defended) {
                    return super.removeFirstFound(orientation, dicePosition);
                }
            }
        } else if (orientation == Orientation.RIGHT) {
            r = dicePosition - tiles.length;
            if (!indexOutOfBound(r, tiles[0].length - 1)) {
                boolean defended = false;
                for (int i = -1; i <= 1 && !defended; i++) {
                    defended = bigMeteoriteRightAttackDCCheck(r + i);
                }
                for (int i = -1; i <= 1 && !defended; i++) {
                    defended = bigMeteoriteRightAttackCCheck(r + i);
                }
                if (!defended) {
                    return super.removeFirstFound(orientation, dicePosition);
                }
            }
        } else {
            return removeFirstFound(orientation, dicePosition);
        }

        return false;
    }

    //TODO CANCEL!!
    /**
     * Displays the current layout of the ship in a grid format.
     * Each tile's junctions and symbol are shown with color codes.
     */
    @Override
    public void displayShip() {
        int numRows = tiles.length;
        int numCols = tiles[0].length;
        String reset = "\u001B[0m";
        StringBuilder sb = new StringBuilder();

        sb.append("\n\n-----------------------------------------------------------------------\n");
        for (int row = 0; row < numRows; row++) {
            for (int subRow = 0; subRow < 3; subRow++) {
                for (int col = 0; col < numCols; col++) {
                    Tile tile = tiles[row][col];
                    Position pos = new Position(row, col);
                    if (col == 0) sb.append("|");

                    if (tile != null) {
                        String center = tile.getTileSymbol();
                        String color = tile.getTileColor();
                        int top = tile.getTopSide().getJunctionConnectors();
                        int right = tile.getRightSide().getJunctionConnectors();
                        int bottom = tile.getBottomSide().getJunctionConnectors();
                        int left = tile.getLeftSide().getJunctionConnectors();

                        switch (subRow) {
                            case 0 -> sb.append("    ").append(color).append(top).append(reset).append("    ").append("|");
                            case 1 -> {
                                if (col % 2 != 0)
                                    sb.append(color).append(left).append("  ").append(center).append("   ").append(right).append(reset).append("|");
                                else
                                    sb.append(color).append(left).append("  ").append(center).append("  ").append(right).append(reset).append("|");
                            }
                            case 2 -> sb.append("    ").append(color).append(bottom).append(reset).append("    ").append("|");
                        }
                    } else {
                        switch (subRow) {
                            case 0, 2 -> sb.append("   ").append("   ").append("   ").append("|");
                            case 1 -> {
                                if (notAvailablePositions.contains(pos)) {
                                    sb.append("   ");
                                    sb.append(col % 2 != 0 ? "❌" : " ❌");
                                    sb.append("   ").append("|");
                                } else {
                                    sb.append("   ").append("   ").append("   ").append("|");
                                }
                            }
                        }
                    }
                }
                sb.append("\n");
            }
            sb.append("-----------------------------------------------------------------------\n");
        }
        sb.append("\n\n");
        System.out.print(sb.toString());
    }
}
