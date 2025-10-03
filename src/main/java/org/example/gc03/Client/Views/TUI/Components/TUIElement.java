package org.example.gc03.Client.Views.TUI.Components;

import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.utils.Position;
import org.jline.keymap.KeyMap;
import org.jline.terminal.Terminal;
import org.jline.utils.InfoCmp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * An abstract base class for all Text User Interface (TUI) components.
 * This class provides fundamental properties and behaviors common to UI elements,
 * such as position, dimensions, focus management, and input handling through JLine's KeyMap.
 * <p>
 * Subclasses must implement the {@link #render(TUIBuffer)}, {@link #focus()}, and {@link #leaveFocus()}
 * methods to define their specific drawing logic and focus-related visual changes.
 * </p>
 */
public abstract class TUIElement {
    private final KeyMap<String> keyMap;
    private final KeyMap<String> defaultKeyMap; // Note: This field is initialized but not used in the provided code.
    private int x;
    private int y;
    private int width;
    private int height;
    private boolean isFocusable;
    private boolean isFocused;
    private Runnable onSelect;
    private Runnable onLeaveFocus;
    private Runnable onFocus;
    private final Map<String,Runnable> inputCallbacks;

    /**
     * Constructs a new {@code TUIElement} with the specified position and dimensions.
     * Initializes default key bindings for common actions like SELECT, FOCUS, UNFOCUS, CANCEL, help, and quit.
     * By default, an element is focusable but not focused.
     *
     * @param x The x-coordinate (column) of the top-left corner of the element.
     * @param y The y-coordinate (row) of the top-left corner of the element.
     * @param width The width of the element.
     * @param height The height of the element.
     */
    public TUIElement(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.keyMap = new KeyMap<String>();
        this.defaultKeyMap = new KeyMap<String>(); // This keymap is initialized but not actively used or merged with `keyMap`.

        // Default key bindings for the element's key map
        keyMap.bind("SELECT", "\r"); // Enter key
        keyMap.bind("FOCUS", "\t"); // Tab key
        keyMap.bind("UNFOCUS", String.valueOf((char)27)); // Escape key
        keyMap.bind("CANCEL", KeyMap.ctrl('c')); // Ctrl+C
        keyMap.bind("w", "w");
        keyMap.bind("a", "a");
        keyMap.bind("s", "s");
        keyMap.bind("d", "d");

        // Default key bindings for the separate defaultKeyMap (currently unused in logic)
        defaultKeyMap.bind("LEFT", String.valueOf((char)37)); // ASCII for left arrow (might not be correct for all terminals)
        defaultKeyMap.bind("UP", String.valueOf((char)38));   // ASCII for up arrow
        defaultKeyMap.bind("RIGHT", String.valueOf((char)39)); // ASCII for right arrow
        defaultKeyMap.bind("DOWN", String.valueOf((char)40));  // ASCII for down arrow
        defaultKeyMap.bind("SELECT", "\r");
        defaultKeyMap.bind("FOCUS", "\t");
        defaultKeyMap.bind("UNFOCUS", String.valueOf((char)27));
        defaultKeyMap.bind("CANCEL", KeyMap.ctrl('c'));

        this.isFocusable = true;
        this.isFocused = false;
        this.inputCallbacks = new HashMap<>();
    }

    /**
     * Abstract method to be implemented by subclasses to define how the element
     * draws itself onto the provided {@link TUIBuffer}.
     *
     * @param buffer The {@link TUIBuffer} to which the element should render its content.
     */
    public abstract void render(TUIBuffer buffer);

    /**
     * Abstract method to be implemented by subclasses to define actions or visual changes
     * when the element gains focus.
     */
    public abstract void focus();

    /**
     * Abstract method to be implemented by subclasses to define actions or visual changes
     * when the element loses focus.
     */
    public abstract void leaveFocus();

    /**
     * Returns the {@link KeyMap} associated with this TUI element. This key map
     * defines how raw terminal input sequences are translated into logical command strings
     * for this specific element.
     *
     * @return The {@link KeyMap} for this element.
     */
    public KeyMap<String> getKeyMap() {
        return keyMap;
    }

    /**
     * Checks if this TUI element currently has focus.
     *
     * @return {@code true} if the element is focused, {@code false} otherwise.
     */
    public boolean getIsFocused(){
        return isFocused;
    }

    /**
     * Sets the focus state of this TUI element.
     * If {@code isFocused} is set to {@code true} and an {@code onFocus} runnable is set,
     * it will be executed asynchronously via {@link ViewTUI#runLater(Runnable)}.
     * If {@code isFocused} is set to {@code false} and an {@code onLeaveFocus} runnable is set,
     * it will be executed asynchronously.
     *
     * @param isFocused {@code true} to give focus to the element, {@code false} to remove it.
     */
    public void setIsFocused(boolean isFocused){
        if(isFocused && onFocus != null){
            ViewTUI.runLater(onFocus);
        }
        if(!isFocused && onLeaveFocus != null){
            ViewTUI.runLater(onLeaveFocus);
        }
        this.isFocused = isFocused;
    }

    /**
     * Returns the width of the TUI element.
     *
     * @return The width in characters.
     */
    public int getWidth(){return width;};

    /**
     * Returns the height of the TUI element.
     *
     * @return The height in characters.
     */
    public int getHeight(){return height;};

    /**
     * Returns the x-coordinate (column) of the top-left corner of the element.
     *
     * @return The x-coordinate.
     */
    public int getX(){return x;};

    /**
     * Returns the y-coordinate (row) of the top-left corner of the element.
     *
     * @return The y-coordinate.
     */
    public int getY(){return y;};

    /**
     * Checks if this TUI element is capable of receiving focus.
     *
     * @return {@code true} if the element is focusable, {@code false} otherwise.
     */
    public boolean isFocusable(){
        return isFocusable;
    };

    /**
     * Sets whether this TUI element can receive focus.
     *
     * @param focusable {@code true} to make the element focusable, {@code false} otherwise.
     */
    public void setIsFocusable(boolean focusable){
        isFocusable = focusable;
    };

    /**
     * Handles a logical input string received from the terminal.
     * This method checks for predefined actions like "SELECT" and "UNFOCUS" and
     * executes associated callbacks. It also checks for custom input callbacks
     * registered via {@link #setInputCallback(String, Runnable)}.
     * All callbacks are executed asynchronously via {@link ViewTUI#runLater(Runnable)}.
     *
     * @param input The logical input string (e.g., "SELECT", "UP", "a").
     */
    public void handleInput(String input){
        if(input.equals("SELECT") && onSelect != null){
            ViewTUI.runLater(onSelect);
        }
        if(input.equals("UNFOCUS") && onLeaveFocus != null){
            ViewTUI.runLater(onLeaveFocus);
        }
        Runnable inputCallback = inputCallbacks.get(input);
        if(inputCallback != null){
            ViewTUI.runLater(inputCallback);
        }
    }

    /**
     * Registers a callback {@link Runnable} to be executed when a specific
     * input string is received by this element.
     *
     * @param input The input string (e.g., "LEFT", "myCustomAction").
     * @param callback The {@link Runnable} to execute when the input matches.
     */
    public void setInputCallback(String input, Runnable callback){
        inputCallbacks.put(input, callback);
    }

    /**
     * Removes a previously registered input callback for a given input string.
     *
     * @param input The input string for which to remove the callback.
     */
    public void removeInputCallback(String input){
        inputCallbacks.remove(input);
    }

    /**
     * Clears all registered input callbacks for this element.
     */
    public void clearInputCallbacks(){
        inputCallbacks.clear();
    }

    /**
     * Sets the position (x, y coordinates) of the TUI element.
     *
     * @param position A {@link Position} object containing the new x and y coordinates.
     */
    public void setPosition(Position position){
        this.x = position.getX();
        this.y = position.getY();
    }

    /**
     * Sets the dimensions (width and height) of the TUI element.
     *
     * @param width The new width of the element.
     * @param height The new height of the element.
     */
    public void setDimensions(int width, int height){
        this.width = width;
        this.height = height;
    }

    /**
     * Sets the {@link Runnable} to be executed when the "SELECT" action is triggered on this element.
     * This typically happens when the Enter key is pressed while the element is focused.
     *
     * @param onSelect The {@link Runnable} to execute.
     */
    public void setOnSelect(Runnable onSelect){
        this.onSelect = onSelect;
    }

    /**
     * Sets the {@link Runnable} to be executed when the element loses focus.
     * This typically happens when the Escape key is pressed or focus shifts to another element.
     *
     * @param onLeaveFocus The {@link Runnable} to execute.
     */
    public void setOnLeaveFocus(Runnable onLeaveFocus){
        this.onLeaveFocus = onLeaveFocus;
    }

    /**
     * Placeholder method for setting the foreground color. Subclasses that support
     * customizable colors should override this method.
     *
     * @param fg The foreground color short value (e.g., from {@link TUIBuffer} constants).
     */
    public void setForeground(short fg){}

    /**
     * Placeholder method for setting the background color. Subclasses that support
     * customizable colors should override this method.
     *
     * @param bg The background color short value (e.g., from {@link TUIBuffer} constants).
     */
    public void setBackground(short bg){}

    /**
     * Placeholder method for getting the current background color. Subclasses that support
     * customizable colors should override this method.
     *
     * @return The background color short value, or 0 if not implemented.
     */
    public short getBackground(){return 0;}

    /**
     * Placeholder method for getting the current foreground color. Subclasses that support
     * customizable colors should override this method.
     *
     * @return The foreground color short value, or 0 if not implemented.
     */
    public short getForeground(){return 0;}

    /**
     * Sets the {@link Runnable} to be executed when the element gains focus.
     * This typically happens when the Tab key is pressed or focus shifts to this element.
     *
     * @param onFocus The {@link Runnable} to execute.
     */
    public void setOnFocus(Runnable onFocus){
        this.onFocus = onFocus;
    }
}