package org.example.gc03.Model.Tiles;

import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Model.Color;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Tiles.BatteryComponent;
import org.example.gc03.utils.Position;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.TestSecondLevelShip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BatteryComponentTest {
    BatteryComponent batteryComponent;
    Ship ship;
    Position pos;
    Position pos2;

    @BeforeEach
    void setUp() throws InvalidArgumentException, CapacityException, InvalidArgumentException, InvalidArgumentException {
        batteryComponent = new BatteryComponent(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 2, 0);
        ship = new TestSecondLevelShip(Color.RED);
        pos = new Position(4, 4);
        pos2 = new Position(4, 5);
        batteryComponent.addToShip(pos2, ship);
    }

    @Test
    void addToShip() throws InvalidArgumentException, InvalidArgumentException {
        //tests the battery is actually added to the ship and isomorphism
        BatteryComponent bc = new BatteryComponent(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 2, 0);
        bc.addToShip(pos, ship);
        assertEquals(pos, ship.getBatteryComponents().defaultGet(bc));
    }

    @Test
    void removeFromShip() throws ResourceNotFoundException {
        //tests the correct remotion from the isomorphism
        batteryComponent.removeFromShip(ship);
        assertFalse(ship.getBatteryComponents().defaultContainsKey(batteryComponent));
    }

    @Test
    void getRemainingBatteries() {
        //getter
        assertEquals(2, batteryComponent.getRemainingBatteries());
    }

    @Test
    void consumeBattery() {
        //tests the remotion of a single battery and the underflow
        try{batteryComponent.consumeBattery();}catch (IllegalStateException e){
            System.out.println(e);
        }
        assertEquals(1, batteryComponent.getRemainingBatteries());

        try{batteryComponent.consumeBattery();}catch (IllegalStateException e){
            System.out.println(e);
        }
        assertEquals(0, batteryComponent.getRemainingBatteries());

        try{batteryComponent.consumeBattery();}catch (IllegalStateException e){
            System.out.println(e + " (3rd try)");
        }
    }

    @Test
    void getTileSymbol(){
        //getter
        assertEquals("\uD83D\uDD0B ", batteryComponent.getTileSymbol());
    }

    @Test
    void getTileColor(){
        //getter
        assertEquals("\u001B[38;5;28m", batteryComponent.getTileColor());
        assertEquals("      BATTERY      ", batteryComponent.getTileName());
    }
}