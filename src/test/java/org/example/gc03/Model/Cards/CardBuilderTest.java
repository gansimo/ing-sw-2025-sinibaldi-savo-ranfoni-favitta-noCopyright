package org.example.gc03.Model.Cards;

import org.example.gc03.Controller.GameCommands.*;
import org.example.gc03.Controller.GameController;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Controller.VirtualView.PlayerProxyMock;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.*;
import org.example.gc03.Model.Boards.Board;
import org.example.gc03.Model.Boards.SecondLevelBoard;
import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.GameStates.*;
import org.example.gc03.Model.Tiles.*;
import org.example.gc03.ServerController;
import org.example.gc03.TestPlayer;
import org.example.gc03.TestSecondLevelShip;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CardBuilderTest {
    List<Card> cards, cards2, actualCard;
    Field field, field2, field3, field9;
    GameData data;
    Game game;
    PlayerProxy proxy;
    TestPlayer p2, p3;

    //THESE TESTS REPRESENT THE DEMO OF A GAME.
    //THEY TEST DIFFERENT SCENARIOS FOR EACH CARD PRESENT IN THE GAME.
    //THEY ARE FUNCTIONAL AND WERE USED TO TEST IF ALL THE CARDS DECORATOR CYCLES AND GAME STATES CYCLES WERE CORRECTLY EXECUTED
    //IN FACT, THERE ARE A LOT OF WHILES THAT DO NOT ALLOW THE TEST TO FINISH, IF THE STATE CYCLE IS BROKEN.

    //BY DOING SO, AFTER EACH CARD ADJUSTMENT IT WAS EASY TO DETECT THE PROBLEM THAT INCURRED.
    //BY SENDING ALL THE GAME COMMANDS TO PERFORM ANY ACTION, WE SIMULATED GAMES AS PLAYERS PSEUDO-REAL ACTIONS,
    //ENSURING THE CORRECT COMMANDS EXECUTION.


    @Test
    void build() {
        cards = CardBuilder.build("/org/example/gc03/cardsT.json", 0);
        System.out.println(cards.size());
        /*cards.remove(13);
        cards.remove(11);
        cards.remove(9);
        cards.remove(4);
        cards.remove(2);
        cards.remove(5);*/

        cards2 = CardBuilder.build("/org/example/gc03/cardsL2.json", 0);
        Card epid = cards2.get(12);
        cards.add(epid);
        Card schiav = cards2.get(2);
        cards.add(schiav);
        Card pir = cards2.get(0);
        cards.add(pir);
    }


    void gamesetup() throws NoSuchFieldException, IOException, IllegalAccessException, ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException, CapacityException, InvalidArgumentException {
        build();

        field = GameController.class.getDeclaredField("game");
        field.setAccessible(true);

        proxy = new PlayerProxyMock(ServerController.getInstance(), new HashSet<String>());
        GameController controller = new GameController(1, 4, "ninja", Color.BLUE, UUID.randomUUID(), proxy);
        game = (Game) field.get(controller);

        field2 = Game.class.getDeclaredField("data");
        field2.setAccessible(true);
        data = (GameData) field2.get(game);

        Field field6;
        field6 = GameData.class.getDeclaredField("players");
        field6.setAccessible(true);
        List<Player> players = (List<Player>) field6.get(data);
        TestPlayer p1 = new TestPlayer("ninja", 1, Color.BLUE);
        players.removeFirst();
        players.add(p1);

        Field field5;
        field5 = Player.class.getDeclaredField("ship");
        field5.setAccessible(true);
        field5.set(data.getPlayerByName("ninja"), new TestSecondLevelShip(Color.BLUE));

        p2 = new TestPlayer("fruit", 1, Color.RED);
        players.add(p2);

        Field field7;
        field7 = Player.class.getDeclaredField("ship");
        field7.setAccessible(true);
        field7.set(data.getPlayerByName("fruit"), new TestSecondLevelShip(Color.RED));

        p3 = new TestPlayer("shifu", 1, Color.YELLOW);
        players.add(p3);

        Field field8;
        field8 = Player.class.getDeclaredField("ship");
        field8.setAccessible(true);
        field8.set(data.getPlayerByName("shifu"), new TestSecondLevelShip(Color.YELLOW));

        field3 = Hourglass.class.getDeclaredField("period");
        field3.setAccessible(true);
        field3.set(data.getHourglass(), 10000);

        field9 = GameData.class.getDeclaredField("cards");
        field9.setAccessible(true);


        new GameCommandStartGame("ninja").execute(game, proxy);

        Tile tile;

        tile = new Engine(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.ENGINE, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,2), data.getPlayerByName("ninja").getShip());
        tile = new Engine(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.ENGINE, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,3), data.getPlayerByName("ninja").getShip());
        tile = new Engine(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.ENGINE, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,4), data.getPlayerByName("ninja").getShip());
        tile = new CargoHold(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        CargoHold ch = (CargoHold) tile;
        ch.addBox(new Box(BoxType.RED));
        ch.addBox(new Box(BoxType.RED));
        ch.addBox(new Box(BoxType.RED));
        tile.addToShip(new Position(2,2), data.getPlayerByName("ninja").getShip());
        tile = new CargoHold(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        ch = (CargoHold) tile;
        ch.addBox(new Box(BoxType.RED));
        tile.addToShip(new Position(2,4), data.getPlayerByName("ninja").getShip());
        tile = new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        tile.addToShip(new Position(3,1), data.getPlayerByName("ninja").getShip());
        tile = new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        tile.addToShip(new Position(2,5), data.getPlayerByName("ninja").getShip());
        tile = new ShieldGenerator(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.rotateRight();
        tile.addToShip(new Position(3,5), data.getPlayerByName("ninja").getShip());
        tile = new ShieldGenerator(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.rotateLeft();
        tile.addToShip(new Position(2,1), data.getPlayerByName("ninja").getShip());
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(1,2), data.getPlayerByName("ninja").getShip());
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(1,3), data.getPlayerByName("ninja").getShip());
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(1,4), data.getPlayerByName("ninja").getShip());
        tile = new Cannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(0,2), data.getPlayerByName("ninja").getShip());
        tile = new Cannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(0,4), data.getPlayerByName("ninja").getShip());
        new GameCommandShipDone("ninja", 0).execute(game, proxy); //0 3 5 6 starting points
        data.getPlayerByName("ninja").getShip().displayShip();


        tile = new Engine(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.ENGINE, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,2), data.getPlayerByName("fruit").getShip());
        tile = new Engine(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.ENGINE, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,3), data.getPlayerByName("fruit").getShip());
        tile = new Engine(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.ENGINE, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,4), data.getPlayerByName("fruit").getShip());
        tile = new CargoHold(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        ch = (CargoHold) tile;
        ch.addBox(new Box(BoxType.RED));
        ch.addBox(new Box(BoxType.RED));
        ch.addBox(new Box(BoxType.RED));
        tile.addToShip(new Position(2,2), data.getPlayerByName("fruit").getShip());
        tile = new CargoHold(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        ch = (CargoHold) tile;
        ch.addBox(new Box(BoxType.RED));
        tile.addToShip(new Position(2,4), data.getPlayerByName("fruit").getShip());
        tile = new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        tile.addToShip(new Position(3,1), data.getPlayerByName("fruit").getShip());
        tile = new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        tile.addToShip(new Position(2,5), data.getPlayerByName("fruit").getShip());
        tile = new ShieldGenerator(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.rotateRight();
        tile.addToShip(new Position(3,5), data.getPlayerByName("fruit").getShip());
        tile = new ShieldGenerator(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.rotateLeft();
        tile.addToShip(new Position(2,1), data.getPlayerByName("fruit").getShip());
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(1,2), data.getPlayerByName("fruit").getShip());
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(1,4), data.getPlayerByName("fruit").getShip());
        tile = new Cannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(0,2), data.getPlayerByName("fruit").getShip());
        tile = new Cannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(0,4), data.getPlayerByName("fruit").getShip());
        tile = new Cannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(1,1), data.getPlayerByName("fruit").getShip());
        tile = new Cannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(1,3), data.getPlayerByName("fruit").getShip());
        tile = new Cannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(1,5), data.getPlayerByName("fruit").getShip());
        new GameCommandShipDone("fruit", 3).execute(game, proxy); //0 3 5 6 starting points
        data.getPlayerByName("fruit").getShip().displayShip();
    }

    void setCrewForAll() {
        new GameCommandCrewDone("ninja").execute(game, proxy);
        new GameCommandCrewDone("fruit").execute(game, proxy);
        new GameCommandCrewDone("shifu").execute(game, proxy);
    }

    void gamesetup1Player() throws NoSuchFieldException, IOException, IllegalAccessException, ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException, CapacityException, InvalidArgumentException {
        build();

        field = GameController.class.getDeclaredField("game");
        field.setAccessible(true);

        proxy = new PlayerProxyMock(ServerController.getInstance(), new HashSet<String>());
        GameController controller = new GameController(1, 4, "ninja", Color.BLUE, UUID.randomUUID(), proxy);
        game = (Game) field.get(controller);

        field2 = Game.class.getDeclaredField("data");
        field2.setAccessible(true);
        data = (GameData) field2.get(game);

        Field field6;
        field6 = GameData.class.getDeclaredField("players");
        field6.setAccessible(true);
        List<Player> players = (List<Player>) field6.get(data);
        TestPlayer p1 = new TestPlayer("ninja", 1, Color.BLUE);
        players.removeFirst();
        players.add(p1);

        Field field5;
        field5 = Player.class.getDeclaredField("ship");
        field5.setAccessible(true);
        field5.set(data.getPlayerByName("ninja"), new TestSecondLevelShip(Color.BLUE));

        field3 = Hourglass.class.getDeclaredField("period");
        field3.setAccessible(true);
        field3.set(data.getHourglass(), 10000);

        field9 = GameData.class.getDeclaredField("cards");
        field9.setAccessible(true);


        new GameCommandStartGame("ninja").execute(game, proxy);

        Tile tile;

        tile = new Engine(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.ENGINE, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,2), data.getPlayerByName("ninja").getShip());
        tile = new Engine(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.ENGINE, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,3), data.getPlayerByName("ninja").getShip());
        tile = new Engine(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.ENGINE, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(3,4), data.getPlayerByName("ninja").getShip());
        tile = new CargoHold(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        CargoHold ch = (CargoHold) tile;
        ch.addBox(new Box(BoxType.RED));
        ch.addBox(new Box(BoxType.RED));
        ch.addBox(new Box(BoxType.RED));
        tile.addToShip(new Position(2,2), data.getPlayerByName("ninja").getShip());
        tile = new CargoHold(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        ch = (CargoHold) tile;
        ch.addBox(new Box(BoxType.RED));
        tile.addToShip(new Position(2,4), data.getPlayerByName("ninja").getShip());
        tile = new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        tile.addToShip(new Position(3,1), data.getPlayerByName("ninja").getShip());
        tile = new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        tile.addToShip(new Position(2,5), data.getPlayerByName("ninja").getShip());
        tile = new ShieldGenerator(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.rotateRight();
        tile.addToShip(new Position(3,5), data.getPlayerByName("ninja").getShip());
        tile = new ShieldGenerator(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.rotateLeft();
        tile.addToShip(new Position(2,1), data.getPlayerByName("ninja").getShip());
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(1,2), data.getPlayerByName("ninja").getShip());
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(1,3), data.getPlayerByName("ninja").getShip());
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(1,4), data.getPlayerByName("ninja").getShip());
        tile = new Cannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(0,2), data.getPlayerByName("ninja").getShip());
        tile = new Cannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(0,4), data.getPlayerByName("ninja").getShip());

        data.getPlayerByName("ninja").getShip().displayShip();
    }

    @Test
    void contrabbandieri() throws InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException {
        gamesetup();
        actualCard = new ArrayList<>();
        actualCard.add(cards.getFirst());
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);
        //state.checkShips();

        new GameCommandShipDone("shifu", 5).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);

        //setCrewForAll();

        //while(! (field10.get(game) instanceof GameStateCardDecision)){}

        //new GameCommandCannonDone("ninja").execute(game, proxy);

        while(! (field10.get(game) instanceof GameStateLoseCargo)){}

        new GameCommandRemoveBox("ninja", new Position(2,2), 0).execute(game, proxy);
        new GameCommandRemoveBox("ninja", new Position(2,2), 2).execute(game, proxy);
        new GameCommandRemoveBox("ninja", new Position(2,4), 0).execute(game, proxy);

        assertEquals(0, data.getPlayerByName("ninja").getShip().getBoxesToLose());
        assertNull(data.getPlayerByName("ninja").getShip().getCargoHolds().inverseGet(new Position(2,2)).getBoxes()[0]);
        assertNotNull(data.getPlayerByName("ninja").getShip().getCargoHolds().inverseGet(new Position(2,2)).getBoxes()[1]);
        assertNull(data.getPlayerByName("ninja").getShip().getCargoHolds().inverseGet(new Position(2,2)).getBoxes()[2]);

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandSetGainReward("fruit", true).execute(game, proxy);

        while(! (field10.get(game) instanceof GameStateLoadCargo)){}


        assertNull(data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,4)).getBoxes()[1]);
        assertNull(data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,4)).getBoxes()[2]);
        new GameCommandAddBox("fruit", new Position(2,4), 1).execute(game, proxy);
        new GameCommandAddBox("fruit", new Position(2,4), 1).execute(game, proxy);
        assertNotNull(data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,2)).getBoxes()[0]);
        assertNotNull(data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,2)).getBoxes()[1]);
        assertNotNull(data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,2)).getBoxes()[2]);
        assertNotNull(data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,4)).getBoxes()[0]);
        assertNotNull(data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,4)).getBoxes()[1]);
        assertNotNull(data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,4)).getBoxes()[2]);

        assertInstanceOf(GameStateLoadCargo.class, field10.get(game));

        new GameCommandLoadCargoDone("fruit").execute(game, proxy);

        Field field11;
        field11 = Board.class.getDeclaredField("boardPositions");
        field11.setAccessible(true);
        List<Player> players = (List<Player>) field11.get(data.getGameBoard());
        assertEquals("fruit", players.get(4).getUsername());    //lost one day for playing the card
        assertEquals("ninja", players.get(0).getUsername());    //lost the card but not days
        assertEquals("shifu", players.get(5).getUsername());    //not affected by card

        assertInstanceOf(GameStateGameOver.class, field10.get(game));
    }

    @Test
    void spazioAperto() throws NoSuchFieldException, InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, InvalidArgumentException, IllegalAccessException {
        gamesetup();
        actualCard = new ArrayList<>();
        actualCard.add(cards.get(1));
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);
        //state.checkShips();

        new GameCommandShipDone("shifu", 5).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);

        //setCrewForAll();

        //open space: engines => + days
        //decisions about engines for everyone

       /* while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandEngineDone("ninja").execute(game, proxy);
        //no double engines, so ninja goes on

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandEngineDone("fruit").execute(game, proxy);
        //same for fruit, no Doubles

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandEngineDone("shifu").execute(game, proxy);
        //same for shifu


        */

        Field field11, field12;
        field11 = Board.class.getDeclaredField("boardPositions");
        field11.setAccessible(true);
        List<Player> players = (List<Player>) field11.get(data.getGameBoard());
        assertEquals("fruit", players.get(0).getUsername());    //gained 3 days
        assertEquals("ninja", players.get(21).getUsername());    //gained 3 days
        assertFalse(data.getPlayerByName("shifu").isAlive());    //no engines, dead

        field12 = Board.class.getDeclaredField("deadPlayers");
        field12.setAccessible(true);
        List<Player> deadPlayers = (List<Player>) field12.get(data.getGameBoard());
        assertEquals("shifu", deadPlayers.get(0).getUsername());

        assertInstanceOf(GameStateGameOver.class, field10.get(game));
    }

    @Test
    void pioggiaMeteoriti() throws InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException {
        gamesetup();
        actualCard = new ArrayList<>();
        actualCard.add(cards.get(2));
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);
        //state.checkShips();

        new GameCommandShipDone("shifu", 5).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);



        //setCrewForAll();

        //pioggia meteoriti: overrided rolldice on player(Test), shoot coming always in the same row/column
        //big TOP, small LEFT, small RIGHT

        //while(! (field10.get(game) instanceof GameStateCardDecision)){}

        //new GameCommandCannonDone("ninja").execute(game, proxy);    //for the big meteorite, but ninja has no double cannon so he takes the shot
        //while(! (field10.get(game) instanceof GameStateCardDecision)){}
        //new GameCommandCannonDone("fruit").execute(game, proxy);    //for the big meteorite, but fruit has no double cannon. He has single cannon in position, so he shouldn't take the shot

        /* this is not necessary because shifu doesn't have enough batteries */
        //while(! (field10.get(game) instanceof GameStateCardDecision)){}
        //new GameCommandCannonDone("shifu").execute(game, proxy);    //for the big meteorite, but shifu has no double cannon so he takes the shot AND HE DIES

        //all decisions for the first shot, so:
        assertNull(data.getPlayerByName("ninja").getShip().getTiles()[1][3]); //destroyed for ninja
        assertNotNull(data.getPlayerByName("fruit").getShip().getTiles()[1][3]); //not destroyed for fruit
        assertNull(data.getPlayerByName("shifu").getShip().getTiles()[2][3]);   //destroyed for shifu
        Field field11, field12;
        field12 = Board.class.getDeclaredField("deadPlayers");
        field12.setAccessible(true);
        List<Player> deadPlayers = (List<Player>) field12.get(data.getGameBoard());
        assertEquals("shifu", deadPlayers.get(0).getUsername());


        while(! (field10.get(game) instanceof GameStateShieldDecision)){}
        //ready for the second shot: LEFT SMALL
        new GameCommandActivateShield("ninja", new Position(2,1), new Position(3,1)).execute(game, proxy);
        while(! (field10.get(game) instanceof GameStateShieldDecision)){}
        new GameCommandShieldDone("ninja").execute(game, proxy);        //ninja covers
        while(! (field10.get(game) instanceof GameStateShieldDecision)){}
        new GameCommandShieldDone("fruit").execute(game, proxy);        //fruit chooses to take the shot

        assertNotNull(data.getPlayerByName("ninja").getShip().getTiles()[2][1]);
        assertNull(data.getPlayerByName("fruit").getShip().getTiles()[2][1]);

        while(! (field10.get(game) instanceof GameStateShieldDecision)){}
        //ready for the third shot: SMALL RIGHT
        new GameCommandShieldDone("ninja").execute(game, proxy);        //ninja takes the shot
        while(! (field10.get(game) instanceof GameStateShieldDecision)){}
        new GameCommandShieldDone("fruit").execute(game, proxy);        //fruit takes the shot

        assertNull(data.getPlayerByName("ninja").getShip().getTiles()[2][5]);
        assertNull(data.getPlayerByName("fruit").getShip().getTiles()[2][5]);

        assertInstanceOf(GameStateGameOver.class, field10.get(game));
    }

    @Test
    void polvereStellare() throws InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException {
        gamesetup();
        actualCard = new ArrayList<>();
        actualCard.add(cards.get(3));
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);
        //state.checkShips();

        //while(! (field10.get(game) instanceof GameStateSetCrew)){}

        //setCrewForAll();

        new GameCommandShipDone("shifu", 5).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);

        //polvere stellare: exposed side => - 1 day
        //no decisions
        //ninja: 15 exposed sides
        //fruit: 12 exposed sides
        //shifu: 4 exposed sides

        //inverse order:
        //1) shifu 5+4 = 9
        //2) fruit 3+12+1(shifu) = 16
        //3) ninja 0+15+1(fruit)+1(shifu) = 17

        while(! (field10.get(game) instanceof GameStateGameOver)){}

        Field field11, field12;
        field11 = Board.class.getDeclaredField("boardPositions");
        field11.setAccessible(true);
        List<Player> players = (List<Player>) field11.get(data.getGameBoard());
        assertEquals("fruit", players.get(16).getUsername());    //lost 13 days
        assertEquals("ninja", players.get(17).getUsername());    //lost 17 days
        assertEquals("shifu", players.get(9).getUsername());    //lost 4 days

        assertEquals("shifu", data.getGameBoard().getTop4Players(data.getPlayerByName("shifu")).getFirst().getUsername());
        assertEquals("fruit", data.getGameBoard().getTop4Players(data.getPlayerByName("shifu")).get(1).getUsername());
        assertEquals("ninja", data.getGameBoard().getTop4Players(data.getPlayerByName("shifu")).get(2).getUsername());

        assertInstanceOf(GameStateGameOver.class, field10.get(game));
    }


    @Test
    void pianeti() throws InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException {
        gamesetup();
        actualCard = new ArrayList<>();
        actualCard.add(cards.get(4));
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);
        //state.checkShips();

        //while(! (field10.get(game) instanceof GameStateSetCrew)){}

        //setCrewForAll();

        new GameCommandShipDone("shifu", 5).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandPlanetDecision(-1, "ninja").execute(game, proxy);  //ninja chooses to ignore the card

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandPlanetDecision(0, "fruit").execute(game, proxy);   //fruit lands on red red

        while(! (field10.get(game) instanceof GameStateLoadCargo)){}

        new GameCommandAddBox("fruit", new Position(2,4), 0).execute(game, proxy); //fruit chooses to pick only one of the two red boxes

        while(! (field10.get(game) instanceof GameStateLoadCargo)){}

        new GameCommandLoadCargoDone("fruit").execute(game, proxy);

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandPlanetDecision(1, "shifu").execute(game, proxy);   //shifu, even without cargos, lands on red blue blue

        while(! (field10.get(game) instanceof GameStateLoadCargo)){}

        new GameCommandLoadCargoDone("shifu").execute(game, proxy); //shifu cannot do anything else, no cargos

        assertEquals(BoxType.RED, data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,4)).getBoxes()[0].getType());       //first box added in setup
        assertEquals(BoxType.RED, data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,4)).getBoxes()[1].getType());       //second box added from planet card

        assertInstanceOf(GameStateGameOver.class, field10.get(game));



    }

    @Test
    void zonaDiGuerra() throws InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException {
        gamesetup();
        actualCard = new ArrayList<>();
        actualCard.add(cards.get(5));
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);
        //state.checkShips();

       // while(! (field10.get(game) instanceof GameStateSetCrew)){}

      //  setCrewForAll();

        new GameCommandShipDone("shifu", 5).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);

        /*new GameCommandCannonDone("ninja").execute(game, proxy);
        while(! (field10.get(game) instanceof GameStateCardDecision)){}
        new GameCommandCannonDone("shifu").execute(game, proxy);
        while(! (field10.get(game) instanceof GameStateCardDecision)){}
        new GameCommandCannonDone("fruit").execute(game, proxy);
        while(! (field10.get(game) instanceof GameStateCardDecision)){}
        new GameCommandEngineDone("ninja").execute(game, proxy);
        while(! (field10.get(game) instanceof GameStateCardDecision)){}
        new GameCommandEngineDone("shifu").execute(game, proxy);
        while(! (field10.get(game) instanceof GameStateCardDecision)){}
        new GameCommandEngineDone("fruit").execute(game, proxy);*/

        //shifu has fewer engines, crew and cannons than everyone else. First of all, he loses 3 days for the crew. Then, he loses 2 crew for the engines => he dies. The third effect (cannon) should be applied to ninja.

        while(! (field10.get(game) instanceof GameStateCrewDecision)){}

        Field field11, field12;
        field11 = Board.class.getDeclaredField("boardPositions");
        field11.setAccessible(true);
        List<Player> players = (List<Player>) field11.get(data.getGameBoard());
        assertEquals("shifu", players.get(8).getUsername());    //lost 3 days

        new GameCommandRemoveCrew("shifu", new Position(2,3), 2).execute(game, proxy);

        assertFalse(data.getPlayerByName("shifu").isAlive());       //shifu dies, no more crew

        data.getPlayerByName("ninja").getShip().displayShip();

        while(! (field10.get(game) instanceof GameStateShieldDecision)){}

        new GameCommandActivateShield("ninja", new Position(3,5), new Position(3,1)).execute(game, proxy);
        new GameCommandShieldDone("ninja").execute(game, proxy);


        assertNull(data.getPlayerByName("ninja").getShip().getTiles()[3][3]); //only one destroyed. Small shot covered with shield successfully
        assertNotNull(data.getPlayerByName("fruit").getShip().getTiles()[3][3]); //not destroyed for fruit
        assertNotNull(data.getPlayerByName("shifu").getShip().getTiles()[2][3]);

        players = (List<Player>) field11.get(data.getGameBoard());
        assertEquals("ninja", players.get(0).getUsername());
        assertEquals("fruit", players.get(3).getUsername());

        assertInstanceOf(GameStateGameOver.class, field10.get(game));
    }

    @Test
    void zonaDiGuerra1Player() throws InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException {
        gamesetup1Player();
        actualCard = new ArrayList<>();
        actualCard.add(cards.get(5));
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);
        //state.checkShips();

        //while(! (field10.get(game) instanceof GameStateSetCrew)){}

        //setCrewForAll();
        new GameCommandShipDone("ninja", 0).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);

        assertInstanceOf(GameStateGameOver.class, field10.get(game));   //check skip: already game over; NO card decision => no crew loss && no shots for ninja

        Field field11, field12;
        field11 = Board.class.getDeclaredField("boardPositions");
        field11.setAccessible(true);
        List<Player> players = (List<Player>) field11.get(data.getGameBoard());
        assertEquals("ninja", players.get(0).getUsername());    //check skip: no days lost

    }

    @Test
    void naveAbbandonata() throws InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException {
        gamesetup();
        actualCard = new ArrayList<>();
        actualCard.add(cards.get(6));
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);
        //state.checkShips();

        //while(! (field10.get(game) instanceof GameStateSetCrew)){}

        //setCrewForAll();

        new GameCommandShipDone("shifu", 5).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);

        //nave abbandonata: first player who accepts and has at least 3 (+1, unless he dies) crew, plays the card

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandSetGainReward("ninja", false).execute(game, proxy);   //ninja refuses

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandSetGainReward("fruit", true).execute(game, proxy);    //fruit accepts

        while(! (field10.get(game) instanceof GameStateCrewDecision)){} //fruit needs to declare where to lose crew

        new GameCommandRemoveCrew("fruit", new Position(1,2 ), 2).execute(game, proxy);
        new GameCommandRemoveCrew("fruit", new Position(1, 4),1).execute(game, proxy);

        assertEquals(4, data.getPlayerByName("fruit").getCredits());

        Field field11;
        field11 = Board.class.getDeclaredField("boardPositions");
        field11.setAccessible(true);
        List<Player> players = (List<Player>) field11.get(data.getGameBoard());
        assertEquals("fruit", players.get(4).getUsername());

        assertInstanceOf(GameStateGameOver.class, field10.get(game));
    }

    @Test
    void stazioneAbbadonata() throws InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException {
        gamesetup();
        actualCard = new ArrayList<>();
        actualCard.add(cards.get(7));
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);
        //state.checkShips();

        //while(! (field10.get(game) instanceof GameStateSetCrew)){}

        //setCrewForAll();

        new GameCommandShipDone("shifu", 5).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);

        //staz abbandonata: first player who accepts and has at least 5 (not +1, because he does not lose crew with this card) crew, plays the card and gains green, yellow box but loses 1 day

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandSetGainReward("ninja", false).execute(game, proxy);      //ninja refuses

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandSetGainReward("fruit", true).execute(game, proxy);       //fruit accepts

        while(! (field10.get(game) instanceof GameStateLoadCargo)){}

        new GameCommandAddBox("fruit", new Position(2,4), 1).execute(game, proxy); //fruit adds the green one
        new GameCommandLoadCargoDone("fruit").execute(game, proxy);

        assertEquals(BoxType.RED, data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,4)).getBoxes()[0].getType());       //first box added in setup
        assertEquals(BoxType.GREEN, data.getPlayerByName("fruit").getShip().getCargoHolds().inverseGet(new Position(2,4)).getBoxes()[1].getType());

        Field field11, field12;
        field11 = Board.class.getDeclaredField("boardPositions");
        field11.setAccessible(true);
        List<Player> players = (List<Player>) field11.get(data.getGameBoard());
        assertEquals("fruit", players.get(4).getUsername());    //lost 1 day
        assertEquals("ninja", players.get(0).getUsername());    //lost 0 days
        assertEquals("shifu", players.get(5).getUsername());    //lost 0 days

        //shifu does not decide anything because fruit already accepted to play the card

        assertInstanceOf(GameStateGameOver.class, field10.get(game));
    }

    @Test
    void epidemia() throws InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException {
        gamesetup();
        actualCard = new ArrayList<>();
        actualCard.add(cards.get(8));
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);
        //state.checkShips();

        //while(! (field10.get(game) instanceof GameStateSetCrew)){}

        //setCrewForAll();

        new GameCommandShipDone("shifu", 5).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);

        //epidemia: no decisions, should be applied to the first player? idk! //TODO primo giocatore e basta o tutti? da regole sembra solo primo, ma non molto chiaro [FATTO]

        assertEquals(1, data.getPlayerByName("ninja").getShip().getCabins().inverseGet(new Position(1, 2)).getCrew());
        assertEquals(1, data.getPlayerByName("ninja").getShip().getCabins().inverseGet(new Position(1, 3)).getCrew());
        assertEquals(1, data.getPlayerByName("ninja").getShip().getCabins().inverseGet(new Position(1, 4)).getCrew());
        assertEquals(1, data.getPlayerByName("ninja").getShip().getCabins().inverseGet(new Position(2, 3)).getCrew());

        assertEquals(2, data.getPlayerByName("fruit").getShip().getCabins().inverseGet(new Position(1, 2)).getCrew());
        assertEquals(2, data.getPlayerByName("fruit").getShip().getCabins().inverseGet(new Position(1, 4)).getCrew());
        assertEquals(2, data.getPlayerByName("fruit").getShip().getCabins().inverseGet(new Position(2, 3)).getCrew());

        assertEquals(2, data.getPlayerByName("shifu").getShip().getCabins().inverseGet(new Position(2, 3)).getCrew());

        assertInstanceOf(GameStateGameOver.class, field10.get(game));
    }

    @Test
    void schiavisti() throws InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException {
        gamesetup();
        actualCard = new ArrayList<>();
        actualCard.add(cards.get(9));
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);
        //adding a double cannon to fruit to reach 7
        Tile tile = new DoubleCannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2,0), data.getPlayerByName("fruit").getShip());

        //state.checkShips();

        //while(! (field10.get(game) instanceof GameStateSetCrew)){}

        //setCrewForAll();

        new GameCommandShipDone("shifu", 5).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);

        //schiavisti: in order, the first who has at least 7 cannon power AND wants to gain the reward, gains 8 credits but loses 2 days. If he doesn't want the reward, the card is defeated anyway and no one will be afflicted by it.
        //if u lose, they rape 4 crew



        //ninja is defeated
        while(! (field10.get(game) instanceof GameStateCrewDecision)){}

        new GameCommandRemoveCrew("ninja", new Position(1,2), 2).execute(game,proxy);        //TODO ...if i remove from the central cabin??
        new GameCommandRemoveCrew("ninja", new Position(1,3), 2).execute(game,proxy);

        while(! (field10.get(game) instanceof GameStateCannonDecision)){}

        new GameCommandActivateDoubleCannon("fruit", new Position(2,0), new Position(3,1)).execute(game,proxy);
        while(! (field10.get(game) instanceof GameStateCannonDecision)){}
        new GameCommandCannonDone("fruit").execute(game,proxy);     //he skips the card, draw in cannon power


        while(! (field10.get(game) instanceof GameStateCrewDecision)){}         //decision for fruit that loses crew and then he dies

        new GameCommandRemoveCrew("shifu", new Position(2,3), 2).execute(game,proxy);

        assertEquals(2, data.getPlayerByName("fruit").getShip().getBatteryComponents().inverseGet(new Position(3,1)).getRemainingBatteries());
        assertEquals(0, data.getPlayerByName("fruit").getCredits());

        Field field11, field12;
        field11 = Board.class.getDeclaredField("boardPositions");
        field11.setAccessible(true);
        List<Player> players = (List<Player>) field11.get(data.getGameBoard());
        assertEquals("fruit", players.get(3).getUsername());    //lost 1 day
        assertEquals("ninja", players.get(0).getUsername());    //lost 0 days

        assertFalse(data.getPlayerByName("shifu").isAlive());

        assertInstanceOf(GameStateGameOver.class, field10.get(game));
    }

    @Test
    void pirati() throws InvalidArgumentException, ResourceNotFoundException, CapacityException, InvalidArgumentException, IOException, NoSuchFieldException, InvalidArgumentException, IllegalAccessException {
       /* gamesetup();
        actualCard = new ArrayList<>();
        actualCard.add(cards.get(10));
        field9.set(data, actualCard);

        Field field10;
        field10 = Game.class.getDeclaredField("state");
        field10.setAccessible(true);
        //GameStateCheckShips state = (GameStateCheckShips) field10.get(game);

        //adding a double cannon to fruit to reach 7
        Tile tile = new DoubleCannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2,0), data.getPlayerByName("fruit").getShip());

        //state.checkShips();

        //while(! (field10.get(game) instanceof GameStateSetCrew)){}

        //setCrewForAll();

        new GameCommandShipDone("shifu", 5).execute(game, proxy); //0 3 5 6 starting points

        while(! (field10.get(game) instanceof GameStateDrawCard)){}

        new GameCommandPlayDrawnCard("ninja").execute(game, proxy);

        //pirati: in order, the first who has at least 6 cannon power AND wants to gain the reward, gains 7 credits but loses 2 days. If he doesn't want the reward, the card is defeated anyway and no one will be afflicted by it.
        //if u lose, from TOP: big shoot, small shoot, big shoot

        //ninja is defeated

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandActivateDoubleCannon("fruit", new Position(2,0), new Position(3,1)).execute(game,proxy);
        while(! (field10.get(game) instanceof GameStateCardDecision)){}
        new GameCommandCannonDone("fruit").execute(game,proxy);     //he defeats the card, more cannon power

        while(! (field10.get(game) instanceof GameStateCardDecision)){}

        new GameCommandSetGainReward("fruit", true).execute(game,proxy);

        while(! (field10.get(game) instanceof GameStateCardDecision)){} //ninja has to defend himself

        new GameCommandActivateShield("ninja", new Position(3, 4), new Position(3,1)).execute(game,proxy);
        new GameCommandShieldDone("ninja").execute(game,proxy);

        //assertInstanceOf(GameStateGameOver.class, field10.get(game));

        assertNull(data.getPlayerByName("ninja").getShip().getTiles()[1][3]);
        assertNull(data.getPlayerByName("ninja").getShip().getTiles()[2][3]);

        System.out.println("[SHIP HERE]");
        data.getPlayerByName("fruit").getShip().displayShip();

        assertEquals(7, data.getPlayerByName("fruit").getCredits());

        Field field11, field12;
        field11 = Board.class.getDeclaredField("boardPositions");
        field11.setAccessible(true);
        List<Player> players = (List<Player>) field11.get(data.getGameBoard());
        assertEquals("fruit", players.get(6).getUsername());    //lost 2 days + 1 bc of shifu
        assertEquals("ninja", players.get(0).getUsername());    //lost 0 days
        assertEquals("shifu", players.get(5).getUsername());    //lost 0 days

        assertInstanceOf(GameStateGameOver.class, field10.get(game));


        */
    }

}