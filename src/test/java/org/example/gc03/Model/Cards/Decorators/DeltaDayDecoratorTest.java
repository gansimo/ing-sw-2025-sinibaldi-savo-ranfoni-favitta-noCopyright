package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.*;
import org.example.gc03.Model.Cards.BaseCard;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Cards.Decorators.DeltaDayDecorator;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Tiles.Engine;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class DeltaDayDecoratorTest {
    Player p;
    Tile tile;
    BaseCard card;
    DeltaDayDecorator decorator;
    DeltaDayDecorator decorator2;
    DeltaDayDecorator decorator3;


    @Test
    void use() throws InvalidArgumentException, InvalidArgumentException, MissingCardDecisionException, NoSuchFieldException, IllegalAccessException {
        //tests the decorator that makes a player lose days.
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));
        Field field;
        field = Player.class.getDeclaredField("ship");
        field.setAccessible(true);
        field.set(p, new TestTutorialShip(Color.BLUE));
        card = new BaseCard("x", 0, "X", 0);
        decorator = new DeltaDayDecorator(card, 2);
        decorator2 = new DeltaDayDecorator(card, "ENGINE_POWER");
        decorator3 = new DeltaDayDecorator(card, "EXPOSED_CONNECTORS");

        tile = new Engine(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.ENGINE, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2,0), p.getShip());

        decorator.use(p);
        assertEquals(2, p.getDeltaDays());
        p.setDeltaDays(0);
        p.beginTurn();
        try{
            decorator2.use(p);
        }catch (MissingCardDecisionException e){
            System.out.println("caught expected exception");
        }

        p.getDecisionManager().setEnginePowerDone();
        assertEquals(1, p.getDeltaDays());
        p.beginTurn();

        p.setDeltaDays(0);
        decorator3.use(p);
        p.beginTurn();
        assertEquals(-7, p.getDeltaDays());
    }
}