package org.example.gc03.Model.Boards;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.Player;
import org.example.gc03.utils.Pair;

import java.util.ArrayList;

/**
 * Represents a specific implementation of the Board for the second level of the game.
 * Initializes the board with 24 positions and defines specific starting positions.
 * Provides a custom display method for visualizing the board state.
 */
public class SecondLevelBoard extends Board {
    /**
     * Constructs a SecondLevelBoard with 24 positions and predefined starting positions.
     * The starting positions are 0, 3, 5, and 6, all initially unoccupied.
     */
    public SecondLevelBoard() {
        super(24);
        pos.add(new Pair<>(0, false));
        pos.add(new Pair<>(3, false));
        pos.add(new Pair<>(5, false));
        pos.add(new Pair<>(6, false));
    }



    /*public void addPlayers(List<Player> players) {
        //the first initialization at the beginning of the game
        int[] pos = {0, 3, 5 ,6};
        for (int i = 0; i < players.size() && i < 4; i++) {
            boardPositions.set(pos[i], players.get(i));
        }
    }*/

    /**
     * Displays a visual representation of the board in the console.
     * The board is shown counterclockwise starting from the first player.
     * Each position is represented by a symbol, with empty positions shown as "  -  ".
     * Player positions are shown using their color symbol.
     */
    public void displayBoard() {

        String[] visualBoard = new String[boardPositions.size()];
        String firstSymbol = null;
        boolean first = true;

        for (int i = 0; i < boardPositions.size(); i++) {
            Player p = boardPositions.get(i);
            String symbol = "  -  "; // Default empty position
            if (p != null && first) {
                symbol = p.getColorSymbol();
                firstSymbol = symbol;
                first = false;
            }
            if(p!=null && !first){
                symbol = p.getColorSymbol();
            }
            visualBoard[i] = symbol;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Board counterclockwise starting from player:").append(firstSymbol).append("\n");

        for (int i = 6; i >= 0; i--) {
            sb.append(visualBoard[i]);
        }
        for (int i = 23; i > 20; i--) {
            sb.append(visualBoard[i]);
        }
        sb.append("\n");

        sb.append(visualBoard[7]).append("                                        ").append(visualBoard[20]).append("\n");
        sb.append(visualBoard[8]).append("                                        ").append(visualBoard[19]).append("\n");

        for (int i = 9; i < 19; i++) {
            sb.append(visualBoard[i]);
        }
        sb.append("\n\n");
        System.out.print(sb.toString());
    }

}

