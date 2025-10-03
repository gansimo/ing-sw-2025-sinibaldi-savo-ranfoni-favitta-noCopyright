package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Client.ClientCommands.ClientCommandDiceValue;
import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.MissingShieldDecisionException;
import org.example.gc03.Exceptions.ShipDisconnectedException;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Cards.PlayerSelectors.MeteoritePlayerSelector;
import org.example.gc03.Model.Cards.PlayerSelectors.PlayerSelectorStrategy;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A card decorator that implements the small shot attack mechanism in the game.
 * This decorator manages the process of applying projectile damage to all players,
 * ensuring that all players make their shield decisions before the effect is applied.
 *
 * <p>The small shot attack follows this sequence:</p>
 * <ol>
 *     <li>The leader rolls a dice to determine the impact coordinate</li>
 *     <li>All players must decide whether to activate their shield generators</li>
 *     <li>Once all players have made their decisions, the shot damage is applied</li>
 *     <li>Players whose ships are disconnected must repair them before continuing</li>
 * </ol>
 */
public class SmallShotDecorator extends CardDecorator {

    /*** The orientation from which the shot approaches the ship.*/
    private final Orientation orientation;

    /**The dice value that determines the coordinate where the shot hits.*/
    private int diceValue;

    /**Flag indicating whether this decorator has been fully played and its effects applied.*/
    private boolean played;

    /**Set containing players that have used this decorator but are waiting
     * for other players' decisions before applying effects.
     */
    private final Set<Player> waitDecPlayers;

    /**
     * Constructs a new SmallShotDecorator with the specified base card and orientation.
     *
     * @param baseCard the base card to be decorated
     * @param orientation the orientation from which the shot approaches
     */
    public SmallShotDecorator(Card baseCard, Orientation orientation) {
        super(baseCard);
        this.orientation = orientation;
        this.diceValue = 0;
        this.waitDecPlayers = new HashSet<>();
        this.played = false;
    }

    /**
     * Executes the small shot attack logic for the specified player.
     * This method coordinates the multi-phase process of the shot attack:
     *
     * <ul>
     *     <li>Phase 1: Dice rolling - The first player rolls to determine impact coordinate</li>
     *     <li>Phase 2: Decision collection - All players must decide on shield activation</li>
     *     <li>Phase 3: Effect application - Shot damage is applied to all players</li>
     *     <li>Phase 4: Ship repair - Players with disconnected ships must repair them</li>
     * </ul>>
     *
     *
     * @param p the player using this decorator
     * @return false always, indicating that the decorator execution is complete or waiting
     * @throws MissingCardDecisionException if a player hasn't made required shield decisions
     * @throws ShipDisconnectedException if one or more ships become disconnected and need repair
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        if(!played) {
            // Phase 1: First player rolls the dice to determine impact coordinate
            if (diceValue == 0) {
                this.diceValue = p.rollDice();
            }

            // Add player to waiting set; return false if player already added and not all players ready
            if (!waitDecPlayers.add(p) && waitDecPlayers.size() != getPlayerSelector().getPlayers().size()) {
                return false;
            }

            // Phase 2: Ensure all alive players with shields have made shield activation decisions
            for (Player player : getPlayerSelector().getPlayers()) {
                if (player.isAlive() && player.getShip().getTotalBatteries() > 0 && player.getShip().getShieldGenerators().defaultSize() > 0) {
                    if (!player.getDecisionManager().getShieldDone()) {
                        player.notifyUpdate(new ClientCommandShowInfo("Missing Decision", "Activate shields generators"));
                        throw new MissingShieldDecisionException("Missing declaration for shield", this, player);
                    }
                }
            }

            // Phase 3: All players have decided - apply shot effects
            if (waitDecPlayers.size() == getPlayerSelector().getPlayers().size()) {
                boolean disconnected = false;
                List<Player> playersRepairShip = new ArrayList<>();
                ClientCommandDiceValue command = new ClientCommandDiceValue(diceValue);
                // Apply shot damage to all waiting players
                for (Player player : waitDecPlayers) {
                    System.out.println("[INFO] SMALL SHOT from " + orientation + " with coord " + diceValue);
                    player.notifyUpdate(command);
                    boolean res = player.getShip().smallShootAttack(orientation, diceValue);
                    if(res){
                        playersRepairShip.add(player);
                    }
                    disconnected = disconnected || res;

                    // Check if player dies (no human crew remaining)
                    if (player.getShip().getNumHumanCrew() == 0) {
                        player.setIsAlive(false);
                    }
                    player.clearDecisions();
                }

                this.played = true;

                // Phase 4: Handle ship disconnections requiring repair
                if(disconnected) {
                    for (Player player : waitDecPlayers) {
                        if (playersRepairShip.contains(player)) {
                            player.notifyUpdate(new ClientCommandShowInfo("Missing Decision", "Repair your ship"));
                        } else {
                            player.notifyUpdate(new ClientCommandShowInfo("Missing Decision", "Wait other players are repairing ships"));
                        }
                        System.out.println("[INFO] BIG METEORITE ship broken");
                    }
                    throw new ShipDisconnectedException("Missing declaration ship disconnection", this, null);
                }

                // Continue to next decorator for all players
                for (Player player : getPlayerSelector().getPlayers()) {
                    super.use(player);
                }
            }
        }
        else {
            // Decorator already played - continue to next decorator
            super.use(p);
        }
        return false;
    }
}