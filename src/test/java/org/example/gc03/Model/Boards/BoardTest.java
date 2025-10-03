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

class BoardTest {

    Game game;
    GameData data;
    Field field;
    TutorialBoard board;
    Player p1, p2, p3, p4;
    List<Player> players, test;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException, InvalidArgumentException {
        // set up a new game with 4 players and assign them to the board
        game = new Game(0, 4, UUID.randomUUID(), new GameSaver("src/test/java/org/example/gc03/Model/Saves/testSave.json"));
        field = Game.class.getDeclaredField("data");
        field.setAccessible(true);
        data = (GameData) field.get(game);
        board = (TutorialBoard) data.getGameBoard();


        p1 = new Player("simo", 0, Color.BLUE, new Dice(0));
        p2 = new Player("marzi", 0, org.example.gc03.Model.Color.RED, new Dice(0));
        p3 = new Player("gio", 0, org.example.gc03.Model.Color.YELLOW, new Dice(0));
        p4 = new Player("leo", 0, org.example.gc03.Model.Color.GREEN, new Dice(0));
        players = new ArrayList<Player>();
        players.add(p1);
        players.add(p2);
        players.add(p3);
        players.add(p4);
        /*board.addPlayers(players);*/
        board.addPlayer(p1, 0);
        board.addPlayer(p2, 2);
        board.addPlayer(p3, 3);
        board.addPlayer(p4, 4);

    }

    @Test
    void addPlayers() {
        //tested in the subclasses (override)
    }

    @Test
    void getTop4Players() {
        //tested backwards and forward overlap. Checked if overlapped player became dead. tested movement beyond index bound. tested when the movement ended on a square occupied by another player. Checked every time if the first player was identified correctly.
        test = board.getTop4Players(players.getFirst());
        assertEquals(players, test);

        test = board.movePlayers(board.getTop4Players(players.getFirst()).getFirst(), p1, -3 );
        assertEquals(p2, test.get(0));
        assertEquals(p3, test.get(1));
        assertEquals(p4, test.get(2));
        assertEquals(p1, test.get(3));
        assertEquals(p2, board.boardPositions.get(2));
        assertEquals(p3, board.boardPositions.get(3));
        assertEquals(p4, board.boardPositions.get(4));
        assertEquals(p1, board.boardPositions.get(6));

        test = board.movePlayers(board.getTop4Players(test.getFirst()).getFirst(), p1, 10);
        assertEquals(p2, board.boardPositions.get(2));
        assertEquals(p3, board.boardPositions.get(3));
        assertEquals(p4, board.boardPositions.get(4));
        assertEquals(p1, board.boardPositions.get(11));
        assertEquals(p1, board.getTop4Players(test.getFirst()).getFirst());

        test = board.movePlayers(board.getTop4Players(test.getFirst()).getFirst(), p4, -3);
        assertEquals(p2, board.boardPositions.get(2));
        assertEquals(p3, board.boardPositions.get(3));
        assertEquals(p4, board.boardPositions.get(7));
        assertEquals(p1, board.boardPositions.get(11));
        assertEquals(p1, board.getTop4Players(test.getFirst()).getFirst());

        test = board.movePlayers(board.getTop4Players(test.getFirst()).getFirst(), p1, 4);
        assertEquals(p2, board.boardPositions.get(2));
        assertEquals(p3, board.boardPositions.get(3));
        assertEquals(null, board.boardPositions.get(7));
        assertEquals(p1, board.boardPositions.get(6));
        assertEquals(p1, board.getTop4Players(test.getFirst()).getFirst());

        test = board.movePlayers(board.getTop4Players(test.getFirst()).getFirst(), p3, -8);
        assertEquals(p2, board.boardPositions.get(2));
        assertEquals(null, board.boardPositions.get(12));
        assertEquals(null, board.boardPositions.get(7));
        assertEquals(p1, board.boardPositions.get(6));
        assertEquals(p1, board.getTop4Players(test.getFirst()).getFirst());
        assertTrue(!p4.isAlive() && !p3.isAlive());

        test = board.movePlayers(board.getTop4Players(test.getFirst()).getFirst(), p2, 18);
        assertEquals(p2, board.boardPositions.get(1));
        assertEquals(p1, board.boardPositions.get(6));
        assertEquals(p2, board.getTop4Players(test.getFirst()).getFirst());
        assertTrue(!p4.isAlive() && !p3.isAlive());

        test = board.movePlayers(board.getTop4Players(test.getFirst()).getFirst(), p1, -14);
        assertEquals(p2, board.boardPositions.get(1));
        assertEquals(null, board.boardPositions.get(3));
        assertEquals(p2, board.getTop4Players(test.getFirst()).getFirst());
        assertTrue(!p4.isAlive() && !p3.isAlive() && !p1.isAlive());


    }

    @Test
    void isOutOfTime() {
    }

    @Test
    void movePlayers() {
        //tested in the other method
    }
}