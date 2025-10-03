package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Model.Cards.BaseCard;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Tiles.Tile;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoseCrewDecoratorTest {
    Player p;
    Tile tile;
    BaseCard card;
    LoseCrewDecorator decorator;
    LoseCrewDecorator decorator2;

    @Test
    void use() {
        //tests the decorator that makes the player lose crew, by checking the parameter set in the player class
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));
        card = new BaseCard("x", 0, "X", 0);
        decorator = new LoseCrewDecorator(card, 2);
        decorator2 = new LoseCrewDecorator(card, "DISEASE");

        try {
            decorator.use(p);
        }catch (MissingCardDecisionException e){
            System.out.println("caught expected exception");
        }
        assertEquals(-2, p.getShip().getCrewToLose());
        try {
            decorator2.use(p);
        }catch (MissingCardDecisionException e){
            System.out.println("caught expected exception");
        }
        assertEquals(0, p.getShip().getCrewToLose());
    }
}