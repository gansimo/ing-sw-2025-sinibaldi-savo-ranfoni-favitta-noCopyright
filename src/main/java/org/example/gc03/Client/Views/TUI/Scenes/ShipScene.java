package org.example.gc03.Client.Views.TUI.Scenes;

import org.example.gc03.Client.ClientModelHelpers.ClientPlayer;
import org.example.gc03.Client.ClientModelHelpers.ClientTile;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUIFormDecorator;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITitleDecorator;
import org.example.gc03.Client.Views.TUI.Components.TUIElement;
import org.example.gc03.Client.Views.TUI.Events.*;
import org.example.gc03.Client.ClientModels.ClientModelTUI;
import org.example.gc03.Client.Views.TUI.Components.Decorators.TUITextDecorator;
import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.Components.TUIRect;
import org.example.gc03.Client.Views.TUI.Components.TUIScene;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.Client.VirtualControllers.VirtualController;
import org.example.gc03.Controller.GameCommands.*;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Color;
import org.example.gc03.utils.Position;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer; // Added for proper unsubscription later

/**
 * The {@code ShipScene} represents an individual player's ship board in the Text User Interface (TUI).
 * It manages the visual display of ship tiles (cabins, engines, cargo holds, etc.), handles
 * player interactions with these tiles (adding/removing crew, boxes, activating components),
 * and provides navigation within the ship grid.
 * <p>
 * This class extends {@link TUIScene}, acting as a sub-scene for the ship-building phase,
 * and contains a grid of {@link TUITextDecorator} instances, each representing a tile position.
 * </p>
 */
public class ShipScene extends TUIScene {
    private TUIScene parentScene;
    private TUITextDecorator[][] tiles;
    private ClientModelTUI clientModel;
    private VirtualController virtualController;
    private int dimX, dimY;
    private Position lastFocus;
    private String playerName;
    private TUITextDecorator[] benchTiles;
    private boolean benchFocused;
    private int benchIndex = 0;
    private boolean shipDone;
    private Position doubleCannonPos;
    private Position doubleEnginePos;
    private Position shieldPos;
    private Consumer<DestroyedTilesEvent> destroyedTilesEventHandler;
    private TUITextDecorator destroyedTilesCounter;
    private int totalDestroyedTiles;

    private int boxIndex = -1;
    private TUIFormDecorator removeBoxDialog;
    private TUIFormDecorator switchBoxDialog;
    private Position sourceSwitchBoxPos;

    private Consumer<CreditsEvent> creditEventHandler;
    private TUITextDecorator creditsCounter;
    private int totalCredits;

    private Consumer<CrewEvent> crewEventHandler;
    private Consumer<UpdateBatteriesEvent> updateBatteriesEventHandler;
    private Consumer<BoxEvent> boxEventHandler;
    private Consumer<RotateTileEvent> rotateTileEventHandler;
    private Consumer<AddedTileEvent> addedTileEventHandler;
    private Consumer<SubShipEvent> subShipEventHandler;

