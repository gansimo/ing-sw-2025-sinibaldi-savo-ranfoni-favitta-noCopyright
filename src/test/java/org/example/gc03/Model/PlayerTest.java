package org.example.gc03.Model;

import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateBench;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateDestroyed;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateHumans;
import org.example.gc03.Model.Ships.SecondLevelShip;
import org.example.gc03.Model.Ships.TutorialShip;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.Model.Tiles.TileBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
class PlayerTest {

    Player p1, p2;
    List<Tile> tiles;

    @BeforeEach
    void setUp() {
        p1 = new Player("ninja", 0, org.example.gc03.Model.Color.BLUE, new Dice(0));
        p2 = new Player("turtle", 1, org.example.gc03.Model.Color.RED, new Dice(0));
        tiles = TileBuilder.build("/org/example/gc03/tiles.json");
    }

    @Test
    void isAlive() {
        //setter
        setIsAlive();
    }

    @Test
    void setIsAlive() {
        //setter
        p1.setIsAlive(true);
        p2.setIsAlive(false);
        assertTrue(p1.isAlive());
        assertFalse(p2.isAlive());
        p2.setIsAlive(true);
        assertTrue(p2.isAlive());
    }

    @Test
    void getUsername() {
        //getter
        assertEquals("ninja", p1.getUsername());
        assertEquals("turtle", p2.getUsername());
    }

    @Test
    void getPlayerID() {
        //getter
        p1.getPlayerID();
    }

    @Test
    void getCredits() {
        //getter
        assertEquals(0, p1.getCredits());
        assertEquals(0, p2.getCredits());
    }

    @Test
    void isInGame() {
        //getter
        assertTrue(p1.isInGame());
        assertTrue(p2.isInGame());
    }

    @Test
    void setInGame() {
        //setter
        p1.setInGame(true);
        p2.setInGame(false);
        assertTrue(p1.isInGame());
        assertFalse(p2.isInGame());
    }

    @Test
    void getShip() {
        //getter
        assertInstanceOf(TutorialShip.class, p1.getShip());
        assertInstanceOf(SecondLevelShip.class, p2.getShip());
    }

    @Test
    void getPickedTile() {
        //getter
        assertNull(p1.getPickedTile());
        assertNull(p2.getPickedTile());
    }

    @Test
    void rollDice() {
        //tests the return value of the dices is valid
        for(int i = 0; i < 500; i++) {
            int rollDice = p1.rollDice();
            assertTrue(2 <= rollDice && rollDice <= 12);
        }
    }

    @Test
    void setDeltaDays() {
        //setter
        p1.setDeltaDays(1);
        p2.setDeltaDays(10);
        assertEquals(1, p1.getDeltaDays());
        assertEquals(10, p2.getDeltaDays());
    }

    @Test
    void getDeltaDays() {
        //getter
        assertEquals(0, p1.getDeltaDays());
        assertEquals(0, p2.getDeltaDays());
        p1.setDeltaDays(3);
        p2.setDeltaDays(5);
        assertEquals(3, p1.getDeltaDays());
        assertEquals(5, p2.getDeltaDays());
    }

    @Test
    void gainCredits() {
        //tests the setter of credits
        p1.gainCredits(10);
        p2.gainCredits(100);
        assertEquals(10, p1.getCredits());
        assertEquals(100, p2.getCredits());
    }

    @Test
    void getHasPicked() {
        //getter
        assertFalse(p1.getHasPicked());
        assertFalse(p2.getHasPicked());
    }

    @Test
    void setHasPicked() {
        //setter
        p1.setHasPicked(true);
        p2.setHasPicked(true);
        assertTrue(p1.getHasPicked());
        assertTrue(p2.getHasPicked());
        p1.setHasPicked(false);
        assertFalse(p1.getHasPicked());
    }

    @Test
    void setPickedTile() {
        //setter
        Tile tile = tiles.getFirst();
        p1.setPickedTile(tile);
        assertEquals(tile, p1.getPickedTile());
        p2.setPickedTile(tile);
        assertEquals(tile, p2.getPickedTile());
    }


    @Test
    void save() {
    }

    @Test
    void load() {
    }

    @Test
    void testToString() {
        //tests the string representation of the player
        assertEquals("Player{name='ninja}", p1.toString());
    }

    @Test
    void getShipDone() {
        //getter
        assertFalse(p1.getShipDone());
        assertFalse(p2.getShipDone());
    }

    @Test
    void setShipDone() {
        //setter
        p1.setShipDone(true);
        assertTrue(p1.getShipDone());
    }

    @Test
    void getColour(){
        //getter
        assertEquals(org.example.gc03.Model.Color.BLUE, p1.getColor());
    }

    @Test
    void getColourSymbol(){
        //getter
        assertEquals("  🔵 ", p1.getColorSymbol());
    }

    @Test
    void shipListener() {
        //debug
        p1.shipListener(new ClientCommandUpdateDestroyed(2));
        p1.shipListener(new ClientCommandUpdateHumans(null, 2, "own"));
        p1.getInGame();
        p1.getCrewDone();
        p1.setCrewDone(true);

    }
}