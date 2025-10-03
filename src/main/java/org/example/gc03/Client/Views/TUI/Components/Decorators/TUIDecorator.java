package org.example.gc03.Client.Views.TUI.Components.Decorators;

import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.example.gc03.utils.Position;
import org.jline.keymap.KeyMap;
import org.jline.terminal.Terminal;

/**
 * An abstract base class for TUI decorators. This class implements the Decorator design pattern,
 * allowing for dynamic addition of responsibilities to a {@link TUIElement} without modifying
 * its core structure. Decorators wrap a {@code baseElement} and delegate most {@link TUIElement}
 * method calls to it, while potentially adding pre- or post-processing logic in their
 * concrete implementations.
 */
public abstract class TUIDecorator extends TUIElement {
    protected TUIElement baseElement;

    /**
     * Constructs a new {@code TUIDecorator} wrapping a given base {@link TUIElement}.
     * The decorator inherits the position and dimensions from its base element.
     *
     * @param baseElement The {@link TUIElement} to be decorated.
     */
    public TUIDecorator(TUIElement baseElement) {
        super(baseElement.getX(), baseElement.getY(), baseElement.getWidth(), baseElement.getHeight());
        this.baseElement = baseElement;
    }

    /**
     * Returns the underlying base {@link TUIElement} that this decorator wraps.
     *
     * @return The base {@link TUIElement}.
     */
    public TUIElement getBaseElement() {
        return baseElement;
    }

    /**
     * Delegates the rendering responsibility to the base element.
     * Subclasses can override this to add drawing logic before or after calling super.render().
     *
     * @param buffer The {@link TUIBuffer} to which the element should render its content.
     */
    @Override
    public void render(TUIBuffer buffer) {
        baseElement.render(buffer);
    }

    /**
     * Delegates the focus action to the base element.
     * Subclasses can override this to add behavior when the decorator gains focus.
     */
    @Override
    public void focus() {
        baseElement.focus();
    }

    /**
     * Delegates the focus state check to the base element.
     *
     * @return {@code true} if the base element is focused, {@code false} otherwise.
     */
    @Override
    public boolean getIsFocused() {
        return baseElement.getIsFocused();
    }

    /**
     * Delegates the leave focus action to the base element.
     * Subclasses can override this to add behavior when the decorator loses focus.
     */
    @Override
    public void leaveFocus() {
        baseElement.leaveFocus();
    }

    /**
     * Delegates input handling to the base element.
     * Subclasses can override this to intercept or add input processing.
     *
     * @param input The logical input string (e.g., "SELECT", "UP").
     */
    @Override
    public void handleInput(String input){
        baseElement.handleInput(input);
    }

    /**
     * Delegates position setting to the base element.
     *
     * @param position A {@link Position} object containing the new x and y coordinates.
     */
    @Override
    public void setPosition(Position position){
        baseElement.setPosition(position);
    }

    /**
     * Delegates dimension setting to the base element.
     *
     * @param width The new width of the element.
     * @param height The new height of the element.
     */
    @Override
    public void setDimensions(int width, int height){
        baseElement.setDimensions(width, height);
    }

    /**
     * Delegates the retrieval of the {@link KeyMap} to the base element.
     *
     * @return The {@link KeyMap} of the base element.
     */
    @Override
    public KeyMap<String> getKeyMap(){
        return baseElement.getKeyMap();
    }

    /**
     * Delegates the retrieval of the x-coordinate to the base element.
     *
     * @return The x-coordinate of the base element.
     */
    @Override
    public int getX(){
        return baseElement.getX();
    }

    /**
     * Delegates the retrieval of the y-coordinate to the base element.
     *
     * @return The y-coordinate of the base element.
     */
    @Override
    public int getY(){
        return baseElement.getY();
    }

    /**
     * Delegates the setting of the "on select" runnable to the base element.
     *
     * @param runnable The {@link Runnable} to execute on select.
     */
    @Override
    public void setOnSelect(Runnable runnable){
        baseElement.setOnSelect(runnable);
    }

    /**
     * Delegates the setting of the "on leave focus" runnable to the base element.
     *
     * @param runnable The {@link Runnable} to execute when focus is lost.
     */
    public void setOnLeaveFocus(Runnable runnable){
        baseElement.setOnLeaveFocus(runnable);
    }

    /**
     * Delegates the setting of the "on focus" runnable to the base element.
     *
     * @param runnable The {@link Runnable} to execute when focus is gained.
     */
    public void setOnFocus(Runnable runnable){
        baseElement.setOnFocus(runnable);
    }

    /**
     * Delegates the setting of the foreground color to the base element.
     *
     * @param fg The foreground color short value.
     */
    @Override
    public void setForeground(short fg){
        baseElement.setForeground(fg);
    }

    /**
     * Delegates the setting of the background color to the base element.
     *
     * @param bg The background color short value.
     */
    @Override
    public void setBackground(short bg){
        baseElement.setBackground(bg);
    }

    /**
     * Delegates the retrieval of the foreground color to the base element.
     *
     * @return The foreground color short value.
     */
    @Override
    public short getForeground(){
        return baseElement.getForeground();
    }

    /**
     * Delegates the retrieval of the background color to the base element.
     *
     * @return The background color short value.
     */
    @Override
    public short getBackground(){
        return baseElement.getBackground();
    }

    /**
     * Delegates the clearing of input callbacks to the base element.
     */
    @Override
    public void clearInputCallbacks() {
        baseElement.clearInputCallbacks();
    }

    /**
     * Delegates the setting of an input callback to the base element.
     *
     * @param input The input string (e.g., "LEFT", "myCustomAction").
     * @param callback The {@link Runnable} to execute when the input matches.
     */
    public void setInputCallback(String input, Runnable callback){
        baseElement.setInputCallback(input, callback);
    }

    /**
     * Delegates the removal of an input callback to the base element.
     *
     * @param input The input string for which to remove the callback.
     */
    public void removeInputCallback(String input){
        baseElement.removeInputCallback(input);
    }
}