package org.example.gc03.GameCommands;

import org.example.gc03.*;
import org.example.gc03.Controller.GameCommands.*;
import org.example.gc03.Controller.GameController;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Controller.VirtualView.PlayerProxyMock;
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

class GameCommandCheckShipsTests {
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
        new GameCommandPickHiddenTile("ninja").execute(game, proxy);
        new GameCommandAddTile("ninja", new Position(2,0)).execute(game, proxy);
        new GameCommandShipDone("ninja", 0).execute(game, proxy);
    }

    @Test
    void gameCommandChooseSubShip() throws ResourceNotFoundException {
        new GameCommandChooseSubShip("ninja", 1).execute(game, proxy);
        assertNull(data.getPlayerByName("ninja").getShip().getTiles()[2][0]);
        assertNotNull(data.getPlayerByName("ninja").getShip().getTiles()[2][3]);
    }

    @Test
    void gameCommandRemoveTile() throws ResourceNotFoundException {
        try {
            new GameCommandRemoveTile("iDoNotExist", new Position(2,0)).execute(game, proxy);
        }catch (Exception e) {
            System.out.println("caught expected exception");
        }

        new GameCommandRemoveTile("ninja", new Position(2,0)).execute(game, proxy);
        assertNull(data.getPlayerByName("ninja").getShip().getTiles()[2][0]);

    }

}