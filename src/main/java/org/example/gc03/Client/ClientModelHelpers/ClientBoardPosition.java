package org.example.gc03.Client.ClientModelHelpers;

/**
 * Represents a position on the game board with coordinates and rotation.
 * This class stores the spatial information for objects placed on the board,
 * including their x and y coordinates and their rotational orientation.
 */
public class ClientBoardPosition {
    /** The x-coordinate position on the board */
    private double x;

    /** The y-coordinate position on the board */
    private double y;

    /** The rotation angle in degrees */
    private int rotation;

    /**
     * Constructs a new ClientBoardPosition with the specified coordinates and rotation.
     *
     * @param x the x-coordinate position on the board
     * @param y the y-coordinate position on the board
     * @param rotation the rotation angle in degrees
     */
    public ClientBoardPosition(double x, double y, int rotation) {
        this.x = x;
        this.y = y;
        this.rotation = rotation;
    }

    /**
     * Gets the x-coordinate position.
     *
     * @return the x-coordinate
     */
    public double getX(){return x;}

    /**
     * Gets the y-coordinate position.
     *
     * @return the y-coordinate
     */
    public double getY(){return y;}

    /**
     * Gets the rotation angle.
     *
     * @return the rotation angle in degrees
     */
    public int getRotation(){return rotation;}

}