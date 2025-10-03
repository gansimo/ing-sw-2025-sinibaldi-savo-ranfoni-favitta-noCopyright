package org.example.gc03.GameCommands;

import org.example.gc03.*;
import org.example.gc03.Controller.GameCommands.*;
import org.example.gc03.Controller.GameController;
import org.example.gc03.Controller.VirtualView.PlayerProxyMock;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.*;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GameCommandShipBuildingTests {
    Field field, field2, field3;
    GameData data;
    Game game;
    PlayerProxy proxy;

    //complete tests in CardBuilder

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException, IOException, ResourceNotFoundException {
        field = GameController.class.getDeclaredField("game");
        field.setAccessible(true);

        proxy = new PlayerProxyMock(ServerController.getInstance(), new HashSet<String>());
        GameController controller = new GameController(1, 4, "ninja", org.example.gc03.Model.Color.BLUE, UUID.randomUUID(), proxy);
        game = (Game) field.get(controller);

        field2 = Game.class.getDeclaredField("data");
        field2.setAccessible(true);
        data = (GameData) field2.get(game);

        Field field5;
        field5 = Player.class.getDeclaredField("ship");
        field5.setAccessible(true);
        field5.set(data.getPlayerByName("ninja"), new TestSecondLevelShip(org.example.gc03.Model.Color.BLUE));

        field3 = Hourglass.class.getDeclaredField("period");
        field3.setAccessible(true);
        field3.set(data.getHourglass(), 10000);

        new GameCommandStartGame("ninja").execute(game, proxy);
    }

    @Test
    void gameCommandPickHiddenTile() throws ResourceNotFoundException {
        new GameCommandPickHiddenTile("ninja").execute(game, proxy);
        assertTrue(data.getPlayerByName("ninja").getHasPicked());
        assertNotNull(data.getPlayerByName("ninja").getPickedTile());
    }

    @Test
    void gameCommandDiscardTile() throws ResourceNotFoundException {
        gameCommandPickHiddenTile();
        new GameCommandDiscardTile("ninja").execute(game, proxy);
        assertFalse(data.getPlayerByName("ninja").getHasPicked());
        assertNull(data.getPlayerByName("ninja").getPickedTile());
    }

    @Test
    void gameCommandPickRevealedTile() throws ResourceNotFoundException {
        gameCommandDiscardTile();
        new GameCommandPickRevealedTile("ninja", 0).execute(game, proxy);
        assertTrue(data.getPlayerByName("ninja").getHasPicked());
        assertNotNull(data.getPlayerByName("ninja").getPickedTile());
    }

    @Test
    void gameCommandPutInBench() throws ResourceNotFoundException {
        gameCommandPickHiddenTile();
        new GameCommandPutInBench("ninja").execute(game, proxy);
        assertFalse(data.getPlayerByName("ninja").getHasPicked());
        assertNull(data.getPlayerByName("ninja").getPickedTile());
    }

    @Test
    void gameCommandPickFromBench() throws ResourceNotFoundException {
        gameCommandPutInBench();
        new GameCommandPickFromBench("ninja", 0).execute(game, proxy);
        assertTrue(data.getPlayerByName("ninja").getHasPicked());
        assertNotNull(data.getPlayerByName("ninja").getPickedTile());
    }

    @Test
    void gameCommandRotate_() throws ResourceNotFoundException {
        gameCommandPickHiddenTile();
        new GameCommandRotateLeft("ninja").execute(game, proxy);
        assertTrue(data.getPlayerByName("ninja").getHasPicked());
        assertNotNull(data.getPlayerByName("ninja").getPickedTile());
        assertEquals(Orientation.RIGHT, data.getPlayerByName("ninja").getPickedTile().getOrientation());

        new GameCommandRotateRight("ninja").execute(game, proxy);
        assertTrue(data.getPlayerByName("ninja").getHasPicked());
        assertNotNull(data.getPlayerByName("ninja").getPickedTile());
        assertEquals(Orientation.TOP, data.getPlayerByName("ninja").getPickedTile().getOrientation());
    }

    @Test
    void gameCommandAddTile() throws ResourceNotFoundException {
        gameCommandPickHiddenTile();
        new GameCommandAddTile("ninja", new Position(2,0)).execute(game, proxy);
        assertFalse(data.getPlayerByName("ninja").getHasPicked());
        assertNotNull(data.getPlayerByName("ninja").getPickedTile());
        assertNotNull(data.getPlayerByName("ninja").getShip().getTiles()[2][0]);
    }

    @Test
    void gameCommandRemoveLastAddedTile() throws ResourceNotFoundException {
        gameCommandAddTile();
        new GameCommandRemoveLastAddedTile("ninja").execute(game, proxy);
        assertTrue(data.getPlayerByName("ninja").getHasPicked());
        assertNotNull(data.getPlayerByName("ninja").getPickedTile());
        assertNull(data.getPlayerByName("ninja").getShip().getTiles()[2][0]);
    }

    @Test
    void gameCommandShipDone() throws ResourceNotFoundException {
        new GameCommandShipDone("ninja", 0).execute(game, proxy);
        assertEquals("ninja", data.getGameBoard().getTop4Players(data.getPlayerByName("ninja")).getFirst().getUsername());
        new GameCommandDisplayBoard("ninja").execute(game, proxy);
        new GameCommandDisplayShip("ninja").execute(game, proxy);
    }

    @Test
    void gameCommandLookAtDeck() throws ResourceNotFoundException {
        new GameCommandLookAtDeck("ninja", 0).execute(game, proxy);
        //look at System.out
        new GameCommandLookAtDeck("iDoNotExist", 0).execute(game, proxy);
    }
}