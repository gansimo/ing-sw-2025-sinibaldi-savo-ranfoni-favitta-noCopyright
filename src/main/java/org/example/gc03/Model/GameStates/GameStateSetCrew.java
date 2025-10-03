package org.example.gc03.Model.GameStates;


import org.example.gc03.Client.ClientCommands.*;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.IllegalStateException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.utils.Position;


import java.util.List;

/**
 * Represents the state where players set their crew (aliens or humans) in their ships' cabins, with life support conditions.
 * 
 * This state is only available in the second level. Players can assign aliens or humans to valid cabins, if there is a life support system around it. If no player has life supports, this state is skipped by the previous state.
 * When all players have finished setting their crew, the game transitions to the card play state.
 */
public class GameStateSetCrew extends GameState{

    /**
     * Constructs a GameStateSetCrew with references to the game and its data.
     *
     * @param game the main game logic
     * @param gd   the game data model
     */
    public GameStateSetCrew(Game game, GameData gd) {
        super(game, gd);
    }

    /**
     * Sets an alien of the specified type in the given position for the player, if allowed. Notifies all players.
     *
     * @param playerName the name of the player
     * @param pos the position to set the alien
     * @param alienType the type of alien to set
     * @throws ResourceNotFoundException if the player is not found
     * @throws InvalidArgumentException if the position is invalid or not a valid cabin
     */
    public void setAlien(String playerName, Position pos, AlienType alienType) throws ResourceNotFoundException, InvalidArgumentException, InvalidArgumentException {
        Player p = gd.getPlayerByName(playerName);
        try {
            p.getShip().setAlien(pos, alienType);
            for(Player player : gd.getAllPlayers()) {
                player.notifyUpdate(new ClientCommandUpdateAlien(pos, alienType, playerName));
            }
            System.out.println("SENDING alien update: " + alienType + pos.getX() + pos.getY());
        }catch (InvalidArgumentException e){
            throw new InvalidArgumentException(e.getMessage() + "\n for info on how to set alien, pleas check the rules!");
        }
    }

    /**
     * Sets humans in the given position for the player, if allowed. Notifies all players.
     *
     * @param playerName the name of the player
     * @param pos the position to set the humans
     * @throws ResourceNotFoundException if the player is not found
     * @throws InvalidArgumentException if the position is invalid or not a valid cabin
     */
    public void setHuman(String playerName, Position pos) throws ResourceNotFoundException, InvalidArgumentException {
        Player p = gd.getPlayerByName(playerName);
        try {
            p.getShip().setHuman(pos);
            for(Player player : gd.getAllPlayers()) {
                player.notifyUpdate(new ClientCommandUpdateHumans(pos, 2, playerName));
            }
        } catch (InvalidArgumentException e){
            throw new InvalidArgumentException(e.getMessage() + "\n for info on how to set alien, pleas check the rules!" );
        }
    }


    /**
     * Marks the player's crew setup as done. If all players are done, transitions to the card play state.
     * Otherwise, notifies the player to wait for others.
     *
     * @param playerName the name of the player
     * @throws ResourceNotFoundException if the player is not found
     */
    public void setCrewDone(String playerName) throws ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        p.setCrewDone(true);

        if(checkAllCrewDone()){
            GameStatePlayCard s = new GameStatePlayCard(game, gd);
            this.nextState(s);
            s.drawCard();
            for(Player player: gd.getAllPlayers()){
                player.notifyUpdate(new ClientCommandUpdateState("CARD"));
                player.notifyUpdate(new ClientCommandShowInfo("Let's start!", "Everyone has finished to set the crew. Let's play the first card!"));
            }
        }
        else{
            p.notifyUpdate(new ClientCommandShowInfo("Crew Done!", "You have successfully set the crew done! Now wait for the other players!"));
        }

    }

    /**
     * Checks if all players have finished setting their crew.
     *
     * @return true if all players are done, false otherwise
     */
    private boolean checkAllCrewDone(){
        for(Player p: gd.getAllPlayers()){
            if(!p.getCrewDone()){
                return false;
            }
        }
        return true;
    }

}
