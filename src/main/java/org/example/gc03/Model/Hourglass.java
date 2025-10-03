package org.example.gc03.Model;

import org.example.gc03.Exceptions.HourglassException;
import org.example.gc03.Model.Save.GameSaver;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Game timer management class that implements an hourglass mechanism with limited usage cycles.
 *
 * <p>The Hourglass class provides timed gameplay functionality with the following features:
 * <ul>
 *   <li>Multiple usage cycles (up to 3 times per game)</li>
 *   <li>Configurable time periods</li>
 *   <li>Save and restore functionality for game persistence</li>
 *   <li>Event notification through HourglassListener</li>
 *   <li>Special handling for tutorial mode (unlimited time)</li>
 * </ul>
 *
 * <p>Usage patterns:
 * <ul>
 *   <li>Usage 1-2: Players can restart the hourglass when time expires</li>
 *   <li>Usage 3: Final countdown - only a ship-done player can restart the hourlgass
 *   and it is aslo triggered the listener notification when expired</li>
 *   <li>Period of -1: Tutorial mode with no time constraints</li>
 * </ul>
 *
 * <p>The hourglass integrates with the game's state management system and can be paused/resumed
 * through the save/restore mechanism, maintaining accurate timing across game sessions.
 */
public class Hourglass {
    /** Base time period in milliseconds for each hourglass cycle */
    private final int period;

    /** Timer instance for managing the countdown (transient for serialization) */
    private transient Timer timer;

    /** Listener that receives notifications when the final hourglass cycle expires */
    private HourglassListener listener;

    /** Timestamp when the current hourglass cycle was started */
    private long startTime;

    /** Number of times the hourglass has been used in the current game */
    private int usages;

    /** Filename for game save operations (currently unused) */
    private String fileNameGameSave;

    /** Game state persistence manager */
    private GameSaver saver;

    /** Remaining seconds from a previously saved game state */
    private int remainSeconds;

    /** Current active period in milliseconds (may differ from base period for restored games) */
    private int actualPeriod;

    /** Flag indicating whether this hourglass was restored with remaining seconds */
    private boolean hasRemSec;

    /**
     * Creates a new Hourglass with the specified time period.
     *
     * <p>This constructor initializes a fresh hourglass for a new game session.
     * The period of -1 creates an unlimited time hourglass for tutorial mode.
     *
     * @param period the time period in seconds for each hourglass cycle, or -1 for unlimited time
     */
    public Hourglass(int period) {
        this.period = period * 1000;
        this.usages = 0;
        this.startTime = 0;
        this.hasRemSec = false;
        this.remainSeconds = 0;
    }

    /**
     * Creates an Hourglass instance from saved game state.
     *
     * <p>This constructor is used when restoring a previously saved game,
     * preserving the exact timer state including usage count and remaining time.
     *
     * @param period the base time period in seconds for each hourglass cycle
     * @param usages the number of times the hourglass has already been used
     * @param remainSeconds the number of seconds remaining from the saved state
     */
    public Hourglass(int period, int usages, int remainSeconds){
        this.period = period * 1000;
        hasRemSec = true;
        this.startTime = 0;
        this.usages = usages;
        this.remainSeconds = remainSeconds;
    }

    /**
     * Gets the base time period of the hourglass in seconds.
     *
     * @return the hourglass period in seconds, or -1 for unlimited time mode
     */
    public int getPeriod() {
        return period/1000;
    }

