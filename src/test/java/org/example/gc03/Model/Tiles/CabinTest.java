package org.example.gc03.Model.Tiles;

import org.example.gc03.*;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class CabinTest {
    LifeSupportSystem lf;
    Cabin cabin;
    Ship ship, tut;
    Position pos;
    Position pos2;

    @BeforeEach
    void setUp() throws InvalidArgumentException, CapacityException, InvalidArgumentException, InvalidArgumentException {
        cabin = new Cabin(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        ship = new TestSecondLevelShip(Color.RED);
        pos = new Position(4, 4);
        pos2 = new Position(4, 5);
        cabin.addToShip(pos2, ship);
        tut = new TestTutorialShip(org.example.gc03.Model.Color.RED);
    }

    @Test
    void addToShip() throws InvalidArgumentException, InvalidArgumentException {
        //tests the addition to the isomorphism
        Cabin c = new Cabin(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        c.addToShip(pos, ship);
        assertEquals(pos, ship.getCabins().defaultGet(c));
    }

    @Test
    void removeFromShip() throws ResourceNotFoundException, NoSuchFieldException, IllegalAccessException, InvalidArgumentException, InvalidArgumentException {
        //tests the remotion from the isomorphism
        cabin.removeFromShip(ship);
        assertFalse(ship.getCabins().defaultContainsKey(cabin));
        Field field, field1;
        field = Cabin.class.getDeclaredField("yellowAlien");
        field.setAccessible(true);
        field1 = Cabin.class.getDeclaredField("purpleAlien");
        field1.setAccessible(true);
        field.set(cabin, true);
        field1.set(cabin, true);
        cabin.addToShip(pos2, ship);
        cabin.removeFromShip(ship);
        assertFalse(ship.getCabins().defaultContainsKey(cabin));
    }

    @Test
    void getCrew() {
        //getter
        cabin.setHumanCrew(ship);
        assertEquals(2, cabin.getCrew());
        assertEquals(2, cabin.getHumanCrew());
    }

    @Test
    void setHumanCrew() throws IllegalAccessException, NoSuchFieldException {
        //setter
        cabin.setHumanCrew(ship);
        assertEquals(2, cabin.getCrew());
        Field field;
        field = Cabin.class.getDeclaredField("yellowAlien");
        field.setAccessible(true);
        field.set(cabin, true);
        cabin.setHumanCrew(ship);
        assertEquals(2, cabin.getCrew());
        field = Cabin.class.getDeclaredField("purpleAlien");
        field.setAccessible(true);
        field.set(cabin, true);
        cabin.setHumanCrew(ship);
        assertEquals(2, cabin.getCrew());
    }

    @Test
    void setYellowAlien() throws InvalidArgumentException, InvalidArgumentException, InvalidArgumentException {
        //setter, checks the correct value of the alien
        lf = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.YELLOW, 0);
        lf.addToShip(new Position(4, 4), ship);
        lf = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.PURPLE, 0);
        lf.addToShip(new Position(3, 5), ship);
        cabin.setYellowAlien(ship);
        cabin.getAlien();
        assertEquals(1, cabin.getCrew());

        try {
            cabin.addToShip(new Position(1, 1), tut);
            cabin.setYellowAlien(tut);
        }catch (InvalidArgumentException e){
            System.out.println("caught expected exception");
        }
        cabin.setPurpleAlien(ship);
        cabin.setYellowAlien(ship);
    }
    @Test
    void setPurpleAlien() throws InvalidArgumentException, InvalidArgumentException, InvalidArgumentException {
        //setter, checks the correct value of the alien
        lf = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.PURPLE, 0);
        lf.addToShip(new Position(4,4), ship);
        cabin.setPurpleAlien(ship);
        assertEquals(1, cabin.getCrew());

        try {
            cabin.addToShip(new Position(1, 1), tut);
            cabin.setYellowAlien(tut);
        }catch (InvalidArgumentException e){
            System.out.println("caught expected exception");
        }
    }

    @Test
    void loseCrew() throws InvalidArgumentException, InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        //different combinations of crew loss, with checks for aliens and humans
        cabin.setHumanCrew(ship);
        assertEquals(1, cabin.loseCrew(ship));
        assertEquals(1, cabin.getCrew());
        assertEquals(1, cabin.loseCrew(ship));
        assertEquals(0, cabin.getCrew());
        assertEquals(0, cabin.loseCrew(ship));
        assertEquals(0, cabin.getCrew());

        lf = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.YELLOW, 0);
        lf.addToShip(new Position(4,4), ship);
        cabin.setYellowAlien(ship);
        assertEquals(1, cabin.loseCrew(ship));
        assertEquals(0, cabin.getCrew());
        assertEquals(0, cabin.loseCrew(ship));
        assertEquals(0, cabin.getCrew());

        lf.removeFromShip(ship);
        lf = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.PURPLE, 0);
        lf.addToShip(new Position(4,4), ship);
        cabin.setPurpleAlien(ship);
        assertEquals(1, cabin.loseCrew(ship));
        assertEquals(0, cabin.getCrew());
        assertEquals(0, cabin.loseCrew(ship));
        assertEquals(0, cabin.getCrew());
    }

    @Test
    void getSetColor(){
        //Setter
        cabin.setColor(org.example.gc03.Model.Color.RED);
        assertEquals("\u001B[38;5;196m", cabin.getTileColor());
        assertEquals("\uD83D\uDD34", cabin.getTileSymbol());
        cabin.setColor(org.example.gc03.Model.Color.YELLOW);
        assertEquals("\u001B[38;5;226m", cabin.getTileColor());
        assertEquals("\uD83D\uDFE1", cabin.getTileSymbol());
        cabin.setColor(org.example.gc03.Model.Color.GREEN);
        assertEquals("\u001B[38;5;28m", cabin.getTileColor());
        assertEquals("\uD83D\uDFE2", cabin.getTileSymbol());
        cabin.setColor(org.example.gc03.Model.Color.BLUE);
        assertEquals("\u001B[38;5;27m", cabin.getTileColor());
        assertEquals("\uD83D\uDD35", cabin.getTileSymbol());
        cabin.setColor(null);
        assertEquals("\u001B[38;5;250m", cabin.getTileColor());
        assertEquals("\uD83C\uDFE0", cabin.getTileSymbol());
        assertEquals("       CABIN       ", cabin.getTileName());
    }
}