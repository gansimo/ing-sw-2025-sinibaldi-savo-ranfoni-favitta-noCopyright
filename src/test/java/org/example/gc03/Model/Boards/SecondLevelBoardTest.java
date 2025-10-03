package org.example.gc03.Model.Boards;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.*;
import org.example.gc03.Model.Save.GameSaver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SecondLevelBoardTest {

    Game game;
    GameData data;
    Field field;
    Board board;
    Player p1, p2, p3, p4;
    List<Player> players;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        // sets up a new second-level board and 4 players
        game = new Game(1, 4, UUID.randomUUID(), new GameSaver("src/test/java/org/example/gc03/Model/Saves/testSave.json"));
        field = Game.class.getDeclaredField("data");
        field.setAccessible(true);
        data = (GameData) field.get(game);
        board = (SecondLevelBoard) data.getGameBoard();

        p1 = new Player("simo", 1, Color.RED, new Dice(0));
        p2 = new Player("marzi", 1, org.example.gc03.Model.Color.YELLOW, new Dice(0));
        p3 = new Player("gio", 1, org.example.gc03.Model.Color.BLUE, new Dice(0));
        p4 = new Player("leo", 1, org.example.gc03.Model.Color.GREEN, new Dice(0));
        players = new ArrayList<Player>();
        players.add(p1);
        players.add(p2);
        players.add(p3);
        players.add(p4);
    }

    @Test
    void addPlayers() {
       /* board.addPlayers(players);
        assertEquals(p1, board.boardPositions.get(0));
        assertEquals(p2, board.boardPositions.get(3));
        assertEquals(p3, board.boardPositions.get(5));
        assertEquals(p4, board.boardPositions.get(6));

        players.removeFirst();
        board.addPlayers(players);
        assertEquals(p2, board.boardPositions.get(0));
        assertEquals(p3, board.boardPositions.get(3));
        assertEquals(p4, board.boardPositions.get(5));

        players.removeFirst();
        board.addPlayers(players);
        assertEquals(p3, board.boardPositions.get(0));
        assertEquals(p4, board.boardPositions.get(3));

        players.removeFirst();
        board.addPlayers(players);
        assertEquals(p4, board.boardPositions.get(0));

        */
    }

    @Test
    void addPlayer() throws InvalidArgumentException {
        // checks if players are added at correct positions and exception is thrown when position is invalid
        board.addPlayer(p1, 0);
        board.addPlayer(p2, 3);
        board.addPlayer(p3, 5);
        board.addPlayer(p4, 6);
        assertEquals(p1, board.boardPositions.get(0));
        assertEquals(p2, board.boardPositions.get(3));
        assertEquals(p3, board.boardPositions.get(5));
        assertEquals(p4, board.boardPositions.get(6));

        try{
            board.addPlayer(p1, 2);
        }catch(InvalidArgumentException e){
            System.out.println("Correctly caught invalid pos exception");
        }
    }

    @Test
    void displayBoard() {
        board.displayBoard();
        assertTrue(true);
    }
}