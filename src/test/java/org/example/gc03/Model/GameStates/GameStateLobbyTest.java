package org.example.gc03.Model.GameStates;

import org.example.gc03.Controller.PlayerProxyEventListener;
import org.example.gc03.Controller.VirtualView.PlayerProxyMock;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Save.GameSaver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
class GameStateLobbyTest {
    Game game;
    GameStateLobby lobby;
    Field field;
    Field field2;
    GameData gd;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        game =  new Game(0, 3, UUID.randomUUID(), new GameSaver("src/test/java/org/example/gc03/Model/Saves/testSave.json")); //creates data and state, initialized to state lobby
        field = Game.class.getDeclaredField("state");
        field.setAccessible(true);
        lobby = (GameStateLobby) field.get(game);

        field2 = Game.class.getDeclaredField("data");
        field2.setAccessible(true);
        gd = (GameData) field2.get(game);
    }

    @Test
    void joinGame() throws InvalidArgumentException, IllegalAccessException, IOException {
        //tests the successfully join for a game
        lobby.joinGame("ninja", Color.BLUE, new PlayerProxyEventListener(new PlayerProxyMock(null, new HashSet<String>())));

        try{
            lobby.joinGame("ninja", org.example.gc03.Model.Color.RED, new PlayerProxyEventListener(new PlayerProxyMock(null, new HashSet<String>())));
        }catch(InvalidArgumentException e){
            System.out.println("Name already taken caught correctly!");
        }
        try{
            lobby.joinGame("john", org.example.gc03.Model.Color.BLUE, new PlayerProxyEventListener(new PlayerProxyMock(null, new HashSet<String>())));
        }catch(InvalidArgumentException e){
            System.out.println("Colour already taken caught correctly!");
        }

        lobby.joinGame("fruit", org.example.gc03.Model.Color.RED, new PlayerProxyEventListener(new PlayerProxyMock(null, new HashSet<String>())));
        lobby.joinGame("shifu", org.example.gc03.Model.Color.YELLOW, new PlayerProxyEventListener(new PlayerProxyMock(null, new HashSet<String>())));

        assertEquals("ninja", gd.getAllPlayers().get(0).getUsername());
        assertEquals("fruit", gd.getAllPlayers().get(1).getUsername());
        assertEquals("shifu", gd.getAllPlayers().get(2).getUsername());

        assertEquals(org.example.gc03.Model.Color.YELLOW, gd.getAllPlayers().get(2).getColor());
        assertEquals(org.example.gc03.Model.Color.RED, gd.getAllPlayers().get(1).getColor());
        assertEquals(org.example.gc03.Model.Color.BLUE, gd.getAllPlayers().get(0).getColor());

        assertInstanceOf(GameStateShipBuilding.class, field.get(game));
    }

    @Test
    void startGame() throws IllegalAccessException {
        lobby.startGame();
        assertInstanceOf(GameStateShipBuilding.class, field.get(game));
    }
}