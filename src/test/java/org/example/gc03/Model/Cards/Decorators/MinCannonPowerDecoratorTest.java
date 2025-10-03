package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.*;
import org.example.gc03.Model.Cards.BaseCard;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Tiles.Cannon;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class MinCannonPowerDecoratorTest {
    Player p, p2;
    Tile tile;
    BaseCard card, alt;
    MinCannonPowerDecorator decorator;

    @Test
    void use() throws MissingCardDecisionException, InvalidArgumentException, InvalidArgumentException, NoSuchFieldException, IllegalAccessException {
        //tests the decorator that counts the value of the firepower, declaring if a player has more or less than a determined value
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));
        Field field;
        field = Player.class.getDeclaredField("ship");
        field.setAccessible(true);
        field.set(p, new TestTutorialShip(Color.BLUE));
        p2 = new Player("shifu", 0, Color.RED, new Dice(0));
        card = new BaseCard("x", 0, "X", 0);
        alt = new BaseCard("x", 0, "X", 0);
        tile = new Cannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2,0), p.getShip());
        tile = new Cannon(Junction.CANNON, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2,1), p.getShip());


        decorator = new MinCannonPowerDecorator(card, alt, 1, true);

        p.getDecisionManager().setCannonPowerDone();
        p2.getDecisionManager().setCannonPowerDone();

        assertTrue(decorator.use(p));
        assertTrue(decorator.use(p2));
        assertTrue(decorator.use(p));

        decorator = new MinCannonPowerDecorator(card, alt, 1, false);
        assertFalse(decorator.use(p2));



    }
}