package org.example.gc03.Client.Views.TUI.Components;

/**
 * Represents a rectangular TUI element that can be rendered as a box, either outlined or filled.
 * The appearance of the rectangle, specifically its border characters, changes when it gains focus.
 * It extends {@link TUIElement} to inherit basic positioning, dimensions, and focus capabilities.
 */
public class TUIRect extends TUIElement {
    private short bg;
    private short fg;
    private boolean filled;
    private short fillerColor = -1;

    /**
     * Constructs a new {@code TUIRect} with specified position, dimensions, background color,
     * foreground color, and fill status. The filler color defaults to the foreground color if filled.
     *
     * @param x The x-coordinate of the top-left corner of the rectangle.
     * @param y The y-coordinate of the top-left corner of the rectangle.
     * @param width The width of the rectangle.
     * @param height The height of the rectangle.
     * @param bg The background color of the rectangle (e.g., from {@link TUIBuffer} constants).
     * @param fg The foreground (border) color of the rectangle (e.g., from {@link TUIBuffer} constants).
     * @param filled {@code true} if the rectangle should be filled with a block character, {@code false} for an outline only.
     */
    public TUIRect(int x, int y, int width, int height, short bg, short fg, boolean filled) {
        super(x,y,width, height);
        this.bg = bg;
        this.fg = fg;
        this.filled = filled;
    }

    /**
     * Constructs a new {@code TUIRect} with specified position, dimensions, background color,
     * foreground color, fill status, and an explicit filler color for the interior if filled.
     *
     * @param x The x-coordinate of the top-left corner of the rectangle.
     * @param y The y-coordinate of the top-left corner of the rectangle.
     * @param width The width of the rectangle.
     * @param height The height of the rectangle.
     * @param bg The background color of the rectangle (e.g., from {@link TUIBuffer} constants).
     * @param fg The foreground (border) color of the rectangle (e.g., from {@link TUIBuffer} constants).
     * @param filled {@code true} if the rectangle should be filled with a block character, {@code false} for an outline only.
     * @param fillerColor The color to use for the filler character if {@code filled} is {@code true}.
     */
    public TUIRect(int x, int y, int width, int height, short bg, short fg, boolean filled, short fillerColor) {
        super(x,y,width, height);
        this.bg = bg;
        this.fg = fg;
        this.filled = filled;
        this.fillerColor = fillerColor;
    }

    /**
     * Renders the rectangle onto the provided {@link TUIBuffer}.
     * The border characters change from single-line to double-line box drawing characters
     * when the rectangle is focused. If {@code filled} is true, the interior is filled
     * with a block character, using {@code fillerColor} if specified, otherwise {@code fg}.
     *
     * @param buffer The {@link TUIBuffer} to which the rectangle will be drawn.
     */
    @Override
    public void render(TUIBuffer buffer) {
        char horizontalChar = '─';
        char verticalChar = '│';
        char topLeftChar = '┌';
        char topRightChar = '┐';
        char bottomLeftChar = '└';
        char bottomRightChar = '┘';

        if(getIsFocused()) {
            horizontalChar = '═'; // U+2550
            verticalChar = '║'; // U+2551
            topLeftChar = '╔'; // U+2552
            topRightChar = '╗'; // U+2555
            bottomLeftChar = '╚'; // U+2558
            bottomRightChar = '╝';// U+255B
        }

        char filler = '█';
        int x = getX();
        int y = getY();
        int width = getWidth();
        int height = getHeight();

        // Draw corners
        buffer.setChar(x, y, topLeftChar, fg, bg);
        buffer.setChar(x + width - 1, y, topRightChar, fg, bg);
        buffer.setChar(x, y + height- 1, bottomLeftChar, fg, bg);
        buffer.setChar(x + width - 1, y + height - 1, bottomRightChar, fg, bg);

        // Draw horizontal borders
        for (int i = 1; i < width - 1; i++) {
            buffer.setChar(x + i, y, horizontalChar, fg, bg);
            buffer.setChar(x + i, y + height - 1, horizontalChar, fg, bg);
        }

        // Draw vertical borders
        for (int i = 1; i < height - 1; i++) {
            buffer.setChar(x, y + i, verticalChar, fg, bg);
            buffer.setChar(x + width - 1, y + i, verticalChar, fg, bg);
        }

        // Fill the interior if specified
        if(filled){
            for(int i = y + 1; i < y + height - 1; i++) {
                for(int j = x + 1; j < x + width - 1; j++) {
                    if(fillerColor != -1){
                        buffer.setChar(j, i, filler, fillerColor, bg);
                    }
                    else{
                        buffer.setChar(j, i, filler, fg, bg);
                    }
                }
            }
        }
    }

    /**
     * Sets the focus state of this rectangle to true, provided it is focusable.
     * This method calls {@link #setIsFocused(boolean)} to update the internal state
     * and trigger any {@code onFocus} callbacks.
     */
    @Override
    public void focus() {
        if(isFocusable()) {
            setIsFocused(true);
        }
    }

    /**
     * Sets the foreground (border) color of the rectangle.
     *
     * @param fg The new foreground color (e.g., from {@link TUIBuffer} constants).
     */
    @Override
    public void setForeground(short fg) {
        this.fg = fg;
    }

    /**
     * Sets the background color of the rectangle.
     *
     * @param bg The new background color (e.g., from {@link TUIBuffer} constants).
     */
    @Override
    public void setBackground(short bg) {
        this.bg = bg;
    }

    /**
     * Set fill for the background
     */
    public void setFilled(boolean filled) {
        this.filled = filled;
    }

    /**
     * Sets the focus state of this rectangle to false.
     * This method calls {@link #setIsFocused(boolean)} to update the internal state
     * and trigger any {@code onLeaveFocus} callbacks.
     */
    @Override
    public void leaveFocus() {
        setIsFocused(false);
    }

    /**
     * Returns the current background color of the rectangle.
     *
     * @return The background color short value.
     */
    @Override
    public short getBackground() {
        return bg;
    }

    /**
     * Returns the current foreground (border) color of the rectangle.
     *
     * @return The foreground color short value.
     */
    @Override
    public short getForeground() {
        return fg;
    }
}