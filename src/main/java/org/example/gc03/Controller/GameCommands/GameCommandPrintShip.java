package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;


public class GameCommandPrintShip extends GameCommand{
    public GameCommandPrintShip(String senderName) {
        super(senderName);
        this.className = this.getClass().getName();
    }

    @Override
    public void execute(Game game, PlayerProxy playerProxy) {
        try {
            game.printShip(senderName, playerProxy);
        }
        catch (Exception e) {
            playerProxy.sendMessage("[ERROR] failed printing your ship");
        }
    }
}

//TODO da cancellare


