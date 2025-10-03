package org.example.gc03.Client.Views.TUI.Components;

import org.jline.terminal.Terminal;
import org.jline.utils.InfoCmp;

import java.util.Arrays;

/**
 * The {@code TUIBuffer} class represents an in-memory buffer for a Text User Interface (TUI).
 * It manages characters and their associated foreground and background attributes, allowing
 * for efficient rendering to a JLine {@link Terminal}.
 * <p>
 * This buffer acts as a canvas where text and colors can be drawn before being flushed to the actual terminal.
 * It provides methods for setting individual characters, clearing the buffer, printing strings,
 * and rendering the entire buffer content to the terminal with appropriate ANSI escape codes for coloring.
 * </p>
 */
public class TUIBuffer {
    private char[][] chars;
    private short[][] attributes;
    private int width;
    private int height;

    // ANSI Foreground Color Constants
    /**
     * ANSI escape code for black foreground color.
     */
    public static final short FG_BLACK = 30;
    /**
     * ANSI escape code for red foreground color.
     */
    public static final short FG_RED = 31;
    /**
     * ANSI escape code for green foreground color.
     */
    public static final short FG_GREEN = 32;
    /**
     * ANSI escape code for yellow foreground color.
     */
    public static final short FG_YELLOW = 33;
    /**
     * ANSI escape code for blue foreground color.
     */
    public static final short FG_BLUE = 34;
    /**
     * ANSI escape code for magenta foreground color.
     */
    public static final short FG_MAGENTA = 35;
    /**
     * ANSI escape code for cyan foreground color.
     */
    public static final short FG_CYAN = 36;
    /**
     * ANSI escape code for white foreground color.
     */
    public static final short FG_WHITE = 37;

    // ANSI Background Color Constants
    /**
     * ANSI escape code for black background color.
     */
    public static final short BG_BLACK = 40;
    /**
     * ANSI escape code for red background color.
     */
    public static final short BG_RED = 41;
    /**
     * ANSI escape code for green background color.
     */
    public static final short BG_GREEN = 42;
    /**
     * ANSI escape code for yellow background color.
     */
    public static final short BG_YELLOW = 43;
    /**
     * ANSI escape code for blue background color.
     */
    public static final short BG_BLUE = 44;
    /**
     * ANSI escape code for magenta background color.
     */
    public static final short BG_MAGENTA = 45;
    /**
     * ANSI escape code for cyan background color.
     */
    public static final short BG_CYAN = 46;
    /**
     * ANSI escape code for white background color.
     */
    public static final short BG_WHITE = 47;
    /**
     * ANSI escape code for dark gray background color.
     */
    public static final short BG_DARK_GRAY = 100;

    /**
     * Constructs a new {@code TUIBuffer} with the specified width and height.
     * The buffer is initialized with spaces and default white foreground/black background colors.
     *
     * @param width The width of the TUI buffer in characters.
     * @param height The height of the TUI buffer in characters.
     */
    public TUIBuffer(int width, int height) {
        this.width = width;
        this.height = height;
        chars = new char[height][width];
        attributes = new short[height][width];
        clear();
    }

    /**
     * Sets a character at the specified coordinates within the buffer, along with its
     * foreground and background colors. The attributes are combined into a single short
     * where foreground is in the lower 8 bits and background is in the upper 8 bits.
     * The coordinates are 0-indexed.
     * This method is thread-safe.
     *
     * @param x The x-coordinate (column) of the character.
     * @param y The y-coordinate (row) of the character.
     * @param c The character to set.
     * @param fg The foreground color (e.g., {@link #FG_WHITE}).
     * @param bg The background color (e.g., {@link #BG_BLACK}).
     */
    public synchronized void setChar(int x, int y, char c, short fg, short bg) {
        if(x >= 0 && x < width && y >= 0 && y < height) {
            chars[y][x] = c;
            attributes[y][x] = (short)(fg | (bg << 8));
        }
    }

