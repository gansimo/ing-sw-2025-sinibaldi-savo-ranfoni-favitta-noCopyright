package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.*;
import org.example.gc03.Model.Cards.BaseCard;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Cards.Decorators.MinCrewDecorator;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Tiles.Cabin;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class MinCrewDecoratorTest {
    Player p, p2;
    Tile tile;
    BaseCard card;
    MinCrewDecorator decorator;

    @Test
    void use() throws InvalidArgumentException, InvalidArgumentException, MissingCardDecisionException, NoSuchFieldException, IllegalAccessException {
        //tests the decorator that counts humans and alien, to understand whether the players reach a determined value or not
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));

        Field field;
        field = Player.class.getDeclaredField("ship");
        field.setAccessible(true);
        field.set(p, new TestTutorialShip(Color.BLUE));

        p2 = new Player("shifu", 0, Color.RED, new Dice(0));
        card = new BaseCard("x", 0, "X", 0);
        tile = new Cabin(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2,0), p.getShip());
        p.getShip().getCabins().inverseGet(new Position(2,0)).setHumanCrew(p.getShip());

        decorator = new MinCrewDecorator(card, 3);

        assertTrue(decorator.use(p));
        assertFalse(decorator.use(p2));

    }
}