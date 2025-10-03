package org.example.gc03.Client.Views.TUI.Components.Decorators;

import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A decorator that adds a customizable timer with a progress bar and textual time display
 * to a {@link TUIElement}. It allows for countdowns, pauses, resumes, and various formatting
 * options for the time.
 * <p>
 * This decorator manages its own internal {@link java.util.Timer} to update the countdown
 * and trigger callbacks.
 * </p>
 */
public class TUITimerDecorator extends TUIDecorator {
    // Timer configuration
    private long totalDurationMillis;
    private AtomicLong remainingTimeMillis;
    private Timer timer;
    private TimerTask timerTask;
    private final AtomicBoolean isRunning;
    private final AtomicBoolean isPaused;

    // Visual configuration
    private int relativeX; // X-offset relative to the base element's top-left
    private int relativeY; // Y-offset relative to the base element's top-left
    private int barWidth;
    private int barHeight;
    private boolean showText;
    private String prefix;
    private TimeFormat timeFormat;

    // Colors
    private short progressBarFg;
    private short progressBarBg;
    private short emptyBarFg;
    private short emptyBarBg;
    private short textFg;
    private short textBg;

    // Progress bar characters
    private char progressChar;
    private char emptyChar;
    private char leftBorder;
    private char rightBorder;

    // Callbacks
    private Runnable onComplete; // Executed when the timer finishes
    private Runnable onTick;     // Executed on each timer update tick

    // Update interval
    private static final int UPDATE_INTERVAL_MS = 100; // How often the timer updates

    /**
     * Defines different formats for displaying the remaining time.
     */
    public enum TimeFormat {
        /** Displays time in seconds only (e.g., "15s"). */
        SECONDS_ONLY,
        /** Displays time in minutes and seconds, or hours, minutes, seconds if applicable (e.g., "1m 30s", "1h 5m 30s"). */
        MINUTES_SECONDS,
        /** Always displays time in hours, minutes, and seconds (e.g., "0h 1m 30s"). */
        HOURS_MINUTES_SECONDS,
        /** Displays time in seconds with one decimal place (e.g., "15.3s"). */
        DECIMAL_SECONDS
    }

    /**
     * Constructs a new {@code TUITimerDecorator} with specified duration, relative position, and bar dimensions.
     * Initializes default visual settings, colors, and characters.
     *
     * @param baseElement The {@link TUIElement} to decorate. The timer will be drawn relative to its position.
     * @param durationMillis The total duration of the timer in milliseconds.
     * @param relativeX The x-offset from the base element's top-left corner where the timer bar starts.
     * @param relativeY The y-offset from the base element's top-left corner where the timer bar starts.
     * @param barWidth The width of the progress bar in characters. Minimum is 3 for borders.
     * @param barHeight The height of the progress bar in characters. Minimum is 1.
     */
    public TUITimerDecorator(TUIElement baseElement, long durationMillis, int relativeX, int relativeY,
                             int barWidth, int barHeight) {
        super(baseElement);
        this.totalDurationMillis = durationMillis;
        this.remainingTimeMillis = new AtomicLong(durationMillis);
        this.relativeX = relativeX;
        this.relativeY = relativeY;
        this.barWidth = Math.max(3, barWidth); // Ensure minimum width for borders
        this.barHeight = Math.max(1, barHeight);
        this.isRunning = new AtomicBoolean(false);
        this.isPaused = new AtomicBoolean(false);

        // Default visual settings
        this.showText = true;
        this.prefix = "Time: ";
        this.timeFormat = TimeFormat.SECONDS_ONLY;

        // Default colors
        this.progressBarFg = TUIBuffer.FG_BLUE;
        this.progressBarBg = TUIBuffer.BG_BLACK;
        this.emptyBarFg = TUIBuffer.FG_WHITE;
        this.emptyBarBg = TUIBuffer.BG_BLACK;
        this.textFg = TUIBuffer.FG_WHITE;
        this.textBg = TUIBuffer.BG_BLACK;

        // Default characters
        this.progressChar = '█';
        this.emptyChar = '░';
        this.leftBorder = '[';
        this.rightBorder = ']';
    }

