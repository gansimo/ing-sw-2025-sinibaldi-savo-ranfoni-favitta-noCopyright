package org.example.gc03;

import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Player;

public class TestPlayer extends Player {
    public TestPlayer(String username, int level, Color color) {
        super(username, level, color, new Dice(0));
    }


    //forcing the dice to return a value for test to avoid non-determinism
    @Override
    public int rollDice() {
        return 7;
    }
}
