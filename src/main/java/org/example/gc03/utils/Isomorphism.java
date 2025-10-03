package org.example.gc03.utils;

import org.example.gc03.Exceptions.InvalidArgumentException;

import java.util.*;
import java.util.function.BiConsumer;

/**
 * A bidirectional, bijective mapping between two sets of objects ({@code Left} and {@code Right}).
 * <p>
 * This class provides constant-time retrieval of the corresponding value in both directions, ensuring
 * that each key maps to exactly one value, and each value maps to exactly one key.
 * </p>
 *
 * <p><strong>Example usage:</strong></p>
 *  * <pre>
 *  *     Isomorphism&lt;String, Integer&gt; iso = new Isomorphism&lt;&gt;();
 *  *     iso.put("A", 1);
 *  *     System.out.println(iso.inverseGet(1)); // Prints: "A"
 *  * </pre>
 *
 * @param <Left> the type of keys in the default map and the type of values in the inverse map.
 * @param <Right> the type of values in the default map and the type of keys in the inverse map.
 *
 * @see java.util.Map
 * @see java.util.HashMap
 */
public final class Isomorphism<Left, Right> {

    /** A map that represents the mapping from a {@code Left} key to a {@code Right} value. */
    private final Map<Left, Right> defaultMap;
    /** A map that represents the mapping from a {@code Right} key to a {@code Left} value. */
    private final Map<Right, Left> inverseMap;

    /**
     * Constructs a new {@code Isomorphism} object with two empty maps:
     * <ul>
     *   <li>A {@code defaultMap} that stores mappings from {@code Left} to {@code Right},</li>
     *   <li>An {@code inverseMap} that stores the inverse mapping from {@code Right} to {@code Left}.</li>
     * </ul>
     * The maps are used to store a bidirectional (1:1) relationship, allowing fast lookups in both directions: from {@code Left} to {@code Right} and from
     * {@code Right} to {@code Left}.
     */
    public Isomorphism() {
        defaultMap = new HashMap<>();
        inverseMap = new HashMap<>();
    }

    /**
     * Retrieves the value associated with the given {@code Left} key in the default map.
     *
     * @param left the {@code Left} key
     * @return the {@code Right} value associated with the key, or {@code null} if the key is not present
     */
    public Right defaultGet(Left left) {
        return defaultMap.get(left);
    }

    /**
     * Retrieves the value associated with the given {@code Right} key in the inverse map.
     *
     * @param right the {@code Right} key
     * @return the {@code Left} value associated with the key, or {@code null} if the key is not present
     */
    public Left inverseGet(Right right) {
        return inverseMap.get(right);
    }

    /**
     * method to get the default map
     * @return the List of Left elements
     */
    public List<Left> getDefaultMap() {
        return new ArrayList<>(defaultMap.keySet());
    }
    /**
     * method to get the inverse map
     * @return the List of Right elements
     */
    public List<Right> getInverseMap() {
        return new ArrayList<>(inverseMap.keySet());
    }

    /**
     * Checks if the given {@code Left} key is present in the default map.
     *
     * @param left the {@code Left} key
     * @return {@code true} if the key is present, {@code false} otherwise
     */
    public boolean defaultContainsKey(Left left) {
            return defaultMap.containsKey(left);
    }

    /**
     * Checks if the given {@code Right} key is present in the default map.
     *
     * @param right the {@code Right} key
     * @return {@code true} if the key is present, {@code false} otherwise
     */
    public boolean inverseContainsKey(Right right) {
            return inverseMap.containsKey(right);
    }


    /**
     * Returns the  number of entries in the default map.
     *
     * @return the size of the default map
     */
    public int defaultSize() {
        return defaultMap.size();
    }

    /**
     * Returns the number of entries in the inverse map.
     *
     * @return the size of the inverse map
     */
    public int inverseSize() {
        return inverseMap.size();
    }

    /** method to get the default keyset of the isomorphism
     * @return the keySet of the default map
     */
    public Set<Left> defaultKeySet() {
        return defaultMap.keySet();
    }

    /**
     * method to get the inverse keyset of the isomorphism
     * @return the keySet of the inverse map
     */
    public Set<Right> inverseKeySet() {
        return inverseMap.keySet();
    }


    /**
     * Adds a new mapping from {@code Left} to {@code Right} to the default map, and from {@code Right} to {@code Left} to the inverse map.
     *
     * @param left  the {@code Left} key to add in the default map and value to add in the inverse map
     * @param right the {@code Right} value to add in the default map and key to add in the inverse map
     * @throws InvalidArgumentException if either the {@code Left} key or the {@code Right} value already exists as keys in their respective maps, or if either
     * argument is {@code null}
     */
    public void put(Left left, Right right) throws InvalidArgumentException {
        if (defaultMap.containsKey(left) || inverseMap.containsKey(right) || left == null || right == null) {
            throw new InvalidArgumentException("One of the arguments is not valid!");
        }
        else{
            defaultMap.put(left, right);
            inverseMap.put(right, left);
        }
    }


    /**
     * Clears both the default map and the inverse map, removing all key-value associations.
     */
    public void clear() {
            defaultMap.clear();
            inverseMap.clear();
    }

    /**
     * Method to replace the Right value of an an element
     * @param left the key
     * @param right the new value
     */
    public void replace(Left left, Right right){
        defaultMap.remove(left);
        defaultMap.put(left, right);
    }


    /**
     * Removes the entry with the given {@code Left} key from the default map, and the corresponding entry from the inverse map.
     *
     * @param left the {@code Left} key to remove from default map
     */
    public void defaultRemove(Left left) {
            inverseMap.remove(defaultMap.get(left));
            defaultMap.remove(left);
    }

    /**
     * Removes the entry with the given {@code Right} key from the inverse map, and the corresponding entry from the default map.
     *
     * @param right the {@code Right} key to remove from inverse map
     */
    public void inverseRemove(Right right) {
        defaultMap.remove(inverseMap.get(right));
        inverseMap.remove(right);
    }

    /**
     * Performs the given action for each entry in the default map.
     *
     * @param action the action to perform, which accepts both the {@code Left} key and the {@code Right} value
     */
    public void forEach(BiConsumer<Left, Right> action) {
        defaultMap.forEach(action);
    }

    /**
     * Returns a set of entries (key-value pairs) in the default map.
     *
     * @return a set containing all entries in the default map
     */
    public Set<Map.Entry<Left, Right>> entrySet() {
        return new HashSet<>(defaultMap.entrySet());
    }
}
