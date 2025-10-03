package org.example.gc03.Model.Tiles;

import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.TestSecondLevelShip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CargoHoldTest {

    CargoHold cargo;
    Ship ship;
    Position pos;
    Position pos2;
    Box box;
    Box box2;

    @BeforeEach
    void setUp() throws InvalidArgumentException, CapacityException, InvalidArgumentException, InvalidArgumentException {
        cargo = new CargoHold(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 3, 0);
        ship = new TestSecondLevelShip(Color.RED);
        pos = new Position(4, 4);
        pos2 = new Position(4, 5);
        cargo.addToShip(pos2, ship);
        box = new Box(BoxType.GREEN);
        box2 = new Box(BoxType.RED);
        cargo.addBox(box);

    }

    @Test
    void addToShip() throws InvalidArgumentException, InvalidArgumentException {
        //checks the correct addition to the isomorphism
        CargoHold c = new CargoHold(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 3, 0);
        c.addToShip(pos, ship);
        assertEquals(pos, ship.getCargoHolds().defaultGet(c));
    }

    @Test
    void removeFromShip() throws ResourceNotFoundException {
        //checks the correct remotion from the isomorphism
        cargo.removeFromShip(ship);
        assertFalse(ship.getCargoHolds().defaultContainsKey(cargo));
    }

    @Test
    void getBoxes() {
        //getter, checks each index contains the right box
        Box[] boxes = new Box[3];
        boxes[0] = box;
        assertEquals(boxes[0], cargo.getBoxes()[0]);
        assertNull(boxes[1]);
        assertNull(boxes[2]);
    }

    @Test
    void isFull() throws CapacityException, InvalidArgumentException {
        //checks the overflow is correctly handled
        assertFalse(cargo.isFull());
        cargo.addBox(box);
        cargo.addBox(box);
        assertTrue(cargo.isFull());

        try{
            cargo.addBox(box);
        }catch(CapacityException e){
            System.out.println("caught full cargo correctly");
        }
    }

    @Test
    void addBox() throws CapacityException, InvalidArgumentException {
        //tests the right box addition
        cargo.addBox(box);
        assertEquals(box, cargo.getBoxes()[1]);
    }

    @Test
    void removeBox() throws InvalidArgumentException {
        //tests chee right box remotion and the invalid index handling
        cargo.removeBox(0);
        assertNull(cargo.getBoxes()[0]);

        try{
            cargo.removeBox(-1);
        }catch(InvalidArgumentException e){
            System.out.println("caught invalid index correctly");
        }
    }

    @Test
    void getSymbolColourName(){
        //getter
        assertEquals("     CARGOHOLD     ", cargo.getTileName());
        assertEquals("\u001B[38;5;218m", cargo.getTileColor());
        assertEquals("\uD83D\uDCE6", cargo.getTileSymbol());
    }
}