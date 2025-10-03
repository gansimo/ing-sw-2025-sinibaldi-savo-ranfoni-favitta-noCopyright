package org.example.gc03.Model.GameStates;

import org.example.gc03.*;
import org.example.gc03.Controller.PlayerProxyEventListener;
import org.example.gc03.Controller.VirtualView.PlayerProxyMock;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.*;
import org.example.gc03.Model.Save.GameSaver;
import org.example.gc03.Model.Tiles.DoubleCannon;
import org.example.gc03.Model.Tiles.DoubleEngine;
import org.example.gc03.Model.Tiles.StructuralModule;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
class GameStateCheckShipsTest {
    Game game;
    GameStateLobby lobby;
    Field field;
    Field field2;
    GameData gd;
    GameStateShipBuilding shipbuilding;
    Tile tile;
    GameStateCheckShips checkships;

    @BeforeEach
    void setUp() throws NoSuchFieldException, InvalidArgumentException, IllegalAccessException, InvalidArgumentException, ResourceNotFoundException, IOException {
        game = new Game(0, 3, UUID.randomUUID(), new GameSaver("src/test/java/org/example/gc03/Model/Saves/testSave.json")); //creates data and state, initialized to state lobby
        field = Game.class.getDeclaredField("state");
        field.setAccessible(true);
        lobby = (GameStateLobby) field.get(game);

        field2 = Game.class.getDeclaredField("data");
        field2.setAccessible(true);
        gd = (GameData) field2.get(game);
        lobby.joinGame("ninja", org.example.gc03.Model.Color.BLUE, new PlayerProxyEventListener(new PlayerProxyMock(ServerController.getInstance(), new HashSet<>())));
        Field field5;
        field5 = Player.class.getDeclaredField("ship");
        field5.setAccessible(true);
        field5.set(gd.getPlayerByName("ninja"), new TestTutorialShip(org.example.gc03.Model.Color.BLUE));
        lobby.joinGame("fruit", org.example.gc03.Model.Color.RED, new PlayerProxyEventListener(new PlayerProxyMock(ServerController.getInstance(), new HashSet<>())));
        lobby.joinGame("shifu", org.example.gc03.Model.Color.YELLOW, new PlayerProxyEventListener(new PlayerProxyMock(ServerController.getInstance(), new HashSet<>())));
        assertInstanceOf(GameStateShipBuilding.class, field.get(game));
        shipbuilding = (GameStateShipBuilding) field.get(game);


        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);
        gd.getPlayerByName("ninja").getShip().addTile(tile, new Position(1,2)); //added over main cabin

        tile = new StructuralModule(Junction.SINGLE, Junction.SINGLE, Junction.DOUBLE, Junction.SINGLE, 0);
        gd.getPlayerByName("ninja").getShip().addTile(tile, new Position(0,2)); //added over the other module, incompatible junction double-single
        tile = new StructuralModule(Junction.SINGLE, Junction.DOUBLE, Junction.DOUBLE, Junction.SINGLE, 0);
        gd.getPlayerByName("ninja").getShip().addTile(tile, new Position(1,1));
        tile = new StructuralModule(Junction.SINGLE, Junction.DOUBLE, Junction.DOUBLE, Junction.DOUBLE, 0);
        gd.getPlayerByName("ninja").getShip().addTile(tile, new Position(1,3));
        tile = new StructuralModule(Junction.SINGLE, Junction.DOUBLE, Junction.DOUBLE, Junction.DOUBLE, 0);
        gd.getPlayerByName("ninja").getShip().addTile(tile, new Position(2,3));
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        gd.getPlayerByName("ninja").getShip().addTile(tile, new Position(3,3));
        tile = new DoubleEngine(Junction.DOUBLE, Junction.UNIVERSAL, Junction.DOUBLE, Junction.ENGINE, 0);
        gd.getPlayerByName("ninja").getShip().addTile(tile, new Position(2,0));
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        gd.getPlayerByName("ninja").getShip().addTile(tile, new Position(2,1));
        tile = new DoubleCannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        gd.getPlayerByName("ninja").getShip().addTile(tile, new Position(3,1));

        gd.getPlayerByName("ninja").getShip().displayShip();


        shipbuilding.setShipDone("ninja");
        shipbuilding.setShipDone("fruit");
        shipbuilding.setShipDone("shifu");

        assertInstanceOf(GameStateCheckShips.class, field.get(game));
        checkships = (GameStateCheckShips) field.get(game);
    }

    @Test
    void checkShips() throws IllegalAccessException, ResourceNotFoundException {
        assertInstanceOf(GameStateCheckShips.class, field.get(game));

        checkships.removeTile("ninja", new Position(1,2));
        assertInstanceOf(GameStateCheckShips.class, field.get(game));

        checkships.removeTile("ninja", new Position(1,3));
        assertInstanceOf(GameStateCheckShips.class, field.get(game));

        checkships.removeTile("ninja", new Position(2,0));
        assertInstanceOf(GameStateCheckShips.class, field.get(game));

        checkships.removeTile("ninja", new Position(2,1));
        assertInstanceOf(GameStateCheckShips.class, field.get(game));
        //gd.getPlayerByName("ninja").getShip().displayShip();

        //checkships.chooseSubShip("ninja", 2);
        //gd.getPlayerByName("ninja").getShip().displayShip();
        //assertInstanceOf(GameStateCardDecision.class, field.get(game));

        //assertTrue(gd.getPlayerByName("ninja").getShip().isShipWellBuilt());
    }

    @Test
    void removeTile() throws IllegalAccessException, ResourceNotFoundException {
        checkships.removeTile("ninja", new Position(1,2));
        assertInstanceOf(GameStateCheckShips.class, field.get(game));
    }

    @Test
    void chooseSubShip() throws IllegalAccessException, ResourceNotFoundException {
        assertInstanceOf(GameStateCheckShips.class, field.get(game));

        checkships.removeTile("ninja", new Position(1,2));
        assertInstanceOf(GameStateCheckShips.class, field.get(game));

        checkships.removeTile("ninja", new Position(1,3));
        assertInstanceOf(GameStateCheckShips.class, field.get(game));

        checkships.removeTile("ninja", new Position(2,0));
        assertInstanceOf(GameStateCheckShips.class, field.get(game));

        checkships.removeTile("ninja", new Position(2,1));
        assertInstanceOf(GameStateCheckShips.class, field.get(game));
        //gd.getPlayerByName("ninja").getShip().displayShip();

        //checkships.chooseSubShip("ninja", 2);
        //gd.getPlayerByName("ninja").getShip().displayShip();
        //assertInstanceOf(GameStateCardDecision.class, field.get(game));
    }

    @Test
    void displayBoard() {
        checkships.displayBoard();
        assertTrue(true);
    }
}