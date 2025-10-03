package org.example.gc03.Model.Tiles;

import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.TestTutorialShip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RestrictedCargoHoldTest {

    RestrictedCargoHold restrictedCargoHold;
    Box box;
    Box box2;

    @BeforeEach
    void setUp() {
        restrictedCargoHold = new RestrictedCargoHold(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 3, 0);
        box = new Box(BoxType.RED);
        box2 = new Box(BoxType.GREEN);
    }

    @Test
    void addBox() throws CapacityException, InvalidArgumentException {
        //checks the right addition of a box, ensuring a red one cannot be added
        try{restrictedCargoHold.addBox(box);}catch(InvalidArgumentException e){
            System.out.println(e);
        }
        restrictedCargoHold.addBox(box2);
        assertEquals(box2, restrictedCargoHold.getBoxes()[0]);
    }

    @Test
    void addToShip() throws InvalidArgumentException, InvalidArgumentException {
        //checks the right addition to the isomorphism
        Ship ship = new TestTutorialShip(Color.RED);
        restrictedCargoHold.addToShip(new Position(1,1), ship);
        assertTrue(ship.getRestrictedCargoHolds().inverseContainsKey(new Position(1,1)));
        assertFalse(ship.getCargoHolds().inverseContainsKey(new Position(1,1)));
    }

    @Test
    void removeFromShip() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        //checks the correct remotion from the isomorphism
        Ship ship = new TestTutorialShip(Color.RED);
        restrictedCargoHold.addToShip(new Position(1,1), ship);
        restrictedCargoHold.removeFromShip(ship);
        assertFalse(ship.getRestrictedCargoHolds().inverseContainsKey(new Position(1,1)));
    }

    @Test
    void getColour() {
        //getter
        assertEquals("\u001B[38;5;117m", restrictedCargoHold.getTileColor());
    }
}