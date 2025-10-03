package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.ClientCommandShowCard;
import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Client.ClientCommands.ClientCommandUpdateState;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the state responsible for managing the main card play loop in the game.
 * 
 * This state draws the next card and transitions to GameStateDrawCard to allow players to see the card before it is played.
 * It then applies the card's effects, handles player decisions, and manages interruptions (such as required decisions)
 * using exceptions. The state tracks the current card, the current player, and manages the flow of play and elimination.
 * When all cards are played or all players are eliminated, the game transitions to the end state.
 */
public class GameStatePlayCard extends GameState {
    /**
     * The card currently being played.
     */
    private Card currentCard;
    /**
     * The card that remains to be played if a decision interrupts the current card.
     */
    private Card remainingCard;
    /**
     * The player currently taking their turn.
     */
    private Player currentPlayer;
    /**
     * The list of players who still need to play the current card.
     */
    private List<Player> remainingPlayersToPlay;
    /**
     * The list of players to be eliminated after the card is played.
     */
    private List<Player> playersToKill;

    /**
     * Constructs a GameStatePlayCard with references to the game and its data.
     * Initializes the lists for tracking play and elimination.
     *
     * @param game the main game logic
     * @param gd   the game data model
     */
    public GameStatePlayCard(Game game, GameData gd){
        super(game, gd);
        playersToKill = new ArrayList<>();
        remainingPlayersToPlay = new ArrayList<>();
    }

    /**
     * Draws the next card and transitions to GameStateDrawCard to allow players to see the card before it is played.
     * If there are no more cards or no alive players, transitions to the end state.
     */
    public void drawCard(){
        if(gd.getCards().isEmpty() || gd.getAlivePlayers().isEmpty()){
            for(Player player: gd.getAllPlayers()){
                player.notifyUpdate(new ClientCommandUpdateState("END"));
            }
            this.nextState(new GameStateGameOver(game, gd));
            return;
        }
        currentCard = gd.getCards().removeFirst();
        for(Player player : gd.getAlivePlayers()){
            player.beginTurn();
            player.notifyUpdate(new ClientCommandShowCard(currentCard.getId(), player.getUsername()));
        }
        this.nextState(new GameStateDrawCard(game, gd, this, gd.getAlivePlayers().getFirst()));
    }

    /**
     * Plays the current card for all selected players. Handles card effects, player decisions, and interruptions.
     * If a decision is required, transitions to the appropriate decision state and resumes play when resolved.
     * Eliminates players as needed and draws the next card.
     */
    public void playCard(){
        try {
            remainingPlayersToPlay = currentCard.getPlayerSelector().selectPlayers(gd.getTurnPlayers());
            for (Player player : remainingPlayersToPlay) {
                currentPlayer = player;
                if (currentCard.use(player)) { currentPlayer = gd.update(player); break; }
                currentPlayer = gd.update(player);
            }
        }
        catch (MissingCardDecisionException e){
            System.out.println("[INFO] " + e.getMessage());
            remainingCard = e.getRemainingCard();
            if(currentPlayer != null) {
                currentPlayer = gd.update(currentPlayer);
            }
            currentPlayer = e.getCurrentPlayer();
            GameStateDecision nextState = e.getNextState(game, gd);
            nextState.setPrevState(this);
            nextState.setPlayersToKill(playersToKill);
            this.nextState(nextState);
            return;
        }

        for(Player p : gd.getAlivePlayers()){
            p.clearDecisions();
        }

        for(Player p : playersToKill){
            p.setIsAlive(false);
            currentPlayer = gd.update(p);
        }
        drawCard();
    }

    /**
     * Resumes playing a card after a decision has been made, continuing from where it was interrupted.
     * Handles card effects, player decisions, and interruptions. Eliminates players as needed and draws the next card.
     *
     * @param currentPlayer the player to resume play with
     */
    public void resumePlayCard(Player currentPlayer){
        System.out.println("[INFO] resume play card");
        try {
            boolean resumed = false;
            remainingPlayersToPlay = remainingCard.getPlayerSelector().selectPlayers(gd.getTurnPlayers());
            currentPlayer = !remainingPlayersToPlay.isEmpty() ? remainingPlayersToPlay.get(0) : null;
            for (Player player : remainingPlayersToPlay) {
                if (resumed) {
                    currentPlayer = player;
                    if (currentCard.use(player)) { currentPlayer = gd.update(player); break; }
                    currentPlayer = gd.update(player);
                }
                if (currentPlayer == null || (player == currentPlayer && !resumed)) {
                    if (remainingCard.use(player)) { currentPlayer = gd.update(player); break; }
                    currentPlayer = gd.update(player);
                    resumed = true;
                }
            }
        }
        catch (MissingCardDecisionException e){
            System.out.println("[INFO] " + e.getMessage());
            remainingCard = e.getRemainingCard();
            if(currentPlayer != null) {
                currentPlayer = gd.update(currentPlayer);
            }
            currentPlayer = e.getCurrentPlayer();
            GameStateDecision nextState = e.getNextState(game, gd);
            nextState.setPrevState(this);
            nextState.setPlayersToKill(playersToKill);
            this.nextState(nextState);
            return;
        }

        for(Player p : playersToKill){
            p.setIsAlive(false);
            currentPlayer = gd.update(p);
        }
        for(Player p : gd.getAlivePlayers()){
            p.clearDecisions();
        }
        drawCard();
    }

    /**
     * Prints the ship for the specified player using the provided proxy.
     *
     * @param playerName the name of the player
     * @param playerProxy the proxy for player communication
     * @throws ResourceNotFoundException if the player is not found
     */
    public void printShip(String playerName, PlayerProxy playerProxy) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        p.getShip().printShip(playerProxy);
    }

    /**
     * Marks the specified player to be eliminated after the card is played.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if the player is not found
     */
    public void abandon(String playerName) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        playersToKill.add(p);
    }
}