    /**
     * Constructs a new {@code ShipScene}.
     * Initializes the ship grid based on game level, sets up coordinate headers,
     * creates interactive tile elements, and subscribes to various ship-related events
     * from the client model. It also sets up dialogs for cargo box management.
     *
     * @param playerName The name of the player this ship belongs to.
     * @param x The x-coordinate of the scene's top-left corner.
     * @param y The y-coordinate of the scene's top-left corner.
     * @param width The width of the ship display area.
     * @param height The height of the ship display area.
     * @param dimX The width of a single tile.
     * @param dimY The height of a single tile.
     * @param clientModel The client-side model.
     * @param virtualController The virtual controller.
     */
    public ShipScene(String playerName, int x, int y, int width, int height, int dimX, int dimY, ClientModelTUI clientModel, VirtualController virtualController) {
        super(x, y, width, height);
        this.playerName = playerName;
        this.clientModel = clientModel;
        this.virtualController = virtualController;
        this.dimX = dimX;
        this.dimY = dimY;
        this.shipDone = false;

        if (clientModel.getLevel() == 0) {
            lastFocus = new Position(0, 2);
            initTutorial();
        } else if (clientModel.getLevel() == 1) {
            lastFocus = new Position(0, 2);
            initSecondLevel();
        }

        this.totalDestroyedTiles = 0;
        initDestroyedTilesCounter();
        this.totalCredits = 0;
        initCreditsCounter();

        TUIElement infoBox = getInfoBox();
        infoBox.setDimensions(infoBox.getWidth() * 2, infoBox.getHeight() * 2);
        TUIElement errorBox = getErrorBox();
        errorBox.setDimensions(errorBox.getWidth() * 2, errorBox.getHeight() * 2);

        TUIElement removeBoxElement = new TUITitleDecorator(new TUIRect(x + width / 2 - 35, y - height / 2 - 6, 70, 18, TUIBuffer.FG_GREEN, TUIBuffer.BG_BLACK, true), "REMOVE BOX", TUIBuffer.FG_GREEN);
        removeBoxElement = new TUITextDecorator(removeBoxElement, "Write the index of the box you want to remove", 2, 8, TUIBuffer.FG_BLACK, TUIBuffer.BG_GREEN);
        List<TUIFormDecorator.FormField> removeFields = new ArrayList<>();
        removeFields.add(new TUIFormDecorator.FormField("boxIndex", "Box index", 2, 4, "Box index".length() + 1, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_GREEN));
        this.removeBoxDialog = new TUIFormDecorator(removeBoxElement, removeFields);

        // Set callbacks for remove box dialog
        this.removeBoxDialog.setOnLeaveFocus(() -> {
            this.removeBoxDialog.setIsFocused(false);
            this.removeElement(removeBoxDialog);
        });

        // Initialize 'Switch Boxes' dialog
        TUIElement switchBoxElement = new TUITitleDecorator(new TUIRect(x + width / 2 - 35, y - height / 2 - 6, 70, 18, TUIBuffer.FG_GREEN, TUIBuffer.BG_BLACK, true), "SWITCH BOXES", TUIBuffer.FG_GREEN);
        switchBoxElement = new TUITextDecorator(switchBoxElement, "Write the indexes of the boxes you want to switch", 2, 8, TUIBuffer.FG_BLACK, TUIBuffer.BG_GREEN);
        List<TUIFormDecorator.FormField> switchFields = new ArrayList<>();
        switchFields.add(new TUIFormDecorator.FormField("sourceBoxIndex", "Source box index", 2, 4, "Source box index".length() + 1, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_GREEN));
        switchFields.add(new TUIFormDecorator.FormField("destBoxIndex", "Dest box index", 2, 6, "Dest box index".length() + 1, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_GREEN));
        this.switchBoxDialog = new TUIFormDecorator(switchBoxElement, switchFields);

        // Set callbacks for switch box dialog
        this.switchBoxDialog.setOnLeaveFocus(() -> {
            this.switchBoxDialog.setIsFocused(false);
            this.removeElement(switchBoxDialog);
        });


        crewEventHandler = event -> {
            TUITextDecorator cabin;
            if (clientModel.getLevel() == 0) {
                cabin = tiles[event.position.getX()][event.position.getY() - 1];
            } else {
                cabin = tiles[event.position.getX()][event.position.getY()];
            }
            if (event.cabin != null) {
                cabin.setText(event.cabin.getTuiRepresentation(dimX, dimY));
            }
        };
        clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().subscribe(CrewEvent.class, crewEventHandler);


        destroyedTilesEventHandler = event -> {
            totalDestroyedTiles = event.numOfDestroyedTiles;
            updateDestroyedTilesCounter();
        };
        clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().subscribe(DestroyedTilesEvent.class, destroyedTilesEventHandler);

        updateBatteriesEventHandler = event -> {
            TUITextDecorator batteryComponent;
            if (clientModel.getLevel() == 0) {
                batteryComponent = tiles[event.position.getX()][event.position.getY() - 1];
            } else {
                batteryComponent = tiles[event.position.getX()][event.position.getY()];
            }
            if (batteryComponent != null) {
                batteryComponent.setText(event.batteryComponent.getTuiRepresentation(dimX, dimY));
            }

            // Reset component activation positions if a battery was updated
            if (doubleCannonPos != null || doubleEnginePos != null || shieldPos != null) {
                doubleCannonPos = null;
                doubleEnginePos = null;
                shieldPos = null;
                parentScene.showMessage("INFO", "Component successfully activated!");
            }
        };
        clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().subscribe(UpdateBatteriesEvent.class, updateBatteriesEventHandler);


        // Handle BoxEvent: updates cargo hold tiles with boxes
        boxEventHandler = event -> {
            TUITextDecorator cargoHold;
            if (clientModel.getLevel() == 0) {
                cargoHold = tiles[event.position.getX()][event.position.getY() - 1];
            } else {
                cargoHold = tiles[event.position.getX()][event.position.getY()];
            }
            if (cargoHold != null && event.cargoHold.getJunctions() != null) {
                cargoHold.setText(event.cargoHold.getTuiRepresentation(dimX, dimY));
            }
        };
        clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().subscribe(BoxEvent.class, boxEventHandler);

        // Handle RotateTileEvent (for placed tiles): updates visual representation of a rotated tile
        rotateTileEventHandler = event -> {
            if (event.isPlaced) {
                if (clientModel.getLevel() == 0) {
                    tiles[event.row][event.col - 1].setText(event.tile.getTuiRepresentation(dimX, dimY));
                } else {
                    tiles[event.row][event.col].setText(event.tile.getTuiRepresentation(dimX, dimY));
                }
            }
        };
        clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().subscribe(RotateTileEvent.class, rotateTileEventHandler);


        creditEventHandler = event -> {
            totalCredits += event.credits;
            updateCreditsCounter();
        };
        clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().subscribe(CreditsEvent.class, creditEventHandler);

        addedTileEventHandler = event -> {
            TUITextDecorator shipTile;
            int eventCol = event.col;
            if (clientModel.getLevel() == 0) {
                eventCol--;
                shipTile = tiles[event.row][eventCol];
            } else {
                shipTile = tiles[event.row][eventCol];
            }

            if (event.addedTile != null) {
                shipTile.setText(event.addedTile.getTuiRepresentation(dimX, dimY));
                shipTile.setBackground(event.addedTile.getSideColor()); // Set tile background color

                final int finalEventCol = eventCol;

                // Callbacks specific to Cabin tiles
                if (event.addedTile.getType().equals("Cabin") && playerName.equals(clientModel.getName())) {
                    shipTile.setInputCallback("1", () -> {
                        ViewTUI.printInfo("COMMAND ALIEN SENT (PURPLE)");
                        virtualController.executeCommand(new GameCommandSetAlien(clientModel.getName(), new Position(event.row, finalEventCol), AlienType.PURPLE));
                    });
                    shipTile.setInputCallback("2", () -> {
                        ViewTUI.printInfo("COMMAND ALIEN SENT (YELLOW)");
                        virtualController.executeCommand(new GameCommandSetAlien(clientModel.getName(), new Position(event.row, finalEventCol), AlienType.YELLOW));
                    });
                    shipTile.setInputCallback("4", () -> {
                        ViewTUI.printInfo("CREW REMOVED");
                        virtualController.executeCommand(new GameCommandRemoveCrew(clientModel.getName(), new Position(event.row, finalEventCol), 1));
                    });
                    shipTile.setInputCallback("3", () -> {
                        virtualController.executeCommand(new GameCommandSetHuman(clientModel.getName(), new Position(event.row, finalEventCol)));
                    });
                }
                // Callbacks specific to CargoHold tiles
                if ((event.addedTile.getType().equals("RestrictedCargoHold") || event.addedTile.getType().equals("CargoHold")) && playerName.equals(clientModel.getName())) {
                    shipTile.setInputCallback("1", () -> {
                        ViewTUI.printInfo("AddBox");
                        virtualController.executeCommand(new GameCommandAddBox(clientModel.getName(), new Position(event.row, finalEventCol), boxIndex));
                    });
                    shipTile.setInputCallback("2", () -> {
                        if("DECISION".equals(clientModel.getState())) {
                            ViewTUI.printInfo("RemoveBox");
                            openRemoveBoxDialog(event.row, finalEventCol);
                        }
                    });
                    shipTile.setInputCallback("3", () -> {
                        if("DECISION".equals(clientModel.getState())) {
                            this.sourceSwitchBoxPos = new Position(event.row, finalEventCol);
                            parentScene.showMessage("INFO", "Select another cargo hold for the destination");
                        }
                    });
                    shipTile.setInputCallback("SELECT", () -> {
                        if("DECISION".equals(clientModel.getState())) {
                            clearMessages(); // Clear existing info/error messages
                            openSwitchBoxDialog(event.row, finalEventCol);
                        }
                    });
                }

                // Callbacks specific to BatteryComponent tiles
                if (event.addedTile.getType().equals("BatteryComponent") && playerName.equals(clientModel.getName())) {
                    shipTile.setInputCallback("2", () -> {
                        if (doubleCannonPos != null) {
                            virtualController.executeCommand(new GameCommandActivateDoubleCannon(clientModel.getName(), doubleCannonPos, new Position(event.row, finalEventCol)));
                        } else if (doubleEnginePos != null) {
                            virtualController.executeCommand(new GameCommandActivateDoubleEngine(clientModel.getName(), doubleEnginePos, new Position(event.row, finalEventCol)));
                        } else if (shieldPos != null) {
                            virtualController.executeCommand(new GameCommandActivateShield(clientModel.getName(), shieldPos, new Position(event.row, finalEventCol)));
                        } else {
                            ViewTUI.printInfo("remove Battery");
                            virtualController.executeCommand(new GameCommandRemoveBatteries(clientModel.getName(), new Position(event.row, finalEventCol), 1));
                        }
                    });
                }

                // Callbacks specific to DoubleCannon tiles
                if (event.addedTile.getType().equals("DoubleCannon") && playerName.equals(clientModel.getName())) {
                    shipTile.setInputCallback("SELECT", () -> {
                        if("WARZONE_DECISION".equals(clientModel.getState()) || "CANNON_DECISION".equals(clientModel.getState())) {
                            this.doubleCannonPos = new Position(event.row, finalEventCol);
                            parentScene.showMessage("INFO", "To activate this double cannon remove a battery, select a battery compoent and press 2");
                        }
                    });
                }
                // Callbacks specific to DoubleEngine tiles
                if (event.addedTile.getType().equals("DoubleEngine") && playerName.equals(clientModel.getName())) {
                    shipTile.setInputCallback("SELECT", () -> {
                        if("WARZONE_DECISION".equals(clientModel.getState()) || "ENGINE_DECISION".equals(clientModel.getState())) {
                            this.doubleEnginePos = new Position(event.row, finalEventCol);
                            parentScene.showMessage("INFO", "To activate this double engine remove a battery, select a battery compoent and press 2");
                        }
                    });
                }
                // Callbacks specific to ShieldGenerator tiles
                if (event.addedTile.getType().equals("ShieldGenerator") && playerName.equals(clientModel.getName())) {
                    shipTile.setInputCallback("SELECT", () -> {
                        if("WARZONE_DECISION".equals(clientModel.getState()) || "SHIELD_DECISION".equals(clientModel.getState())) {
                            this.shieldPos = new Position(event.row, finalEventCol);
                            parentScene.showMessage("INFO", "To activate this shield remove a battery, select a battery compoent and press 2");
                        }
                    });
                }
            } else {
                shipTile.setText("");
                shipTile.setBackground(TUIBuffer.BG_BLACK);
                shipTile.setForeground(TUIBuffer.FG_WHITE);
                shipTile.clearInputCallbacks();
            }
        };
        clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().subscribe(AddedTileEvent.class, addedTileEventHandler);


        // Display player name below the ship grid
        TUIElement name = new TUITextDecorator(new TUIRect(x + width / 2 - (dimX - 3) / 2, y + height - 5, dimX - 3, 3, TUIBuffer.BG_BLACK, TUIBuffer.FG_BLUE, false), playerName, 2, 1);
        name.setIsFocusable(false);
        addElement(name);


        clientModel.getPlayerByName(playerName).getShip().setTile(2, 3, clientModel.getCenter(playerName));
        //tiles[2][3].setColors(clientModel.getShortColor(), TUIBuffer.BG_BLACK);

        clientModel.getEventDispatcher().subscribe(ChangePhaseEvent.class, event -> {
            if (event.phase.equals("CARD") || event.phase.equals("CREW")) {
                for (int i = 0; i < tiles.length; i++) {
                    for (int j = 0; j < tiles[0].length; j++) {
                        if (tiles[i][j] != null) {
                            int col = j;
                            if(clientModel.getLevel() == 0) {
                                col++;
                            }
                            ClientTile t = clientModel.getPlayerByName(playerName).getShip().getTile(i, col);
                            if(t != null && t.getType() != null) {
                                tiles[i][j].setBackground(t.getSideColor());
                            }
                            else {
                                tiles[i][j].setBackground(TUIBuffer.BG_BLACK);
                                tiles[i][j].setForeground(TUIBuffer.FG_WHITE);
                            }
                        }
                    }
                }
            }
        });
    }

