package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.MissingEngineDecisionException;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Player;

/**
 * Card decorator that modifies a player's day progression based on various conditions.
 * This decorator can either apply a fixed delta day value
 *
 * The decorator supports two modes of operation:
 * <ul>
 *   <li><strong>Fixed Delta:</strong> Applies a predetermined day change value</li>
 *   <li><strong>Conditional Delta:</strong> Calculates day change based on ship conditions</li>
 * </ul>
 *
 */
public class DeltaDayDecorator extends CardDecorator {

    /** The fixed number of days to add or subtract */
    private int deltaDay;

    /** The condition string that determines who will receive the penalty
     * <p>
     *     <strong> Example: star-dust applies the penalty based on its exposed connector
     *     so the player loses as many days as his exposed connectors</strong>
     * </p>
     * */
    private String condition;

    /**
     * Constructs a new DeltaDayDecorator with a fixed delta day value.
     *
     * @param baseCard the card to be decorated
     * @param deltaDay the number of days to add (positive) or subtract (negative)
     */
    public DeltaDayDecorator(Card baseCard, int deltaDay) {
        super(baseCard); //it is necessary in order to call use() methods in cascade
        this.deltaDay = deltaDay;
        this.condition = null;
    }

    /**
     * Constructs a new DeltaDayDecorator with a condition-based delta calculation.
     *
     * @param baseCard the card to be decorated
     * @param condition the condition string that determines how delta days are calculated
     *                  (e.g., "EXPOSED_CONNECTORS")
     * @throws IllegalArgumentException if baseCard or condition is null
     */
    public DeltaDayDecorator(Card baseCard, String condition) {
        super(baseCard); //it is necessary in order to call use() methods in cascade
        this.deltaDay = 0;
        this.condition = condition;
    }

    /**
     * Executes the delta day modification based on the configured mode.
     *
     * The method operates differently based on the constructor used:
     * <ul>
     *   <li><strong>Fixed Delta Mode:</strong> Simply applies the fixed deltaDay value</li>
     *   <li><strong>Conditional Mode:</strong> Calculates delta based on the condition
     *   </li>
     * </ul>
     *
     * For ENGINE_POWER condition, if the player hasn't made the required engine power decision
     * and has available engines, they are prompted to make the decision.
     *
     * @param p the player to apply the delta day effect to
     * @return false to indicate this decorator modifies game state
     * @throws MissingCardDecisionException if ENGINE_POWER condition requires a decision that hasn't been made
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        p.setDeltaDays(deltaDay);
        if (condition != null && !p.isTurnDone()) {
            if (condition.equals("ENGINE_POWER")) {
                if (!p.getDecisionManager().getEnginePowerDone() && p.getShip().getTotalBatteries() > 0 && !p.getShip().getDoubleEngines().defaultKeySet().isEmpty()) {
                    p.notifyUpdate(new ClientCommandShowInfo("Missing Decision", "Activate double engines"));
                    throw new MissingEngineDecisionException("[INFO] Missing declarations about engine power", this, p);
                }
                int enginePower = p.getShip().getTotalEnginePower();
                if (enginePower > 0) {
                    p.setDeltaDays(p.getShip().getTotalEnginePower());
                } else {
                    p.setIsAlive(false);
                }
                p.endTurn();
                return false;
            } else if (condition.equals("EXPOSED_CONNECTORS")) {
                p.setDeltaDays(-p.getShip().getTotalNotSmoothSides());
                return false;
            }
        }
        super.use(p);
        return false;
    }
}