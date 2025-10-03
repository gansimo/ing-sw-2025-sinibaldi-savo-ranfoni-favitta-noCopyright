package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.MissingCannonDecisionException;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Player;

import java.util.HashSet;
import java.util.Set;

/**
 * Decorator that adds minimum cannon power requirement functionality to a card.
 * Players must meet or exceed the minimum cannon power to succeed with the card.
 * Players who fail the cannon power check will have an alternative card applied to them.
 * The decorator can operate in two modes: immediate defeat processing or delayed defeat processing.
 */
public class MinCannonPowerDecorator extends CardDecorator {
    /** The minimum cannon power required to succeed with this card */
    private final int minCannonPower;
    /** The alternative card to apply to players who fail the cannon power check */
    private final Card alternativeCard;
    /** Set of players who have been defeated (failed the cannon power check) */
    private final Set<Player> defeatedPlayers;
    /** Whether to delay processing defeated players until all players have attempted */
    private final boolean delayDefeated;
    /** Whether the card has been defeated (at least one player succeeded) */
    private boolean defeated;
    /** Number of players who drew (tied with the minimum cannon power) */
    private int numDraws;

    /**
     * Creates a new MinCannonPowerDecorator.
     *
     * @param baseCard the card to decorate with cannon power requirements
     * @param alternativeCard the card to apply to players who fail the cannon power check
     * @param minCannonPower the minimum cannon power required to succeed
     * @param delayDefeated whether to delay processing defeated players until all have attempted
     */
    public MinCannonPowerDecorator(Card baseCard, Card alternativeCard, int minCannonPower, boolean delayDefeated) {
        super(baseCard);
        this.defeatedPlayers = new HashSet<>();
        this.alternativeCard = alternativeCard;
        this.minCannonPower = minCannonPower;
        this.delayDefeated = delayDefeated;
        this.defeated = false;
        this.numDraws = 0;
    }

    /**
     * Uses the card by checking the player's cannon power against the minimum requirement.
     * First prompts for double cannon activation if the player has batteries and double cannons.
     * Then evaluates the player's total cannon power:
     * <ul>
     *     <li>If above minimum or card already defeated: player succeeds, executes base card</li>
     *     <li>If below minimum: player is defeated, alternative card is applied (immediately or delayed)</li>
     *     <li>If equal to minimum: player draws, turn ends</li>
     * </ul>
     *
     * @param p the player using the card
     * @return true if the card was defeated (player succeeded), false if player was defeated or drew
     * @throws MissingCardDecisionException if the player needs to decide about activating double cannons
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        if (!p.getDecisionManager().getCannonPowerDone() && p.getShip().getTotalBatteries() > 0 && !p.getShip().getDoubleCannons().defaultKeySet().isEmpty()) {
            p.notifyUpdate(new ClientCommandShowInfo("Missing decision", "Activate double cannons"));
            throw new MissingCannonDecisionException("[INFO] Missing declarations about cannon power", this, p);
        }

        float playerCannonPower = p.getShip().getTotalCannonPower();

        if (playerCannonPower > minCannonPower || defeated) {
            if (!defeated) {
                defeated = true;
                getPlayerSelector().setWon(p);
                for (Player player : getPlayerSelector().getPlayers()) {
                    if (!defeatedPlayers.contains(player)) {
                        getPlayerSelector().setDraw(player);
                    }
                }
                super.setDecisionFallback(this);
                super.use(p);
            }
            if (delayDefeated) {
                for (Player dp : defeatedPlayers) {
                    if (!dp.isTurnDone()) {
                        alternativeCard.setDecisionFallback(this);
                        alternativeCard.use(dp);
                    }
                }
            }
            return true; // Card defeated
        } else if (playerCannonPower < minCannonPower) {
            if (delayDefeated) {
                if (!p.isTurnDone()) {
                    defeatedPlayers.add(p);
                }
            } else {
                alternativeCard.setDecisionFallback(this);
                if (!defeatedPlayers.contains(p)) {
                    defeatedPlayers.add(p); // this player defeated
                    alternativeCard.use(p);
                }
            }
        } else {
            numDraws++;
            getPlayerSelector().setDraw(p);
            p.endTurn();
        }

        // Player defeated - if delaying and all players have been defeated
        if ((delayDefeated && getPlayerSelector().getPlayers().size() == defeatedPlayers.size())) {
            for (Player dp : defeatedPlayers) {
                if (!dp.isTurnDone()) {
                    alternativeCard.setDecisionFallback(this);
                    alternativeCard.use(dp);
                }
            }
        }

        return false; // Card not defeated
    }
}