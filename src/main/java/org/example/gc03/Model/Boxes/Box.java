package org.example.gc03.Model.Boxes;

/**
 * Represents a box, characterized by its type.
 * Provides access to the box type and its associated value.
 */
public class Box {
    /**
     * The type of this box, which determines its properties and value.
     */
    private BoxType type;

    /**
     * Constructs a Box with the specified type.
     *
     * @param type the type of the box
     */
    public Box(BoxType type) {
        this.type = type;
    }

    /**
     * Returns the type of this box.
     *
     * @return the BoxType of this box
     */
    public BoxType getType(){
        return type;
    }

    /**
     * Returns the value associated with this box's type.
     *
     * @return the integer value of the box type
     */
    public int getValue(){
        return type.getValue();
    }
}