    /**
     * Starts or restarts the hourglass timer.
     *
     * <p>The hourglass can be started under the following conditions:
     * <ul>
     *   <li>First time use (usages == 0)</li>
     *   <li>Previous cycle has expired and less than 3 total usages</li>
     *   <li>Not in unlimited time mode (period != -1)</li>
     * </ul>
     *
     * <p>Special behavior:
     * <ul>
     *   <li>If restored from save: Uses remaining seconds for the first start</li>
     *   <li>Third usage: Sets up timer with listener notification when expired</li>
     *   <li>Automatic save of timing state through GameSaver</li>
     * </ul>
     *
     * @throws HourglassException if the hourglass cannot be started due to usage limits or timing constraints
     */
    public void startHourglass() throws HourglassException {
        //the hourglass can be restarted if and only if it is the first time or
        // if the hourglass' time is finished and the usages < 2
        boolean isFinished;
        if(hasRemSec){
            //there are remainingSeconds from load
            actualPeriod = remainSeconds*1000; //we set the actual period as the remaining seconds
            isFinished = true; //it is the first time for the remaining seconds of the hourglass
            hasRemSec = false; //the first time we enter in start with all good conditions, we reset the hasRemSec
        }else{
            //we do not have anymore remainingSeconds or we have never had them
            actualPeriod = period;
            if(remainSeconds>0){
                //checking if the remianingSeconds has finished
                isFinished = System.currentTimeMillis() - startTime > remainSeconds*1000;
                if(isFinished){
                    remainSeconds = 0; //as long as they finished, we set remainSeconds as 0, so that the following hourglass
                    //check isFinished with the true period of the hourglass
                }
            }else{
                isFinished = System.currentTimeMillis() - startTime > actualPeriod;
            }
        }
        //System.out.println("isFinished = " + isFinished + ", actualPeriod = " + actualPeriod);
        if((usages == 0 || (isFinished && usages < 3)) && actualPeriod != -1) {
            this.startTime = System.currentTimeMillis();
            this.usages++;
            System.out.println("Starting hourglass at usage " + usages);
            if (usages == 3) {
                //the third reversal of the Hourglass can be done ONLY from a player whose ship is done
                // we are sure of the condition above because it is checked before calling the method
                // for the third time in the GameStateShipBuilding
                timer = new Timer();
                timer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        if (listener != null) {
                            listener.onTimerExpired();
                            timer.cancel();
                        }
                    }
                }, actualPeriod);
            }
        }else{
            throw new HourglassException("The hourglass could not be started now!");
        }
    }

    /**
     * Gets the remaining time period for the current hourglass cycle.
     *
     * <p>This method returns the configured period rather than calculating
     * the actual remaining time from the current moment.
     *
     * @return the remaining period in seconds
     */
    public int getRemainingPeriod() {
        return actualPeriod/1000;
    }

    /**
     * Sets the GameSaver instance for persisting hourglass state.
     *
     * <p>The GameSaver is used to automatically save timing information
     * during gameplay, allowing games to be resumed with accurate timer state.
     *
     * @param saver the GameSaver instance to use for persistence operations
     */
    public void setSaver(GameSaver saver) {
        this.saver = saver;
    }

    /**
     * Sets the listener to be notified when the final hourglass cycle expires.
     *
     * <p>The listener is only called when the hourglass is used for the third time
     * and the timer expires. This typically triggers a game state transition.
     *
     * @param listener the HourglassListener to receive expiration notifications
     */
    public void setListener(HourglassListener listener){
        this.listener = listener;
    }

    /**
     * Gets the number of times the hourglass has been used in the current game.
     *
     * @return the usage count (0-3)
     */
    public int getUsages(){
        return usages;
    }

    /**
     * Checks if the hourglass has run out of time and saves the current state.
     *
     * <p>This method performs several functions:
     * <ul>
     *   <li>Calculates remaining time from the current moment</li>
     *   <li>Saves timing state through the GameSaver</li>
     *   <li>Determines if the hourglass has expired based on usage and time</li>
     * </ul>
     *
     * <p>Return conditions:
     * <ul>
     *   <li>false: If never started, unlimited time mode, or not on final usage</li>
     *   <li>true: Only when on the third usage and time has expired</li>
     * </ul>
     *
     * @return true if the hourglass is out of time and on final usage, false otherwise
     */
    public boolean isOutOfTime(){
        long time = System.currentTimeMillis();
        long remainTime = period - (time - startTime);
        if(remainTime > 0){
            saver.saveTime((int) remainTime/1000, usages-1); //remainTime is saved in seconds
        }else{
            saver.saveTime(0, usages-1);
        }

        if(usages == 0 ) {
            // The hourglass has never been started
            return false;
        }

        if (period == -1000){
            return false;
        }
        if(usages ==  3) {
            return time - startTime > period;
        }
        return false;
    }
}

/*Hourglass has a listener called by hourglass when the hourglass expires for the 2nd time => now this listener needs
 to be actually set up. You do this through setListener, but to do it you need to have a reference to hourglass to do
 hourglass.setListener. But our listener is the shipbuilding state, because it's the one that needs to be notified to
 transition to the state after. So to do this, it's enough to create a method in the GD to set the Listener.
 The state implements listener, so as an implementer of this interface, it overrides onTimerExpired.
 What we want to do is set the nextState. Now we need to set on the hourglass the fact that the listener is this state,
 so in the constructor of the state we set the state itself as a listener in the GD.*/