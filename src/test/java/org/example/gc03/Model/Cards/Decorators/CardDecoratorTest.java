package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Model.Cards.BaseCard;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.Cards.Decorators.BigShotDecorator;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Tiles.Tile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class CardDecoratorTest {
    Player p;
    Tile tile;
    BaseCard card;
    BigShotDecorator decorator;
    Field field;

    @BeforeEach
    void setUp() throws InvalidArgumentException, InvalidArgumentException, NoSuchFieldException {
        p = new Player("ninja", 0, Color.BLUE, new Dice(0));

        card = new BaseCard("x", 0, "X", 0);
        decorator = new BigShotDecorator(card, Orientation.TOP);

        field = BaseCard.class.getDeclaredField("playerSelector");
        field.setAccessible(true);
    }

    @Test
    void getPlayerSelector() throws IllegalAccessException {
        assertEquals(field.get(card), decorator.getPlayerSelector());
    }

    @Test
    void getBaseCard() {
        assertEquals(card, decorator.getBaseCard());
    }

    @Test
    void getName() {
        assertEquals("x", decorator.getName());
    }

    @Test
    void getImgPath() {
        assertEquals("X", decorator.getImgPath());
    }

    @Test
    void getLevel() {
        assertEquals(0, decorator.getLevel());
    }
}