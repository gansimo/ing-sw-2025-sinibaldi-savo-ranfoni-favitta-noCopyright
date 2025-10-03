package org.example.gc03.Client.Views.TUI.Components;

import org.example.gc03.utils.Position;

/**
 * A utility class providing static methods for common animation easing functions
 * and linear interpolation (Lerp) for float values and {@link Position} objects.
 * These functions can be used to create smooth transitions and animations in a TUI.
 */
public class TUIAnimation {

    /**
     * Performs linear interpolation (Lerp) between two float values.
     * Given a start value, an end value, and a percentage (t) between 0 and 1,
     * this method calculates a value proportionally between start and end.
     *
     * @param start_value The starting float value.
     * @param end_value The ending float value.
     * @param pct The interpolation percentage (0.0 to 1.0).
     * @return The interpolated float value.
     */
    public static float Lerp(float start_value, float end_value, float pct) {
        return (start_value + (end_value - start_value) * pct);
    }

    /**
     * Performs linear interpolation (Lerp) between two {@link Position} objects.
     * Given a starting position, an ending position, and a percentage (t) between 0 and 1,
     * this method calculates an interpolated position. The resulting coordinates are
     * cast to integers, which may result in some precision loss.
     * The `t` value is clamped between 0 and 1.
     *
     * @param start The starting {@link Position}.
     * @param end The ending {@link Position}.
     * @param t The interpolation percentage (0.0 to 1.0).
     * @return The interpolated {@link Position}.
     */
    public static Position Lerp(Position start, Position end, float t){
        if(t < 0) {
            t = 0;
        }
        if(t > 1){
            t = 1;
        }
        int newX = (int)(start.getX() + (end.getX() - start.getX())*t);
        int newY = (int)(start.getY() + (end.getY() - start.getY())*t);
        return new Position(newX, newY);
    }

    /**
     * Implements an "Ease In" (quadratic) easing function.
     * This function starts slowly and accelerates towards the end.
     * For an input `t` in the range [0, 1], it returns `t * t`.
     *
     * @param t The input value, typically representing time or progress (0.0 to 1.0).
     * @return The eased value (0.0 to 1.0).
     */
    public static float EaseIn(float t){
        return t*t;
    }

    /**
     * Flips an input value across the 0.5 axis.
     * Useful for creating inverse easing functions (e.g., from EaseIn to EaseOut).
     * For an input `x` in the range [0, 1], it returns `1 - x`.
     *
     * @param x The input value (0.0 to 1.0).
     * @return The flipped value (0.0 to 1.0).
     */
    public static float Flip(float x) {
        return 1 - x;
    }

    /**
     * Implements an "Ease Out" (quadratic) easing function.
     * This function starts quickly and decelerates towards the end.
     * It uses the {@link #Flip(float)} function in conjunction with {@link #EaseIn(float)}.
     *
     * @param t The input value, typically representing time or progress (0.0 to 1.0).
     * @return The eased value (0.0 to 1.0).
     */
    public static float EaseOut(float t) {
        float value = Flip(t);
        return Flip(value*value);
    }

    /**
     * Implements an "Ease In Out" (quadratic) easing function.
     * This function combines EaseIn and EaseOut, starting slowly, accelerating in the middle,
     * and decelerating towards the end.
     * It uses linear interpolation between {@link #EaseIn(float)} and {@link #EaseOut(float)}.
     *
     * @param t The input value, typically representing time or progress (0.0 to 1.0).
     * @return The eased value (0.0 to 1.0).
     */
    public static float EaseInOut(float t){
        return Lerp(EaseIn(t), EaseOut(t), t);
    }

    /**
     * Implements a "Spike" easing function, which accelerates rapidly to a peak
     * at the midpoint (t=0.5) and then decelerates rapidly.
     * It uses {@link #EaseIn(float)} for both the ascending and descending phases.
     *
     * @param t The input value, typically representing time or progress (0.0 to 1.0).
     * @return The eased value (0.0 to 1.0), peaking at 1.0 at t=0.5.
     */
    public static float Spike(float t) {
        if (t <= .5f)
            return EaseIn(t / .5f); // Ease in for the first half

        return EaseIn(Flip(t)/.5f); // Ease in for the second half, flipped
    }
}