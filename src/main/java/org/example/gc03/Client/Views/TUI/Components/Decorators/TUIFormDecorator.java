package org.example.gc03.Client.Views.TUI.Components.Decorators;

import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.example.gc03.Client.Views.TUI.Components.TUIRect;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.jline.keymap.KeyMap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A decorator that transforms a {@link TUIElement} into a interactive form,
 * allowing users to input text into multiple fields. It manages focus between fields,
 * handles text input, backspace, tab for navigation, and submission.
 * It extends {@link TUIDecorator}, adding form-specific rendering and input logic.
 */
public class TUIFormDecorator extends TUIDecorator {

    /**
     * Inner class representing a single input field within the form.
     * It holds properties like name, label, current value, and rendering offsets.
     */
    public static class FormField {
        public final String name; // Unique name for the field, used for data retrieval
        public final String label; // Text label displayed next to the input
        public final StringBuilder value; // Current text content of the input field
        public final int relativeX; // X-offset for the label and input relative to the form's base
        public final int relativeY; // Y-offset for the label and input relative to the form's base
        public final int inputXOffset; // X-offset from the label's end to the input's start
        public final int maxLength; // Maximum number of characters allowed in the input
        public short fgColor = TUIBuffer.FG_WHITE; // Foreground color for the field text
        public short bgColor = TUIBuffer.BG_BLACK; // Background color for the field text

        /**
         * Constructs a new {@code FormField} with default white foreground and black background.
         *
         * @param name Unique identifier for this field.
         * @param label Display label for the field.
         * @param relativeX X-coordinate relative to the form's top-left corner.
         * @param relativeY Y-coordinate relative to the form's top-left corner.
         * @param inputXOffset Horizontal offset from the end of the label to the start of the input area.
         * @param maxLength Maximum allowed length of the input text. If 0 or less, effectively infinite.
         */
        public FormField(String name, String label, int relativeX, int relativeY, int inputXOffset, int maxLength) {
            this.name = name;
            this.label = label;
            this.value = new StringBuilder();
            this.relativeX = relativeX;
            this.relativeY = relativeY;
            this.inputXOffset = inputXOffset;
            this.maxLength = maxLength > 0 ? maxLength : Integer.MAX_VALUE;
        }

        /**
         * Constructs a new {@code FormField} with custom foreground and background colors.
         *
         * @param name Unique identifier for this field.
         * @param label Display label for the field.
         * @param relativeX X-coordinate relative to the form's top-left corner.
         * @param relativeY Y-coordinate relative to the form's top-left corner.
         * @param inputXOffset Horizontal offset from the end of the label to the start of the input area.
         * @param maxLength Maximum allowed length of the input text.
         * @param fgColor Foreground color for the field.
         * @param bgColor Background color for the field.
         */
        public FormField(String name, String label, int relativeX, int relativeY, int inputXOffset, int maxLength, short fgColor, short bgColor) {
            this(name, label, relativeX, relativeY, inputXOffset, maxLength);
            this.fgColor = fgColor;
            this.bgColor = bgColor;
        }

        /**
         * Returns the current text content of this form field.
         * @return The text value as a String.
         */
        public String getText() {
            return value.toString();
        }
    }

    private final List<FormField> fields;
    private int currentFieldIndex; // Index of the currently focused form field
    private boolean isFormFocused; // True if the form (and thus one of its fields) has focus
    private final KeyMap<String> keyMap; // KeyMap specific to the form's input handling
    private Consumer<Map<String, String>> onSubmitCallback; // Callback executed on form submission

