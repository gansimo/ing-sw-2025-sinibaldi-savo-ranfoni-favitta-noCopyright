package org.example.gc03.GameCommands;

import org.example.gc03.*;
import org.example.gc03.Controller.GameCommands.GameCommandStartGame;
import org.example.gc03.Controller.GameCommands.GameCommandStartHourglass;
import org.example.gc03.Controller.GameController;
import org.example.gc03.Controller.VirtualView.PlayerProxyMock;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Hourglass;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;

class GameCommandStartHourglassTest {
    Field field, field2, field3;

    //complete tests in CardBuilder

    @Test
    void execute() throws NoSuchFieldException, IllegalAccessException, InterruptedException, IOException {
        field = GameController.class.getDeclaredField("game");
        field.setAccessible(true);

        PlayerProxy proxy = new PlayerProxyMock(ServerController.getInstance(), new HashSet<String>());
        GameController controller = new GameController(1, 4, "ninja", Color.BLUE, UUID.randomUUID(), proxy);
        Game game = (Game) field.get(controller);

        field2 = Game.class.getDeclaredField("data");
        field2.setAccessible(true);
        GameData data = (GameData) field2.get(game);

        field3 = Hourglass.class.getDeclaredField("period");
        field3.setAccessible(true);
        field3.set(data.getHourglass(), 1000);

        new GameCommandStartGame("ninja").execute(game, proxy);

        long time = System.currentTimeMillis();
        while(System.currentTimeMillis() < time + 1100){}

        new GameCommandStartHourglass("notExists").execute(game, proxy);
        assertFalse(data.getHourglass().isOutOfTime());

        new GameCommandStartHourglass("ninja").execute(game, proxy);
        assertFalse(data.getHourglass().isOutOfTime());
    }
}