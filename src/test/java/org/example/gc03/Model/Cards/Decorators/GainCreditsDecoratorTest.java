package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Model.Cards.BaseCard;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Tiles.Tile;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
class GainCreditsDecoratorTest {
    Player p;
    Tile tile;
    BaseCard card;
    GainCreditsDecorator decorator;

    @Test
    void use() throws MissingCardDecisionException {
        //tests the decorator that makes a player gain credits
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));
        card = new BaseCard("x", 0, "X", 0);
        decorator = new GainCreditsDecorator(card, 2);

        decorator.use(p);

        assertEquals(2, p.getCredits());

    }
}