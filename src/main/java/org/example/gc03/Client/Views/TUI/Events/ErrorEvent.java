package org.example.gc03.Client.Views.TUI.Events;

/**
 * Represents a TUI event carrying an error message.
 * This event is typically used to display critical feedback,
 * warnings, or error conditions to the user in a designated error display area
 * or pop-up within the TUI.
 */
public class ErrorEvent extends TUIEvent {
    /**
     * The title of the error message, often displayed prominently
     * (e.g., in a message box header).
     */
    public String title;
    /**
     * The detailed content of the error message, explaining the issue.
     */
    public String message;

    /**
     * Constructs a new {@code ErrorEvent}.
     *
     * @param title The title for the error message.
     * @param message The content of the error message.
     */
    public ErrorEvent(String title, String message) {
        this.title = title;
        this.message = message;
    }
}