    /**
     * Constructs a new {@code TUITimerDecorator} with specified duration, relative position, and bar width.
     * The bar height defaults to 1.
     *
     * @param baseElement The {@link TUIElement} to decorate.
     * @param durationMillis The total duration of the timer in milliseconds.
     * @param relativeX The x-offset from the base element's top-left corner.
     * @param relativeY The y-offset from the base element's top-left corner.
     * @param barWidth The width of the progress bar in characters.
     */
    public TUITimerDecorator(TUIElement baseElement, long durationMillis, int relativeX, int relativeY, int barWidth) {
        this(baseElement, durationMillis, relativeX, relativeY, barWidth, 1);
    }

    /**
     * Starts the timer countdown. If the timer is already running, this method does nothing.
     * It sets up a {@link java.util.TimerTask} to decrement the remaining time at fixed intervals.
     */
    public synchronized void start() {
        if (isRunning.get()) {
            return;
        }

        isRunning.set(true);
        isPaused.set(false);

        timer = new Timer(true); // Daemon thread so it doesn't prevent JVM exit
        timerTask = new TimerTask() {
            @Override
            public void run() {
                if (isPaused.get()) {
                    return; // Do nothing if paused
                }

                long remaining = remainingTimeMillis.addAndGet(-UPDATE_INTERVAL_MS);

                if (onTick != null) {
                    onTick.run(); // Execute onTick callback
                }

                if (remaining <= 0) {
                    remainingTimeMillis.set(0); // Ensure it doesn't go negative
                    stop(); // Stop the timer
                    if (onComplete != null) {
                        onComplete.run(); // Execute onComplete callback
                    }
                }
            }
        };

        // Schedule the task to run repeatedly
        timer.scheduleAtFixedRate(timerTask, UPDATE_INTERVAL_MS, UPDATE_INTERVAL_MS);
    }

    /**
     * Stops the timer. This cancels the internal {@link java.util.Timer} and {@link java.util.TimerTask},
     * releasing their resources.
     */
    public synchronized void stop() {
        isRunning.set(false);
        if (timer != null) {
            timer.cancel(); // Cancel all tasks for this timer
            timer = null;
        }
        if (timerTask != null) {
            timerTask.cancel(); // Cancel the specific task
            timerTask = null;
        }
    }

    /**
     * Pauses the timer. The countdown will halt but can be resumed later.
     */
    public void pause() {
        isPaused.set(true);
    }

    /**
     * Resumes the timer from its paused state.
     */
    public void resume() {
        isPaused.set(false);
    }

    /**
     * Resets the timer to its initial total duration without starting it.
     * Any ongoing timer is stopped first.
     */
    public synchronized void reset() {
        stop();
        remainingTimeMillis.set(totalDurationMillis);
    }

    /**
     * Restarts the timer. This is equivalent to calling {@link #reset()} followed by {@link #start()}.
     */
    public synchronized void restart() {
        reset();
        start();
    }

    /**
     * Formats the given time in milliseconds into a human-readable string
     * based on the currently set {@link TimeFormat}.
     *
     * @param millis The time in milliseconds to format.
     * @return A formatted string representation of the time.
     */
    private String formatTime(long millis) {
        long totalSeconds = Math.max(0, millis) / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        switch (timeFormat) {
            case SECONDS_ONLY:
                return totalSeconds + "s";

            case MINUTES_SECONDS:
                if (hours > 0) {
                    return hours + "h " + minutes + "m " + seconds + "s";
                } else if (minutes > 0) {
                    return minutes + "m " + seconds + "s";
                } else {
                    return seconds + "s";
                }

            case HOURS_MINUTES_SECONDS:
                // Ensures leading zeros or consistent format if hours/minutes are 0,
                // but the original logic prints "0h 0m 10s" when only seconds are present.
                // Replicated the original formatting choice.
                if (hours > 0) {
                    return String.format("%dh %dm %ds", hours, minutes, seconds);
                } else if (minutes > 0) {
                    return String.format("%dm %ds", minutes, seconds);
                } else {
                    return seconds + "s";
                }

            case DECIMAL_SECONDS:
                double decimalSeconds = Math.max(0, millis) / 1000.0;
                return String.format("%.1fs", decimalSeconds);

            default:
                return totalSeconds + "s"; // Fallback
        }
    }

