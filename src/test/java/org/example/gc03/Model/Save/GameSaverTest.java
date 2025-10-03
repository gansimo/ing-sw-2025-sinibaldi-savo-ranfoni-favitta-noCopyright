package org.example.gc03.Model.Save;

import org.example.gc03.Controller.GameCommands.GameCommand;
import org.example.gc03.Controller.GameCommands.GameCommandStartGame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameSaverTest {
    GameSaver saver;

    @BeforeEach
    void setUp() {
        saver = new GameSaver("src/test/java/org/example/gc03/Model/Saves/testSave.json");
    }

    @Test
    void saveTime() {
        long time = System.currentTimeMillis();
        saver.saveTime(time, 500);
    }

    @Test
    void addGameCommand() {
        saver.addGameCommand("{\n" +
                "      \"senderName\": \"scsdc\",\n" +
                "      \"quantity\": 1,\n" +
                "      \"className\": \"org.example.gc03.Controller.GameCommands.GameCommandRemoveBatteries\",\n" +
                "      \"position\": {\n" +
                "        \"x\": 2,\n" +
                "        \"y\": 4\n" +
                "      }\n" +
                "    }");
    }
}