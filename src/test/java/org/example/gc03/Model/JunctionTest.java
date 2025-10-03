package org.example.gc03.Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JunctionTest {

    @Test
    void getJunctionConnectors() {
        //tests the right value of connectors for each junction
        Junction j0 = Junction.SMOOTH;
        Junction j1 = Junction.SINGLE;
        Junction j2 = Junction.DOUBLE;
        Junction j3 = Junction.UNIVERSAL;
        Junction j4 = Junction.CANNON;
        Junction j5 = Junction.ENGINE;

        assertEquals(0, j0.getJunctionConnectors());
        assertEquals(1, j1.getJunctionConnectors());
        assertEquals(2, j2.getJunctionConnectors());
        assertEquals(3, j3.getJunctionConnectors());
        assertEquals(0, j4.getJunctionConnectors());
        assertEquals(0, j5.getJunctionConnectors());

    }
}