    /**
     * Renders the base element, then draws the progress bar and optionally the time text
     * at their calculated positions relative to the base element.
     *
     * @param buffer The {@link TUIBuffer} to which the timer elements will be drawn.
     */
    @Override
    public void render(TUIBuffer buffer) {
        super.render(buffer); // Render the base element first

        int startX = getX() + relativeX;
        int startY = getY() + relativeY;

        // Calculate current progress (0.0 to 1.0)
        double progress = totalDurationMillis > 0 ?
                (double) remainingTimeMillis.get() / totalDurationMillis : 0.0;
        progress = Math.max(0.0, Math.min(1.0, progress)); // Clamp between 0 and 1

        // Render progress bar visualization
        renderProgressBar(buffer, startX, startY, progress);

        // Render time text if enabled
        if (showText) {
            renderTimeText(buffer, startX, startY + barHeight); // Text appears below the bar
        }
    }

    /**
     * Helper method to draw the graphical progress bar onto the buffer.
     *
     * @param buffer The {@link TUIBuffer} to draw on.
     * @param startX The absolute x-coordinate to start drawing the bar.
     * @param startY The absolute y-coordinate to start drawing the bar.
     * @param progress The current progress (0.0 to 1.0).
     */
    private void renderProgressBar(TUIBuffer buffer, int startX, int startY, double progress) {
        int innerWidth = barWidth - 2; // Space for the actual progress characters, excluding borders
        int filledWidth = (int) Math.round(innerWidth * progress); // Number of characters to fill

        for (int row = 0; row < barHeight; row++) {
            int currentY = startY + row;

            // Draw left border character
            buffer.setChar(startX, currentY, leftBorder, emptyBarFg, emptyBarBg);

            // Draw progress bar content (filled and empty portions)
            for (int col = 0; col < innerWidth; col++) {
                int currentX = startX + 1 + col; // Offset by 1 for the left border

                if (col < filledWidth) {
                    // Draw filled part of the bar
                    buffer.setChar(currentX, currentY, progressChar, progressBarFg, progressBarBg);
                } else {
                    // Draw empty part of the bar
                    buffer.setChar(currentX, currentY, emptyChar, emptyBarFg, emptyBarBg);
                }
            }

            // Draw right border character
            buffer.setChar(startX + barWidth - 1, currentY, rightBorder, emptyBarFg, emptyBarBg);
        }
    }

    /**
     * Helper method to draw the time text onto the buffer.
     *
     * @param buffer The {@link TUIBuffer} to draw on.
     * @param startX The absolute x-coordinate to start drawing the text.
     * @param startY The absolute y-coordinate to start drawing the text.
     */
    private void renderTimeText(TUIBuffer buffer, int startX, int startY) {
        String timeText = prefix + formatTime(remainingTimeMillis.get());

        for (int i = 0; i < timeText.length(); i++) {
            // Ensure text does not exceed the width of the base element
            if (startX + i < getX() + getWidth()) {
                buffer.setChar(startX + i, startY, timeText.charAt(i), textFg, textBg);
            }
        }
    }

    /**
     * Sets the total duration of the timer in milliseconds.
     * If the timer is not running, its remaining time is also reset to this new duration.
     *
     * @param durationMillis The new total duration in milliseconds.
     */
    public void setDuration(long durationMillis) {
        this.totalDurationMillis = durationMillis;
        if (!isRunning.get()) { // Only reset remaining time if timer is not active
            this.remainingTimeMillis.set(durationMillis);
        }
    }

    /**
     * Sets the relative position of the timer bar and text within the decorated base element.
     *
     * @param relativeX The new x-offset from the base element's top-left.
     * @param relativeY The new y-offset from the base element's top-left.
     */
    public void setPosition(int relativeX, int relativeY) {
        this.relativeX = relativeX;
        this.relativeY = relativeY;
    }

    /**
     * Sets the dimensions of the progress bar.
     * Ensures minimum width of 3 and height of 1.
     *
     * @param width The new width of the bar in characters.
     * @param height The new height of the bar in characters.
     */
    public void setBarSize(int width, int height) {
        this.barWidth = Math.max(3, width);
        this.barHeight = Math.max(1, height);
    }

