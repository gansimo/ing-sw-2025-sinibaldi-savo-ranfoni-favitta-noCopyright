package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.Cards.BaseCard;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Ships.Ship;
import org.example.gc03.Model.Tiles.Tile;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GainCargoDecoratorTest {
    Player p;
    Tile tile;
    BaseCard card;
    GainCargoDecorator decorator;
    Field field;

    @Test
    void use() throws NoSuchFieldException, IllegalAccessException, MissingCardDecisionException {
        //tests the decorator that makes a player gain cargos.
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));
        card = new BaseCard("x", 0, "X", 0);
        Box b1 = new Box(BoxType.GREEN);
        Box b2 = new Box(BoxType.BLUE);
        Box b3 = new Box(BoxType.YELLOW);
        field = Ship.class.getDeclaredField("availableBoxes");
        field.setAccessible(true);
        List<Box> av = (List<Box>) field.get(p.getShip());

        List<Box> l = new ArrayList<Box>();
        l.add(b1);
        l.add(b2);
        l.add(b3);

        decorator = new GainCargoDecorator(card, l);

        try {
            assertTrue(decorator.use(p));
        }catch (MissingCardDecisionException e){
            //
        }

        assertEquals(l, av);
    }
}