    /**
     * Sets the parent scene of this scene
     * @param parentScene
     */
    public void setParentScene(TUIScene parentScene) {
        this.parentScene = parentScene;
    }

    /**
     * Opens a dialog for removing a box from a cargo hold.
     * The dialog prompts the user to enter the index of the box to remove.
     * On submission, it sends a {@link GameCommandRemoveBox} command.
     *
     * @param row The row of the cargo hold tile.
     * @param col The column of the cargo hold tile.
     */
    public void openRemoveBoxDialog(int row, int col) {
        removeBoxDialog.setOnSubmitCallback(data -> {
            try {
                int boxIndex = Integer.parseInt(data.get("boxIndex"));
                virtualController.executeCommand(new GameCommandRemoveBox(clientModel.getName(), new Position(row, col), boxIndex));
                removeBoxDialog.leaveFocus(); // Unfocus the dialog
                removeElement(removeBoxDialog); // Remove dialog from scene
                removeBoxDialog.reset(); // Clear dialog form fields
            } catch (NumberFormatException e) {
                parentScene.showError("Error", "Invalid box index. Please enter a number.");
            }
        });
        addElement(removeBoxDialog); // Add dialog to scene
        removeBoxDialog.setIsFocused(true);
        focus(removeBoxDialog); // Set focus to the dialog
    }

