package org.example.gc03.Model;

/**
 * Enum representing the types of junctions on the sides of a tile.
 * <p>
 * Junctions define how tiles can connect to each other and whether
 * a connection is valid or not, based on the type and orientation.
 */
public enum Junction {
    /**
     * A smooth junction (no connector).
     */
    SMOOTH,

    /**
     * A junction with a single connector.
     */
    SINGLE,

    /**
     * A junction with a double connector.
     */
    DOUBLE,

    /**
     * A junction that can connect with any other type (wildcard).
     */
    UNIVERSAL,

    /**
     * A smooth junction (no connector) where a cannon points.
     */
    CANNON,

    /**
     * A smooth junction (no connector) where an engine points.
     */
    ENGINE;


    /**
     * Returns the number of connectors associated with this junction type.
     *
     * @return the number of connectors for the junction
     */
    public int getJunctionConnectors(){
        if(this == Junction.CANNON || this == Junction.ENGINE){
            return 0;
        }

        return this.ordinal();
    }
}



