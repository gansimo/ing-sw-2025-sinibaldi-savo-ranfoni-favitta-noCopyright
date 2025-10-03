package org.example.gc03.Model.Tiles;

import org.example.gc03.*;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShieldGeneratorTest {
    ShieldGenerator shield;
    Ship ship;
    Position pos;
    Position pos2;

    @BeforeEach
    void setUp() throws InvalidArgumentException, InvalidArgumentException {
        shield = new ShieldGenerator(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        ship = new TestSecondLevelShip(Color.RED);
        pos = new Position(4, 4);
        pos2 = new Position(3, 3);
        shield.addToShip(pos2, ship);
    }

    @Test
    void addToShip() throws InvalidArgumentException, InvalidArgumentException {
        //checks the correct addition to the isomorphism
        ShieldGenerator s = new ShieldGenerator(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        s.addToShip(pos, ship);
        assertEquals(pos, ship.getShieldGenerators().defaultGet(s));
    }

    @Test
    void removeFromShip() throws ResourceNotFoundException {
        //checks the right remotion from the isomorphism
        shield.removeFromShip(ship);
        assertFalse(ship.getShieldGenerators().defaultContainsKey(shield));
    }

    @Test
    void use() {
        //checks the correct activation
        shield.use();
        assertTrue(shield.getStatus());
    }

    @Test
    void reset() {
        //checks the correct reset
        shield.use();
        shield.reset();
        assertFalse(shield.getStatus());
    }

    @Test
    void getStatus() {
        //getter of the current active/inactive status
        assertFalse(shield.getStatus());
        shield.use();
        assertTrue(shield.getStatus());
        shield.reset();
        assertFalse(shield.getStatus());
    }

    @Test
    void doesShieldCover(){
        //checks if the shield successfully detects whether it can cover the ship from meteorites
        assertTrue(shield.doesShieldCover(Orientation.TOP));
        assertTrue(shield.doesShieldCover(Orientation.RIGHT));
        assertFalse(shield.doesShieldCover(Orientation.LEFT));
        assertFalse(shield.doesShieldCover(Orientation.BOTTOM));
        shield.rotateRight();
        assertTrue(shield.doesShieldCover(Orientation.RIGHT));
        assertTrue(shield.doesShieldCover(Orientation.BOTTOM));
        assertFalse(shield.doesShieldCover(Orientation.LEFT));
        assertFalse(shield.doesShieldCover(Orientation.TOP));
        shield.rotateRight();
        assertTrue(shield.doesShieldCover(Orientation.BOTTOM));
        assertTrue(shield.doesShieldCover(Orientation.LEFT));
        assertFalse(shield.doesShieldCover(Orientation.TOP));
        assertFalse(shield.doesShieldCover(Orientation.RIGHT));
        shield.rotateRight();
        assertTrue(shield.doesShieldCover(Orientation.LEFT));
        assertTrue(shield.doesShieldCover(Orientation.TOP));
        assertFalse(shield.doesShieldCover(Orientation.RIGHT));
        assertFalse(shield.doesShieldCover(Orientation.BOTTOM));
    }

    @Test
    void getTileColourNameSymbol() {
        //getter
        assertEquals("\uD83D\uDEE1", shield.getTileSymbol());
        assertEquals("\u001B[38;5;46m", shield.getTileColor());
        assertEquals("      SHIELD       ", shield.getTileName());
    }
}