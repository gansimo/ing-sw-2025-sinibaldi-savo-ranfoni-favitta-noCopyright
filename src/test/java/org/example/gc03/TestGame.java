package org.example.gc03;

import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.GameStates.GameStateLobby;
import org.example.gc03.Model.Save.GameSaver;

import java.util.UUID;

public class TestGame extends Game {

    public TestGame(int level, int numberOfPlayers) {
        super(level, numberOfPlayers, UUID.randomUUID(), null);
    }

}
