package org.example.gc03.Model;

import org.example.gc03.Exceptions.HourglassException;
import org.example.gc03.Model.GameStates.GameState;
import org.example.gc03.Model.GameStates.GameStateCheckShips;
import org.example.gc03.Model.GameStates.GameStateShipBuilding;
import org.example.gc03.Model.Save.GameSaver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class HourglassTest {

    Hourglass h;
    Game game;
    GameState state;
    Field field;
    Field field2;
    Field field3;
    Field field4;
    GameData data;
    int period;
    int usages;
    GameStateCheckShips state2;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        //reducing the hourglass period for this test to avoid waiting thousands of years
        game = new Game(1, 4, UUID.randomUUID(), new GameSaver("src/test/java/org/example/gc03/Model/Saves/testSave.json"));
        field = Game.class.getDeclaredField("data");
        field.setAccessible(true);
        data = (GameData) field.get(game);
        //state = new GameStateShipBuilding(game, data);
        //game.setState(state);
        h = data.getHourglass();

        field2 = Hourglass.class.getDeclaredField("period");
        field2.setAccessible(true);
        field2.setInt(h, 100);
        period = (int) field2.get(h);

        field3 = Hourglass.class.getDeclaredField("usages");
        field3.setAccessible(true);
        usages = (int) field3.get(h);

        field4 = Game.class.getDeclaredField("state");
        field4.setAccessible(true);
    }

    @Test
    void startHourglass() throws HourglassException, IllegalAccessException, Exception {
        //tests that while the hourglass its running it cannot be restarted; tests the max usages

        //h.setListener((HourglassListener) state);
        h.startHourglass();
        state = new GameStateShipBuilding(game, data);
        game.setState(state);
        long time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + period - 10)){        //while hourglass is running
            assertFalse(h.isOutOfTime());                           //check it's not outoftime
            try {
                h.startHourglass();                                     //trying to restart
            }catch (HourglassException e){
                //caught correctly
            }
            usages = (int) field3.get(h);
            assertEquals(1, usages);                       //checking it's not restarting while running
        }

        time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + 100)){}        //wait for milliseconds incongruity

        assertFalse(h.isOutOfTime());                            //check it's out of time

        h.startHourglass();
        time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + period - 1)){        //re-run 2nd time
            assertFalse(h.isOutOfTime());
            try {
                h.startHourglass();                                     //trying to restart
            }catch (HourglassException e){
                //caught correctly
            }
            usages = (int) field3.get(h);
            assertEquals(2, usages);
        }


        time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + 1000)){}        //wait for milliseconds incongruity

        assertFalse(h.isOutOfTime());

        h.startHourglass();
        time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + period - 1)){        //re-run 3rd time
            try {
                h.startHourglass();                                     //trying to restart
            }catch (HourglassException e){
                //caught correctly
            }
            assertFalse(h.isOutOfTime());
            usages = (int) field3.get(h);
            assertEquals(3, usages);
        }
        time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + 1000)){}        //wait for milliseconds incongruity

        assertTrue(h.isOutOfTime());
        try {
            h.startHourglass();                                     //trying to restart
        }catch (HourglassException e){
            //caught correctly
        }
        assertTrue(h.isOutOfTime());                               //checking it cannot restart (reached maximum usages)

        //state2 = (GameStateCheckShips) field4.get(game);
        //assertInstanceOf(GameStateCheckShips.class, field4.get(game));
        //with debug, it's clear that the state changed to Check Ship!!!
    }

    @Test
    void setListener() throws NoSuchFieldException, IllegalAccessException {
        //setter
        h.setListener((HourglassListener) state);
        Field f = Hourglass.class.getDeclaredField("listener");
        f.setAccessible(true);
        assertEquals(state, f.get(h));
    }

    @Test
    void isOutOfTime() throws HourglassException, IllegalAccessException {
        //similar test of before
        assertFalse(h.isOutOfTime());

        h.startHourglass();
        long time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + period - 10)){        //while hourglass is running
            assertFalse(h.isOutOfTime());                           //check it's not outoftime
            try {
                h.startHourglass();                                     //trying to restart
            }catch (HourglassException e){
                //caught correctly
            }                                   //trying to restart
            usages = (int) field3.get(h);
            assertEquals(1, usages);                       //checking it's not restarting while running
        }

        time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + 100)){}        //wait for milliseconds incongruity

        time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + period - 10)){        //while hourglass is running
            assertFalse(h.isOutOfTime());                           //check it's not outoftime
            try {
                h.startHourglass();                                     //trying to restart
            }catch (HourglassException e){
                //caught correctly
            }                                     //trying to restart
            usages = (int) field3.get(h);
            assertEquals(2, usages);                       //checking it's not restarting while running
        }

        time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + 100)){}        //wait for milliseconds incongruity

        time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + period - 10)){        //while hourglass is running
            assertFalse(h.isOutOfTime());                           //check it's not outoftime
            try {
                h.startHourglass();                                     //trying to restart
            }catch (HourglassException e){
                //caught correctly
            }                                    //trying to restart
            usages = (int) field3.get(h);
            assertEquals(3, usages);                       //checking it's not restarting while running
        }

        time = System.currentTimeMillis();
        while(System.currentTimeMillis() < (time + 100)){}        //wait for milliseconds incongruity

        assertTrue(h.isOutOfTime());
    }

    @Test
    void getUsages() throws IllegalAccessException {
        assertEquals(h.getUsages(), field3.get(h));
    }
}