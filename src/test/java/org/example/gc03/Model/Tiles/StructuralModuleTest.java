package org.example.gc03.Model.Tiles;

import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Tiles.StructuralModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StructuralModuleTest {
    StructuralModule mod;

    @BeforeEach
    void setUp() {
        mod = new StructuralModule(Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, Junction.UNIVERSAL, 0);
    }

    @Test
    void getTileSymbol() {
        //getter
        assertEquals("▦ ", mod.getTileSymbol());
    }

    @Test
    void getTileColour() {
        //getter
        assertEquals("\u001B[38;5;94m", mod.getTileColor());
    }

    @Test
    void getTileName() {
        //getter
        assertEquals("      MODULE       ", mod.getTileName());
    }
}