package org.example.gc03.Client.Views.TUI.Components.Decorators;

import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.jline.terminal.Terminal;

/**
 * A decorator that draws multiline text onto a {@link TUIElement}, typically within its bounds.
 * It supports basic ANSI escape code parsing (SGR parameters for foreground/background colors and reset)
 * to allow styled text. Text automatically wraps and handles newlines, truncating if it exceeds
 * the available display area.
 */
public class TUITextDecorator extends TUIDecorator {
    private String text;
    private int relativeTextX; // X-offset from the base element's top-left for text rendering
    private int relativeTextY; // Y-offset from the base element's top-left for text rendering
    private short defaultForegroundColor;
    private short defaultBackgroundColor;

    private static final String ANSI_ESC_INTRO = "\u001B["; // Standard ANSI escape sequence introducer

    /**
     * Constructs a new {@code TUITextDecorator} with explicit text, relative positioning,
     * and default foreground/background colors.
     *
     * @param baseElement The {@link TUIElement} to which the text will be added.
     * @param text The initial string content. Can contain ANSI escape codes for styling.
     * @param relativeTextX The x-offset from the base element's top-left corner where text drawing begins.
     * @param relativeTextY The y-offset from the base element's top-left corner where text drawing begins.
     * @param foregroundColor The default foreground color for text that is not explicitly styled by ANSI codes.
     * @param backgroundColor The default background color for text that is not explicitly styled by ANSI codes.
     */
    public TUITextDecorator(TUIElement baseElement, String text, int relativeTextX, int relativeTextY, short foregroundColor, short backgroundColor) {
        super(baseElement);
        this.text = text != null ? text : ""; // Ensure text is never null
        this.relativeTextX = relativeTextX;
        this.relativeTextY = relativeTextY;
        this.defaultForegroundColor = foregroundColor;
        this.defaultBackgroundColor = backgroundColor;
    }

    /**
     * Constructs a new {@code TUITextDecorator} with text and relative positioning,
     * using default white foreground and black background colors.
     *
     * @param baseElement The {@link TUIElement} to which the text will be added.
     * @param text The initial string content. Can contain ANSI escape codes for styling.
     * @param relativeTextX The x-offset from the base element's top-left corner where text drawing begins.
     * @param relativeTextY The y-offset from the base element's top-left corner where text drawing begins.
     */
    public TUITextDecorator(TUIElement baseElement, String text, int relativeTextX, int relativeTextY) {
        this(baseElement, text, relativeTextX, relativeTextY, TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK);
    }

