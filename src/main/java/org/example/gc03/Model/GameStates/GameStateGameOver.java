package org.example.gc03.Model.GameStates;

import org.example.gc03.Client.ClientCommands.ClientCommandShowInfo;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.ResourceNotFoundException;
import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;
import org.example.gc03.Model.Player;
import org.example.gc03.ServerController;

import java.io.File;
import java.util.UUID;

/**
 * Represents the state entered when the game is over (all players are dead or all cards are finished).
 * 
 * This state performs final point calculation for each player, notifies players of their results, and cleans up resources
 * such as removing clients and deleting saved game files. It also provides methods to display the final board and ships.
 */
public class GameStateGameOver extends GameState{

    /**
     * Constructs a GameStateGameOver, calculates final points, notifies players, and cleans up resources.
     *
     * @param game the main game logic
     * @param gd the game data model
     */
    public GameStateGameOver(Game game, GameData gd){
        super(game, gd);
        getTotalPoints();
        ServerController serverController = ServerController.getInstance();
        for(Player player : gd.getAllPlayers()) {
            serverController.removeClientName(player.getUsername());
        }


        serverController.removeController(gd.getUuid());
        deleteFileByUUID(gd.getUuid());
    }

    /**
     * Deletes the saved game file associated with the given UUID, if it exists.
     *
     * @param uuid the UUID of the game to delete
     */
    private static void deleteFileByUUID(UUID uuid) {
        String filepath = ServerController.getInstance().getSavePath() + uuid.toString() + ".json";
        File file = new File(filepath); // cartella 'files', file con nome 'uuid'

        if (file.exists()) {
            if (file.delete()) {
                System.out.println("Deleted file: " + file.getAbsolutePath());
            } else {
                System.out.println("It is not possible to delete the file: " + file.getAbsolutePath());
            }
        } else {
            System.out.println("the file does not exists: " + file.getAbsolutePath());
        }
    }

    /**
     * Displays the final state of the game board.
     */
    public void displayBoard() {
        gd.displayBoard();
    }

    /**
     * Displays the ship for the specified player.
     *
     * @param playerName the name of the player
     * @throws InvalidArgumentException if the player is invalid
     * @throws ResourceNotFoundException if the player is not found
     */
    public void displayShip(String playerName) throws InvalidArgumentException, ResourceNotFoundException {
        Player p = gd.getPlayerByName(playerName);
        p.getShip().displayShip();
    }

    /**
     * Calculates the final points for the specified player, based on their position, ship, and other factors.
     *
     * @param playerName the name of the player
     * @return the total points for the player
     */
    private int getPoints(String playerName) {
        int level = gd.getLevel();

        try {
            Player p = gd.getPlayerByName(playerName);

            int points = 0;

            if(p.isAlive()){

                if(p.equals(gd.getAllPlayers().getFirst())){
                    points += (level == 0 ? 4 : 9);
                }
                else if(p.equals(gd.getAllPlayers().get(1))){
                    points += (level == 0 ? 3 : 6);
                }
                else if(p.equals(gd.getAllPlayers().get(2))){
                    points += (level == 0 ? 2 : 4);
                }
                else if(p.equals(gd.getAllPlayers().get(3))){
                    points += (level == 0 ? 1 : 2);
                }

                //bestShip
                int min = gd.getAlivePlayers().get(0).getShip().getTotalExposedConnectors();

                for(int i = 1; i < gd.getAlivePlayers().size(); i++){
                    if(gd.getAlivePlayers().get(i).getShip().getTotalExposedConnectors() < min){
                        min = gd.getAlivePlayers().get(i).getShip().getTotalExposedConnectors();
                    }
                }

                if(p.getShip().getTotalExposedConnectors() == min){
                    points += (level == 0 ? 2 : 4);
                }
            }

            //box(red4 yellow3 green2 blue1)
            points += p.getShip().getBoxPoints(p.isAlive());


            //benched & destroyed
            points -= p.getShip().getBenchedTiles().size();
            points -= p.getShip().getDestroyedTiles().size();

            points+=p.getCredits();

            return points;

        } catch (ResourceNotFoundException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Calculates and notifies all players of their final points and results.
     */
    private void getTotalPoints(){
        for(Player player : gd.getAllPlayers()){
            int points = getPoints(player.getUsername());
            if(points > 0){
                player.notifyUpdate(new ClientCommandShowInfo( "You won!", "You finished the race with " + points + " points!"));
            }
            else{
                player.notifyUpdate(new ClientCommandShowInfo("You lost!", "You finished the race with " + points + " points!"));
            }

            System.out.println("[INFO] you got " + points + " points");
        }
    }
}
