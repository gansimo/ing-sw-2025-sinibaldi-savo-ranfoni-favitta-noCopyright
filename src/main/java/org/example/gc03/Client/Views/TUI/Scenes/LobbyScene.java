package org.example.gc03.Client.Views.TUI.Scenes;

import org.example.gc03.Client.ClientModelHelpers.ClientPlayer;
import org.example.gc03.Client.ClientModels.ClientModelTUI;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITextDecorator;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITitleDecorator;
import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.example.gc03.Client.Views.TUI.Components.TUIRect;
import org.example.gc03.Client.Views.TUI.Components.TUIScene;
import org.example.gc03.Client.Views.TUI.Events.LobbyUpdateEvent;
import org.example.gc03.Client.VirtualControllers.VirtualController;
import org.jline.terminal.Terminal;

import java.util.List;
import java.util.function.Consumer;

/**
 * The {@code LobbyScene} represents the game lobby in the Text User Interface (TUI).
 * This scene is displayed after a player successfully creates or joins a game,
 * and it shows a list of all players currently connected to the same game lobby.
 * <p>
 * It extends {@link TUIScene} and primarily uses a {@link TUITextDecorator}
 * to display dynamic information about the connected players. It subscribes to
 * {@link LobbyUpdateEvent}s to keep the player list up-to-date.
 * </p>
 */
public class LobbyScene extends TUIScene {
    private TUITextDecorator title;
    private ClientModelTUI clientModel;
    private Consumer<LobbyUpdateEvent> lobbyUpdateEventConsumer; // Event handler for lobby updates

    private TUITextDecorator connectedPlayers; // Decorator for displaying connected players

    private final Terminal terminal; // Reference to the JLine terminal

    /**
     * Constructs a new {@code LobbyScene}.
     * It initializes the scene's layout, sets up the title, and establishes
     * an event listener to dynamically update the list of connected players.
     *
     * @param clientModel The client-side model providing game state and event dispatching.
     * @param terminal The JLine {@link Terminal} instance for display information.
     * @param vc The {@link VirtualController} (though not directly used in this constructor, passed to super).
     * @param x The x-coordinate of the scene's top-left corner.
     * @param y The y-coordinate of the scene's top-left corner.
     * @param width The width of the scene.
     * @param height The height of the scene.
     */
    public LobbyScene(ClientModelTUI clientModel, Terminal terminal, VirtualController vc, int x, int y, int width, int height) {
        super(x, y, width, height); // Call to TUIScene constructor
        this.clientModel = clientModel;
        this.terminal = terminal; // Initialize terminal reference

        // Define the event handler for lobby updates
        this.lobbyUpdateEventConsumer = event -> {
            updatePlayers(event.players); // Call method to update displayed players
        };
        // Subscribe to the LobbyUpdateEvent using the defined consumer
        this.clientModel.getEventDispatcher().subscribe(LobbyUpdateEvent.class, lobbyUpdateEventConsumer);

        // Define the large ASCII art title (identical to LoginScene)
        int titleHorizontalLength = "  ██████╗  █████╗ ██╗      █████╗ ██╗  ██╗██╗   ██╗     ████████╗██████╗ ██╗   ██╗ ██████╗██╗  ██╗███████╗██████╗ ".length();

        String titleString = "   ██████╗  █████╗ ██╗      █████╗ ██╗  ██╗██╗   ██╗    ████████╗██████╗ ██╗   ██╗ ██████╗██╗  ██╗███████╗██████╗ " +
                "  ██╔════╝ ██╔══██╗██║     ██╔══██╗╚██╗██╔╝╚██╗ ██╔╝    ╚══██╔══╝██╔══██╗██║   ██║██╔════╝██║ ██╔╝██╔════╝██╔══██╗" +
                "  ██║  ███╗███████║██║     ███████║ ╚███╔╝  ╚████╔╝        ██║   ██████╔╝██║   ██║██║     █████╔╝ █████╗  ██████╔╝" +
                "  ██║   ██║██╔══██║██║     ██╔══██║ ██╔██╗   ╚██╔╝         ██║   ██╔══██╗██║   ██║██║     ██╔═██╗ ██╔══╝  ██╔══██╗" +
                "  ╚██████╔╝██║  ██║███████╗██║  ██║██╔╝ ██╗   ██║          ██║   ██║  ██║╚██████╔╝╚██████╗██║  ██╗███████╗██║  ██║" +
                "   ╚═════╝ ╚═╝  ╚═╝╚══════╝╚═╝  ╚═╝╚═╝  ╚═╝   ╚═╝          ╚═╝   ╚═╝  ╚═╝ ╚═════╝  ╚═════╝╚═╝  ╚═╝╚══════╝╚═╝  ╚═╝";
        // Create a rectangle to contain the title
        TUIRect titleContainer = new TUIRect(terminal.getWidth() / 2 - titleHorizontalLength / 2, 4, titleHorizontalLength, 6, TUIBuffer.BG_BLACK, TUIBuffer.BG_BLACK, false);
        this.title = new TUITextDecorator(titleContainer, titleString, 0, 0, TUIBuffer.FG_CYAN, TUIBuffer.BG_BLACK);
        this.title.setIsFocusable(false); // Title is not interactive
        this.addElement(this.title); // Add title to the scene

        initConnectedPlayers(); // Initialize the connected players display area
    }

    /**
     * Initializes the {@link TUITextDecorator} responsible for displaying the list of connected players.
     * It creates a bordered rectangle and sets up the text decorator within it.
     */
    private void initConnectedPlayers() {
        // Create a rectangle container for the connected players list
        TUIElement element = new TUITitleDecorator(new TUIRect(terminal.getWidth() / 2 - terminal.getWidth() / 6 , terminal.getHeight() / 3, terminal.getWidth() / 3, 22, TUIBuffer.FG_YELLOW, TUIBuffer.BG_BLACK, false), "Connected Players", TUIBuffer.FG_GREEN);
        this.connectedPlayers = new TUITextDecorator(element, "", 3, 2);
        this.connectedPlayers.setIsFocusable(false); // The list display itself is not interactive
        addElement(this.connectedPlayers); // Add to the scene
    }

    /**
     * Updates the displayed list of connected players. It clears the previous list
     * and re-populates it with the names and colors of the provided players.
     *
     * @param players A list of {@link ClientPlayer} objects representing players in the lobby.
     */
    private void updatePlayers(List<ClientPlayer> players) {
        this.connectedPlayers.setText(""); // Clear existing text
        for (ClientPlayer player : players) {
            // Append player name and color, followed by a newline
            this.connectedPlayers.concatText(player.getName() + " [" + player.getColor() + "]");
            this.connectedPlayers.endl();
        }
    }

    /**
     * Disposes of resources held by the scene when it is no longer active.
     * Specifically, it unsubscribes the {@link LobbyUpdateEvent} handler
     * to prevent memory leaks and unnecessary updates.
     */
    @Override
    public void dispose() {
        // Unsubscribe the event handler to clean up resources associated with this scene
        this.clientModel.getEventDispatcher().unsubscribe(LobbyUpdateEvent.class, lobbyUpdateEventConsumer);
        // Additional cleanup for elements if necessary (e.g., if elements have their own timers or threads)
    }

}