package org.example.gc03.Model.GameStates;

import org.example.gc03.Controller.PlayerProxyEventListener;
import org.example.gc03.Controller.VirtualView.PlayerProxyMock;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Model.*;
import org.example.gc03.Model.Save.GameSaver;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.TestSecondLevelShip;
import org.example.gc03.TestTutorialShip;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
class GameStateShipBuildingTest {

    Game game;
    GameStateLobby lobby;
    Field field;
    Field field2;
    GameData gd;
    GameStateShipBuilding shipbuilding;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException, InvalidArgumentException, ResourceNotFoundException, IOException {
        game = new Game(0, 3, UUID.randomUUID(), new GameSaver("src/test/java/org/example/gc03/Model/Saves/testSave.json")); //creates data and state, initialized to state lobby
        field = Game.class.getDeclaredField("state");
        field.setAccessible(true);
        lobby = (GameStateLobby) field.get(game);

        field2 = Game.class.getDeclaredField("data");
        field2.setAccessible(true);
        gd = (GameData) field2.get(game);
        lobby.joinGame("ninja",Color.BLUE, new PlayerProxyEventListener(new PlayerProxyMock(null, new HashSet<String>())));
        lobby.joinGame("fruit", Color.RED, new PlayerProxyEventListener(new PlayerProxyMock(null, new HashSet<String>())));

        Field field0;
        field0 = Player.class.getDeclaredField("ship");
        field0.setAccessible(true);
        field0.set(gd.getPlayerByName("ninja"), new TestTutorialShip(Color.BLUE));

        lobby.joinGame("shifu", Color.YELLOW, new PlayerProxyEventListener(new PlayerProxyMock(null, new HashSet<String>())));
        assertInstanceOf(GameStateShipBuilding.class, field.get(game));
        shipbuilding = (GameStateShipBuilding) field.get(game);
    }

    void setUp2() throws NoSuchFieldException, IllegalAccessException, InvalidArgumentException, ResourceNotFoundException, IOException {
        game =  new Game(1, 3, UUID.randomUUID(), new GameSaver("src/test/java/org/example/gc03/Model/Saves/testSave.json")); //creates data and state, initialized to state lobby
        field = Game.class.getDeclaredField("state");
        field.setAccessible(true);
        lobby = (GameStateLobby) field.get(game);

        field2 = Game.class.getDeclaredField("data");
        field2.setAccessible(true);
        gd = (GameData) field2.get(game);
        lobby.joinGame("ninja", Color.BLUE, new PlayerProxyEventListener(new PlayerProxyMock(null, new HashSet<String>())));
        lobby.joinGame("fruit", Color.RED, new PlayerProxyEventListener(new PlayerProxyMock(null, new HashSet<String>())));

        Field field0;
        field0 = Player.class.getDeclaredField("ship");
        field0.setAccessible(true);
        field0.set(gd.getPlayerByName("ninja"), new TestSecondLevelShip(Color.BLUE));

        lobby.joinGame("shifu", Color.YELLOW, new PlayerProxyEventListener(new PlayerProxyMock(null, new HashSet<String>())));
        assertInstanceOf(GameStateShipBuilding.class, field.get(game));
        shipbuilding = (GameStateShipBuilding) field.get(game);
    }

    @Test
    void onTimerExpired() throws IllegalAccessException {
        try {
            shipbuilding.onTimerExpired();
        }catch (Exception e){
            //
        }
        //assertInstanceOf(GameStateCheckShips.class, field.get(game));
    }

    @Test
    void pickHiddenTile() throws Exception {
        //checks the pick from hidden tiles phase for a player, ensuring he can perform only certain actions
        Tile tile;
        gd.getHiddenTiles().clear();
        try{
            tile = shipbuilding.pickHiddenTile("ninja");
        }catch(ResourceNotFoundException e){
            System.out.println("hidden empty caught correctly");
        }

        setUp();

        tile = shipbuilding.pickHiddenTile("ninja");
        assertEquals(gd.getPlayerByName("ninja").getPickedTile(), tile);

        try{
            tile = shipbuilding.pickHiddenTile("ninja");
        }catch(IllegalStateException e){
            System.out.println("already picked caught correctly");
        }

        shipbuilding.setShipDone("ninja");
        try{
            tile = shipbuilding.pickHiddenTile("ninja");
        }catch(ShipDoneException e){
            System.out.println("ship done caught correctly");
        }

    }

