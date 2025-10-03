package org.example.gc03.Client.Views.TUI.Scenes;

import org.example.gc03.Client.ClientModels.ClientModelTUI;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITextDecorator;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITitleDecorator;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.example.gc03.Client.Views.TUI.Components.TUIScene;
import org.example.gc03.Client.Views.TUI.Events.RevealedTileEvent;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.Client.Views.View;
import org.example.gc03.Client.VirtualControllers.VirtualController;
import org.example.gc03.Controller.GameCommands.GameCommandPickRevealedTile;
import org.example.gc03.utils.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The {@code RevealedScene} is a specialized {@link TUIScene} responsible for displaying
 * and managing a collection of "revealed tiles" during the game. It dynamically resizes
 * its display area as more tiles are revealed and allows interaction (picking) of these tiles.
 * When focused, it expands to show more tiles; when unfocused, it collapses.
 */
public class RevealedScene extends TUIScene {
    private List<TUIElement> hiddenElements;
    private TUITitleDecorator border;
    private Position lastPosition;
    private int originalHeight;
    private VirtualController virtualController;
    private ClientModelTUI clientModel;
    private int maxHeight;
    private int unFocusHeight;

    private Consumer<RevealedTileEvent> revealedTileEventHandler;

    /**
     * Constructs a new {@code RevealedScene}.
     * Initializes the scene's dimensions, sets up event listeners for revealed tiles,
     * and configures callbacks for when the scene gains or loses focus to handle
     * expansion and collapse.
     *
     * @param x The x-coordinate of the scene's top-left corner.
     * @param y The y-coordinate of the scene's top-left corner.
     * @param width The width of the scene.
     * @param height The initial (collapsed) height of the scene.
     * @param maxHeight The maximum height the scene can expand to.
     * @param virtualController The {@link VirtualController} for sending game commands.
     * @param clientModel The {@link ClientModelTUI} providing game state and event dispatching.
     */
    public RevealedScene(int x, int y, int width, int height, int maxHeight, VirtualController virtualController, ClientModelTUI clientModel) {
        super(x, y, width, height);
        this.originalHeight = height;
        this.lastPosition = new Position(x + 1, y + 1);
        this.virtualController = virtualController;
        this.clientModel = clientModel;
        this.maxHeight = maxHeight;
        this.unFocusHeight = height;
        this.hiddenElements = new ArrayList<>();

        revealedTileEventHandler = (event) -> {
            if (event.revealedTile == null) {
                try {
                    TUIElement elem = get(event.index + 1);
                    if (elem != null) {
                        removeRevealed(elem);
                        if (getSize() > 0) {
                            focus(get(0));
                        }
                        leaveFocus();
                    }
                }catch (IndexOutOfBoundsException e){}
            }
        };
        clientModel.getEventDispatcher().subscribe(RevealedTileEvent.class, revealedTileEventHandler);

        setOnFocus(()-> {
            ViewTUI.runLater(() ->{
                if (getHeight() >= originalHeight * 3) {
                    this.border.setDimensions(getWidth(), maxHeight);
                    for (TUIElement element : hiddenElements) {
                        addElement(element);
                    }
                }
            });
        });

        setOnLeaveFocus(() -> {
            ViewTUI.runLater(() ->{
                ViewTUI.printInfo("RUN SET ON LEAVE FOCUS");

                this.border.setDimensions(getWidth(), unFocusHeight);
                for(TUIElement element : hiddenElements) {
                    removeElement(element);
                }
            });
        });
    }

    /**
     * Adds a new revealed tile (represented by a {@link TUIElement}) to the scene.
     * It positions the tile sequentially and handles resizing the scene's boundary
     * if more space is needed. If the scene reaches its maximum display capacity,
     * new tiles are added to a hidden list, and the border title is updated.
     *
     * @param revealed The {@link TUIElement} representing the revealed tile to add.
     */
    public void addRevealed(TUIElement revealed) {
        ViewTUI.runLater(() -> {
            if(lastPosition.getX() >= getX() + getWidth() - 1) {

                this.lastPosition = new Position(getX() + 1, getY() + getHeight() -1);
                if(getHeight() < originalHeight*2) {
                    this.border.setDimensions(getWidth(), getHeight() + originalHeight - 2);
                    this.unFocusHeight = getHeight() + originalHeight - 2;
                }
                this.setDimensions(getWidth(), getHeight() + originalHeight - 2);


            }
            revealed.setPosition(this.lastPosition);
            int index;
            if(getHeight() < originalHeight*3) {
                addElement(revealed);
                index = getSize() - 2;
            }
            else{
                border.setTitle("REVEALED TILES (FULL) press 'o' to see others");
                hiddenElements.add(revealed);
                index = getSize() - 2 + hiddenElements.size();
            }
            revealed.setOnSelect(() -> {
                // TODO: Ensure the 'index' passed here correctly corresponds to the model's index for picking.
                virtualController.executeCommand(new GameCommandPickRevealedTile(clientModel.getName(), index));
            });
            lastPosition = new Position(lastPosition.getX() + revealed.getWidth(), lastPosition.getY());
        });
    }

    /**
     * Removes a specific revealed tile from the scene and reorganizes the remaining tiles.
     * This method rebuilds the list of elements to ensure no gaps are left after removal.
     *
     * @param revealed The {@link TUIElement} representing the revealed tile to remove.
     */
    public synchronized void removeRevealed(TUIElement revealed) {
        ViewTUI.runLater(() -> {
            ViewTUI.printInfo("REMOVE ELEMENT");
            List<TUIElement> notToRemove = new ArrayList<>();
            for(int i = 0; i < getSize(); i++) {
                TUIElement element = get(i);
                element.leaveFocus();
                if(!element.equals(revealed) && !element.equals(border)) {
                    notToRemove.add(element);
                }
            }
            for(TUIElement element : hiddenElements) {
                if(!notToRemove.contains(element)) {
                    if(!element.equals(revealed)) {
                        notToRemove.add(element);
                    }
                }
            }
            clear();
            lastPosition = new Position(getX() + 1, getY() + 1);
            for(TUIElement element : notToRemove) {
                addRevealed(element);
            }
        });

    }

    /**
     * Clears all revealed tiles from the scene, resets its dimensions to the original height,
     * and clears the list of hidden elements. The border is kept.
     */
    @Override
    public void clear(){
        ViewTUI.runLater(() -> {
            super.clear();
            addElement(border);
            this.hiddenElements.clear();
            this.setDimensions(getWidth(), originalHeight);
            border.setDimensions(getWidth(), originalHeight);
            this.unFocusHeight = originalHeight;
        });

    }

    /**
     * Sets the border decorator for this scene. The border is immediately added to the scene.
     *
     * @param border The {@link TUITitleDecorator} to use as the scene's border.
     */
    public void setBorder(TUITitleDecorator border) {
        ViewTUI.runLater(() -> {
            this.border = border;
            addElement(border);
            border.setIsFocusable(false);
        });

    }

    /**
     * Disposes of resources held by the scene.
     * This method unsubscribes the {@link RevealedTileEvent} listener
     * to prevent memory leaks when the scene is no longer active.
     */
    @Override
    public void dispose() {
        clientModel.getEventDispatcher().unsubscribe(RevealedTileEvent.class, revealedTileEventHandler);
        super.dispose();
    }
}