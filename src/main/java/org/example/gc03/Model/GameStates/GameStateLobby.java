package org.example.gc03.Model.GameStates;

//import org.example.gc03.Client.ClientCommands.ClientCommandStartGame;
//import org.example.gc03.Client.ClientCommands.ClientCommandUpdateLobby;
import org.example.gc03.Controller.PlayerProxyEventListener;
import org.example.gc03.Client.ClientCommands.ClientCommandJoinSuccess;
import org.example.gc03.Client.ClientCommands.*;
import org.example.gc03.Controller.PlayerProxyEventListener;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Cards.Card;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;
import org.example.gc03.ServerController;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Represents the lobby state of the game, where players can join before the game starts.
 * 
 * In this state, new players can join the game, and the lobby is updated for all participants.
 * When the required number of players is reached, the game transitions to the ship building phase.
 * Only actions related to joining and starting the game are allowed in this state.
 */
public class GameStateLobby extends GameState {
    /**
     * Constructs a GameStateLobby with references to the game and its data.
     *
     * @param game the main game logic
     * @param gd   the game data model
     */
    public GameStateLobby(Game game, GameData gd) {
        super(game, gd);
    }

    /**
     * Handles a player joining the game lobby. Checks for unique username and color, adds the player,
     * notifies all players of the updated lobby, and starts the game if the required number of players is reached.
     *
     * @param playerName     the name of the player joining
     * @param color          the color chosen by the player
     * @param playerlistener the event listener for the player
     * @throws InvalidArgumentException if the username or color is already taken
     */
    public void joinGame(String playerName, Color color, PlayerProxyEventListener playerlistener) throws InvalidArgumentException {
        for(Player player : gd.getAllPlayers()) {
            //already checked in the serverController
            if(player.getUsername().equals(playerName)) { //the username is the same of another player
                System.out.println("this username has already been used");
                throw new InvalidArgumentException("this username has already been used");
            }

            if(player.getColor().equals(color)) { //the username is the same of another player
                System.out.println("this colour has already been used");
                throw new InvalidArgumentException("this colour has already been used");
            }
        }
        Player newPlayer = new Player(playerName, gd.getLevel(), color, gd.getDice());
        newPlayer.addEventListener(playerlistener);
        gd.addPlayer(newPlayer);
        newPlayer.notifyUpdate(new ClientCommandJoinSuccess(newPlayer.getUsername(), newPlayer.getColor()));
        System.out.println("[INFO][GameStateLobby] sending ClientCommandJoinSuccess");

        //notifying all the players that a player joined
        for (Player p : gd.getAllPlayers()) {
            if(!p.getUsername().equals(playerName)) {
                //is different from the last one who has joined
                p.notifyUpdate(new ClientCommandUpdateLobby(playerName, color.toString(), gd.getLevel()));
            }
            newPlayer.notifyUpdate(new ClientCommandUpdateLobby(p.getUsername(), p.getColor().toString(), gd.getLevel()));
            System.out.println("[INFO][GameStateLobby] sending ClientUpdateLobby");
        }

        //notifying all the players that the game has started
        if(gd.getAllPlayers().size() == gd.getMatchNumOfPlayers()){
            System.out.println("[info][GameStateLobby] starting the game");
            //there are all the players, the game can start
            startGame();
        }else{
            ServerController.getInstance().resendInfo(); //every time a player joins, the information are updated

        }
    }

    /**
     * Converts a list of Card objects to a list of their IDs.
     *
     * @param cards the list of cards
     * @return a list of card IDs
     */
    private List<Integer> CardToId(List<Card> cards){
        List<Integer> ids = new ArrayList<>();
        for(Card card : cards){
            ids.add(card.getId());
        }
        return ids;
    }

    /**
     * Starts the game when the lobby is full. Notifies all players, sends initial cards and decks,
     * saves player data, and transitions to the ship building state.
     */
    public void startGame(){
        List<Card>[] cardsAndDecks = gd.getCardsAndDecks();
        for (Player player : gd.getAllPlayers()) {
            //player.notifyPropertyChange(new PropertyChangeEvent(this, "Game started let's build your ship", null, null));
            List<Integer> cardsIds = CardToId(cardsAndDecks[0]);
            player.notifyUpdate(new ClientCommandUpdateCards(cardsIds));
            //System.out.println(cardsIds);
            if(gd.getLevel()==1){
                System.out.println("[INFO][GameStateLobby] Sending decks to client");
                for(int i=1;i<cardsAndDecks.length;i++){
                    List<Integer> deckIds = CardToId(cardsAndDecks[i]);
                    player.notifyUpdate(new ClientCommandUpdateDeck(i-1, deckIds));
                    //System.out.println(deckIds);
                    player.notifyUpdate(new ClientCommandUpdateState("SHIP"));
                }
            }
            player.notifyUpdate(new ClientCommandStartGame(gd.getUuid().toString()));
        }
        gd.getGameSaver().saveSeedAndLevel(gd.getSeed(), gd.getLevel());
        gd.getGameSaver().savePlayersAndID(gd.getAllPlayers(), gd.getUuid());
        gd.start();
        this.nextState(new GameStateShipBuilding(game, gd));
    }
}