    @Test
    void pickRevealedTile() throws Exception {
        //checks the pick from revealed tiles phase for a player, ensuring he can perform only certain actions
        Tile tile;
        try{
            shipbuilding.pickRevealedTile("ninja", 1);
        }catch(ResourceNotFoundException e){
            System.out.println("revealed empty caught correctly");
        }

        tile = shipbuilding.pickHiddenTile("ninja");
        shipbuilding.discardTile("ninja");
        tile = shipbuilding.pickHiddenTile("ninja");

        try{
            shipbuilding.pickRevealedTile("ninja", 1);
        }catch(IllegalStateException e){
            System.out.println("already picked caught correctly");
        }

        shipbuilding.discardTile("ninja");

        try{
            shipbuilding.pickRevealedTile("ninja", 6);
        }catch(ResourceNotFoundException e){
            System.out.println("invalid index caught correctly");
        }

        shipbuilding.pickRevealedTile("ninja", 1);
        assertEquals(tile, gd.getPlayerByName("ninja").getPickedTile());

        shipbuilding.setShipDone("ninja");
        try{
            shipbuilding.pickRevealedTile("ninja", 0);
        }catch(ShipDoneException e){
            System.out.println("ship done caught correctly");
        }

    }

    @Test
    void pickFromBench() throws Exception{
        //checks the pick from benched tiles phase for a player, ensuring he can perform only certain actions
        try{
            shipbuilding.pickFromBench("ninja", 1);
        }catch(ResourceNotFoundException e){
            System.out.println("no bench caught correctly");
        }


        setUp2();

        Tile tile;
        try{
            shipbuilding.pickFromBench("ninja", 1);
        }catch(CapacityException e){
            System.out.println("bench empty caught correctly");
        }

        tile = shipbuilding.pickHiddenTile("ninja");

        try{
            shipbuilding.pickFromBench("ninja", 0);
        }catch(IllegalStateException e){
            System.out.println("already picked caught correctly");
        }

        shipbuilding.putInBench("ninja");

        try{
            shipbuilding.pickFromBench("ninja", 6);
        }catch(IndexOutOfBoundsException e){
            System.out.println("invalid index caught correctly");
        }

        shipbuilding.pickFromBench("ninja", 0);
        assertEquals(tile, gd.getPlayerByName("ninja").getPickedTile());

        shipbuilding.setShipDone("ninja");
        try{
            shipbuilding.pickFromBench("ninja", 0);
        }catch(ShipDoneException e){
            System.out.println("ship done caught correctly");
        }
    }

    @Test
    void discardTile() throws Exception {
        //tests the discard tile phase, ensuring the wrong actions are correctly handled
        Tile tile;
        tile = shipbuilding.pickHiddenTile("ninja");
        shipbuilding.discardTile("ninja");
        assertEquals(tile, gd.getRevealedTiles().getFirst());

        try{
            shipbuilding.discardTile("ninja");
        }catch (IllegalStateException e){
            System.out.println("not picked caught correctly");
        }
    }

    @Test
    void putInBench() throws Exception {
        //tests the benching phase, ensuring illegal actions are handled
        try{
            shipbuilding.putInBench("ninja");
        }catch(ResourceNotFoundException e){
            System.out.println("no bench caught correctly");
        }


        setUp2();


        Tile tile;
        try{
            shipbuilding.putInBench("ninja");
        }catch (IllegalStateException e){
            System.out.println("not picked caught correctly");
        }

        tile = shipbuilding.pickHiddenTile("ninja");
        shipbuilding.putInBench("ninja");
        assertEquals(tile, gd.getPlayerByName("ninja").getShip().getBenchedTiles().getFirst());
        tile = shipbuilding.pickHiddenTile("ninja");
        shipbuilding.putInBench("ninja");
        assertEquals(tile, gd.getPlayerByName("ninja").getShip().getBenchedTiles().get(1));
        tile = shipbuilding.pickHiddenTile("ninja");

        try{
            shipbuilding.putInBench("ninja");
        }catch(CapacityException e){
            System.out.println("full bench caught correctly");
        }
    }

    @Test
    void addTile() throws Exception {
        //tests the addition to the ship phase, ensuring that illegal actions are correctly handled
        try{
            shipbuilding.addTile("ninja", new Position(2, 1));
        }catch (IllegalStateException e){
            System.out.println("not picked caught correctly");
        }
        Tile tile;
        tile = shipbuilding.pickHiddenTile("ninja");

        shipbuilding.addTile("ninja", new Position(2, 1));
        assertEquals(tile, gd.getPlayerByName("ninja").getShip().getTiles()[2][1]);

        tile = shipbuilding.pickHiddenTile("ninja");
        try{
            shipbuilding.addTile("ninja", new Position(2, 1));
        }catch (IllegalStateException e){
            System.out.println("already taken caught correctly");
        }

    }

