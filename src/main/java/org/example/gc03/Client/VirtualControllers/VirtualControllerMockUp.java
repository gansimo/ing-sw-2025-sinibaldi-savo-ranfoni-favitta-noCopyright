package org.example.gc03.Client.VirtualControllers;

import org.example.gc03.Controller.GameCommands.GameCommand;
import org.example.gc03.Controller.GameCommands.GameCommandCreateGame;
import org.example.gc03.Controller.GameCommands.GameCommandJoinGame;
import org.example.gc03.Controller.GameCommands.GameCommandLoadGame;

public class VirtualControllerMockUp extends VirtualController{

    public VirtualControllerMockUp() {
        super("", 0, "TUI");
        
    }

    public void sendMessage(String msg) {}
    public void executeCommand(GameCommand command) {}
    public void executeCommand(GameCommandCreateGame command) {}
    public void executeCommand(GameCommandJoinGame command) {}
    public void executeCommand(GameCommandLoadGame command) {}
}