    /**
     * Renders the base element, then draws the managed text onto the provided {@link TUIBuffer}.
     * It handles line breaks, automatic text wrapping based on the available width,
     * and basic parsing of ANSI SGR (Select Graphic Rendition) escape codes
     * to apply inline foreground and background colors. Text is truncated if it
     * exceeds the available display height.
     *
     * @param buffer The {@link TUIBuffer} to which the text and base element will be drawn.
     */
    @Override
    public void render(TUIBuffer buffer) {
        super.render(buffer); // Render the base element first

        if (this.text == null || this.text.isEmpty()) {
            return; // Nothing to draw if text is null or empty
        }

        short currentFg = this.defaultForegroundColor;
        short currentBg = this.defaultBackgroundColor;

        // Calculate absolute starting coordinates for text within the base element
        int textStartX = getX() + relativeTextX;
        int textStartY = getY() + relativeTextY;

        // Calculate the maximum width and height available for text display
        int textDisplayMaxWidth = getWidth() - (relativeTextX * 2);
        int textDisplayMaxHeight = getHeight() - (relativeTextY * 2);

        // If the calculated display area is invalid, return
        if (textDisplayMaxWidth <= 0 || textDisplayMaxHeight <= 0) {
            return;
        }

        int currentDrawX = textStartX;
        int currentDrawY = textStartY;
        int textLength = text.length();

        // Iterate through the text character by character
        for (int i = 0; i < textLength; ) {
            // Stop rendering if current line exceeds maximum display height
            if (currentDrawY >= textStartY + textDisplayMaxHeight) {
                break;
            }

            // Check for ANSI escape sequence (e.g., "\u001B[31m")
            if (text.startsWith(ANSI_ESC_INTRO, i)) {
                int endOfParams = i + ANSI_ESC_INTRO.length();
                int endOfSequence = -1;

                // Find the 'm' character that terminates the SGR sequence
                for(int j = endOfParams; j < textLength; j++) {
                    if (text.charAt(j) == 'm') {
                        endOfSequence = j;
                        break;
                    }

                    // Only allow digits and semicolons within the SGR parameters
                    if (!Character.isDigit(text.charAt(j)) && text.charAt(j) != ';') {
                        break; // Not a valid SGR sequence
                    }
                }

                if (endOfSequence != -1) {
                    // Extract the SGR parameters (e.g., "31;40")
                    String sgrParamsString = text.substring(endOfParams, endOfSequence);
                    String[] params = sgrParamsString.isEmpty() ? new String[]{"0"} : sgrParamsString.split(";");

                    // Parse each SGR parameter
                    for (String paramStr : params) {
                        if (paramStr.isEmpty()) paramStr = "0"; // Handle empty parameters (e.g., "ESC[;m") as reset

                        try {
                            int code = Integer.parseInt(paramStr);
                            if (code == 0) { // Reset attributes
                                currentFg = this.defaultForegroundColor;
                                currentBg = this.defaultBackgroundColor;
                            } else if (code >= 30 && code <= 37) { // Standard foreground colors
                                currentFg = (short) code;
                            } else if (code == 39) { // Reset foreground
                                currentFg = this.defaultForegroundColor;
                            } else if (code >= 40 && code <= 47) { // Standard background colors
                                currentBg = (short) code;
                            } else if (code == 49) { // Reset background
                                currentBg = this.defaultBackgroundColor;
                            }
                            // Other SGR codes (e.g., bold, italic) are ignored for simplicity.

                        } catch (NumberFormatException ignored) {
                            // Ignore invalid number formats within the escape sequence
                        }
                    }
                    i = endOfSequence + 1; // Move index past the processed escape sequence
                    continue; // Continue to the next character in the loop
                }
            }

            char c = text.charAt(i);

            // Handle newline character
            if (c == '\n') {
                currentDrawY++;
                currentDrawX = textStartX; // Reset X for the new line
                i++;
                // Check if new line exceeds display height
                if (currentDrawY >= textStartY + textDisplayMaxHeight) break;
                continue; // Move to next character
            }

            // Draw the character if within the display width
            if (currentDrawX < textStartX + textDisplayMaxWidth) {
                buffer.setChar(currentDrawX, currentDrawY, c, currentFg, currentBg);
            }

            currentDrawX++; // Move to the next column
            i++;            // Move to the next character in the source text

            // Handle automatic text wrapping if current line exceeds display width
            if (currentDrawX >= textStartX + textDisplayMaxWidth) {
                // Check if there's space for a new line within the display height
                if (currentDrawY < textStartY + textDisplayMaxHeight - 1) {
                    currentDrawY++; // Move to the next line
                    currentDrawX = textStartX; // Reset X for the new line
                } else {
                    // If no more lines can be drawn and there's more text (not just a trailing newline), break
                    if (i < textLength && text.charAt(i) != '\n') {
                        break;
                    }
                }
            }
        }
    }

    /**
     * Returns the current text content of the decorator.
     * @return The text string.
     */
    public String getText() {
        return text;
    }

    /**
     * Appends a newline character to the current text, effectively starting a new line.
     */
    public void endl() {
        this.text = (this.text == null ? "" : this.text) + "\n";
    }

    /**
     * Sets the text content for the decorator, replacing any existing text.
     * If the input text is {@code null}, it defaults to an empty string.
     * @param text The new text string.
     */
    public void setText(String text) {
        this.text = text != null ? text : "";
    }

    /**
     * Appends a given string to the current text content.
     * If the text to concatenate is {@code null}, it appends an empty string.
     * @param textToConcat The string to append.
     */
    public void concatText(String textToConcat) {
        this.text = (this.text == null ? "" : this.text) + (textToConcat != null ? textToConcat : "");
    }

    /**
     * Sets the relative starting position (offsets) for where the text will be drawn
     * within the base element's bounds.
     * @param relativeX The new x-offset.
     * @param relativeTextY The new y-offset.
     */
    public void setRelativePosition(int relativeX, int relativeTextY) {
        this.relativeTextX = relativeX;
        this.relativeTextY = relativeTextY;
    }

    /**
     * Sets the default foreground and background colors for the text.
     * These colors are used when no ANSI escape codes are applied, or after a reset code (SGR 0).
     * @param foreground The default foreground color.
     * @param background The default background color.
     */
    public void setColors(short foreground, short background) {
        this.defaultForegroundColor = foreground;
        this.defaultBackgroundColor = background;
    }
}