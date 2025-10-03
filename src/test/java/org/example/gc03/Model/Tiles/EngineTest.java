package org.example.gc03.Model.Tiles;

import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.TestSecondLevelShip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EngineTest {
    Engine engine;
    Ship ship;
    Position pos;
    Position pos2;

    @BeforeEach
    void setUp() throws InvalidArgumentException, CapacityException, InvalidArgumentException, InvalidArgumentException {
        engine = new Engine(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        ship = new TestSecondLevelShip(Color.RED);
        pos = new Position(4, 4);
        pos2 = new Position(4, 5);
        engine.addToShip(pos2, ship);
    }

    @Test
    void addToShip() throws InvalidArgumentException, InvalidArgumentException {
        //checks the correct addition to the isomorphism
        Engine e = new Engine(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        e.addToShip(pos, ship);
        assertEquals(pos, ship.getEngines().defaultGet(e));
    }

    @Test
    void removeFromShip() throws ResourceNotFoundException {
        //checks the correct remotion from the isomorphism
        engine.removeFromShip(ship);
        assertFalse(ship.getEngines().defaultContainsKey(engine));
    }

    @Test
    void getColorSymbolName(){
        //getter
        assertEquals("🚀", engine.getTileSymbol());
        assertEquals("\u001B[38;5;94m", engine.getTileColor());
        assertEquals("      ENGINE       ", engine.getTileName());
    }
}