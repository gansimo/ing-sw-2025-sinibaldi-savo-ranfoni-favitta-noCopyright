package org.example.gc03.Model;

import java.util.Random;

/**
 * A utility class to simulate dice rolls in the game.
 * This dice generates numbers from 2 to 12 inclusive, simulating two six-sided dice.
 *
 * Because in the game is always required to roll two dice which values have to be summed
 */
public class Dice {

    /** The seed used for deterministic random number generation.*/
    private long seed;

    /** The Random instance used to generate dice values.*/
    private Random random;

    /**
     * Constructs a {@code Dice} object with the specified seed for reproducible rolls.
     *
     * @param seed the seed value for the random number generator
     */
    public Dice(long seed) {
        this.seed = seed;
        this.random = new Random(seed);
    }

    /**
     * Simulates a dice roll, returning a number between 2 and 12 (inclusive).
     * Equivalent to rolling two standard six-sided dice.
     *
     * @return the result of the dice roll (2 to 12)
     */
    public int rollDice() {
        return (int) (random.nextFloat() * 11) + 2;
    }
}
