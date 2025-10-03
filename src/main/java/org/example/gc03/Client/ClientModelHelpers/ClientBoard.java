package org.example.gc03.Client.ClientModelHelpers;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents the client-side game board with player positions and board configuration.
 * This class manages the positions of players on the board, including handling
 * dead players and providing coordinate data for different difficulty levels.
 */
public class ClientBoard {
    /** The difficulty level of the board (0 or 1) */
    int level;

    /** The total number of positions available on the board */
    int totalPos;

    /** Maps player names to their current positions on the board */
    private Map<String, Integer> playersPositions;

    /** Array containing position data for each board position including coordinates and rotation */
    private ClientBoardPosition[] boardPosData; //each node contains x, y and rotation

    /** Maps dead position indices to their availability status */
    private Map<Integer, Boolean> deadTaken;

    /**
     * Constructs a new ClientBoard with the specified level and total positions.
     * Initializes all position data and dead player tracking structures.
     *
     * @param level the difficulty level of the board (0 or 1)
     * @param totalPosition the total number of positions on the board
     */
    public ClientBoard(int level, int totalPosition) {
        this.level = level;
        this.totalPos = totalPosition;
        this.playersPositions = new HashMap<>();
        this.boardPosData = new ClientBoardPosition[totalPosition+4];
        this.deadTaken = new HashMap<>();
        inizializePosition(level, totalPosition);
    }

    /**
     * Gets the array of board position data.
     *
     * @return the array containing all board positions with their coordinates and rotations
     */
    public ClientBoardPosition[] getBoardPos() {
        return boardPosData;
    }

    /**
     * Updates a player's position on the board.
     * If the position is -1, the player is considered dead and moved to the first available dead position.
     *
     * @param playerName the name of the player to update
     * @param position the new position index, or -1 if the player is dead
     */
    public void updateBoardPosition(String playerName, int position){
        playersPositions.remove(playerName); //removing old position
        if(position == -1){
            System.out.println("Player " + playerName + " is dead");
            //the player is dead
            playersPositions.put(playerName, firstFree());
            //System.out.println("position first free " + firstFree());
        }else{

            playersPositions.put(playerName, position); //setting new position
        }
        System.out.println("DEBUG: playerPos: " + playersPositions);
    }

    /**
     * Finds the first available dead position for a dead player.
     *
     * @return the index of the first free dead position
     */
    private int firstFree(){
        int res = 0;
        for(Map.Entry<Integer, Boolean> entry : this.deadTaken.entrySet()){
            if(!entry.getValue()){
                //it means that it is not taken the position so
                res = entry.getKey();
                entry.setValue(true); //so that is occupied
                break;
            }
        }
        return res;
    }

    /**
     * Gets the current positions of all players on the board.
     *
     * @return a map of player names to their current position indices
     */
    public Map<String, Integer> getPlayersPositions() {
        return playersPositions;
    }

    /**
     * Initializes the board positions with coordinates and rotations based on the difficulty level.
     * Sets up both regular board positions and dead player positions.
     * Level 0 has 18 regular positions (0-17) and 4 dead positions (18-21).
     * Level 1 has 24 regular positions (0-23) and 4 dead positions (24-27).
     *
     * @param level the difficulty level (0 or 1)
     * @param totalPosition the total number of regular positions on the board
     */
    private void inizializePosition(int level, int totalPosition) {
        for(int i=totalPosition; i<totalPosition+4; i++){
            deadTaken.put(i, false);

        }
        System.out.println("DEBUG: deadTaken: " + deadTaken);
        if(level == 0){
            boardPosData[0] = new ClientBoardPosition(650, -652, 79);
            boardPosData[1] = new ClientBoardPosition(580, -660, 65);
            boardPosData[2] = new ClientBoardPosition(510, -663, 55);
            boardPosData[3] = new ClientBoardPosition(437, -653, 45);
            boardPosData[4] = new ClientBoardPosition(365, -630, 35);
            boardPosData[5] = new ClientBoardPosition(300, -585, 20);
            boardPosData[6] = new ClientBoardPosition(262, -515, -8);
            boardPosData[7] = new ClientBoardPosition(300, -438, -70);
            boardPosData[8] = new ClientBoardPosition(365, -393, -85);
            boardPosData[9] = new ClientBoardPosition(439, -370, -105);
            boardPosData[10] = new ClientBoardPosition(510, -366, -112);
            boardPosData[11] = new ClientBoardPosition(575, -367, -120);
            boardPosData[12] = new ClientBoardPosition(645, -375, -130);
            boardPosData[13] = new ClientBoardPosition(718, -393, -147);
            boardPosData[14] = new ClientBoardPosition(785, -436, -160);
            boardPosData[15] = new ClientBoardPosition(816, -507, -190);
            boardPosData[16] = new ClientBoardPosition(782, -583, -270);
            boardPosData[17] = new ClientBoardPosition(716, -630, -282);

            //form 18 to 21 are deadPositions
            boardPosData[18] = new ClientBoardPosition(310, -675, 15);
            boardPosData[19] = new ClientBoardPosition(275, -640, 18);
            boardPosData[20] = new ClientBoardPosition(240, -605, 21);
            boardPosData[21] = new ClientBoardPosition(205, -570, 22);
        } else if (level == 1) {

            boardPosData[0] = new ClientBoardPosition(683, -635, 84);
            boardPosData[1] = new ClientBoardPosition(623, -645, 77);
            boardPosData[2] = new ClientBoardPosition(567, -653, 60);
            boardPosData[3] = new ClientBoardPosition(513, -655, 55);
            boardPosData[4] = new ClientBoardPosition(454, -650, 47);
            boardPosData[5] = new ClientBoardPosition(397, -635, 40);
            boardPosData[6] = new ClientBoardPosition(350, -615, 26);
            boardPosData[7] = new ClientBoardPosition(302, -585, 14);
            boardPosData[8] = new ClientBoardPosition(259, -537, 0);
            boardPosData[9] = new ClientBoardPosition(258, -465, -40);
            boardPosData[10] = new ClientBoardPosition(295, -412, -84);
            boardPosData[11] = new ClientBoardPosition(344, -376, -90);
            boardPosData[12] = new ClientBoardPosition(395, -357, -100);
            boardPosData[13] = new ClientBoardPosition(454, -342, -112);
            boardPosData[14] = new ClientBoardPosition(510, -338, -112);
            boardPosData[15] = new ClientBoardPosition(565, -334, -125);
            boardPosData[16] = new ClientBoardPosition(620, -340, -134);
            boardPosData[17] = new ClientBoardPosition(677, -353, -141);
            boardPosData[18] = new ClientBoardPosition(734, -373, -145);
            boardPosData[19] = new ClientBoardPosition(785, -407, -160);
            boardPosData[20] = new ClientBoardPosition(817, -457, -180);
            boardPosData[21] = new ClientBoardPosition(822, -527, -232);
            boardPosData[22] = new ClientBoardPosition(787, -578, -260);
            boardPosData[23] = new ClientBoardPosition(730, -613, -283);
            //from 24 to 27 are dead pos
            boardPosData[24] = new ClientBoardPosition(325, -680, 15);
            boardPosData[25] = new ClientBoardPosition(290, -645, 18);
            boardPosData[26] = new ClientBoardPosition(250, -605, 21);
            boardPosData[27] = new ClientBoardPosition(215, -565, 25);
        }

    }
}