    /**
     * Opens a dialog for switching boxes between two cargo holds.
     * The dialog prompts the user for source and destination box indexes.
     * On submission, it sends a {@link GameCommandSwitchBoxes} command.
     *
     * @param row The row of the destination cargo hold tile.
     * @param col The column of the destination cargo hold tile.
     */
    public void openSwitchBoxDialog(int row, int col) {
        switchBoxDialog.setOnSubmitCallback(data -> {
            try {
                int sourceBoxIndex = Integer.parseInt(data.get("sourceBoxIndex"));
                int destBoxIndex = Integer.parseInt(data.get("destBoxIndex"));
                virtualController.executeCommand(new GameCommandSwitchBoxes(clientModel.getName(), sourceSwitchBoxPos, sourceBoxIndex, new Position(row, col), destBoxIndex));
                switchBoxDialog.leaveFocus(); // Unfocus the dialog
                removeElement(switchBoxDialog); // Remove dialog from scene
                switchBoxDialog.reset(); // Clear dialog form fields
            } catch (NumberFormatException e) {
                parentScene.showError("Error", "Invalid box index. Please enter a number.");
            }
        });
        addElement(switchBoxDialog);// Add dialog to scene
        switchBoxDialog.setIsFocused(true);
        focus(switchBoxDialog); // Set focus to the dialog
    }

