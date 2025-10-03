package org.example.gc03.Model.Cards.Decorators;

import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Player;

import java.util.Optional;

/**
 * Decorator that adds a decision point for gaining rewards from a card.
 * The player can choose whether to gain the reward (and continue with the card's effect)
 * or decline the reward (and end their turn).
 */
public class GainRewardDecisionDecorator extends CardDecorator {

    /**
     * Creates a new GainRewardDecisionDecorator.
     *
     * @param baseCard the card to decorate with reward decision functionality
     */
    public GainRewardDecisionDecorator(Card baseCard) {
        super(baseCard);
    }

    /**
     * Uses the card by checking if the player has made a decision about gaining the reward.
     * <ul>
     *     <li>If the player chooses to gain the reward, the base card's functionality is executed.</li>
     *     <li>If the player declines, their turn ends immediately.</li>
     *     <li>If no decision has been made, prompts the player for a decision.</li>
     * </ul>
     *
     * @param p the player using the card
     * @return true if the reward was gained and card used successfully, false if reward was declined
     * @throws MissingCardDecisionException if the player hasn't made a decision about gaining the reward
     */
    @Override
    public boolean use(Player p) throws MissingCardDecisionException {
        Optional<Boolean> dec = p.getDecisionManager().getGainReward();
        if (dec.isPresent()) {
            if (dec.get()) {
                super.use(p);
                return true;
            } else {
                p.endTurn();
                return false;
            }
        } else {
            p.notifyUpdate(new ClientCommandShowInfo("Missing Decision", "Do you want the reward"));
            throw new MissingCardDecisionException("Missing decision about gaining reward", this, p);
        }
    }
}