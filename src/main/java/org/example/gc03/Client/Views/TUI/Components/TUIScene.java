package org.example.gc03.Client.Views.TUI.Components;

import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITextDecorator;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITitleDecorator;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.utils.Position;
import org.jline.keymap.KeyMap;
import org.jline.terminal.Terminal;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a logical "scene" or screen within a Text User Interface (TUI).
 * A {@code TUIScene} is a container for multiple {@link TUIElement}s, managing
 * their rendering and focus. It provides mechanisms for cycling focus among its
 * child elements and displaying informational or error messages in pop-up boxes.
 * <p>
 * This class extends {@link TUIElement} but typically acts as a root or a large container,
 * managing the input for its children.
 * </p>
 */
public class TUIScene extends TUIElement{
    private List<TUIElement> elements;
    private TUIElement currentElement; // The currently focused element within the scene
    protected KeyMap<String> actualKeyMap; // The active keymap, dynamically updated based on focused element

    private TUITextDecorator infoBox;
    private TUITitleDecorator infoBoxTitle;
    private TUITextDecorator errorBox;
    private TUITitleDecorator errorBoxTitle;

    private Runnable errBoxOnClose; // Callback for when the error box is closed
    private Runnable infoBoxOnClose; // Callback for when the info box is closed

    /**
     * Constructs a new {@code TUIScene} with the specified position and dimensions.
     * Initializes an empty list of elements and sets up default informational and error pop-up boxes
     * centrally positioned within the scene's bounds.
     *
     * @param x The x-coordinate (column) of the top-left corner of the scene.
     * @param y The y-coordinate (row) of the top-left corner of the scene.
     * @param width The width of the scene.
     * @param height The height of the scene.
     */
    public TUIScene(int x, int y, int width, int height) {
        super(x, y, width, height);
        elements = new ArrayList<>();
        actualKeyMap = new KeyMap();

        int boxWidth = width / 4;
        int boxHeight = height / 4;
        // Initialize error and info boxes with appropriate styling and positioning
        this.errorBoxTitle = new TUITitleDecorator(new TUIRect(width/2 - boxWidth/2, height/2 - boxHeight/2, boxWidth, boxHeight, TUIBuffer.BG_BLACK, TUIBuffer.FG_RED, true), "", TUIBuffer.FG_RED);
        this.infoBoxTitle = new TUITitleDecorator(new TUIRect(width/2 - boxWidth/2, height/2 - boxHeight/2, boxWidth, boxHeight, TUIBuffer.BG_BLACK, TUIBuffer.FG_GREEN, true), "", TUIBuffer.FG_GREEN);

        this.infoBox = new TUITextDecorator(infoBoxTitle, "Press ENTER to close", 2, 6, TUIBuffer.FG_BLACK, TUIBuffer.BG_GREEN);
        this.infoBox = new TUITextDecorator(infoBox, "", 2, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_GREEN);

        this.errorBox = new TUITextDecorator(errorBoxTitle, "Press ENTER to close", 2, 6, TUIBuffer.FG_BLACK, TUIBuffer.BG_RED);
        this.errorBox = new TUITextDecorator(errorBox, "", 2, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_RED);
    }

    /**
     * Returns the {@link TUITextDecorator} instance used for displaying informational messages.
     *
     * @return The info message box.
     */
    protected TUITextDecorator getInfoBox(){
        return infoBox;
    }

    /**
     * Returns the {@link TUITextDecorator} instance used for displaying error messages.
     *
     * @return The error message box.
     */
    protected TUITextDecorator getErrorBox(){
        return errorBox;
    }

    /**
     * Handles focusing within the scene.
     * If the scene itself is not focused, it attempts to find the first focusable element
     * and sets it as the {@code currentElement}.
     * If the scene is already focused, it cycles focus to the next focusable element in its list.
     * If no next focusable element is found, it wraps around to the first focusable element.
     */
    @Override
    public void focus() {
        if(!this.getIsFocused()){
            // If scene is not focused, find the first focusable element to focus on
            for(TUIElement element : elements){
                if(element.isFocusable() && currentElement == null){
                    currentElement = element;
                    currentElement.focus();
                    this.setIsFocused(true); // Scene itself is now focused because an element within it is.
                    break;
                }
                else if(element.equals(currentElement)){
                    // This branch seems to indicate that if currentElement is already set
                    // but the scene isn't focused, it should clear currentElement and re-find the first.
                    // This might be a slight logical edge case depending on how focus is managed externally.
                    currentElement = null;
                }
            }
            if(currentElement == null){
                // If no current element was found (e.g., initial state or cleared), find the first focusable
                for(TUIElement element : elements) {
                    if (element.isFocusable()) {
                        currentElement = element;
                        currentElement.focus();
                        this.setIsFocused(true);
                        break;
                    }
                }
            }
        }
        else{
            // If scene is already focused, cycle to the next focusable element
            int index = elements.indexOf(currentElement);
            if (index >= 0 && index < elements.size()-1) {
                currentElement.leaveFocus();
                currentElement = null; // Clear currentElement to search for the next
                for (int i = index+1; i < elements.size(); i++) {
                    if (elements.get(i).isFocusable()) {
                        currentElement = elements.get(i);
                        currentElement.focus();
                        break;
                    }
                }
                // If no next focusable element found after current, wrap around to the beginning
                if(currentElement == null){
                    for(TUIElement element : elements){
                        if(element.isFocusable()){
                            currentElement = element;
                            currentElement.focus();
                            this.setIsFocused(true);
                            break;
                        }
                    }
                }
            }
            // If current element is the last one, wrap around to the first focusable
            if(index == elements.size()-1){
                currentElement.leaveFocus();
                for(TUIElement element : elements){
                    if(element.isFocusable()){
                        currentElement = element;
                        currentElement.focus();
                        this.setIsFocused(true);
                        break;
                    }
                }
            }
        }
    }

