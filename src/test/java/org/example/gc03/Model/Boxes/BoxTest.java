package org.example.gc03.Model.Boxes;

import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Boxes.BoxType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoxTest {

    @Test
    void getType() {
        // verifies that getType() returns the correct BoxType assigned during construction
        Box box = new Box(BoxType.GREEN);
        assertEquals(BoxType.GREEN, box.getType());
    }

    @Test
    void getValue() {
        // verifies that getValue() returns the expected value for a GREEN box (should be 2)
        Box box = new Box(BoxType.GREEN);
        assertEquals(2, box.getValue());
    }
}