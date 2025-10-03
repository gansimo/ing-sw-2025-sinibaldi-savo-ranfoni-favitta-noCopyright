package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientTile;
import org.example.gc03.utils.Position;

/**
 * Represents a TUI event related to the dices.
 * This event is typically dispatched when the current card throws some attacks.
 */
public class DiceEvent extends TUIEvent {
    /**
     * The value of the first dice.
     */
    public int firstDiceValue;

    /**
     * The value of the second dice.
     */
    public int secondDiceValue;

    /**
     * Constructs a new {@code DiceEvent}.
     *
     * @param firstDiceValue The value of the first dice
     * @param secondDiceValue The value of the second dice
     */
    public DiceEvent(int firstDiceValue, int secondDiceValue) {
        this.firstDiceValue = firstDiceValue;
        this.secondDiceValue = secondDiceValue;
    }
}