    /**
     * Explicitly sets focus to a specific {@link TUIElement} within this scene.
     * If the element exists in this scene, it gains focus and becomes the {@code currentElement}.
     * The scene itself also becomes focused.
     *
     * @param element The {@link TUIElement} to focus on.
     */
    public void focus(TUIElement element){
        for(TUIElement e : elements){
            if(e.equals(element)){
                e.focus();
                if(currentElement != null){
                    currentElement.leaveFocus();
                }
                this.currentElement = e;
                this.setIsFocused(true);
                return;
            }
        }
    }

    /**
     * Removes focus from the scene and its currently focused element.
     * The scene's {@link #getIsFocused()} state becomes false, and the {@code currentElement}
     * also has its {@link TUIElement#leaveFocus()} method called.
     */
    @Override
    public void leaveFocus() {
        this.setIsFocused(false);
        if (currentElement != null) {
            currentElement.leaveFocus();
        }
    }

    /**
     * Renders all child {@link TUIElement}s onto the provided {@link TUIBuffer}.
     * Elements are rendered in the order they were added to the scene.
     *
     * @param buffer The {@link TUIBuffer} to which the scene's elements will be drawn.
     */
    @Override
    public void render(TUIBuffer buffer) {
        for (TUIElement element : elements) {
            element.render(buffer);
        }
    }

    /**
     * Checks if this scene contains the specified {@link TUIElement}.
     *
     * @param element The element to check for.
     * @return {@code true} if the element is part of this scene, {@code false} otherwise.
     */
    public boolean contains(TUIElement element){
        return elements.contains(element);
    }

    /**
     * Returns the base {@link KeyMap} of the {@code TUIScene} itself, inherited from {@link TUIElement}.
     * This keymap defines the default scene-wide key bindings.
     *
     * @return The base {@link KeyMap} of the scene.
     */
    protected KeyMap<String> getBaseKeyMap(){
        return super.getKeyMap();
    }

    /**
     * Returns the currently active {@link KeyMap} for the scene.
     * If an element within the scene is currently focused, its {@link KeyMap} is returned.
     * Otherwise, the scene's own base {@link KeyMap} is returned.
     * The {@code actualKeyMap} field is updated to reflect the currently active keymap.
     *
     * @return The {@link KeyMap} that should be used for input processing based on current focus.
     */
    @Override
    public KeyMap<String> getKeyMap() {
        KeyMap<String> activeKeyMap;
        if(currentElement != null && this.currentElement.getIsFocused()){
            activeKeyMap = currentElement.getKeyMap();
        }
        else{
            activeKeyMap = super.getKeyMap();
        }
        // Clear and re-bind actualKeyMap to match the activeKeyMap
        // This ensures the scene's keymap always reflects the current focused element's or its own.
        for(var bind : actualKeyMap.getBoundKeys().keySet()){
            actualKeyMap.unbind(bind);
        }
        for(var bind : activeKeyMap.getBoundKeys().keySet()){
            actualKeyMap.bind(activeKeyMap.getBoundKeys().get(bind), bind);
        }

        return actualKeyMap;
    }

    /**
     * Adds a {@link TUIElement} to this scene. The element will be rendered
     * and considered for focus management.
     *
     * @param element The {@link TUIElement} to add.
     */
    public void addElement(TUIElement element) {
        elements.add(element);
    }

    /**
     * Removes a {@link TUIElement} from this scene. If the removed element
     * was the currently focused element, {@code currentElement} is set to null.
     *
     * @param element The {@link TUIElement} to remove.
     */
    public void removeElement(TUIElement element) {
        if(element.equals(currentElement)){
            currentElement = null;
        }
        elements.remove(element);
    }