    /**
     * Constructs a new {@code TUIFormDecorator}.
     *
     * @param baseElement The {@link TUIElement} to be decorated, typically a {@link TUIRect}
     * that will serve as the background/frame for the form.
     * @param fields A list of {@link FormField} objects defining the form's input fields.
     */
    public TUIFormDecorator(TUIElement baseElement, List<FormField> fields) {
        super(baseElement);
        this.fields = fields != null ? new ArrayList<>(fields) : new ArrayList<>();
        this.currentFieldIndex = 0; // Start with the first field focused
        this.isFormFocused = false;

        this.keyMap = new KeyMap<>();
        keyMap.bind("NEXT_FIELD", "\t"); // Tab key for next field
        keyMap.bind("SUBMIT_OR_NEXT", "\r"); // Enter key for submit or next field
        keyMap.bind("DELETE_PREVIOUS_CHAR_WIN", "\b"); // Backspace key
        keyMap.bind("DELETE_PREVIOUS_CHAR_MAC", String.valueOf((char)127)); // Backspace key
        keyMap.bind("UNFOCUS", String.valueOf((char)27)); // Escape key to unfocus the form
    }

    /**
     * Sets the callback that will be executed when the form is submitted.
     * The callback receives a {@link Map} where keys are {@link FormField#name}
     * and values are the text contents of the fields.
     *
     * @param callback The {@link Consumer} to call on submission.
     */
    public void setOnSubmitCallback(Consumer<Map<String, String>> callback) {
        this.onSubmitCallback = callback;
    }

    /**
     * Renders the base element, then iterates through all form fields to draw their
     * labels and current input values. It also draws a cursor for the currently
     * focused field.
     *
     * @param buffer The {@link TUIBuffer} to which the form elements will be drawn.
     */
    @Override
    public void render(TUIBuffer buffer) {
        super.render(buffer); // Render the base element first

        int formBaseX = getX(); // Absolute X position of the decorator's top-left
        int formBaseY = getY(); // Absolute Y position of the decorator's top-left

        for (int i = 0; i < fields.size(); i++) {
            FormField field = fields.get(i);

            // Render Label for the field
            int labelPosX = formBaseX + field.relativeX;
            int labelPosY = formBaseY + field.relativeY;
            for (int charIdx = 0; charIdx < field.label.length(); charIdx++) {
                buffer.setChar(labelPosX + charIdx, labelPosY, field.label.charAt(charIdx), field.fgColor, field.bgColor);
            }

            // Render Input Text Area (the actual value typed by the user)
            int inputBaseX = formBaseX + field.relativeX + field.inputXOffset;
            int inputPosY = labelPosY; // Input is on the same line as the label

            for (int charIdx = 0; charIdx < field.value.length(); charIdx++) {
                // Draw each character of the current field's value
                buffer.setChar(inputBaseX + charIdx, inputPosY, field.value.charAt(charIdx), field.fgColor, field.bgColor);
            }

            // Render Cursor if this field is currently focused within the form
            if (isFormFocused && i == currentFieldIndex) {
                int cursorX = inputBaseX + field.value.length();
                if (field.value.length() < field.maxLength) { // Cursor for typing
                    buffer.setChar(cursorX, inputPosY, '⎕', field.fgColor, field.bgColor);
                } else if (field.value.length() == field.maxLength) {
                    buffer.setChar(cursorX, inputPosY, '⎕', field.fgColor, TUIBuffer.FG_RED);
                }
            }
        }
    }

    /**
     * Sets the form's focus state to true and calls the base element's focus method.
     * It also sets the decorator's own focused state to true.
     */
    @Override
    public void focus() {
        super.focus();
        this.isFormFocused = true;
        setIsFocused(true); // Call TUIElement's setIsFocused to trigger callbacks
    }

    /**
     * Sets the form's focus state to false and calls the base element's leave focus method.
     * It also sets the decorator's own focused state to false.
     */
    @Override
    public void leaveFocus() {
        this.isFormFocused = false;
        setIsFocused(false); // Call TUIElement's setIsFocused to trigger callbacks
        super.leaveFocus();
    }

    /**
     * Returns the {@link KeyMap} that should be active for input processing.
     * If the form is focused, its internal keyMap is returned (for form navigation/input).
     * Otherwise, the keyMap of the base element is returned.
     *
     * @return The appropriate {@link KeyMap}.
     */
    @Override
    public KeyMap<String> getKeyMap() {
        if (isFormFocused) {
            return keyMap;
        } else {
            return baseElement.getKeyMap();
        }
    }

