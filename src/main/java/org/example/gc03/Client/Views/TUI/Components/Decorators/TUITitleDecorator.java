package org.example.gc03.Client.Views.TUI.Components.Decorators;

import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.example.gc03.Client.Views.TUI.Components.TUIRect;

/**
 * A decorator that adds a centered title to a {@link TUIElement}, typically a {@link TUIRect}.
 * The title is drawn on the top border of the base element.
 * It extends {@link TUIDecorator}, delegating most operations to its base element
 * and adding specific rendering logic for the title.
 */
public class TUITitleDecorator extends TUIDecorator {
    private String title;
    private short fg; // Foreground color for the title text

    /**
     * Constructs a new {@code TUITitleDecorator}.
     *
     * @param baseElement The {@link TUIElement} to which the title will be added (e.g., a rectangle).
     * @param title The string to display as the title.
     * @param fg The foreground color for the title text (e.g., from {@link TUIBuffer} constants).
     */
    public TUITitleDecorator(TUIElement baseElement, String title, short fg) {
        super(baseElement);
        this.title = "< " + title + " >";
        this.fg = fg;
    }

    /**
     * Renders the base element first, and then overlays the centered title
     * on its top border. The title's background is fixed to {@link TUIBuffer#BG_BLACK}.
     *
     * @param buffer The {@link TUIBuffer} to which the title and base element will be drawn.
     */
    @Override
    public void render(TUIBuffer buffer){
        super.render(buffer); // Render the base element first

        int j = 0; // Index for iterating through title characters
        // Calculate the starting X position to center the title on the base element's top edge
        int startingPoint = baseElement.getX() + baseElement.getWidth()/2 - title.length()/2;

        // Draw each character of the title
        for(int i = startingPoint; i < startingPoint + title.length(); i++){
            // Set the character on the buffer at the base element's top row (baseElement.getY())
            // with the specified foreground color and black background.
            buffer.setChar(i, baseElement.getY(), title.charAt(j),  fg, TUIBuffer.BG_BLACK);
            j++;
        }
    }

    /**
     * Sets the title string for this decorator.
     *
     * @param title The new title string.
     */
    public void setTitle(String title) {
        this.title = "< " + title + " >";
    }

    /**
     * Delegates the focus action to the base element.
     */
    @Override
    public void focus(){
        super.focus();
    }

    /**
     * Delegates the leave focus action to the base element.
     */
    @Override
    public void leaveFocus() {
        super.leaveFocus();
    }
}