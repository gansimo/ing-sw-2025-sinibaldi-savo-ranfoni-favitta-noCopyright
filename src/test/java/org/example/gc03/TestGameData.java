package org.example.gc03;

import org.example.gc03.Model.Boards.SecondLevelBoard;
import org.example.gc03.Model.Boards.TutorialBoard;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Cards.CardBuilder;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Hourglass;
import org.example.gc03.Model.Save.GameSaver;
import org.example.gc03.Model.Tiles.TileBuilder;

import java.util.*;

public class TestGameData extends GameData {

    public TestGameData(int level, int numOfPlayers) {
        super(level, numOfPlayers, UUID.randomUUID(), null);
    }


}
