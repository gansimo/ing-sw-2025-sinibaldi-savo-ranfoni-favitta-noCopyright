package org.example.gc03.Model.Cards.PlayerSelectors;

import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.MissingCannonDecisionException;
import org.example.gc03.Exceptions.MissingEngineDecisionException;
import org.example.gc03.Exceptions.MissingWarzoneDecisionException;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * A player selector strategy that selects players based on specified conditions.
 * This selector evaluates players against a series of conditions and selects the player
 * who meets the criteria (typically the minimum value for a given attribute).
 *
 * <p>The selector supports the following conditions:</p>
 * <ul>
 *     <li>MIN_CANNON_POWER: Selects the player with the lowest cannon power</li>
 *     <li>MIN_ENGINE_POWER: Selects the player with the lowest engine power</li>
 *     <li>MIN_CREW: Selects the player with the smallest crew size</li>
 * </ul>
 *
 * Before selection, the selector ensures all players have made necessary decisions
 * about activating their double cannons and double engines.
 */
public class ConditionalPlayerSelector extends PlayerSelectorStrategy {

    /**
     * List of conditions that will be evaluated to select players.
     * Each condition represents a criterion for player selection.
     */
    private List<String> conditions;

    /**
     * The card that is using this selector strategy.
     * Used for exception handling and decision management.
     */
    private Card card;

    /**
     * The final player selected to be the target (e.g., to be shot).
     * This is determined by the last condition in the conditions list.
     */
    private Player toShot;

    /**
     * Constructs a new ConditionalPlayerSelector for the specified card.
     *
     * @param card the card that will use this selector strategy
     */
    public ConditionalPlayerSelector(Card card) {
        this.conditions = new ArrayList<>();
        this.card = card;
    }

    /**
     * Adds a condition to the list of conditions that will be evaluated during player selection.
     * Conditions are evaluated in the order they are added.
     *
     * @param condition the condition to add (e.g., "MIN_CANNON_POWER", "MIN_ENGINE_POWER", "MIN_CREW")
     */
    public void addCondition(String condition) {
        this.conditions.add(condition);
    }

    /**
     * Selects players based on the configured conditions after ensuring all players
     * have made required decisions about their ship systems.
     *
     * <p>The method performs the following steps:</p>
     * <ol>
     *      <li>Checks if only one player is alive (skips selection if so)</li>
     *      <li>Validates that all players have made decisions about cannon and engine power</li>
     *      <li>Evaluates each condition to find the player who meets the criteria</li>
     *      <li>Sets the last selected player as the target</li>
     * </ol>
     *
     * @param allPlayers the complete list of players available for selection
     * @return a list of players selected based on the conditions (one per condition)
     * @throws MissingCardDecisionException if players haven't made required decisions about cannon/engine power
     */
    @Override
    public List<Player> selectPlayers(List<Player> allPlayers) throws MissingCardDecisionException {
        this.players = new ArrayList<>(allPlayers);
        List<Player> res = new ArrayList<>();

        // Skip selection if only one player is alive
        if (allPlayers.size() == 1) return res;

        // Ensure all players have made decisions about cannon and engine power
        for(Player player : allPlayers) {
            if((!player.getDecisionManager().getCannonPowerDone() || !player.getDecisionManager().getEnginePowerDone()) && player.getShip().getTotalBatteries() > 0){
                if(!player.getShip().getDoubleCannons().defaultKeySet().isEmpty() && player.getShip().getDoubleEngines().defaultKeySet().isEmpty() && !player.getDecisionManager().getCannonPowerDone()){
                    player.notifyUpdate(new ClientCommandShowInfo("Missing Decision", "Activate double cannons"));
                    throw new MissingCannonDecisionException("[INFO] Missing declarations about engine power and cannon power", card, player);
                }
                else if(!player.getShip().getDoubleEngines().defaultKeySet().isEmpty() && player.getShip().getDoubleCannons().defaultKeySet().isEmpty() && !player.getDecisionManager().getEnginePowerDone()){
                    player.notifyUpdate(new ClientCommandShowInfo("Missing Decision", "Activate double engines"));
                    throw new MissingEngineDecisionException("[INFO] Missing declarations about engine power and cannon power", card, player);
                }
                else if (!player.getShip().getDoubleEngines().defaultKeySet().isEmpty() && !player.getShip().getDoubleCannons().defaultKeySet().isEmpty() && (!player.getDecisionManager().getCannonPowerDone() || !player.getDecisionManager().getEnginePowerDone())){
                    player.notifyUpdate(new ClientCommandShowInfo("Missing Decision", "Activate double cannons and double engines"));
                    throw new MissingWarzoneDecisionException("[INFO] Missing declarations about engine power and cannon power", card, player);
                }
            }
        }

        // Evaluate each condition to select players
        int i = 0;
        Player player = null;
        for (String condition : conditions) {
            if (condition.equals("MIN_CANNON_POWER")) {
                player = allPlayers.stream().reduce(allPlayers.getFirst(), (a, b) -> a.getShip().getTotalCannonPower() > b.getShip().getTotalCannonPower() ? b : a);
            } else if (condition.equals("MIN_ENGINE_POWER")) {
                player = allPlayers.stream().reduce(allPlayers.getFirst(), (a, b) -> a.getShip().getTotalEnginePower() > b.getShip().getTotalEnginePower() ? b : a);
            } else if (condition.equals("MIN_CREW")) {
                player = allPlayers.stream().reduce(allPlayers.getFirst(), (a, b) -> a.getShip().getNumCrew() > b.getShip().getNumCrew() ? b : a);
            }

            // The last condition determines the target player
            if(i == conditions.size()-1){
                this.toShot = player;
            }
            res.add(player);
            i++;
        }
        return res;
    }

    /**
     * Removes the first condition from the conditions list.
     * This is typically used after a condition has been processed.
     */
    public void popCondition(){
        conditions.removeFirst();
    }

    /**
     * Returns the final target player selected by the conditions.
     * This overrides the parent method to return only the player who should be targeted
     * (e.g., for an attack) rather than all eligible players.
     *
     * @return a list containing only the target player, or an empty list if no target is set
     */
    @Override
    public List<Player> getPlayers() {
        return List.of(toShot);
    }
}