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

class DoubleEngineTest {

    DoubleEngine doubleEngine;
    Ship ship;
    Position pos;
    Position pos2;

    @BeforeEach
    void setUp() throws InvalidArgumentException, CapacityException, InvalidArgumentException, InvalidArgumentException {
        doubleEngine = new DoubleEngine(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        ship = new TestSecondLevelShip(Color.RED);
        pos = new Position(4, 4);
        pos2 = new Position(4, 5);
        doubleEngine.addToShip(pos2, ship);
    }

    @Test
    void addToShip() throws InvalidArgumentException, InvalidArgumentException {
        //checks the correct addition to the isomorphism
        DoubleEngine de = new DoubleEngine(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        de.addToShip(pos, ship);
        assertEquals(pos, ship.getDoubleEngines().defaultGet(de));
    }

    @Test
    void removeFromShip() throws ResourceNotFoundException {
        //checks the correct remotion from the isomorphism
        doubleEngine.removeFromShip(ship);
        assertFalse(ship.getDoubleEngines().defaultContainsKey(doubleEngine));
    }

    @Test
    void use() {
        //checks the correct activation of the DE
        assertFalse(doubleEngine.getStatus());
        doubleEngine.use();
        assertTrue(doubleEngine.getStatus());
    }

    @Test
    void reset() {
        //checks the correct reset of the DE
        doubleEngine.use();
        assertTrue(doubleEngine.getStatus());
        doubleEngine.reset();
        assertFalse(doubleEngine.getStatus());
    }

    @Test
    void getStatus() {
        //getter
        assertFalse(doubleEngine.getStatus());
        doubleEngine.use();
        assertTrue(doubleEngine.getStatus());
    }

    @Test
    void getSymbol(){
        //getter
        assertEquals("\uD83D\uDD27", doubleEngine.getTileSymbol());
    }
}