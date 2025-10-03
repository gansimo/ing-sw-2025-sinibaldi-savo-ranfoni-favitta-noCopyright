package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.*;
import org.example.gc03.Model.*;
import org.example.gc03.Model.Cards.BaseCard;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Cards.Decorators.SmallMeteoriteDecorator;
import org.example.gc03.Model.Cards.PlayerSelectors.MeteoritePlayerSelector;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Tiles.BatteryComponent;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class SmallMeteoriteDecoratorTest {
    Player p;
    Tile tile;
    BaseCard card;
    SmallMeteoriteDecorator decorator;

    @Test
    void use() throws InvalidArgumentException, InvalidArgumentException, MissingCardDecisionException, NoSuchFieldException, IllegalAccessException {
        //tests the decorator that shoots a small meteorite. To see the complete test, look at the actual card.
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));

        Field field;
        field = Player.class.getDeclaredField("ship");
        field.setAccessible(true);
        field.set(p, new TestTutorialShip(Color.BLUE));

        card = new BaseCard("x", 0, "X", 0);
        decorator = new SmallMeteoriteDecorator(card, Orientation.TOP);
        tile = new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        tile.addToShip(new Position(3,3), p.getShip());

        try{
            decorator.use(p);
        }catch(MissingCardDecisionException e){
            System.out.println("caught expected exception");
        }

        p.getDecisionManager().setShieldDone();

        assertFalse(decorator.use(p));
    }
}