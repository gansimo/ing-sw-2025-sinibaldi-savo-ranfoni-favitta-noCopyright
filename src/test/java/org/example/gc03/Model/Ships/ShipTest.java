package org.example.gc03.Model.Ships;

import org.example.gc03.*;
import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.Tiles.*;
import org.example.gc03.utils.Pair;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
class ShipTest {

    LifeSupportSystem lf;
    Ship ship;
    List<Tile> tiles;
    Tile tile;
    boolean flag;
    Field field;
    List<Position> radix;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException, InvalidArgumentException, InvalidArgumentException {
        ship = new TestTutorialShip(Color.RED);
        tiles = TileBuilder.build("/org/example/gc03/tiles.json");
        field = Ship.class.getDeclaredField("subShipRadix");
        field.setAccessible(true);
        radix = (List<Position>) field.get(ship);
    }

    @Test
    void getNumOfDestroyedTiles() {
        //getter
        ship.getDestroyedTiles();

    }

    @Test
    void getBenchedTiles() {
        //getter
        ship.getBenchedTiles();
        ship.isNotAvailablePos(new Position(0, 0));
        try {
            ship.getPosition(new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 1, 1));
        }catch (ResourceNotFoundException e){
            //
        }
        //getter
    }

    @Test
    void removeFromBench() {
        // Ensures that removing from an empty bench doesn't throw errors.
        assertEquals(0, ship.getBenchedTiles().size());
        ship.removeFromBench(0);
        assertEquals(0, ship.getBenchedTiles().size());
    }


    @Test
    void addToDestroyed() {
        // Verifies that a tile is correctly added to the destroyed list.
        ship.addToDestroyed(tiles.get(0));
        assertEquals(1, ship.getDestroyedTiles().size());
    }

    @Test
    void addTile() throws InvalidArgumentException {
        // Tests valid tile placement and checks that invalid positions are handled properly.
        ship = new TutorialShip(Color.RED);
        ship.addTile(tiles.get(2), new Position(2,1));
        assertEquals(tiles.get(2), ship.getTiles()[2][1]);

        try{
            ship.addTile(tiles.get(2), new Position(3,1000));
        }catch(InvalidArgumentException e){
            System.out.println("invalid position, caught correctly");
        }

        try{
            ship.addTile(tiles.get(2), new Position(3,3));
        }catch(InvalidArgumentException e){
            System.out.println("detached tile, caught correctly");
        }
    }

    @Test
    void addEngine() throws InvalidArgumentException, InvalidArgumentException {
        // Ensures that an engine is added and correctly tracked by position.
        tile = new Engine(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, 0);
        tile.addToShip(new Position(3,1), ship);

        ship.getEngines().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertTrue(flag);

        assertTrue(ship.getEngines().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void addCannon() throws InvalidArgumentException, InvalidArgumentException {
        // Checks that a cannon is added to the ship and mapped to the correct position.
        tile = new Cannon(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.CANNON, 0);
        tile.addToShip(new Position(3,1), ship);

        ship.getCannons().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertTrue(flag);

        assertTrue(ship.getCannons().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void addCabin() throws InvalidArgumentException, InvalidArgumentException {
        // Verifies that a cabin is added and position is correctly stored.
        tile = new Cabin(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,1), ship);

        ship.getCabins().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertTrue(flag);

        assertTrue(ship.getCabins().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void addShieldGenerator() throws InvalidArgumentException, InvalidArgumentException {
        // Ensures proper addition of a shield generator to the ship.
        tile = new ShieldGenerator(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,1), ship);

        ship.getShieldGenerators().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertTrue(flag);

        assertTrue(ship.getShieldGenerators().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void addBatteryComponent() throws InvalidArgumentException, InvalidArgumentException {
        // Tests correct insertion of a battery component with position tracking.
        tile = new BatteryComponent(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 3, 0);
        tile.addToShip(new Position(3,1), ship);

        ship.getBatteryComponents().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertTrue(flag);

        assertTrue(ship.getBatteryComponents().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void addCargoHold() throws InvalidArgumentException, InvalidArgumentException {
        // Checks that a cargo hold is added and associated with the correct position.
        tile = new CargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 2,0);
        tile.addToShip(new Position(3,1), ship);

        ship.getCargoHolds().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertTrue(flag);

        assertTrue(ship.getCargoHolds().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void addDoubleCannon() throws InvalidArgumentException, InvalidArgumentException {
        // Ensures a double cannon is correctly added and tracked by position.
        tile = new DoubleCannon(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.CANNON, 0);
        tile.addToShip(new Position(3,1), ship);

        ship.getDoubleCannons().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertTrue(flag);

        assertTrue(ship.getDoubleCannons().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void addDoubleEngine() throws InvalidArgumentException, InvalidArgumentException {
        // Verifies proper addition of a double engine and its position mapping.
        tile = new DoubleEngine(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.CANNON, 0);
        tile.addToShip(new Position(3,1), ship);

        ship.getDoubleEngines().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertTrue(flag);

        assertTrue(ship.getDoubleEngines().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void addLifeSupportSystem() throws InvalidArgumentException, InvalidArgumentException {
        // Verifies adding a life support system and mapping it to its position.
        tile = new LifeSupportSystem(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.CANNON, AlienType.PURPLE, 0);
        tile.addToShip(new Position(3,1), ship);

        ship.getLifeSupportSystems().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertTrue(flag);

        assertTrue(ship.getLifeSupportSystems().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void addRestrictedCargoHold() throws InvalidArgumentException, InvalidArgumentException {
        // Checks correct addition of a restricted cargo hold with proper position tracking.
        tile = new RestrictedCargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.CANNON, 1,0);
        tile.addToShip(new Position(3,1), ship);

        ship.getRestrictedCargoHolds().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertTrue(flag);

        assertTrue(ship.getRestrictedCargoHolds().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void addStructuralModule() throws InvalidArgumentException, InvalidArgumentException {
        // Tests adding a structural module and storing its position correctly.
        tile = new StructuralModule(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.CANNON, 0);
        tile.addToShip(new Position(3,1), ship);

        ship.getStructuralModules().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertTrue(flag);

        assertTrue(ship.getStructuralModules().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void removeTile() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        // Ensures a tile is removed by object and validates position is cleared.
        tiles.get(0).addToShip(new Position(3,1), ship);
        assertNotNull(ship.getTiles()[3][1]);
        ship.removeTile(tiles.get(0));
        assertNull(ship.getTiles()[3][1]);

        try{
            ship.removeTile(new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 2, 2));
        }catch (ResourceNotFoundException e){
            //
        }
    }

    @Test
    void testRemoveTile() throws InvalidArgumentException, InvalidArgumentException {
        // Verifies tile removal by position and checks that the grid is updated.
        tiles.get(0).addToShip(new Position(3,1), ship);
        assertNotNull(ship.getTiles()[3][1]);
        ship.removeTile(new Position(3,1));
        assertNull(ship.getTiles()[3][1]);
    }

    @Test
    void removeEngine() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        // Confirms proper removal of engine tile and clearing its mapping.
        tile = new Engine(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, 0);
        tile.addToShip(new Position(3,1), ship);
        tile.removeFromShip(ship);

        ship.getEngines().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertFalse(flag);

        assertFalse(ship.getEngines().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void removeCannon() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        // Verifies that a cannon is correctly removed from the ship and its map.
        tile = new Cannon(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, 0);
        tile.addToShip(new Position(3,1), ship);
        tile.removeFromShip(ship);

        ship.getCannons().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertFalse(flag);

        assertFalse(ship.getCannons().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void removeCabin() throws ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException {
        // Checks if cabin tile is properly removed from the ship and its references.
        tile = new Cabin(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, 0);
        tile.addToShip(new Position(3,1), ship);
        tile.removeFromShip(ship);

        ship.getCabins().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertFalse(flag);

        assertFalse(ship.getCabins().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void removeShieldGenerator() throws ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException {
        // Ensures that a shield generator is removed and unmapped from its position.
        tile = new ShieldGenerator(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, 0);
        tile.addToShip(new Position(3,1), ship);
        tile.removeFromShip(ship);

        ship.getShieldGenerators().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertFalse(flag);

        assertFalse(ship.getShieldGenerators().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void removeBatteryComponent() throws ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException {
        // Tests the removal of a battery component and its mapping from the ship.
        tile = new BatteryComponent(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, 3,0);
        tile.addToShip(new Position(3,1), ship);
        tile.removeFromShip(ship);

        ship.getBatteryComponents().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertFalse(flag);

        assertFalse(ship.getBatteryComponents().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void removeCargoHold() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        // Confirms a cargo hold tile is correctly removed and position cleared.
        tile = new CargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, 2,0);
        tile.addToShip(new Position(3,1), ship);
        tile.removeFromShip(ship);

        ship.getCargoHolds().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertFalse(flag);

        assertFalse(ship.getCargoHolds().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void removeDoubleCannon() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        // Ensures the double cannon is removed and no longer tracked in the ship.
        tile = new DoubleCannon(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, 0);
        tile.addToShip(new Position(3,1), ship);
        tile.removeFromShip(ship);

        ship.getDoubleCannons().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertFalse(flag);

        assertFalse(ship.getDoubleCannons().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void removeDoubleEngine() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        // Tests if a DoubleEngine tile is correctly removed from the ship and the mapping is cleared.
        tile = new DoubleEngine(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, 0);
        tile.addToShip(new Position(3,1), ship);
        tile.removeFromShip(ship);

        ship.getDoubleEngines().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertFalse(flag);

        assertFalse(ship.getDoubleEngines().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void removeLifeSupportSystem() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        // Tests if a LifeSupportSystem tile is correctly removed and is no longer in the ship's internal mappings.
        tile = new LifeSupportSystem(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, AlienType.PURPLE, 0);
        tile.addToShip(new Position(3,1), ship);
        tile.removeFromShip(ship);

        ship.getLifeSupportSystems().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertFalse(flag);

        assertFalse(ship.getLifeSupportSystems().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void removeRestrictedCargoHold() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        // Tests removal of a RestrictedCargoHold tile and ensures it is properly deregistered.
        tile = new RestrictedCargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, 2,0);
        tile.addToShip(new Position(3,1), ship);
        tile.removeFromShip(ship);

        ship.getRestrictedCargoHolds().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertFalse(flag);

        assertFalse(ship.getRestrictedCargoHolds().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void removeStructuralModule() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        // Ensures StructuralModule tiles can be removed cleanly from the ship and mappings.
        tile = new StructuralModule(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.ENGINE, 0);
        tile.addToShip(new Position(3,1), ship);
        tile.removeFromShip(ship);

        ship.getStructuralModules().forEach((e, position) -> {
            if (e.equals(tile)) {
                flag = true;
            }
        });
        assertFalse(flag);

        assertFalse(ship.getStructuralModules().inverseContainsKey(new Position(3,1)));
    }

    @Test
    void getEngines() {
        //getter, tested
    }

    @Test
    void getDoubleEngines() {
        //getter, tested
    }

    @Test
    void getCannons() {
        //getter, tested
    }

    @Test
    void getDoubleCannons() {
        //getter, tested
    }

    @Test
    void getCabins() {
        //getter, tested
    }

    @Test
    void getShieldGenerators() {
        //getter, tested
    }

    @Test
    void getBatteryComponents() {
        //getter, tested
    }

    @Test
    void getCargoHolds() {
        //getter, tested
    }

    @Test
    void isShipWellBuilt() throws InvalidArgumentException, InvalidArgumentException {
        // Tests for structural validity of the ship:
        // 1. Incompatible junction types (e.g., smooth vs single)
        // 2. Invalid cannon positioning
        // 3. Engines facing wrong side
        // 4. Disconnected "sub-ships" (components not connected to the main body)
        // 5. Final exposed connector count correctness
        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);
        ship.addTile(tile, new Position(1,2)); //added over main cabin
        ship.addTile(tile, new Position(0,2)); //added over the other module, incompatible junction double-single
        assertFalse(ship.isShipWellBuilt());
        //ship.displayShip();
        ship.removeTile(new Position(0,2));

        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.SMOOTH, Junction.SINGLE, 0);
        ship.addTile(tile, new Position(0,2));
        //ship.displayShip();
        assertFalse(ship.isShipWellBuilt());        //tested incompatible smooth-single
        ship.removeTile(new Position(0,2));

        tile = new Cannon(Junction.SINGLE, Junction.SINGLE, Junction.CANNON, Junction.SINGLE, 0);
        ship.addTile(tile, new Position(0,2));
        //ship.displayShip();
        assertFalse(ship.isShipWellBuilt());        //tested incompatible cannon-single
        ship.removeTile(new Position(0,2));

        tile = new Engine(Junction.SINGLE, Junction.ENGINE, Junction.UNIVERSAL, Junction.SINGLE, 0);
        tile.addToShip(new Position(0,2), ship);
        //ship.displayShip();
        assertFalse(ship.isShipWellBuilt());        //tested wrong-sided engine
        ship.removeTile(new Position(0,2));

        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.SMOOTH, Junction.SINGLE, 0);
        tile.addToShip(new Position(1,1), ship);
        tile = new Cannon(Junction.CANNON, Junction.SINGLE, Junction.SINGLE, Junction.SINGLE, 0);
        tile.addToShip(new Position(2,1), ship);
        //ship.displayShip();
        assertFalse(ship.isShipWellBuilt());        //tested cannon adjacent to another junction
        ship.removeTile(new Position(2,1));
        ship.displayShip();


        //      tests for disconnected subships          //

        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2, 4), ship);
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3, 4), ship);
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3, 3), ship);
        ship.displayShip();
        assertFalse(ship.isShipWellBuilt());
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3, 1), ship);
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(4, 0), ship);
        ship.displayShip();
        assertFalse(ship.isShipWellBuilt());
        assertEquals(61, ship.getTotalExposedConnectors());      //generated 4 sub-ships and checked the correct number of radix

    }

    @Test
    void indexOutOfBound() {
        //tested inside other methods
    }

    @Test
    void getTotalExposedConnectors() throws InvalidArgumentException, InvalidArgumentException {
        // Validates the count of exposed connectors after placing multiple tiles
        // Ensures connectors are calculated correctly even in disconnected structures
        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);
        ship.addTile(tile, new Position(1,2));
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2, 4), ship);
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3, 4), ship);
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3, 3), ship);
        ship.displayShip();
        assertFalse(ship.isShipWellBuilt());
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3, 1), ship);
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(4, 0), ship);
        ship.displayShip();
        assertFalse(ship.isShipWellBuilt());
        assertEquals(4, radix.size());
    }

    @Test
    void isRightLifeSupportSystemAround() throws InvalidArgumentException, InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        // Tests that a purple alien cabin detects nearby LifeSupportSystem in all four directions
        // Includes repositioning the life support system and reassigning aliens to simulate proper behavior
        ship = new TestSecondLevelShip(Color.RED);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,1), ship);
        tile = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.PURPLE, 0);
        tile.addToShip(new Position(3,0), ship);
        ship.getCabins().inverseGet(new Position(3,1)).setPurpleAlien(ship);
        assertTrue(ship.isRightLifeSupportSystemAround(ship.getCabins().inverseGet(new Position(3,1)), AlienType.PURPLE));

        tile.removeFromShip(ship);
        tile.addToShip(new Position(3,2), ship);
        ship.displayShip();
        ship.getCabins().inverseGet(new Position(3,1)).loseCrew(ship);
        ship.getCabins().inverseGet(new Position(3,1)).setPurpleAlien(ship);
        assertTrue(ship.isRightLifeSupportSystemAround(ship.getCabins().inverseGet(new Position(3,1)), AlienType.PURPLE));

        tile.removeFromShip(ship);
        tile.addToShip(new Position(2,1), ship);
        ship.getCabins().inverseGet(new Position(3,1)).loseCrew(ship);
        ship.getCabins().inverseGet(new Position(3,1)).setPurpleAlien(ship);
        assertTrue(ship.isRightLifeSupportSystemAround(ship.getCabins().inverseGet(new Position(3,1)), AlienType.PURPLE));

        tile.removeFromShip(ship);
        tile.addToShip(new Position(4,1), ship);
        ship.getCabins().inverseGet(new Position(3,1)).loseCrew(ship);
        ship.getCabins().inverseGet(new Position(3,1)).setPurpleAlien(ship);
        assertTrue(ship.isRightLifeSupportSystemAround(ship.getCabins().inverseGet(new Position(3,1)), AlienType.PURPLE));
    }

    @Test
    void isRightShieldActive() throws InvalidArgumentException, InvalidArgumentException {
        // Tests shield coverage based on direction and rotation:
        // 1. Default orientation and coverage
        // 2. Coverage after each rotation
        // 3. Resetting a shield
        // 4. Multiple shields affecting global ship coverage
        // Ensures correct mapping from orientation to shield coverage logic
        tile = new ShieldGenerator(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);
        tile.addToShip(new Position(1,2),ship);         //added shield that covers top-right by default
        ship.getShieldGenerators().inverseGet(new Position(1,2)).use();
        assertTrue(ship.isRightShieldActive(Orientation.TOP));
        assertTrue(ship.isRightShieldActive(Orientation.RIGHT));
        assertFalse(ship.isRightShieldActive(Orientation.BOTTOM));
        assertFalse(ship.isRightShieldActive(Orientation.LEFT));

        tile.rotateRight();                                 //shield rotated, now covers right-bottom
        assertTrue(ship.isRightShieldActive(Orientation.RIGHT));
        assertTrue(ship.isRightShieldActive(Orientation.BOTTOM));
        assertFalse(ship.isRightShieldActive(Orientation.LEFT));
        assertFalse(ship.isRightShieldActive(Orientation.TOP));

        tile.rotateRight();                                 //shield rotated, now covers bottom-left
        assertTrue(ship.isRightShieldActive(Orientation.BOTTOM));
        assertTrue(ship.isRightShieldActive(Orientation.LEFT));
        assertFalse(ship.isRightShieldActive(Orientation.TOP));
        assertFalse(ship.isRightShieldActive(Orientation.RIGHT));

        tile.rotateRight();                                 //shield rotated, now covers left-top
        assertTrue(ship.isRightShieldActive(Orientation.LEFT));
        assertTrue(ship.isRightShieldActive(Orientation.TOP));
        assertFalse(ship.isRightShieldActive(Orientation.RIGHT));
        assertFalse(ship.isRightShieldActive(Orientation.BOTTOM));

        ship.getShieldGenerators().inverseGet(new Position(1,2)).reset();//shield turned off, covers no side
        assertFalse(ship.isRightShieldActive(Orientation.LEFT));
        assertFalse(ship.isRightShieldActive(Orientation.TOP));
        assertFalse(ship.isRightShieldActive(Orientation.RIGHT));
        assertFalse(ship.isRightShieldActive(Orientation.BOTTOM));

        tile = new ShieldGenerator(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);
        tile.addToShip(new Position(1,1),ship);
        tile = new ShieldGenerator(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);
        tile.addToShip(new Position(3,2),ship);

        assertFalse(ship.isRightShieldActive(Orientation.TOP));     //added more shields, all off, so there's no cover
        assertFalse(ship.isRightShieldActive(Orientation.RIGHT));
        assertFalse(ship.isRightShieldActive(Orientation.BOTTOM));
        assertFalse(ship.isRightShieldActive(Orientation.LEFT));

        ship.getShieldGenerators().inverseGet(new Position(3,2)).use(); //activated the last shield added
        assertTrue(ship.isRightShieldActive(Orientation.TOP));                //check top-right covered by def
        assertTrue(ship.isRightShieldActive(Orientation.RIGHT));
        assertFalse(ship.isRightShieldActive(Orientation.BOTTOM));
        assertFalse(ship.isRightShieldActive(Orientation.LEFT));

        ship.getTiles()[1][2].rotateLeft();
        ship.getShieldGenerators().inverseGet(new Position(1,2)).use(); //rotated and activated to cover left-bottom, so every side is covered
        assertTrue(ship.isRightShieldActive(Orientation.TOP));                //check top-right covered by def
        assertTrue(ship.isRightShieldActive(Orientation.RIGHT));
        assertTrue(ship.isRightShieldActive(Orientation.BOTTOM));
        assertTrue(ship.isRightShieldActive(Orientation.LEFT));
    }

    @Test
    void isRightDoubleCannonActive() throws InvalidArgumentException, InvalidArgumentException {
        // Similar to shield test but for DoubleCannons:
        // 1. Activation and checking coverage in one direction
        // 2. Verifies logic holds across rotations
        // 3. Resets cannon and ensures no direction is active
        tile = new DoubleCannon(Junction.CANNON, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,2),ship);
        ship.getDoubleCannons().inverseGet(new Position(1,2)).use();
        assertTrue(ship.isRightDoubleCannonActive(Orientation.TOP,1,2));        //check top covered
        assertFalse(ship.isRightDoubleCannonActive(Orientation.RIGHT,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.BOTTOM,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.LEFT,1,2));

        tile.rotateRight();            //rotated, cannon oriented right
        assertTrue(ship.isRightDoubleCannonActive(Orientation.RIGHT,1,2));      //check right
        assertFalse(ship.isRightDoubleCannonActive(Orientation.BOTTOM,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.LEFT,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.TOP,1,2));

        tile.rotateRight();     //...
        assertTrue(ship.isRightDoubleCannonActive(Orientation.BOTTOM,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.LEFT,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.TOP,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.RIGHT,1,2));

        tile.rotateRight();     //...
        assertTrue(ship.isRightDoubleCannonActive(Orientation.LEFT,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.TOP,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.RIGHT,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.BOTTOM,1,2));


        ship.getDoubleCannons().inverseGet(new Position(1,2)).reset();      //turned offfff
        assertFalse(ship.isRightDoubleCannonActive(Orientation.TOP,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.RIGHT,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.BOTTOM,1,2));
        assertFalse(ship.isRightDoubleCannonActive(Orientation.LEFT,1,2));
    }

    @Test
    void removeFirstFound() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        // Tests the removeFirstFound method
        // 1. Removes tiles in specified directions (RIGHT, TOP, LEFT, BOTTOM)
        // 2. Verifies removal happens in correct order
        // 3. Verifies correct ship state after each removal
        // 4. Ends with full tile removal and checks connector count = 0
        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,2),ship);
        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,3),ship);
        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,2),ship);
        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,1),ship);

        ship.displayShip();

        Method met;
        met = Ship.class.getDeclaredMethod("removeFirstFound", Orientation.class, int.class);
        met.setAccessible(true);



        met.invoke(ship, Orientation.RIGHT, 6);
        assertNull(ship.getTiles()[1][3]);

        met.invoke(ship, Orientation.TOP, 7);
        assertNull(ship.getTiles()[1][2]);

        met.invoke(ship, Orientation.LEFT, 6);
        assertNull(ship.getTiles()[1][1]);

        met.invoke(ship, Orientation.LEFT, 6); //non rimuove niente, riga vuota

        met.invoke(ship, Orientation.BOTTOM, 7);
        assertNull(ship.getTiles()[3][2]);

        met.invoke(ship, Orientation.BOTTOM, 7);
        assertNull(ship.getTiles()[2][2]);

        met.invoke(ship, Orientation.BOTTOM, 7);       //niente, nave vuota

        assertEquals(0, ship.getTotalExposedConnectors());      //quick check che è vuota
    }

    @Test
    void smallMeteoriteAttack() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        //Tests if small meteorites correctly destroy or miss ship tiles based on their shield or empty status.
        tile = new StructuralModule(Junction.SMOOTH, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,2),ship);
        tile = new Cannon(Junction.CANNON, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,3),ship);
        tile = new Cannon(Junction.SINGLE, Junction.CANNON, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,2),ship);
        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,1),ship);
        tile = new Cannon(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.CANNON, 0);       //cannon oriented top side
        tile.addToShip(new Position(2,1),ship);
        tile = new Cannon(Junction.SINGLE, Junction.SINGLE, Junction.CANNON, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,1),ship);

        ship.displayShip();


        ship.smallMeteoriteAttack(Orientation.TOP, 7);
        assertNotNull(ship.getTiles()[1][2]);

        ship.smallMeteoriteAttack(Orientation.TOP, 8);
        assertNotNull(ship.getTiles()[1][3]);

        ship.smallMeteoriteAttack(Orientation.TOP, 6);
        assertNull(ship.getTiles()[1][1]);

        ship.smallMeteoriteAttack(Orientation.TOP, 6);
        assertNull(ship.getTiles()[2][1]);

        ship.smallMeteoriteAttack(Orientation.RIGHT, 6);
        assertNull(ship.getTiles()[1][3]);

        ship.smallMeteoriteAttack(Orientation.BOTTOM, 7);
        assertNull(ship.getTiles()[3][2]);

        ship.smallMeteoriteAttack(Orientation.BOTTOM, 6);
        assertNotNull(ship.getTiles()[3][1]);

        ship.smallMeteoriteAttack(Orientation.LEFT, 8);
        assertNull(ship.getTiles()[3][1]);
    }

    @Test
    void bigMeteoriteAttack() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException {
        //Checks behavior of big meteorites, especially interaction with cannons, double cannons, and tutorial rules.
        tile = new StructuralModule(Junction.SMOOTH, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,2),ship);
        tile = new Cannon(Junction.CANNON, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,3),ship);
        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,1),ship);
        tile = new Cannon(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.CANNON, 0);       //cannon oriented top side
        tile.addToShip(new Position(2,1),ship);
        tile = new Cannon(Junction.SINGLE, Junction.CANNON, Junction.SINGLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,1),ship);
        tile = new DoubleCannon(Junction.CANNON, Junction.SINGLE, Junction.SINGLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,3),ship);


        //ship is tutorial ship in this test, so is called bigMeteoriteAttack override, that re-calls super (this method), if the meteor comes from top, otherwise the first tile is destroyed anyway.
        ship.displayShip();

        ship.getDoubleCannons().inverseGet(new Position(3,3)).use();  //double cannon activated
        ship.bigMeteoriteAttack(Orientation.TOP, 8);
        assertNotNull(ship.getTiles()[1][3]);
        assertNotNull(ship.getTiles()[3][3]);

        ship.getDoubleCannons().inverseGet(new Position(3,3)).reset();  //double cannon deactivated
        ship.bigMeteoriteAttack(Orientation.TOP, 8);            //should be destroyed by the single cannon
        assertNotNull(ship.getTiles()[1][3]);
        assertNotNull(ship.getTiles()[3][3]);

        ship.bigMeteoriteAttack(Orientation.RIGHT, 6);      //little cannon destroyed
        assertNull(ship.getTiles()[1][3]);

        ship.getDoubleCannons().inverseGet(new Position(3,3)).use();        //dc activated
        ship.bigMeteoriteAttack(Orientation.TOP, 8);            //dc should destroy met
        assertNotNull(ship.getTiles()[3][3]);

        ship.bigMeteoriteAttack(Orientation.LEFT, 8);
        assertNull(ship.getTiles()[3][1]);       //single cannon correctly oriented, but ship is tutorial so the big meteor destroys everything

        ship.bigMeteoriteAttack(Orientation.TOP, 7);
        assertNull(ship.getTiles()[1][2]);        //smooth side, destroyed anyway

        ship.getDoubleCannons().inverseGet(new Position(3,3)).reset();  //double cannon deactivated
        ship.bigMeteoriteAttack(Orientation.TOP, 8);            //dc should be destroyed
        assertNull(ship.getTiles()[3][3]);
        ship.displayShip();
    }

    @Test
    void smallShootAttack() throws ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException, InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        //same as removefirstfound
        ship.smallShootAttack(Orientation.TOP, 7);
        removeFirstFound();
    }

    @Test
    void bigShootAttack() throws ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException, InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        //same as removefirstfound
        ship.bigShootAttack(Orientation.TOP, 7);
        removeFirstFound();
    }

    @Test
    void getNumCrew() throws InvalidArgumentException, InvalidArgumentException, ResourceNotFoundException, InvalidArgumentException {
        //Confirms crew count updates accurately when meteorite attacks hit crew-carrying tiles.
        ship = new TestSecondLevelShip(Color.RED);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,2),ship);
        ship.getCabins().inverseGet(new Position(1,2)).setHumanCrew(ship);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,3),ship);
        ship.getCabins().inverseGet(new Position(1,3)).setHumanCrew(ship);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,1),ship);
        ship.getCabins().inverseGet(new Position(1,1)).setHumanCrew(ship);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(2,1),ship);

        lf = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.PURPLE, 0);
        lf.addToShip(new Position(2,0), ship);
        ship.getCabins().inverseGet(new Position(2,1)).setPurpleAlien(ship);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,1),ship);

        lf = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.YELLOW, 0);
        lf.addToShip(new Position(4,1), ship);
        ship.getCabins().inverseGet(new Position(3,1)).setYellowAlien(ship);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,3),ship);

        assertEquals(12, ship.getNumCrew());
        ship.displayShip();

        ship.smallMeteoriteAttack(Orientation.LEFT, 8);
        assertEquals(11, ship.getNumCrew());
    }

    @Test
    void loseCrew() {
        //to be implemented
    }

    @Test
    void setAvailableBoxes() throws NoSuchFieldException, IllegalAccessException {
        // Ensures that the method correctly sets the number of usable boxes (available actions).
        Box b1 = new Box(BoxType.YELLOW);
        Box b2 = new Box(BoxType.RED);
        List<Box> boxes = new ArrayList<Box>();
        boxes.add(b1);
        boxes.add(b2);
        Field field = Ship.class.getDeclaredField("availableBoxes");
        field.setAccessible(true);
        ArrayList<Box> b = (ArrayList<Box>)field.get(ship);

        ship.setAvailableBoxes(boxes);
        assertEquals(b1, b.getFirst());
        assertEquals(b2, b.getLast());

    }

    @Test
    void gainBox() throws NoSuchFieldException, IllegalAccessException, InvalidArgumentException, InvalidArgumentException, CapacityException, InvalidArgumentException {
        //Verifies that boxes are correctly added to cargo and restricted cargo holds.
        setAvailableBoxes();
        tile = new CargoHold(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,3),ship);
        tile = new RestrictedCargoHold(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3, 0);       //cannon oriented top side
        tile.addToShip(new Position(2,3),ship);

        ship.gainBox(new Position(2,3), 0);
        ship.gainBox(new Position(1,3), 0);

        assertEquals( BoxType.YELLOW ,ship.getRestrictedCargoHolds().inverseGet(new Position(2,3)).getBoxes()[0].getType());
        assertEquals( BoxType.RED ,ship.getCargoHolds().inverseGet(new Position(1,3)).getBoxes()[0].getType());
    }

    @Test
    void removeBox() throws InvalidArgumentException, CapacityException, InvalidArgumentException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException, InvalidArgumentException {
        // Checks if boxes are removed from holds and added back to available pool.
        gainBox();
        ship.removeBox(new Position(2,3), 0);
        ship.removeBox(new Position(1,3), 0);
        Field field = Ship.class.getDeclaredField("availableBoxes");
        field.setAccessible(true);
        ArrayList<Box> b = (ArrayList<Box>)field.get(ship);

        assertEquals(BoxType.YELLOW, b.getFirst().getType());
        assertEquals(BoxType.RED, b.getLast().getType());
    }

    @Test
    void switchBoxes() throws InvalidArgumentException, InvalidArgumentException, CapacityException, InvalidArgumentException, InvalidArgumentException {
        //Tests swapping boxes between two cargo holds.
        Box b1 = new Box(BoxType.YELLOW);
        Box b2 = new Box(BoxType.GREEN);
        tile = new CargoHold(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,3),ship);
        tile = new CargoHold(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3, 0);       //cannon oriented top side
        tile.addToShip(new Position(2,3),ship);

        ship.getCargoHolds().inverseGet(new Position(1,3)).addBox(b1);
        ship.getCargoHolds().inverseGet(new Position(2,3)).addBox(b2);

        ship.switchBoxes(new Position(1, 3), 0, new Position(2, 3), 0);

        assertEquals(b2, ship.getCargoHolds().inverseGet(new Position(1,3)).getBoxes()[0]);
        assertEquals(b1, ship.getCargoHolds().inverseGet(new Position(2,3)).getBoxes()[0]);
    }

    @Test
    void getTotalCannonPower() throws InvalidArgumentException, InvalidArgumentException {
        //Confirms total cannon power increases correctly when double cannons are used.
        tile = new Cannon(Junction.CANNON, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,3),ship);
        tile = new Cannon(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.CANNON, 0);       //cannon oriented top side
        tile.addToShip(new Position(2,1),ship);
        tile = new Cannon(Junction.SINGLE, Junction.CANNON, Junction.SINGLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,1),ship);
        tile = new DoubleCannon(Junction.CANNON, Junction.SINGLE, Junction.SINGLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,3),ship);
        tile = new DoubleCannon(Junction.SMOOTH, Junction.CANNON, Junction.SINGLE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(4,3),ship);

        assertEquals(2.0, ship.getTotalCannonPower());

        ship.getDoubleCannons().inverseGet(new Position(3, 3)).use();
        assertEquals(4.0, ship.getTotalCannonPower());

        ship.getDoubleCannons().inverseGet(new Position(4, 3)).use();
        assertEquals(5.0, ship.getTotalCannonPower());

    }

    @Test
    void getTotalEnginePower() throws InvalidArgumentException, InvalidArgumentException {
        //works as getTotalCannonPower
        tile = new Engine(Junction.SINGLE, Junction.SMOOTH, Junction.ENGINE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,1),ship);
        tile = new DoubleEngine(Junction.SMOOTH, Junction.SINGLE, Junction.ENGINE, Junction.SINGLE, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,3),ship);

        assertEquals(1.0, ship.getTotalEnginePower());

        ship.getDoubleEngines().inverseGet(new Position(3, 3)).use();
        assertEquals(3.0, ship.getTotalEnginePower());

    }

    @Test
    void manageDisease() throws InvalidArgumentException, InvalidArgumentException, InvalidArgumentException {
        //Simulates crew infection and confirms proper crew removal without support.
        ship = new TestSecondLevelShip(Color.RED);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,2),ship);
        ship.getCabins().inverseGet(new Position(1,2)).setHumanCrew(ship);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,3),ship);
        ship.getCabins().inverseGet(new Position(1,3)).setHumanCrew(ship);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(1,1),ship);
        ship.getCabins().inverseGet(new Position(1,1)).setHumanCrew(ship);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(2,1),ship);
        lf = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.PURPLE, 0);
        lf.addToShip(new Position(2,0), ship);
        ship.getCabins().inverseGet(new Position(2,1)).setPurpleAlien(ship);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,1),ship);
        lf = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.YELLOW, 0);
        lf.addToShip(new Position(4,1), ship);
        ship.getCabins().inverseGet(new Position(3,1)).setYellowAlien(ship);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,3),ship);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);       //cannon oriented top side
        tile.addToShip(new Position(3,4),ship);
        ship.getCabins().inverseGet(new Position(3,4)).setHumanCrew(ship);

        ship.displayShip();

        ship.manageDisease();

        assertEquals(1, ship.getCabins().inverseGet(new Position(1,2)).getCrew());
        assertEquals(1, ship.getCabins().inverseGet(new Position(1,3)).getCrew());
        assertEquals(1, ship.getCabins().inverseGet(new Position(1,1)).getCrew());

        assertEquals(0, ship.getCabins().inverseGet(new Position(2,1)).getCrew());
        //assertEquals(1, ship.getCabins().inverseGet(new Position(2,2)).getCrew());

        assertEquals(0, ship.getCabins().inverseGet(new Position(3,1)).getCrew());
        assertEquals(1, ship.getCabins().inverseGet(new Position(3,3)).getCrew());
        assertEquals(1, ship.getCabins().inverseGet(new Position(3,4)).getCrew());


        ship.getCabins().inverseGet(new Position(3,1)).setHumanCrew(ship);
        ship.manageDisease();
        assertEquals(0, ship.getCabins().inverseGet(new Position(1,2)).getCrew());
        assertEquals(0, ship.getCabins().inverseGet(new Position(1,3)).getCrew());
        assertEquals(0, ship.getCabins().inverseGet(new Position(1,1)).getCrew());

        assertEquals(0, ship.getCabins().inverseGet(new Position(2,1)).getCrew());
        //assertEquals(0, ship.getCabins().inverseGet(new Position(2,2)).getCrew());

        assertEquals(2, ship.getCabins().inverseGet(new Position(3,1)).getCrew());
        assertEquals(0, ship.getCabins().inverseGet(new Position(3,3)).getCrew());
        assertEquals(0, ship.getCabins().inverseGet(new Position(3,4)).getCrew());
    }

    @Test
    void displayShip() {
        //works
    }

    @Test
    void getTiles() {
        //getter
    }

    @Test
    void chooseSubShip() throws InvalidArgumentException, InvalidArgumentException, NoSuchFieldException, IllegalAccessException {
        //Checks correct sub-ship is chosen when ship is broken into parts.
        for(int i = 0; i<4; i++) {
            setUp();
            tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
            tile.addToShip(new Position(2, 4), ship);
            tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
            tile.addToShip(new Position(3, 4), ship);
            tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
            tile.addToShip(new Position(3, 3), ship);
            tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
            tile.addToShip(new Position(3, 1), ship);
            tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
            tile.addToShip(new Position(4, 0), ship);
            ship.displayShip();
            ship.isShipWellBuilt();
            ship.chooseSubShip(i);
            ship.displayShip();
        }
    }

    @Test
    void print() {
        //Confirms printShip method executes without error.
        ship.printShip(null);
    }

    @Test
    void precious() throws InvalidArgumentException, CapacityException {
        //Validates correct box point calculation and box loss prioritization.
        tile = new CargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 2,0);
        tile.addToShip(new Position(3,1), ship);
        CargoHold c = (CargoHold) tile;
        c.addBox(new Box(BoxType.RED));
        c.addBox(new Box(BoxType.RED));
        tile = new CargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 2,0);
        tile.addToShip(new Position(3,2), ship);
        c = (CargoHold) tile;
        c.addBox(new Box(BoxType.RED));
        c.addBox(new Box(BoxType.GREEN));
        tile = new CargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 2,0);
        tile.addToShip(new Position(3,3), ship);
        c = (CargoHold) tile;
        c.addBox(new Box(BoxType.RED));
        tile = new CargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 2,0);
        tile.addToShip(new Position(3,4), ship);
        c = (CargoHold) tile;
        c.addBox(new Box(BoxType.YELLOW));

        tile = new RestrictedCargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.CANNON, 3,0);
        tile.addToShip(new Position(2,3), ship);
        c = (RestrictedCargoHold) tile;
        c.addBox(new Box(BoxType.GREEN));
        c.addBox(new Box(BoxType.GREEN));
        tile = new RestrictedCargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.CANNON, 3,0);
        tile.addToShip(new Position(1,2), ship);
        c = (RestrictedCargoHold) tile;
        c.addBox(new Box(BoxType.YELLOW));
        c.addBox(new Box(BoxType.GREEN));
        tile = new RestrictedCargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.CANNON, 3,0);
        tile.addToShip(new Position(1,3), ship);
        c = (RestrictedCargoHold) tile;
        c.addBox(new Box(BoxType.BLUE));
        tile = new RestrictedCargoHold(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.CANNON, 3,0);
        tile.addToShip(new Position(2,4), ship);
        c = (RestrictedCargoHold) tile;
        c.addBox(new Box(BoxType.GREEN));

        int p = ship.getBoxPoints(true);
        assertEquals(33, p);

        ship.setBoxesToLose(12);
        ship.getMostPreciousBoxes();

        ship.setBoxesToLose(500);
        ship.getMostPreciousBoxes();


    }

    @Test
    void batteries() throws InvalidArgumentException {
        //Tests battery count retrieval and correct battery removal from components.
        tile = new BatteryComponent(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 2,0);
        tile.addToShip(new Position(3,1), ship);
        tile = new BatteryComponent(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        tile.addToShip(new Position(3,2), ship);
        tile = new BatteryComponent(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 1,0);
        tile.addToShip(new Position(3,3), ship);
        tile = new BatteryComponent(Junction.SINGLE, Junction.SMOOTH, Junction.UNIVERSAL, Junction.UNIVERSAL, 2,0);
        tile.addToShip(new Position(3,4), ship);

        List<Pair<Position,Integer>> ret = ship.getAllRemainingBatteries();
        assertEquals(4, ret.size());
        int i=0;
        for(Pair<Position,Integer> p : ret) {
            i += p.getRight();
        }
        assertEquals(8, i);

        int r = ship.removeBatteries(new Position(3, 1), 1);

        assertEquals(1, r);
    }
}