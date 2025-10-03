package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Client.ClientCommands.ClientCommandDiceValue;
import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.ShipDisconnectedException;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Card decorator that implements a big shot attack effect.
 * This decorator coordinates a multi-player big shot attack where all affected
 * players are simultaneously hit by a powerful projectile from a specific
 * orientation. The attack's impact location is determined by a dice roll.
 *
 * Unlike other attack decorators, the big shot doesn't require player decisions
 * before execution - it applies damage directly to all players once all have
 * been processed - nothing can protect the ship from this type of attack.
 * <p>If ships are disconnected during the attack, it handles
 * the repair phase coordination.</p>
 *
 */
public class BigShotDecorator extends CardDecorator {

    /** The orientation from which the big shot is fired */
    private final Orientation orientation;

    /** The dice value that determines the shot's impact coordinates */
    private int diceValue;

    /** Flag indicating whether this decorator has been played/resolved */
    private boolean played;

    /**
     * Set containing players that have used this decorator but are waiting
     * for other players to be processed before applying effects
     */
    private final Set<Player> waitDecPlayers;

    /**
     * Constructs a new BigShotDecorator with the specified base card and orientation.
     *
     * @param baseCard the card to be decorated
     * @param orientation the direction from which the big shot is fired
     * @throws IllegalArgumentException if baseCard or orientation is null
     */
    public BigShotDecorator(Card baseCard, Orientation orientation) {
        super(baseCard);
        this.orientation = orientation;
        this.diceValue = 0;
        this.waitDecPlayers = new HashSet<>();
        this.played = false;
    }

    /**
     * Executes the big shot attack with coordinated multi-player processing.
     *
     * The method operates in several phases:
     * <ol>
     *   <li><strong>Dice Roll Phase:</strong> The first player to use this card rolls the dice
     *       to determine the shot's impact coordinates</li>
     *   <li><strong>Player Collection Phase:</strong> All affected players are collected
     *       before the attack is resolved</li>
     *   <li><strong>Attack Resolution Phase:</strong> Once all players have been processed,
     *       the big shot attack is applied to all players' ships simultaneously</li>
     *   <li><strong>Repair Phase:</strong> If any ships are disconnected, players are notified
     *       to repair their ships or wait for others to complete repairs</li>
     * </ol>
     *
     * Players who lose all human crew members are marked as not alive.
     *
     * @param p the player being processed for this attack
     * @return false to indicate this decorator requires coordination with other players
     * @throws MissingCardDecisionException if player decisions are required (though not used in this implementation)
     * @throws ShipDisconnectedException if ships become disconnected and need repair
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        if (!played) {
            /* the first one rolls the dice */
            if (diceValue == 0) {
                this.diceValue = p.rollDice();
            }
            /* if the player p is already in waitDecPlayers and other players are waiting to play this card we can go to the next player */
            if (!waitDecPlayers.add(p) && waitDecPlayers.size() != getPlayerSelector().getPlayers().size()) {
                return false;
            }

            /* all the players have taken a decision at this point and played this decorator so
             * it is possible to apply the effects and go to the next decorator. */
            if (waitDecPlayers.size() == getPlayerSelector().getPlayers().size()) {
                boolean disconnected = false;
                List<Player> playersRepairShip = new ArrayList<>();
                ClientCommandDiceValue command = new ClientCommandDiceValue(diceValue);
                for (Player player : waitDecPlayers) {
                    System.out.println("[INFO] BIG SHOT from " + orientation + " with coord " + diceValue);
                    player.notifyUpdate(command);
                    boolean res = player.getShip().bigShootAttack(orientation, diceValue);
                    if (res) {
                        playersRepairShip.add(player);
                    }
                    disconnected = disconnected || res;
                    if (player.getShip().getNumHumanCrew() == 0) {
                        player.setIsAlive(false);
                    }
                    player.clearDecisions();
                }
                this.played = true;
                if (disconnected) {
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
                for (Player player : getPlayerSelector().getPlayers()) {
                    super.use(player);
                }
            }
        }
        /* all the players have received the effect of this decorator go to the next*/
        else {
            super.use(p);
        }
        return false;
    }
}