    /**
     * Sets whether the textual representation of the remaining time should be displayed.
     *
     * @param showText {@code true} to show text, {@code false} to hide it.
     */
    public void setShowText(boolean showText) {
        this.showText = showText;
    }

    /**
     * Sets the prefix string displayed before the formatted time (e.g., "Time: ").
     * If {@code null} is passed, it defaults to an empty string.
     *
     * @param prefix The string prefix.
     */
    public void setPrefix(String prefix) {
        this.prefix = prefix != null ? prefix : "";
    }

    /**
     * Sets the format for displaying the remaining time.
     *
     * @param format The {@link TimeFormat} to use.
     */
    public void setTimeFormat(TimeFormat format) {
        this.timeFormat = format;
    }

    /**
     * Sets the foreground and background colors for the filled portion of the progress bar.
     *
     * @param foreground The foreground color for the progress bar.
     * @param background The background color for the progress bar.
     */
    public void setProgressBarColors(short foreground, short background) {
        this.progressBarFg = foreground;
        this.progressBarBg = background;
    }

    /**
     * Sets the foreground and background colors for the empty portion of the progress bar.
     *
     * @param foreground The foreground color for the empty bar.
     * @param background The background color for the empty bar.
     */
    public void setEmptyBarColors(short foreground, short background) {
        this.emptyBarFg = foreground;
        this.emptyBarBg = background;
    }

    /**
     * Sets the foreground and background colors for the time text display.
     *
     * @param foreground The foreground color for the text.
     * @param background The background color for the text.
     */
    public void setTextColors(short foreground, short background) {
        this.textFg = foreground;
        this.textBg = background;
    }

    /**
     * Sets the characters used to represent the filled and empty portions of the progress bar.
     *
     * @param progressChar The character for the filled part.
     * @param emptyChar The character for the empty part.
     */
    public void setProgressBarChars(char progressChar, char emptyChar) {
        this.progressChar = progressChar;
        this.emptyChar = emptyChar;
    }

    /**
     * Sets the characters used for the left and right borders of the progress bar.
     *
     * @param leftBorder The character for the left border.
     * @param rightBorder The character for the right border.
     */
    public void setBorderChars(char leftBorder, char rightBorder) {
        this.leftBorder = leftBorder;
        this.rightBorder = rightBorder;
    }

    /**
     * Sets the {@link Runnable} to be executed when the timer completes its countdown.
     *
     * @param onComplete The {@link Runnable} to execute.
     */
    public void setOnComplete(Runnable onComplete) {
        this.onComplete = onComplete;
    }

    /**
     * Sets the {@link Runnable} to be executed on each update tick of the timer.
     *
     * @param onTick The {@link Runnable} to execute on each tick.
     */
    public void setOnTick(Runnable onTick) {
        this.onTick = onTick;
    }

    /**
     * Checks if the timer is currently running (not stopped or paused).
     *
     * @return {@code true} if the timer is running, {@code false} otherwise.
     */
    public boolean isRunning() {
        return isRunning.get();
    }

    /**
     * Checks if the timer is currently paused.
     *
     * @return {@code true} if the timer is paused, {@code false} otherwise.
     */
    public boolean isPaused() {
        return isPaused.get();
    }

    /**
     * Returns the remaining time in milliseconds.
     *
     * @return The remaining time.
     */
    public long getRemainingTimeMillis() {
        return remainingTimeMillis.get();
    }

    /**
     * Returns the progress as a double value between 0.0 and 1.0, where 1.0 means completed.
     *
     * @return The completion progress.
     */
    public double getProgress() {
        return totalDurationMillis > 0 ?
                1.0 - ((double) remainingTimeMillis.get() / totalDurationMillis) : 1.0;
    }

    /**
     * Returns the total initial duration of the timer in milliseconds.
     *
     * @return The total duration.
     */
    public long getTotalDurationMillis() {
        return totalDurationMillis;
    }

    /**
     * Cleans up resources used by the timer, specifically stopping the internal {@link java.util.Timer}.
     * This method should be called when the decorator is no longer needed to prevent resource leaks.
     */
    public void dispose() {
        stop();
    }
}