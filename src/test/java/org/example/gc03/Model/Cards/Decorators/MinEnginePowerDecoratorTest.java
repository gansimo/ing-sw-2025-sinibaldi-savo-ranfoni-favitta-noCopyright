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
import org.example.gc03.Model.Tiles.Engine;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class MinEnginePowerDecoratorTest {
    Player p;
    Tile tile;
    BaseCard card, alt;
    MinEnginePowerDecorator decorator;

    @Test
    void use() throws InvalidArgumentException, InvalidArgumentException, MissingCardDecisionException, NoSuchFieldException, IllegalAccessException {
        //tests the decorator that counts the engine power for players and determines whether the player reaches a determined value
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));
        Field field;
        field = Player.class.getDeclaredField("ship");
        field.setAccessible(true);
        field.set(p, new TestTutorialShip(Color.BLUE));
        card = new BaseCard("x", 0, "X", 0);
        alt = new BaseCard("x", 0, "X", 0);

        decorator = new MinEnginePowerDecorator(card, alt, 1);

        try{
            decorator.use(p);
        }catch (MissingCardDecisionException e){
            System.out.println("caught expected exception");
        }

        p.getDecisionManager().setEnginePowerDone();

        assertTrue(decorator.use(p)); //alternative

        tile = new Engine(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.ENGINE, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2,0), p.getShip());

        assertTrue(decorator.use(p)); //true

    }
}