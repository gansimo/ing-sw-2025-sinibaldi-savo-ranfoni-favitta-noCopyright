package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.Cards.BaseCard;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Tiles.BatteryComponent;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.utils.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoseCargoDecoratorTest {
    Player p;
    Tile tile;
    BaseCard card;
    LoseCargoDecorator decorator;

    @Test
    void use() throws MissingCardDecisionException, InvalidArgumentException {
        //tests the decorator that makes the player lose cargos
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));
        card = new BaseCard("x", 0, "X", 0);
        decorator = new LoseCargoDecorator(card, 2);
        Tile tile = new BatteryComponent(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 2, 0);
        tile.addToShip(new Position(2, 3), p.getShip());

        try {
            decorator.use(p);
        }catch (MissingCardDecisionException e){
            System.out.println("caught expected exception");
        }
        assertEquals(2, p.getShip().getBoxesToLose());
    }
}