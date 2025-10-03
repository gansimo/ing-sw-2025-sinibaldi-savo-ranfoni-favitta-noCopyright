package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;

public class GameCommandDisplayShip extends GameCommand{
    public GameCommandDisplayShip(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    @Override
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.displayShip(senderName);
        }
        catch (Exception e) {
            // TODO: Exception handling
        }
    }
}

//TODO da cancellare


