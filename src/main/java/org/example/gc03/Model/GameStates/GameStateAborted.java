package org.example.gc03.Model.GameStates;

import org.example.gc03.Model.Game;
import org.example.gc03.Model.GameData;

/**
 * Represents the state of the game when it has been aborted, typically due to player disconnections or a manual abort.
 * 
 * This state is set by the Game class when the abort() method is called, indicating that the game cannot continue.
 * No further actions are processed in this state.
 */
public class GameStateAborted extends GameState {
    /**
     * Constructs a GameStateAborted with references to the game and its data.
     *
     * @param game the main game logic
     * @param gd the game data model
     */
    public GameStateAborted(Game game, GameData gd) {
        super(game, gd);
    }
}
