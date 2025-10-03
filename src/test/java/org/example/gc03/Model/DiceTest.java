package org.example.gc03.Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiceTest {

    @Test
    void rollDice() {
        //tests validity of dices return value
        Dice dice = new Dice(System.currentTimeMillis());
        for(int i = 0; i < 1000; i++) {
            assertTrue(dice.rollDice() > 1 && dice.rollDice() < 13);
        }
    }
}