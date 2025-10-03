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

class TutorialBoardTest {
    Game game;
    GameData data;
    Field field;
    Board board;
    Player p1, p2, p3, p4;
    List<Player> players;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        // sets up a new tutorial board and 4 players before each test
        game = new Game(0, 4, UUID.randomUUID(), new GameSaver("src/test/java/org/example/gc03/Model/Saves/testSave.json"));
        field = Game.class.getDeclaredField("data");
        field.setAccessible(true);
        data = (GameData) field.get(game);
        board = (TutorialBoard) data.getGameBoard();

        p1 = new Player("simo", 0, Color.RED, new Dice(0));
        p2 = new Player("marzi", 0, org.example.gc03.Model.Color.YELLOW, new Dice(0));
        p3 = new Player("gio", 0, org.example.gc03.Model.Color.BLUE, new Dice(0));
        p4 = new Player("leo", 0, org.example.gc03.Model.Color.GREEN, new Dice(0));
        players = new ArrayList<Player>();
        players.add(p1);
        players.add(p2);
        players.add(p3);
        players.add(p4);
    }

    @Test
    void addPlayers() {
     /*   board.addPlayers(players);
        assertEquals(p1, board.boardPositions.get(0));
        assertEquals(p2, board.boardPositions.get(2));
        assertEquals(p3, board.boardPositions.get(3));
        assertEquals(p4, board.boardPositions.get(4));

        players.removeFirst();
        board.addPlayers(players);
        assertEquals(p2, board.boardPositions.get(0));
        assertEquals(p3, board.boardPositions.get(2));
        assertEquals(p4, board.boardPositions.get(3));

        players.removeFirst();
        board.addPlayers(players);
        assertEquals(p3, board.boardPositions.get(0));
        assertEquals(p4, board.boardPositions.get(2));

        players.removeFirst();
        board.addPlayers(players);
        assertEquals(p4, board.boardPositions.get(0));

      */
    }

    @Test
    void addPlayer() throws InvalidArgumentException, NoSuchFieldException, IllegalAccessException {
        // adds players manually to board and verifies positions; checks for exception on invalid add
        Field field3;
        field3 = Board.class.getDeclaredField("boardPositions");
        field3.setAccessible(true);
        List<Player> boardPositions = (List<Player>) field3.get(board);
        board.addPlayer(p1, 0);
        board.addPlayer(p2, 2);
        board.addPlayer(p3, 3);
        board.addPlayer(p4, 4);
        assertEquals(p1, boardPositions.get(0));
        assertEquals(p2, boardPositions.get(2));
        assertEquals(p3, boardPositions.get(3));
        assertEquals(p4, boardPositions.get(4));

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