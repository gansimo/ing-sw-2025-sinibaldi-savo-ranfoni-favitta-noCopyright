package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Client.ClientCommands.ClientCommandDiceValue;
import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.MissingCannonDecisionException;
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
 * Card decorator that implements a big meteorite attack effect.
 * This decorator coordinates a multi-player meteorite attack where all affected
 * players must make decisions before the attack is resolved. The meteorite
 * comes from a specific orientation and its damage is determined by the dice roll.
 *
 * The decorator ensures all players have made required decisions (such as
 * activating double cannons) before applying the meteorite damage. If ships
 * are disconnected during the attack, it handles the repair phase.
 *
 */
public class BigMeteoriteDecorator extends CardDecorator {

    /** The orientation from which the meteorite approaches */
    private final Orientation orientation;

    /** The dice value that determines the meteorite's impact coordinates */
    private int diceValue;

    /** Flag indicating whether this decorator has been played/resolved */
    private boolean played;

    /**
     * Set containing players that have used this decorator but are waiting
     * for other players' decisions before applying effects
     */
    private final Set<Player> waitDecPlayers;

    /**
     * Constructs a new BigMeteoriteDecorator with the specified base card and orientation.
     *
     * @param baseCard the card to be decorated
     * @param orientation the direction from which the meteorite approaches
     */
    public BigMeteoriteDecorator(Card baseCard, Orientation orientation) {
        super(baseCard);
        this.orientation = orientation;
        this.diceValue = 0;
        this.waitDecPlayers = new HashSet<>();
        this.played = false;
    }

    /**
     * Executes the big meteorite attack with coordinated multi-player decision making.
     *
     * The method operates in several phases:
     * <ol>
     *   <li><strong>Dice Roll Phase:</strong> The first player to use this card rolls the dice
     *       to determine the meteorite's impact coordinates</li>
     *   <li><strong>Decision Collection Phase:</strong> All alive players with batteries and
     *       double cannons must decide whether to activate their cannons</li>
     *   <li><strong>Attack Resolution Phase:</strong> Once all decisions are made, the meteorite
     *       attack is applied to all players' ships</li>
     *   <li><strong>Repair Phase:</strong> If any ships are disconnected, players are notified
     *       to repair their ships</li>
     * </ol>
     *
     * Players who lose all human crew members are marked as not alive.
     *
     * @param p the player using the card
     * @return false to indicate this decorator requires coordination with other players
     * @throws MissingCardDecisionException if a player hasn't made required cannon decisions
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

            /* This is in order to ensure all alive players have taken a decision
             * before applying the effect of the decorator */
            for (Player player : getPlayerSelector().getPlayers()) {
                if (player.isAlive() && player.getShip().getTotalBatteries() > 0 && player.getShip().getDoubleCannons().defaultSize() > 0) {
                    if (!player.getDecisionManager().getCannonPowerDone()) {
                        player.notifyUpdate(new ClientCommandShowInfo("Missing Decision", "Activate double cannons"));
                        throw new MissingCannonDecisionException("Missing declaration for cannon power", this, player);
                    }
                }
            }

            /* all the players have taken a decision at this point and played this decorator so
             * it is possible to apply the effects and go to the next decorator. */
            if (waitDecPlayers.size() == getPlayerSelector().getPlayers().size()) {
                boolean disconnected = false;
                List<Player> playersRepairShip = new ArrayList<>();
                ClientCommandDiceValue command = new ClientCommandDiceValue(diceValue);
                for (Player player : waitDecPlayers) {
                    System.out.println("[INFO] BIG METEORITE from " + orientation + " with coord " + diceValue);
                    player.notifyUpdate(command);
                    boolean res = player.getShip().bigMeteoriteAttack(orientation, diceValue);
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