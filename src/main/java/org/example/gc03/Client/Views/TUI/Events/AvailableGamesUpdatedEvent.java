package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.ClientModelHelpers.ClientAvailableGame;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a TUI event indicating that the list of available games on the server has been updated.
 * This event is typically dispatched to inform the UI (e.g., a lobby or login scene)
 * to refresh its display of games that players can join or load.
 */
public class AvailableGamesUpdatedEvent extends TUIEvent{
    /**
     * A list of {@link ClientAvailableGame} objects, representing the most current
     * set of games that are available for joining or loading on the server.
     */
    public final List<ClientAvailableGame> availableGames;

    /**
     * Constructs a new {@code AvailableGamesUpdatedEvent}.
     *
     * @param availableGames A list of the currently available games.
     */
    public AvailableGamesUpdatedEvent(List<ClientAvailableGame> availableGames) { this.availableGames = availableGames; }
}