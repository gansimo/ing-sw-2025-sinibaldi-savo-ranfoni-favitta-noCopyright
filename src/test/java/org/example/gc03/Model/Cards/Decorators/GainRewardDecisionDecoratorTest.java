package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Model.Cards.BaseCard;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Tiles.Tile;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GainRewardDecisionDecoratorTest {
    Player p;
    Tile tile;
    BaseCard card;
    GainRewardDecisionDecorator decorator;

    @Test
    void use() throws MissingCardDecisionException {
        //tests a decorator that marks the gain reward decision for a player
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));
        card = new BaseCard("x", 0, "X", 0);
        decorator = new GainRewardDecisionDecorator(card);

        try {
            assertFalse(decorator.use(p));
        }catch(MissingCardDecisionException e){
            System.out.println("caught missing card decision");
        }

        p.getDecisionManager().setGainReward(true);
        assertTrue(decorator.use(p));

        p.getDecisionManager().setGainReward(false);
        assertFalse(decorator.use(p));
    }
}