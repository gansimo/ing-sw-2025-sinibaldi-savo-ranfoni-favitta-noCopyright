package org.example.gc03.Controller.GameCommands;

import org.example.gc03.Client.ClientModels.ClientModel;
import org.example.gc03.Model.Game;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.Model.Player;

import java.io.Serializable;

/**
 * Abstract base class for all game commands.
 * <p>
 * Game commands are sent by clients to request actions that affect the game state.
 * These commands are handled by the server and executed on the {@link Game} model.
 * </p>
 * <p>
 * Each subclass of {@code GameCommand} must implement the {@link #execute(Game, PlayerProxy)} method
 * to define the specific behavior of the command.
 * </p>
 */
public abstract class GameCommand implements Serializable {

    /**
     * The name of the player who sent this command.
     */
    protected String senderName;

    /**
     * The name of the class used to deserialize the command, all commands will
     * set this.className = this.getClass().getName(); in their constructor
     */
    protected String className;

    /**
     * Constructs a new {@code GameCommand} with the specified sender name.
     *
     * @param senderName The name of the player who issued the command.
     */
    public GameCommand(String senderName) {
        this.senderName = senderName;
    }


    /**
     * Executes the command on the given {@link Game} instance.
     * This method defines how the command alters the game state or interacts with the model.
     *
     * @param game         The {@link Game} instance on which the command should operate.
     * @param playerProxy  The communication interface to the client that issued the command.
     *  *                  Used to send updates or error messages back.
     */
    public abstract void execute(Game game, PlayerProxy playerProxy);

    /**
     * Gets the name of the player who sent this command.
     *
     * @return The sender's name.
     */
    public String getSenderName(){
        return senderName;
    }
}
