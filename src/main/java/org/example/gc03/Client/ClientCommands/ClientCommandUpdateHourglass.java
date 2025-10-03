package org.example.gc03.Client.ClientCommands;

import org.example.gc03.Client.ClientModels.ClientModel;

/**
 * This implementation configures the timer period and initiates the hourglass
 * countdown mechanism to track time-sensitive game events.
 */
public class ClientCommandUpdateHourglass extends ClientCommand {

    /** The time period duration for the hourglass timer */
    private int period;

    /**
     * Constructs a new ClientCommandUpdateHourglass with the specified time period.
     *
     * @param period the time period duration for the hourglass timer
     */
    public ClientCommandUpdateHourglass(int period) {
        this.period = period;
        this.className = this.getClass().getName();
    }

    /**
     * Configures and activates the hourglass timer in the client model.
     * This method first sets the timer period, then initiates the hourglass which is the
     * property observed that causes the trigger of the hourglass start
     * countdown to begin tracking the specified time duration.
     *
     * @param clientModel the client model where the hourglass timer will be configured and started
     */
    public void execute(ClientModel clientModel){
        clientModel.setPeriod(period);
        clientModel.startHourglass();
    }
}