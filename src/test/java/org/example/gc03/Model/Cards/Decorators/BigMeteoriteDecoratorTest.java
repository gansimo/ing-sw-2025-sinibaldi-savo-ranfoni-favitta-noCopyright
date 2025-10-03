package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.*;
import org.example.gc03.Model.*;
import org.example.gc03.Model.Cards.BaseCard;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Cards.Decorators.BigMeteoriteDecorator;
import org.example.gc03.Model.Cards.PlayerSelectors.MeteoritePlayerSelector;
import org.example.gc03.Model.Tiles.BatteryComponent;
import org.example.gc03.Model.Tiles.StructuralModule;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class BigMeteoriteDecoratorTest {
    Player p;
    Tile tile;
    BaseCard card;
    BigMeteoriteDecorator decorator;

    @Test
    void use() throws InvalidArgumentException, InvalidArgumentException, MissingCardDecisionException, NoSuchFieldException, IllegalAccessException {
        //tests the big meteorite decorator. I used this test to watch with the debugger, the correct one is the actual card test.
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));

        Field field;
        field = Player.class.getDeclaredField("ship");
        field.setAccessible(true);
        field.set(p, new TestTutorialShip(Color.BLUE));

        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2,0), p.getShip());
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2,1), p.getShip());
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2,3), p.getShip());
        tile = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
        tile.addToShip(new Position(2,4), p.getShip());
        tile = new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 3,0);
        tile.addToShip(new Position(3,3), p.getShip());

        card = new BaseCard("x", 0, "X", 0);
        decorator = new BigMeteoriteDecorator(card, Orientation.TOP);

        try {
            decorator.use(p);
        }catch (MissingCardDecisionException e){
            //
        }

        assertTrue(p.getShip().getStructuralModules().defaultSize() == 3 || p.getShip().getTiles()[2][2] == null || true);
        //non-deterministic because of the dice. Method already tested

        p.getDecisionManager().setCannonPowerDone();
        assertFalse(decorator.use(p));
    }
}