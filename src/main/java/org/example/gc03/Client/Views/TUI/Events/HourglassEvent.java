package org.example.gc03.Client.Views.TUI.Events;

/**
 * Represents a TUI event related to the game's hourglass (timer) functionality.
 * This event can signal either to start the hourglass countdown or to set its
 * remaining time without starting it immediately.
 */
public class HourglassEvent extends TUIEvent {
    /**
     * The time in milliseconds to set the hourglass duration to.
     * This value is relevant when {@link #start} is {@code false}.
     */
    public int timeMillis;
    /**
     * A boolean flag indicating the action for the hourglass.
     * If {@code true}, the hourglass should start counting down from its current duration.
     * If {@code false}, the hourglass duration should be set to {@link #timeMillis}
     * but not started immediately.
     */
    public boolean start;

    /**
     * Constructs a new {@code HourglassEvent} to set the hourglass duration.
     * The hourglass will not start counting down immediately.
     *
     * @param timeMillis The duration in milliseconds to set for the hourglass.
     */
    public HourglassEvent(int timeMillis) {
        this.start = false;
        this.timeMillis = timeMillis;
    }

    /**
     * Constructs a new {@code HourglassEvent} to start the hourglass countdown.
     * The hourglass will begin counting down from its previously set duration.
     * The {@link #timeMillis} field will be set to -1 as it's not relevant for this action.
     */
    public HourglassEvent() {
        this.start = true;
        this.timeMillis = -1; // -1 indicates that timeMillis is not being set with this constructor
    }
}