    /**
     * Handles a logical input string. If the input is "FOCUS", it calls the scene's {@link #focus()} method
     * to cycle focus. If it's "UNFOCUS", it calls {@link #leaveFocus()}.
     * Otherwise, if there is a {@code currentElement} focused, the input is delegated to that element's
     * {@link TUIElement#handleInput(String)} method.
     *
     * @param input The logical input string (e.g., "SELECT", "UP", "FOCUS").
     */
    public void handleInput(String input) {
        if(input.equals("FOCUS")){
            this.focus();
        }
        else if(input.equals("UNFOCUS")){
            this.leaveFocus();
        }
        else if(currentElement != null){
            this.currentElement.handleInput(input);
        }
        else{
            ViewTUI.printInfo("INPUT UNHANDLED");
        }
    }

    /**
     * Returns the index of the specified {@link TUIElement} within the scene's list of elements.
     *
     * @param element The element to find the index of.
     * @return The index of the element, or -1 if not found.
     */
    public int indexOfElement(TUIElement element) {
        return elements.indexOf(element);
    }

    /**
     * Returns the {@link TUIElement} at the specified index in the scene's list.
     *
     * @param index The index of the element to retrieve.
     * @return The {@link TUIElement} at the given index.
     * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt;= size()).
     */
    public TUIElement get(int index) {
        return elements.get(index);
    }

    /**
     * Returns the number of elements currently in the scene.
     *
     * @return The size of the elements list.
     */
    public int getSize(){
        return elements.size();
    }

    /**
     * Clears all {@link TUIElement}s from the scene.
     * The {@code currentElement} is also set to null.
     */
    public void clear(){
        this.elements.clear();
        this.currentElement = null;
    }

    /**
     * A lifecycle method intended to be overridden by subclasses to define
     * specific cleanup or resource release behavior when the scene is disposed
     * or no longer active.
     */
    public void dispose(){}

    /**
     * Displays an informational message box on top of the current scene content.
     * The message box will have a specified title and message.
     * It temporarily shifts focus to the message box.
     *
     * @param title The title of the informational message box.
     * @param message The content message to display.
     */
    public void showMessage(String title, String message){
        if(currentElement != null){
            currentElement.leaveFocus();
        }
        clearMessages(); // Clear any existing info/error boxes
        infoBox.setText(message);
        infoBoxTitle.setTitle(title);
        // Set the callback for closing the info box
        if(infoBoxOnClose == null) {
            infoBox.setInputCallback("SELECT", () -> {
                if(infoBoxOnClose != null) {
                    infoBoxOnClose.run(); // Execute custom close action
                }
                removeElement(this.infoBox); // Remove the info box from the scene
                infoBox.leaveFocus();
                this.setIsFocused(false);
                currentElement = null;
                focus();
            });
        }
        addElement(this.infoBox); // Add the info box to the scene for rendering
        focus(this.infoBox); // Set focus to the info box
    }

    /**
     * Displays an error message box on top of the current scene content.
     * The error box will have a specified title and message.
     * It temporarily shifts focus to the error box.
     *
     * @param title The title of the error message box.
     * @param message The error message to display.
     */
    public void showError(String title, String message){
        if(currentElement != null){
            currentElement.leaveFocus();
        }
        clearMessages(); // Clear any existing info/error boxes
        errorBox.setText(message);
        errorBoxTitle.setTitle(title);

        // Set the callback for closing the error box
        errorBox.setInputCallback("SELECT", () -> {
            if(errBoxOnClose != null) {
                errBoxOnClose.run(); // Execute custom close action
            }
            removeElement(this.errorBox); // Remove the error box from the scene
            errorBox.leaveFocus();
            this.setIsFocused(false);
            focus();
        });
        addElement(this.errorBox); // Add the error box to the scene for rendering
        focus(this.errorBox); // Set focus to the error box
    }

    /**
     * Clears any currently displayed informational or error message boxes from the scene.
     */
    public void clearMessages(){
        removeElement(this.infoBox);
        removeElement(this.errorBox);
    }

    /**
     * Gives a reference to the list of elements
     * @return a list o TUIElements
     */
    public List<TUIElement> getElements(){
        return elements;
    }

    /**
     * Sets a custom {@link Runnable} to be executed when the *error* message box is closed.
     * This overrides the default behavior of restoring previous focus.
     *
     * @param onClose The {@link Runnable} to execute on error box close.
     */
    public void setErrorBoxOnClose(Runnable onClose){
        this.errBoxOnClose = onClose;
    }

    /**
     * Sets a custom {@link Runnable} to be executed when the *info* message box is closed.
     * This overrides the default behavior of restoring previous focus.
     *
     * @param onClose The {@link Runnable} to execute on info box close.
     */
    public void setInfoBoxOnClose(Runnable onClose){
        this.infoBoxOnClose = onClose;
    }
}