    @Test
    void removeLastAddedTile() throws Exception {
        //tests the remotion from ship phase for a player, ensuring that the illegal actions are handled
        try{
            shipbuilding.removeLastAddedTile("ninja");
        }catch (IllegalStateException e){
            System.out.println("player hasn't placed a tile yet caught correctly");
        }
        Tile tile;
        tile = shipbuilding.pickHiddenTile("ninja");
        shipbuilding.addTile("ninja", new Position(2, 1));
        shipbuilding.removeLastAddedTile("ninja");

        assertNull(gd.getPlayerByName("ninja").getShip().getTiles()[2][1]);

        try{
            shipbuilding.addTile("ninja", new Position(2, 1));
            tile = shipbuilding.pickHiddenTile("ninja");
            shipbuilding.removeLastAddedTile("ninja");
        }catch (IllegalStateException e){
            System.out.println("new pick caught correctly");
        }
    }

    @Test
    void rotateTileLeft() throws Exception {
        //tests the rotation of -90 degrees of a tile phase, ensuring illegal actions are handled correctly
        try{
            shipbuilding.rotateTileLeft("ninja");
        }catch (IllegalStateException e){
            System.out.println("not picked caught correctly");
        }

        Tile tile;
        tile = shipbuilding.pickHiddenTile("ninja");
        shipbuilding.rotateTileLeft("ninja");
        assertEquals(Orientation.RIGHT, gd.getPlayerByName("ninja").getPickedTile().getOrientation());
    }

    @Test
    void rotateTileRight() throws Exception {
        //tests the rotation of 90 degrees of a tile phase, ensuring illegal actions are handled correctly
        try{
            shipbuilding.rotateTileRight("ninja");
        }catch (IllegalStateException e){
            System.out.println("not picked caught correctly");
        }

        Tile tile;
        tile = shipbuilding.pickHiddenTile("ninja");
        shipbuilding.rotateTileRight("ninja");
        assertEquals(Orientation.LEFT, gd.getPlayerByName("ninja").getPickedTile().getOrientation());
    }

    @Test
    void displayShip() throws InvalidArgumentException, ResourceNotFoundException {
        //debug method
        shipbuilding.displayShip("ninja");
        assertTrue(true);
    }

    @Test
    void lookAtDeck() throws Exception {
        //tests the illegal actions of looking at decks
        try{
            shipbuilding.lookAtDeck("ninja", 1);
        }catch (InvalidArgumentException e){
            System.out.println("invalid level caught correctly");
        }

        setUp2();

        try{
            shipbuilding.lookAtDeck("ninja", 3);
        }catch (InvalidArgumentException e){
            System.out.println("invalid deck index caught correctly");
        }


        try{
            shipbuilding.lookAtDeck("ninja", 1);

            shipbuilding.pickHiddenTile("ninja");
            shipbuilding.lookAtDeck("ninja", 1);
        }catch (IllegalStateException e){
            System.out.println("has picked caught correctly");
        }
    }

    @Test
    void checkAllShipDone() throws ResourceNotFoundException {
        //tests the correct check of the ship done declarations
        assertFalse(shipbuilding.checkAllShipDone());
        shipbuilding.setShipDone("ninja");
        shipbuilding.setShipDone("fruit");
        //shipbuilding.setShipDone("shifu");
        assertFalse(shipbuilding.checkAllShipDone());
        shipbuilding.setShipDone("shifu");
        assertTrue(shipbuilding.checkAllShipDone());
    }

    @Test
    void setShipDone() throws Exception {
        //checks the correct handling of the declaration of a ship done for a single player
        Tile tile;
        tile = shipbuilding.pickHiddenTile("ninja");

        shipbuilding.setShipDone("ninja");
        assertTrue(gd.getPlayerByName("ninja").getShipDone());
        assertEquals(tile, gd.getPlayerByName("ninja").getShip().getDestroyedTiles().getFirst());
    }

    @Test
    void addPlayer() throws Exception {
        //checks the correct addition to the gameboard and checks for the illegal action
        shipbuilding.addPlayer("ninja", 0);
        //no assert because calls a method already tested
        try{
            shipbuilding.addPlayer("fruit", 0);
        }catch (InvalidArgumentException e){
            System.out.println("invalid pos caught correctly");
        }
    }

    @Test
    void startHourglass() throws Exception {
        //checks the hourglass start/restart, but the method is already tested for the hourglass
        setUp2();
        Field field3;
        field3 = Hourglass.class.getDeclaredField("period");
        field3.setAccessible(true);
        field3.set(gd.getHourglass(), 1000);

        while(gd.getHourglass().getUsages() < 2) {
            try {
                shipbuilding.startHourglass("ninja");
            }catch(HourglassException e){
                //caught correctly
            }
        }

        shipbuilding.setShipDone("ninja");
        while(gd.getHourglass().getUsages() != 3) {
            try {
                shipbuilding.startHourglass("ninja");
            }catch(HourglassException e){
                //caught correctly
            }
        }
    }

    @Test
    void displayBoard() {
        shipbuilding.displayBoard();
        assertTrue(true);
    }
}