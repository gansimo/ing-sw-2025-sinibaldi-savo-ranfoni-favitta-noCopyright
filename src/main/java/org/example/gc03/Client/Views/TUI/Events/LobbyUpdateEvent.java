package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientPlayer;
import org.example.gc03.Model.Color;

import java.util.List;

/**
 * Represents a TUI event indicating an update to the game lobby's state.
 * This event is typically dispatched when players join or leave the lobby,
 * and it carries the most current list of connected players.
 */
public class LobbyUpdateEvent extends TUIEvent {
    /**
     * A list of {@link ClientPlayer} objects, representing all players
     * currently present in the game lobby. This list includes their names,
     * colors, and potentially other relevant lobby-specific information.
     */
    public List<ClientPlayer> players;

    /**
     * Constructs a new {@code LobbyUpdateEvent}.
     *
     * @param players A list of the current players in the lobby.
     */
    public LobbyUpdateEvent(List<ClientPlayer> players) {
        this.players = players;
    }
}