    /**
     * Renders the current content of the buffer to the provided JLine {@link Terminal}.
     * This method efficiently updates the terminal by sending ANSI escape codes to set
     * cursor position, hide the cursor, change colors, and print characters.
     * It optimizes rendering by only sending new color codes when the color changes.
     * After rendering, it flushes the terminal's writer.
     * This method is thread-safe.
     *
     * @param terminal The JLine {@link Terminal} to which the buffer content will be rendered.
     */
    public synchronized void render(Terminal terminal) {
        terminal.puts(InfoCmp.Capability.cursor_invisible); // Hide cursor
        terminal.puts(InfoCmp.Capability.cursor_address, 0, 0); // Move cursor to top-left (0,0)

        short lastFg = -1; // Keep track of the last foreground color applied
        short lastBg = -1; // Keep track of the last background color applied

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < height; i++) { // Iterate through rows
            for (int j = 0; j < width; j++) { // Iterate through columns
                short attr = attributes[i][j];
                short fg = (short)(attr & 0xFF);         // Extract foreground color (lower 8 bits)
                short bg = (short)((attr >> 8) & 0xFF);  // Extract background color (upper 8 bits)

                // If colors have changed since the last character, append new ANSI color codes
                if (lastFg != fg || lastBg != bg) {
                    lastFg = fg;
                    lastBg = bg;
                    sb.append(String.format("\33[%d;%dm", fg, bg)); // ANSI SGR (Select Graphic Rendition) code
                }
                sb.append(chars[i][j]); // Append the character
            }
            // Reset colors at the end of each line to avoid color bleed to the next line
            // unless it's the very last line. This is a common practice for terminal output.
            if(i < height - 1) {
                sb.append("\033[0m"); // ANSI reset code
            }
        }

        terminal.writer().print(sb.toString()); // Print the entire buffer content
        terminal.flush(); // Ensure all output is sent to the terminal

        terminal.puts(InfoCmp.Capability.carriage_return); // Move cursor to start of current line
        terminal.puts(InfoCmp.Capability.clr_eol);         // Clear to end of line (useful for leftover characters)
        // Note: The cursor is left invisible. The caller or next render might make it visible.
    }

    /**
     * Clears the entire buffer. All characters are reset to spaces (' ') and
     * all attributes are set to default white foreground on black background ({@link #FG_WHITE}, {@link #BG_BLACK}).
     * This method is thread-safe.
     */
    public synchronized void clear() {
        for (int y = 0; y < height; y++) {
            Arrays.fill(chars[y], ' '); // Fill row with spaces
            Arrays.fill(attributes[y], (short)(FG_WHITE | (BG_BLACK << 8))); // Fill row with default attributes
        }
    }

    /**
     * Prints a string to the buffer starting at the specified coordinates with the given
     * foreground and background colors. The string will be truncated if it extends beyond
     * the buffer's width.
     * This method uses {@link #setChar(int, int, char, short, short)} internally.
     * This method is thread-safe.
     *
     * @param x The starting x-coordinate (column) for the string.
     * @param y The starting y-coordinate (row) for the string.
     * @param str The string to print.
     * @param fg The foreground color for the string.
     * @param bg The background color for the string.
     */
    public synchronized void printString(int x, int y, String str, short fg, short bg) {
        for (int i = 0; i < str.length(); i++) {
            if (x + i < width) { // Check if the character is within the buffer's width
                // The setChar method has its own bounds check (x > 0 && x < width && y > 0 && y < height).
                // If setChar's logic is kept, then characters at x=0 or y=0 might not be drawn.
                // Assuming `printString` intends to draw at the exact `x`, `y` passed,
                // and if `setChar` is fixed to use `x >= 0`, `y >= 0`, this loop behaves as expected.
                // With current setChar, characters at x=0 will not be printed.
                setChar(x + i, y, str.charAt(i), fg, bg);
            }
        }
    }

    /**
     * Returns the height of the TUI buffer.
     *
     * @return The height of the buffer in characters.
     */
    public int getHeight() {
        return height;
    }

    /**
     * Returns the width of the TUI buffer.
     *
     * @return The width of the buffer in characters.
     */
    public int getWidth() {
        return width;
    }
}