package org.example.gc03.Model.Tiles;

import org.example.gc03.*;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CannonTest {
    Cannon cannon;
    Ship ship;
    Position pos;
    Position pos2;

    @BeforeEach
    void setUp() throws InvalidArgumentException, CapacityException, InvalidArgumentException, InvalidArgumentException {
        cannon = new Cannon(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        ship = new TestSecondLevelShip(Color.RED);
        pos = new Position(4, 4);
        pos2 = new Position(4, 5);
        cannon.addToShip(pos2, ship);
    }

    @Test
    void addToShip() throws InvalidArgumentException, InvalidArgumentException {
        //checks the correct addition to the isomorphism
        Cannon c = new Cannon(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        c.addToShip(pos, ship);
        assertEquals(pos, ship.getCannons().defaultGet(c));
    }

    @Test
    void removeFromShip() throws ResourceNotFoundException {
        //checks the correct remotion from the isomorphism
        cannon.removeFromShip(ship);
        assertFalse(ship.getCannons().defaultContainsKey(cannon));
    }

    @Test
    void doesDestroyMeteor(){
        //checks that the cannon detect the incoming meteorite
        cannon = new Cannon(Junction.CANNON, Junction.SINGLE, Junction.DOUBLE, Junction.SMOOTH, 0);
        assertTrue(cannon.doesDestroyMeteor(Orientation.TOP));
        assertFalse(cannon.doesDestroyMeteor(Orientation.BOTTOM));
        assertFalse(cannon.doesDestroyMeteor(Orientation.LEFT));
        assertFalse(cannon.doesDestroyMeteor(Orientation.RIGHT));
    }

    @Test
    void getTileColourSymbolName(){
        //getter
        assertEquals("\uD83D\uDD2B", cannon.getTileSymbol());
        assertEquals("      CANNON       ", cannon.getTileName());
        assertEquals("\u001B[38;5;201m", cannon.getTileColor());
    }
}