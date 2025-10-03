package org.example.gc03.Model.Boxes;

/**
 * Enum representing the possible types of boxes.
 * Each type is associated with a color and a unique integer value.
 */
public enum BoxType {
    /**
     * Blue box type.
     */
    BLUE,
    /**
     * Green box type.
     */
    GREEN,
    /**
     * Yellow box type.
     */
    YELLOW,
    /**
     * Red box type.
     */
    RED;

    /**
     * Returns the integer value associated with this box type.
     * The value is the ordinal of the enum constant plus one, in order to make the value start from 1.
     *
     * @return the integer value of the box type
     */
    public int getValue(){
        return this.ordinal()+1;
    }
}
