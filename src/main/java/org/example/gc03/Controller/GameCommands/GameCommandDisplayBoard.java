package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

public class GameCommandDisplayBoard extends GameCommand{

    public GameCommandDisplayBoard(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    @Override
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.displayBoard();
        }
        catch (Exception e) {
            // TODO: Exception handling
        }
    }
}

//TODO da cancellare