package org.example.gc03.Model.Tiles;

import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.TestSecondLevelShip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoubleCannonTest {
    DoubleCannon doubleCannon;
    Ship ship;
    Position pos;
    Position pos2;

    @BeforeEach
    void setUp() throws InvalidArgumentException, CapacityException, InvalidArgumentException, InvalidArgumentException {
        doubleCannon = new DoubleCannon(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        ship = new TestSecondLevelShip(Color.RED);
        pos = new Position(4, 4);
        pos2 = new Position(4, 5);
        doubleCannon.addToShip(pos2, ship);
    }

    @Test
    void addToShip() throws InvalidArgumentException, InvalidArgumentException {
        //checks the right addition to the isomorphism
        DoubleCannon dc = new DoubleCannon(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        dc.addToShip(pos, ship);
        assertEquals(pos, ship.getDoubleCannons().defaultGet(dc));
    }

    @Test
    void removeFromShip() throws ResourceNotFoundException {
        //checks the right remotion from the isomorphism
        doubleCannon.removeFromShip(ship);
        assertFalse(ship.getDoubleCannons().defaultContainsKey(doubleCannon));
    }

    @Test
    void use() {
        //checks the correct activation of the DC
        assertFalse(doubleCannon.getStatus());
        doubleCannon.use();
        assertTrue(doubleCannon.getStatus());
    }

    @Test
    void reset() {
        //checks the correct reset of the DC
        doubleCannon.use();
        assertTrue(doubleCannon.getStatus());
        doubleCannon.reset();
        assertFalse(doubleCannon.getStatus());
    }

    @Test
    void getStatus() {
        //getter
        assertFalse(doubleCannon.getStatus());
        doubleCannon.use();
        assertTrue(doubleCannon.getStatus());
    }

    @Test
    void getSymbol() {
        //getter
        assertEquals("\uD83D\uDCA5", doubleCannon.getTileSymbol());
    }
}