    /**
     * Initializes the 5x5 ship grid for game level 0 (tutorial level).
     * It adds row and column headers and creates {@link TUITextDecorator} instances
     * for each valid tile position, setting up their selection callbacks.
     */
    private void initTutorial() {
        // Column headers (numbers 5-9)
        for (int j = 0; j < 5; j++) {
            TUITextDecorator columnHeader = new TUITextDecorator(
                    new TUIRect(j * dimX + getX() + (dimX / 2) - 1, getY() - dimY, 4, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_BLACK, false),
                    String.valueOf(j + 5), 0, 0
            );
            addElement(columnHeader);
        }

        // Row headers (numbers 5-9)
        for (int i = 0; i < 5; i++) {
            TUITextDecorator rowHeader = new TUITextDecorator(
                    new TUIRect(getX() - dimX / 2, i * dimY + getY() + dimY / 2 - 1, 4, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_BLACK, false),
                    String.valueOf(i + 5), 0, 0
            );
            addElement(rowHeader);
        }

        this.tiles = new TUITextDecorator[5][5];
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                // Exclude specific positions for level 0 invalid cells
                if (!((i == 0 && (j == 0 || j == 1 || j == 3 || j == 4)) || (i == 1 && (j == 0 || j == 4)) || (i == 4 && j == 2))) {
                    tiles[i][j] = new TUITextDecorator(new TUIRect(j * dimX + getX(), i * dimY + getY(), dimX, dimY, TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK, false), "", 1, 1);
                    int finalI = i;
                    int finalJ = j;
                    // Set a callback for selecting a tile position to add a new tile
                    tiles[i][j].setOnSelect(() -> {
                        virtualController.executeCommand(new GameCommandAddTile(clientModel.getName(), new Position(finalI, finalJ)));
                    });
                    addElement(tiles[i][j]);
                }
            }
        }
    }

    /**
     * Initializes the 5x7 ship grid and bench for game level 1.
     * It adds row and column headers, creates interactive tile elements for the main ship,
     * and sets up the two bench slots with their respective selection callbacks.
     */
    private void initSecondLevel() {
        // Column headers (numbers 4-10)
        for (int j = 0; j < 7; j++) {
            TUITextDecorator columnHeader = new TUITextDecorator(
                    new TUIRect(j * dimX + getX() + (dimX / 2) - 1, getY() - dimY, 4, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_BLACK, false),
                    String.valueOf(j + 4), 0, 0
            );
            addElement(columnHeader);
        }

        // Row headers (numbers 5-9)
        for (int i = 0; i < 5; i++) {
            TUITextDecorator rowHeader = new TUITextDecorator(
                    new TUIRect(getX() - dimX / 2, i * dimY + getY() + dimY / 2 - 1, 4, 2, TUIBuffer.FG_BLACK, TUIBuffer.BG_BLACK, false),
                    String.valueOf(i + 5), 0, 0
            );
            addElement(rowHeader);
        }

        this.tiles = new TUITextDecorator[5][7];
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 7; j++) {
                // Exclude specific positions for level 1 invalid cells
                if (!((i == 0 && (j == 0 || j == 1 || j == 3 || j == 5 || j == 6)) || (i == 1 && (j == 0 || j == 6)) || (i == 4 && j == 3))) {
                    tiles[i][j] = new TUITextDecorator(new TUIRect(j * dimX + getX(), i * dimY + getY(), dimX, dimY, TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK, false), "", 1, 1);
                    int finalI = i;
                    int finalJ = j;

                    tiles[i][j].setOnSelect(() -> {
                        virtualController.executeCommand(new GameCommandAddTile(clientModel.getName(), new Position(finalI, finalJ)));
                    });
                    addElement(tiles[i][j]);
                }
            }
        }

        this.benchTiles = new TUITextDecorator[2];

        benchTiles[0] = new TUITextDecorator(new TUIRect(getWidth() + getX() - 2 * dimX + 5, getY() - 2, dimX, dimY, TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK, false), "", 1, 1);
        benchTiles[1] = new TUITextDecorator(new TUIRect(getWidth() + getX() - dimX + 5, getY() - 2, dimX, dimY, TUIBuffer.FG_WHITE, TUIBuffer.BG_BLACK, false), "", 1, 1);


        benchTiles[0].setOnSelect(() -> {
            virtualController.executeCommand(new GameCommandPickFromBench(clientModel.getName(), 0));
        });

        benchTiles[1].setOnSelect(() -> {
            virtualController.executeCommand(new GameCommandPickFromBench(clientModel.getName(), 1));
        });


        subShipEventHandler = event -> {
            int index = 0;
            for (Position radix : event.radices) {
                tiles[radix.getX()][radix.getY()].setBackground(TUIBuffer.BG_YELLOW);
                tiles[radix.getX()][radix.getY()].setForeground(TUIBuffer.FG_BLACK);
                int finalIndex = index;
                // On select, revert background and choose the sub-ship
                tiles[radix.getX()][radix.getY()].setOnSelect(() -> {
                    ViewTUI.runLater(() -> {
                        virtualController.executeCommand(new GameCommandChooseSubShip(clientModel.getName(), finalIndex));
                    });
                });
                index++;
            }
            if(!event.radices.isEmpty()){
                lastFocus = new Position(event.radices.getFirst().getX(), event.radices.getFirst().getY());
            }
            if(this.parentScene != null){
                this.leaveFocus();
                parentScene.leaveFocus();
            }

        };
        clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().subscribe(SubShipEvent.class, subShipEventHandler);


        // Handle BenchEvent: updates bench tile visuals
        clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().subscribe(BenchEvent.class, event -> {
            if (event.tile != null) {
                benchTiles[event.index].setText(event.tile.getTuiRepresentation(dimX, dimY));
            } else {
                // Logic for shifting bench tiles when one is removed
                if (event.index == 0 && !(benchTiles[1].getText().isEmpty())) {
                    benchTiles[0].setText(benchTiles[1].getText());
                    benchTiles[1].setText("");
                } else {
                    benchTiles[event.index].setText("");
                }
            }
        });
    }

    /**
     * Sets focus to this ShipScene. It focuses the tile at {@link #lastFocus} position.
     */
    @Override
    public void focus() {
        this.setIsFocused(true); // Mark ShipScene as focused
        tiles[lastFocus.getX()][lastFocus.getY()].focus(); // Delegate focus to the specific tile
    }

    /**
     * Removes focus from this ShipScene. It removes focus from the tile at {@link #lastFocus} position.
     */
    @Override
    public void leaveFocus() {
        this.setIsFocused(false); // Mark ShipScene as unfocused
        tiles[lastFocus.getX()][lastFocus.getY()].leaveFocus();
    }

    public void closeDialogs(){
        removeElement(removeBoxDialog);
        removeBoxDialog.leaveFocus();
        removeElement(switchBoxDialog);
        switchBoxDialog.leaveFocus();
    }


    public TUIFormDecorator getFocusedDialog(){
        if(switchBoxDialog.getIsFocused()){
            return switchBoxDialog;
        }
        if(removeBoxDialog.getIsFocused()){
            return removeBoxDialog;
        }
        return null;
    }

    /**
     * Returns the name of the player this ship belongs to.
     *
     * @return The player's name.
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Handles input specific to the ShipScene, including navigation within the ship grid
     * and interaction with individual tiles or bench slots. It prioritizes input to
     * open dialogs if they are currently focused.
     *
     * @param input The logical input string (e.g., "w", "a", "s", "d" for navigation, "r" for remove).
     */
    @Override
    public void handleInput(String input) {
        // Prioritize input handling for active dialogs
        if (switchBoxDialog != null && switchBoxDialog.getIsFocused()) {
            switchBoxDialog.handleInput(input);
            return;
        }

        if (removeBoxDialog != null && removeBoxDialog.getIsFocused()) {
            removeBoxDialog.handleInput(input);
            return;
        }

        // Delegate input to the currently focused tile if not benchFocused
        if (tiles[lastFocus.getX()][lastFocus.getY()] != null && !benchFocused) {
            tiles[lastFocus.getX()][lastFocus.getY()].handleInput(input);
        }

        // Handle navigation within the ship grid
        if (input.equals("w")) { // Move focus UP
            if (tiles[lastFocus.getX()][lastFocus.getY()] != null) {
                tiles[lastFocus.getX()][lastFocus.getY()].leaveFocus();
            }
            do {
                // Wrap around rows (5 rows total)
                lastFocus = new Position((5 + lastFocus.getX() - 1) % 5, lastFocus.getY());
            } while (tiles[lastFocus.getX()][lastFocus.getY()] == null);
            ViewTUI.printInfo("w pressed from ship scene focus: " + lastFocus.getX() + " " + lastFocus.getY());
            if (tiles[lastFocus.getX()][lastFocus.getY()] != null) {
                tiles[lastFocus.getX()][lastFocus.getY()].focus();
            }
        }
        if (input.equals("d")) { // Move focus RIGHT
            if (tiles[lastFocus.getX()][lastFocus.getY()] != null) {
                tiles[lastFocus.getX()][lastFocus.getY()].leaveFocus();
            }
            do {
                if (clientModel.getLevel() == 0) {
                    lastFocus = new Position(lastFocus.getX(), (lastFocus.getY() + 1) % 5); // 5 columns for level 0
                } else {
                    lastFocus = new Position(lastFocus.getX(), (lastFocus.getY() + 1) % 7); // 7 columns for level 1
                }
            } while (tiles[lastFocus.getX()][lastFocus.getY()] == null);
            ViewTUI.printInfo("d pressed from ship scene focus: " + lastFocus.getX() + " " + lastFocus.getY());
            if (tiles[lastFocus.getX()][lastFocus.getY()] != null) {
                tiles[lastFocus.getX()][lastFocus.getY()].focus();
            }
        }
        if (input.equals("s")) { // Move focus DOWN
            if (tiles[lastFocus.getX()][lastFocus.getY()] != null) {
                tiles[lastFocus.getX()][lastFocus.getY()].leaveFocus();
            }
            do {
                // Wrap around rows (5 rows total)
                lastFocus = new Position((lastFocus.getX() + 1) % 5, lastFocus.getY());
            } while (tiles[lastFocus.getX()][lastFocus.getY()] == null);
            ViewTUI.printInfo("s pressed from ship scene focus: " + lastFocus.getX() + " " + lastFocus.getY());
            if (tiles[lastFocus.getX()][lastFocus.getY()] != null) {
                tiles[lastFocus.getX()][lastFocus.getY()].focus();
            }
        }
        if (input.equals("a")) { // Move focus LEFT
            if (tiles[lastFocus.getX()][lastFocus.getY()] != null) {
                tiles[lastFocus.getX()][lastFocus.getY()].leaveFocus();
            }
            do {
                if (clientModel.getLevel() == 0) {
                    lastFocus = new Position(lastFocus.getX(), (5 + lastFocus.getY() - 1) % 5); // 5 columns for level 0
                } else {
                    lastFocus = new Position(lastFocus.getX(), (7 + lastFocus.getY() - 1) % 7); // 7 columns for level 1
                }
            } while (tiles[lastFocus.getX()][lastFocus.getY()] == null);
            ViewTUI.printInfo("a pressed from ship scene focus: " + lastFocus.getX() + " " + lastFocus.getY());
            if (tiles[lastFocus.getX()][lastFocus.getY()] != null) {
                tiles[lastFocus.getX()][lastFocus.getY()].focus();
            }
        }
        if (input.equals("r")) { // Remove tile
            virtualController.executeCommand(new GameCommandRemoveTile(clientModel.getName(), lastFocus));
        }
    }

    /**
     * Initializes the destroyed tiles counter display
     */
    private void initDestroyedTilesCounter() {
        int counterX = getX() + 5;
        int counterY = getY() - 2;
        int counterWidth = 30;
        int counterHeight = 1;

        destroyedTilesCounter = new TUITextDecorator(
                new TUIRect(counterX, counterY, counterWidth, counterHeight,
                        TUIBuffer.FG_BLACK, TUIBuffer.BG_BLACK, false),
                "Number of Destroyed Tiles: 0",
                0, 0,
                TUIBuffer.FG_RED, TUIBuffer.BG_BLACK
        );

        destroyedTilesCounter.setIsFocusable(false);
        addElement(destroyedTilesCounter);
    }

    /**
     * Updates the destroyed tiles counter display
     */
    private void updateDestroyedTilesCounter() {
        destroyedTilesCounter.setText("Number of Destroyed Tiles: " + totalDestroyedTiles);
    }

    /**
     * Initializes the credits counter display
     */
    private void initCreditsCounter() {
        int counterX = getX() + 5;
        int counterY = getY() - 4;
        int counterWidth = 20;
        int counterHeight = 1;

        creditsCounter = new TUITextDecorator(
                new TUIRect(counterX, counterY, counterWidth, counterHeight,
                        TUIBuffer.FG_BLACK, TUIBuffer.BG_BLACK, false),
                "Credits: 0",
                0, 0,
                TUIBuffer.FG_GREEN, TUIBuffer.BG_BLACK
        );

        creditsCounter.setIsFocusable(false);
        addElement(creditsCounter);
    }

    /**
     * Updates the credits counter display
     */
    private void updateCreditsCounter() {
        creditsCounter.setText("Credits: " + totalCredits);
    }

    /**
     * Returns the array of bench tile decorators. This is specifically for level 1 games.
     *
     * @return An array of {@link TUITextDecorator} representing the bench slots.
     */
    public TUITextDecorator[] getBench() {
        return benchTiles;
    }

    /**
     * Sets the flag indicating that the ship building is confirmed as complete.
     * This might alter the behavior of certain input actions, like 'r' (remove tile).
     */
    public void setShipDone() {
        this.shipDone = true;
    }

    /**
     * Returns the 2D array of tile decorators representing the ship's grid.
     *
     * @return A 2D array of {@link TUITextDecorator} objects.
     */
    public TUITextDecorator[][] getTiles() {
        return tiles;
    }

    /**
     * Sets the available box index. This index is used when adding a box to a cargo hold.
     *
     * @param avBoxIndex The index of the available box.
     */
    public void setBoxIndex(int avBoxIndex) {
        this.boxIndex = avBoxIndex;
    }


    /**
     * Disposes of resources held by the scene when it is no longer active.
     * This method unsubscribes all event listeners that were subscribed in the constructor
     * to prevent memory leaks.
     */
    @Override
    public void dispose() {
        if (clientModel.getPlayerByName(playerName) != null && clientModel.getPlayerByName(playerName).getShip() != null) {
            clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().unsubscribe(CrewEvent.class, crewEventHandler);
            clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().unsubscribe(UpdateBatteriesEvent.class, updateBatteriesEventHandler);
            clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().unsubscribe(BoxEvent.class, boxEventHandler);
            clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().unsubscribe(AddedTileEvent.class, addedTileEventHandler);
            clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().unsubscribe(DestroyedTilesEvent.class, destroyedTilesEventHandler);
            clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().unsubscribe(CreditsEvent.class, creditEventHandler);

            if (subShipEventHandler != null) { // Only unsubscribe if initialized (level 1 specific)
                clientModel.getPlayerByName(playerName).getShip().getEventDispatcher().unsubscribe(SubShipEvent.class, subShipEventHandler);
            }
            if (clientModel.getLevel() == 1 && benchTiles != null) {
                // Bench tiles might have their own onSelect handlers that need clearing
                for (TUITextDecorator benchTile : benchTiles) {
                    if (benchTile != null) {
                        benchTile.clearInputCallbacks();
                    }
                }
            }
        }

        // Clear input callbacks for all tiles on the ship grid
        if (tiles != null) {
            for (int i = 0; i < tiles.length; i++) {
                for (int j = 0; j < tiles[0].length; j++) {
                    if (tiles[i][j] != null) {
                        tiles[i][j].clearInputCallbacks();
                    }
                }
            }
        }

        removeElement(removeBoxDialog);
        removeElement(switchBoxDialog);

        super.dispose();
    }
}