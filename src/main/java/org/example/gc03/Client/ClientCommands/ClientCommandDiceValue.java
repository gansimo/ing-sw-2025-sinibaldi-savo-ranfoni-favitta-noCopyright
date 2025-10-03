package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Client.Views.TUI.Events.CrewEvent;
import org.example.gc03.Client.Views.TUI.Events.DiceEvent;

import java.util.Random;

/**
 * Represents a command sent to the client to set the values of two dice.
 * This command is responsible for updating the dice values within the {@link ClientModel}.
 * From server arrives a number (from 2 to 12) which represent the sum of two dice value
 * (each dice is from 1 to 6), so, in the client-side, to reproduce the dice's usage the first
 * value is randomly generated (from 1 to 6), and the second dice value is calculated based on the
 * provided total dice value from server
 */
public class ClientCommandDiceValue extends ClientCommand {

    /**
     * The value of the first dice.
     */
    private int firstDiceValue;

    /**
     * The value of the second dice.
     */
    private int secondDiceValue;

    /**
     * The {@code firstDiceValue} is randomly determined, and the {@code secondDiceValue}
     * is derived from the total.
     *
     * @param diceValue The total sum that the two dice should add up to.
     */
    public ClientCommandDiceValue(int diceValue) {
        this.className = this.getClass().getName();
        int minFirstDice = Math.max(1, diceValue - 6);
        int maxFirstDice = Math.min(6, diceValue - 1);
        int range = maxFirstDice - minFirstDice + 1;
        Random rand = new Random();
        this.firstDiceValue = rand.nextInt(range) + minFirstDice;
        this.secondDiceValue = diceValue - this.firstDiceValue;
    }

    /**
     * Executes this command on the provided {@link ClientModel}.
     * This method sets the values of the two dice in the {@code clientModel}
     * using the {@code firstDiceValue} and {@code secondDiceValue} determined
     * during the command's construction so that they can be visualized
     *
     * @param clientModel The {@link ClientModel} instance on which the command will be executed.
     */
    @Override
    public void execute(ClientModel clientModel) {
        clientModel.setDiceValues(firstDiceValue, secondDiceValue);
    }
}