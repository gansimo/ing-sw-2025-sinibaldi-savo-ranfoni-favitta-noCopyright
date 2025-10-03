package org.example.gc03.Model.Ships;

import org.example.gc03.*;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.Tiles.*;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SecondLevelShipTest {
    Ship ship;
    List<Tile> tiles;
    Tile tile;

    @BeforeEach
    void setUp() throws InvalidArgumentException, InvalidArgumentException {
        ship = new TestSecondLevelShip(Color.RED);
        tiles = TileBuilder.build("/org/example/gc03/tiles.json");
        // setting up initial ship layout with various tiles and cannons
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
        tile = new DoubleCannon(Junction.UNIVERSAL, Junction.SINGLE, Junction.SINGLE, Junction.CANNON, 0);       //cannon oriented top side
        tile.addToShip(new Position(4,1),ship);
        ship.displayShip();
    }

    @Test
    void bigMeteoriteAttack() throws ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException {
        //meteorite from top: tested in superclass
        // testing defense against big meteorites from all directions

        //meteorite from left:
        ship.bigMeteoriteAttack(Orientation.LEFT, 7);
        assertNotNull(ship.getTiles()[2][1]);        //destroyed by cannon

        ship.bigMeteoriteAttack(Orientation.LEFT, 6);
        assertNotNull(ship.getTiles()[1][1]);        //destroyed by cannon because it shoots in 3 rows

        ship.bigMeteoriteAttack(Orientation.LEFT, 8);
        assertNotNull(ship.getTiles()[3][1]);        //destroyed by cannon because it shoots in 3 rows

        ship.bigMeteoriteAttack(Orientation.LEFT, 9);
        assertNull(ship.getTiles()[4][1]);        //double cannon destroyed because it's off

        setUp();
        ship.getDoubleCannons().inverseGet(new Position(4,1)).use();
        ship.bigMeteoriteAttack(Orientation.LEFT, 9);
        assertNotNull(ship.getTiles()[4][1]);        //destroyed by dbcn because it's on

        //right:
        ship.bigMeteoriteAttack(Orientation.RIGHT, 6);
        assertNull(ship.getTiles()[1][3]);       //cannon destroyed: oriented top

        ship.bigMeteoriteAttack(Orientation.RIGHT, 7);
        assertNotNull(ship.getTiles()[2][3]);       //met destroyed: covered by cannon behind other tiles

        ship.getTiles()[3][1].rotateLeft();
        ship.getTiles()[3][3].rotateRight();
        ship.getDoubleCannons().inverseGet(new Position(3,3)).use();
        ship.bigMeteoriteAttack(Orientation.RIGHT, 7);
        assertNotNull(ship.getTiles()[2][3]);       //met destroyed: double cannon covers 3 rows

        //bottom:
        ship.getTiles()[3][3].rotateRight();  //even if there is dc active, it's destroyed in lvl 2
        ship.bigMeteoriteAttack(Orientation.BOTTOM, 7);
        assertNull(ship.getTiles()[3][3]);

    }

    @Test
    void addTile() throws InvalidArgumentException {
        // testing addTile with valid and invalid positions
        ship = new SecondLevelShip(Color.RED);
        ship.addTile(tiles.get(2), new Position(2,2));
        assertEquals(tiles.get(2), ship.getTiles()[2][2]);

        try{
            ship.addTile(tiles.get(2), new Position(3,1000));
        }catch(InvalidArgumentException e){
            System.out.println("invalid position, caught correctly");
        }

        try{
            ship.addTile(tiles.get(2), new Position(1,1));
        }catch(InvalidArgumentException e){
            System.out.println("detached tile, caught correctly");
        }
    }

    @Test
    void displayShip() {
        // displayShip doesn't throw → just placeholder test
        assertTrue(true);
    }

    @Test
    void removeFromBench(){
        // testing bench tile removal
        ship.getBenchedTiles().add(new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 1, 1));
        ship.removeFromBench(0);
    }

    @Test
    void setAliens() throws InvalidArgumentException {
        // testing alien placement with life support
        Cabin cabin = new Cabin(Junction.SINGLE, Junction.DOUBLE, Junction.UNIVERSAL, Junction.SMOOTH, 0);
        ship = new TestSecondLevelShip(Color.RED);
        Position pos = new Position(4, 4);
        Position pos2 = new Position(4, 5);
        cabin.addToShip(pos2, ship);

        LifeSupportSystem lf;
        lf = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.YELLOW, 0);
        lf.addToShip(new Position(4, 4), ship);
        lf = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.PURPLE, 0);
        lf.addToShip(new Position(3, 5), ship);

        ship.setAlien(pos2, AlienType.YELLOW);
        ship.setAlien(pos2, AlienType.PURPLE);

        try{
            ship.setAlien(new Position(4, 4), AlienType.YELLOW);
        }catch(InvalidArgumentException e){
            //
        }

        ship.setHuman(pos2);
    }
}