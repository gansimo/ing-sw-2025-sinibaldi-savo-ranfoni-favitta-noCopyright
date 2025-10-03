package org.example.gc03.Model.Boards;


import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.Player;
import org.example.gc03.utils.Pair;

import java.util.ArrayList;

/**
 * Represents a tutorial implementation of the Board for introductory or simplified gameplay.
 * Initializes the board with 18 positions and defines specific starting positions for tutorial purposes.
 * Provides a custom display method for visualizing the board state.
 */
public class TutorialBoard extends Board {

    /**
     * Constructs a TutorialBoard with 18 positions and predefined starting positions.
     * The starting positions are 0, 2, 3, and 4, all initially unoccupied.
     */
    public TutorialBoard() {
        super(18);
        //the first initialization at the beginning of the game
        pos.add(new Pair<>(0, false));
        pos.add(new Pair<>(2, false));
        pos.add(new Pair<>(3, false));
        pos.add(new Pair<>(4, false));
    }

    /*public void addPlayers(List<Player> players) {
        int[] pos = {0, 2, 3, 4};
        for (int i = 0; i < players.size() && i < 4; i++) {
            boardPositions.set(pos[i], players.get(i));
        }
    }*/

    /**
     * Displays a visual representation of the tutorial board in the console.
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

        for (int i = 4; i >= 0; i--) {
            sb.append(visualBoard[i]);
        }
        for (int i = 17; i > 15; i--) {
            sb.append(visualBoard[i]);
        }
        sb.append("\n");

        sb.append(visualBoard[5]).append("                         ").append(visualBoard[15]).append("\n");
        sb.append(visualBoard[6]).append("                         ").append(visualBoard[14]).append("\n");

        for (int i = 7; i < 14; i++) {
            sb.append(visualBoard[i]);
        }
        sb.append("\n\n");
        System.out.print(sb.toString());
    }

}

