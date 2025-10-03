package org.example.gc03.Client.Views.TUI.Components.Decorators;

import org.example.gc03.Client.Views.TUI.Components.TUIAnimation;
import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.example.gc03.utils.Position;

import java.util.function.Function;

/**
 * A decorator that applies position-based animations to a {@link TUIElement}.
 * It uses a specified easing function and duration to smoothly move the base element
 * from a starting {@link Position} to an ending {@link Position}.
 * The animation progress is updated on each call to the {@link #render(TUIBuffer)} method.
 */
public class TUIAnimationDecorator extends TUIDecorator {
    private final float duration; // Total duration of the animation in milliseconds
    private final Function<Float, Float> easingFunction; // Function to apply easing to the animation progress
    private float elapsed; // Elapsed time in milliseconds since the animation started
    private final Position from; // Starting position of the animation
    private final Position to;   // Ending position of the animation

    private boolean isPlaying; // True if the animation is currently active
    private boolean isAnimationFinished; // True if the animation has completed

    /**
     * Constructs a new {@code TUIAnimationDecorator}.
     *
     * @param tuiElement The {@link TUIElement} to be animated.
     * @param from The starting {@link Position} for the animation.
     * @param to The ending {@link Position} for the animation.
     * @param easingFunction A {@link Function} that takes a float (progress from 0.0 to 1.0)
     * and returns an eased float value (e.g., {@link TUIAnimation#EaseIn(float)}).
     * @param duration The total duration of the animation in milliseconds.
     */
    public TUIAnimationDecorator(TUIElement tuiElement, Position from, Position to, Function<Float, Float> easingFunction, float duration) {
        super(tuiElement);
        this.easingFunction = easingFunction;
        this.duration = duration;
        this.from = from;
        this.to = to;

        this.elapsed = 0f;
        this.isPlaying = false;
        this.isAnimationFinished = false;

        // Initialize the base element's position to the starting point
        if (this.baseElement != null) {
            this.baseElement.setPosition(this.from);
        }
    }

    /**
     * Starts the animation from the beginning.
     * If the animation was already finished, calling this method will restart it.
     * The base element's position is immediately set to the 'from' position.
     */
    public void startAnimation() {
        this.elapsed = 0f;
        this.isPlaying = true;
        this.isAnimationFinished = false;
        // Ensure the element starts at the 'from' position
        if (this.baseElement != null) {
            this.baseElement.setPosition(this.from);
        }
    }

    /**
     * Resets the animation to its initial state (elapsed time to 0, stopped, not finished).
     * The base element's position is returned to the 'from' position.
     * It can be started again using {@link #startAnimation()}.
     */
    public void resetAnimation() {
        this.elapsed = 0f;
        this.isPlaying = false;
        this.isAnimationFinished = false;
        if (this.baseElement != null) {
            this.baseElement.setPosition(this.from);
        }
    }

    /**
     * Checks if the animation is currently playing.
     *
     * @return {@code true} if the animation is active, {@code false} otherwise.
     */
    public boolean isPlaying() {
        return this.isPlaying;
    }

    /**
     * Checks if the animation has completed its full duration.
     *
     * @return {@code true} if the animation has finished, {@code false} otherwise.
     */
    public boolean isFinished() {
        return this.isAnimationFinished;
    }

    /**
     * Updates the animation state. This method calculates the current position
     * of the base element based on elapsed time, duration, and the easing function.
     * It marks the animation as finished when the duration is met.
     * This method is intended to be called repeatedly, ideally once per frame.
     *
     * The `elapsed` variable is incremented by a fixed value (16ms), simulating
     * a typical frame time (approx. 60 FPS). For more accurate timing,
     * this could be updated with actual delta time.
     */
    private void animate() {
        if (!isPlaying || isAnimationFinished) {
            return; // Do nothing if not playing or already finished
        }

        // Handle zero or negative duration case: jump directly to 'to' position
        if (duration <= 0) {
            if (this.baseElement != null) {
                this.baseElement.setPosition(to);
            }
            isPlaying = false;
            isAnimationFinished = true;
            return;
        }

        // Increment elapsed time (assuming 16ms per frame for smooth animation)
        elapsed += 16;
        float progress = elapsed / duration; // Calculate raw progress (0.0 to 1.0+)

        if (progress >= 1.0f) {
            progress = 1.0f; // Clamp progress at 1.0 when finished
            // Ensure final position is exactly 'to'
            if (this.baseElement != null) {
                this.baseElement.setPosition(TUIAnimation.Lerp(from, to, easingFunction.apply(progress)));
            }
            isPlaying = false;
            isAnimationFinished = true; // Mark as finished
        } else {
            // Update position using Lerp and the easing function
            if (this.baseElement != null) {
                this.baseElement.setPosition(TUIAnimation.Lerp(from, to, easingFunction.apply(progress)));
            }
        }
    }

    /**
     * Renders the animated base element. This method first calls {@link #animate()}
     * to update the base element's position, and then delegates the actual rendering
     * to the base element.
     *
     * @param buffer The {@link TUIBuffer} to which the animated element will be drawn.
     */
    @Override
    public void render(TUIBuffer buffer) {
        animate(); // Update the element's position based on animation progress
        super.render(buffer); // Render the base element at its new position
    }
}