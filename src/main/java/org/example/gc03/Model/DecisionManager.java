package org.example.gc03.Model;


import org.example.gc03.Exceptions.InvalidArgumentException;

import java.util.Optional;
/**
 * The {@code DecisionManager} class is responsible for storing and managing player decisions
 * during various game phases, including encounters with planets, pirates, open space,
 * and combat-related choices.
 *
 * <p>This class handles temporary, per-phase decision states and provides a way to query,
 * update, and reset them between rounds or encounters.</p>
 *
 * <p>Decisions tracked include:</p>
 * <ul>
 *     <li>Planet index selection</li>
 *     <li>Whether to gain a reward (used for pirates, smugglers, slavers)</li>
 *     <li>Combat/defense status flags (engine, cannon, shield usage)</li>
 * </ul>
 */
public class DecisionManager {

    /**The number of planets available to the player to choose from.*/
    private int numofPlanets;

    /**The selected planet index, wrapped in an {@link Optional}. Empty if no selection has been made.*/
    private Optional<Integer> planetIndex;

    /**Whether the player chose to gain a reward (e.g., from pirates, smugglers, or slavers).*/
    private Optional<Boolean> gainReward;

    /** Indicates if the player has declared engine power (e.g., during open space phase).*/
    private boolean enginePowerDone;

    /** Indicates if the player has declared cannon power (e.g., during combat or attack defense).*/
    private boolean cannonPowerDone;

    /** Indicates if the player has used or activated a shield (e.g., for meteorite or laser defense).*/
    private boolean shieldDone;


    /* decisions are for:
        - Planet index subcard int                                  [DONE]
        - Abandoned ship (play or not for all players) boolean
        - Abandoned station (play or not) boolean
        - Open Space (declare engine power)                         [DONE]
        - Pirates (reward get or not)                               [DONE]
        - Smugglers (reward get or not)                             [DONE]
        - Slavers (reward get or not)                               [DONE]
    */

    /**
     * Constructs a new {@code DecisionManager} with all decision states unset and inactive.
     */
    public DecisionManager() {
        this.gainReward = Optional.empty();
        this.planetIndex = Optional.empty();
        this.enginePowerDone = false;
        this.cannonPowerDone = false;
        this.shieldDone = false;
        this.numofPlanets = 0;
    }

    /**
     * Sets the number of available planets for the current turn or decision event.
     * This value bounds the valid range for planet index selection.
     *
     * @param numofPlanets the total number of planet options.
     */
    public void setNumOfPlanets(int numofPlanets) { this.numofPlanets = numofPlanets; }

    /**
     * Sets the selected index for a planet sub-card.
     * A value of -1 means the player opted to skip.
     *
     * @param decision the chosen planet index or -1 to skip.
     * @throws InvalidArgumentException if the decision is out of valid range [-1, numofPlanets - 1].
     */
    public void setPlanetIndex(int decision) throws InvalidArgumentException {
        if(decision < -1 || decision > numofPlanets -1) { throw new InvalidArgumentException("Planet index must be between -1 and " + (numofPlanets-1) + "."); }
        this.planetIndex = Optional.of(decision);
    }

    /**
     * Returns the selected planet index, if any.
     *
     * @return an {@code Optional<Integer>} containing the planet index or empty if not set.
     */
    public Optional<Integer> getPlanetIndex() { return planetIndex; }

    /**
     * Sets the player's decision to gain or skip a reward from pirate/smuggler/slaver events.
     *
     * @param gainReward {@code true} to gain reward, {@code false} to skip it.
     */
    public void setGainReward(boolean gainReward) {
        this.gainReward = Optional.of(gainReward);
    };
    /**
     * Returns whether the player chose to gain a reward, if the decision has been made.
     *
     * @return an {@code Optional<Boolean>} indicating reward choice.
     */
    public Optional<Boolean> getGainReward() { return gainReward; }

    /**
     * Marks the engine power declaration as complete for this turn.
     */
    public void setEnginePowerDone() {
        this.enginePowerDone = true;
    };
    /**
     * Returns whether engine power has been declared.
     *
     * @return {@code true} if engine power has been declared; otherwise {@code false}.
     */
    public boolean getEnginePowerDone() { return enginePowerDone; }

    /**
     * Marks the cannon power declaration as complete for this turn.
     */
    public void setCannonPowerDone() {
        this.cannonPowerDone = true;
    };
    /**
     * Returns whether cannon power has been declared.
     *
     * @return {@code true} if cannon power has been declared; otherwise {@code false}.
     */
    public boolean getCannonPowerDone() { return cannonPowerDone; }

    /**
     * Marks the shield usage declaration as complete for this turn.
     */
    public void setShieldDone() {
        this.shieldDone = true;
    };
    /**
     * Returns whether shield use has been declared.
     *
     * @return {@code true} if shield usage has been declared; otherwise {@code false}.
     */
    public boolean getShieldDone() { return shieldDone; }


    /**
     * Resets all decision fields to their default/empty states.
     * Typically called at the end of an encounter or game phase.
     */
    public void clear(){
        this.gainReward = Optional.empty();
        this.planetIndex = Optional.empty();
        this.enginePowerDone = false;
        this.cannonPowerDone = false;
        this.shieldDone = false;
    }
}