    /**
     * Handles logical input strings received by the form.
     * This method interprets commands like "NEXT_FIELD", "SUBMIT_OR_NEXT", "DELETE_PREVIOUS_CHAR",
     * and also processes regular character input for the currently focused field.
     *
     * @param logicalOperation The logical input string (e.g., "NEXT_FIELD", "a", "BACKSPACE").
     */
    @Override
    public void handleInput(String logicalOperation) {
        // Debugging print, remove in production
        ViewTUI.printInfo("HANDLE INPUT FROM FORM DECORATOR");

        // If form is not focused or has no fields, delegate input to the base element
        if (!isFormFocused || fields.isEmpty()) {
            ViewTUI.printInfo("HANDLE INPUT FROM FORM DECORATOR IF 1"); // Debugging print
            super.handleInput(logicalOperation);
            return;
        }

        FormField currentField = fields.get(currentFieldIndex);

        switch (logicalOperation) {
            case "UNFOCUS":
                ViewTUI.printInfo("HANDLE INPUT FROM FORM DECORATOR UNFOCUS");
                leaveFocus();
                return;
            case "NEXT_FIELD":
                // Cycle to the next field
                currentFieldIndex = (currentFieldIndex + 1) % fields.size();
                break;
            case "SUBMIT_OR_NEXT": // Typically triggered by Enter key
                if (currentFieldIndex == fields.size() - 1) {
                    // If it's the last field, trigger submission
                    if (onSubmitCallback != null) {
                        Map<String, String> formData = new HashMap<>();
                        for (FormField field : fields) {
                            formData.put(field.name, field.value.toString());
                        }
                        onSubmitCallback.accept(formData); // Execute submission callback
                    }
                } else {
                    // Otherwise, move to the next field
                    currentFieldIndex = (currentFieldIndex + 1) % fields.size();
                }
                break;
            case "DELETE_PREVIOUS_CHAR_MAC" : // Backspace key
                if (currentField.value.length() > 0) {
                    currentField.value.deleteCharAt(currentField.value.length() - 1);
                }
                break;
            case "DELETE_PREVIOUS_CHAR_WIN" : // Backspace key
                if (currentField.value.length() > 0) {
                    currentField.value.deleteCharAt(currentField.value.length() - 1);
                }
                break;
            default:
                // Handle regular character input
                if (logicalOperation != null && !logicalOperation.isEmpty()) {
                    for (char c : logicalOperation.toCharArray()) {
                        // Skip control characters (e.g., non-printable ASCII)
                        if (Character.isISOControl(c)) continue;

                        // Append character if max length not reached
                        if (currentField.value.length() < currentField.maxLength) {
                            currentField.value.append(c);
                        } else {
                            break; // Stop appending if max length is hit
                        }
                    }
                }
                break;
        }
    }

    /**
     * Returns the currently focused {@link FormField}.
     *
     * @return The {@link FormField} that currently has focus, or {@code null} if the form
     * is not focused or has no fields.
     */
    public FormField getCurrentField() {
        if (isFormFocused && !fields.isEmpty() && currentFieldIndex >= 0 && currentFieldIndex < fields.size()) {
            return fields.get(currentFieldIndex);
        }
        return null;
    }

    /**
     * Sets the index of the currently focused field.
     * The index must be within the valid range of fields.
     *
     * @param fieldIndex The 0-based index of the field to focus.
     */
    public void setCurrentFieldIndex(int fieldIndex) {
        if (fieldIndex >= 0 && fieldIndex < fields.size()) {
            this.currentFieldIndex = fieldIndex;
        }
    }

    /**
     * Attempts to focus a specific field by its name.
     *
     * @param fieldName The {@link FormField#name} of the field to focus.
     * @return {@code true} if the field was found and focused, {@code false} otherwise.
     */
    public boolean focusFieldByName(String fieldName) {
        for (int i = 0; i < fields.size(); i++) {
            if (fields.get(i).name.equals(fieldName)) {
                this.currentFieldIndex = i;
                return true;
            }
        }
        return false;
    }

    /**
     * Resets all form fields by clearing their current text values.
     */
    public void reset(){
        for(FormField field : fields){
            field.value.setLength(0);
        }
    }
}