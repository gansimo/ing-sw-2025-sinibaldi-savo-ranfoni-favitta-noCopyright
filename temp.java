package org.example.gc03;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HourGlassTest {

    HourGlass hourGlass1;
    HourGlass hourGlass2;
    int period1;
    int period2;

    @BeforeEach
    void setUp() {
        period1 = 3;
        hourGlass1 = new HourGlass(period1);
        period2 = 0;
        hourGlass2 = new HourGlass(period2);
    }

    @Test
    void startHourGlass() {
        long startTime = System.currentTimeMillis();
        hourGlass1.startHourGlass();
        long endTime = System.currentTimeMillis();
        long elapsedTime = (endTime - startTime)/1000;

        assertEquals(3, elapsedTime);
    }

    @Test
    void isOutOfTime() {
        assertTrue(hourGlass2.isOutOfTime());

        assertFalse(hourGlass1.isOutOfTime());
        hourGlass1.startHourGlass();
        assertTrue(hourGlass2.isOutOfTime());

    }
}