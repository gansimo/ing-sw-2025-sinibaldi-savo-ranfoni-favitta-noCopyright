package org.example.gc03.Model.Tiles;

import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Tiles.LifeSupportSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LifeSupportSystemTest {
    LifeSupportSystem lfp, lfy;

    @BeforeEach
    void setUp() {
        lfp = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.PURPLE, 0);
        lfy = new LifeSupportSystem(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, AlienType.YELLOW, 0);
    }

    @Test
    void getTileSymbol() {
        //getter
        assertEquals("⚛", lfp.getTileSymbol());
    }

    @Test
    void getTileColor() {
        //getter
        assertEquals("\u001B[38;5;93m", lfp.getTileColor());
        assertEquals("\u001B[38;5;220m", lfy.getTileColor());
    }

    @Test
    void getType() {
        //getter
        assertEquals(AlienType.PURPLE, lfp.getType());
        assertEquals(AlienType.YELLOW, lfy.getType());
    }

    @Test
    void getTileName() {
        //getter
        assertEquals(" LIFESUPPORTSYSTEM ", lfp.getTileName());
    }
}