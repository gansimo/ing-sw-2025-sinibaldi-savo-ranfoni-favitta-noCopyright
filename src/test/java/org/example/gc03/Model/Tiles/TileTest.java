package org.example.gc03.Model.Tiles;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.SecondLevelShip;
import org.example.gc03.Model.Ships.Ship;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TileTest {

    Tile cargo;
    Tile tile;
    Ship ship;
    Position pos;
    Position pos2;

    @BeforeEach
    void setUp() throws InvalidArgumentException, InvalidArgumentException {
        cargo = new CargoHold(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 2, 0);
        tile = new StructuralModule(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        ship = new SecondLevelShip(Color.RED);
        pos = new Position(2, 2);
        pos2 = new Position(3, 3);
        tile.addToShip(pos2, ship);

    }

    @Test
    void addToShip() throws InvalidArgumentException, InvalidArgumentException {
        //example of an isomorphism addition
        cargo.addToShip(pos, ship);
        assertEquals(pos, ship.getCargoHolds().defaultGet((CargoHold) cargo));
    }

    @Test
    void removeFromShip() throws ResourceNotFoundException {
        //example of remotion from an isomorphism
        tile.removeFromShip(ship);
        assertNull(ship.getCargoHolds().defaultGet((CargoHold) cargo));
    }

    @Test
    void getTopSide() {
        //getter
        assertEquals(Junction.SINGLE, cargo.getTopSide());
    }

    @Test
    void getRightSide() {
        //getter
        assertEquals(Junction.DOUBLE,cargo.getRightSide());
    }

    @Test
    void getBottomSide() {
        //getter
        assertEquals(Junction.UNIVERSAL,cargo.getBottomSide());
    }

    @Test
    void getLeftSide() {
        //getter
        assertEquals(Junction.SMOOTH,cargo.getLeftSide());
    }

    @Test
    void rotateLeft() {
        //checks the correct rotation of -90 degrees
        cargo.rotateLeft();
        assertEquals(Junction.DOUBLE, cargo.getTopSide());
        assertEquals(Junction.UNIVERSAL, cargo.getRightSide());
        assertEquals(Junction.SMOOTH, cargo.getBottomSide());
        assertEquals(Junction.SINGLE, cargo.getLeftSide());
    }

    @Test
    void rotateRight() {
        //checks the correct rotation of 90 degrees
        cargo.rotateRight();
        assertEquals(Junction.SMOOTH, cargo.getTopSide());
        assertEquals(Junction.SINGLE, cargo.getRightSide());
        assertEquals(Junction.DOUBLE, cargo.getBottomSide());
        assertEquals(Junction.UNIVERSAL, cargo.getLeftSide());
    }

    @Test
    void getters() {
        cargo.setColor(null);
        cargo.getExtraContent();
        cargo.getImgPath();
        Tile tile = new StructuralModule(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        tile.getCargoHoldPoints();
    }
}