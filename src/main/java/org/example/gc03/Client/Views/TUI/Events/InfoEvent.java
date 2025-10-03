package org.example.gc03.Client.Views.TUI.Events;

/**
 * Represents a TUI event carrying general informational messages or prompts.
 * This event is typically used to display non-critical notifications,
 * instructions, or questions to the user in a designated info display area
 * or pop-up within the TUI.
 */
public class InfoEvent extends TUIEvent {
    /**
     * The title of the informational message, often displayed prominently
     * (e.g., in a message box header).
     */
    public String title;
    /**
     * The main content of the informational message or prompt.
     */
    public String message;

    /**
     * Constructs a new {@code InfoEvent}.
     *
     * @param title The title for the information message.
     * @param message The content of the information message.
     */
    public InfoEvent(String title, String message) {
        this.title = title;
        this.message = message;
    }
}