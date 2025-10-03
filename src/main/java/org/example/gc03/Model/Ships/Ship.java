package org.example.gc03.Model.Ships;


import javafx.geometry.Pos;
import org.example.gc03.Client.ClientCommands.*;
import org.example.gc03.Controller.GameCommands.GameCommand;
import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.Tiles.*;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Junction;
import org.example.gc03.utils.Position;
import org.example.gc03.Controller.VirtualView.PlayerProxy;
import org.example.gc03.utils.Isomorphism;
import org.example.gc03.utils.Pair;

import java.io.Serializable;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * Abstract class representing a spaceship in the game.
 *
 * <p>This class manages the layout and components of a ship using a grid of {@link Tile}s.
 * It handles tile placement, tracks destroyed and benched tiles. </p>
 *
 * <p>Provides utility methods for subclasses to implement board-specific behavior.
 * The ship also tracks game-specific elements such as unavailable positions, alien crew presence and
 *  maintains mappings between component types (e.g., engines, cannons, cabins) and their positions
 *  via {@link Isomorphism}s.</p>
 *
 * <p>Supports updates via a {@code Consumer<ClientCommand>} listener,
 * typically used to notify the client when the ship state changes
 * (e.g., a tile is destroyed).</p>
 *
 * <p>This class implements {@link Serializable} for persistence.</p>
 *
 * @see Tile
 * @see Position
 * @see Isomorphism
 * @see InvalidArgumentException
 * @see ClientCommand
 */
public abstract class Ship implements Serializable {

    /** Grid representation of the ship structure, containing tiles. */
    protected Tile[][] tiles;

    /** List of tiles that have been destroyed during gameplay. */
    private List<Tile> destroyedTiles;

    /** Tiles temporarily benched (during ship building). */
    private List<Tile> benchedTiles;

    /** Positions where tiles cannot be placed. */
    protected Set<Position> notAvailablePositions;

    /** List of boxes available to be gained by the ship during box-related events. */
    protected List<Box> availableBoxes;

    /** Number of crew members to be lost, used during crew members-related events. */
    protected int crewToLose;

    /** Number of boxes to be lost, used during cargo-related events. */
    protected int boxesToLose;

    /** Indicates whether the ship has a yellow alien on board. */
    boolean yellowAlien;

    /** Indicates whether the ship has a purple alien on board. */
    boolean purpleAlien;

    /**
     * Bidirectional mapping between each component and its position on the grid.
     * Allows retrieving the position of a component and vice versa.
     * See {@link Isomorphism}.
     */
    private Isomorphism<Engine, Position> engines;
    private Isomorphism<DoubleEngine, Position> doubleEngines;
    private Isomorphism<Cannon, Position> cannons;
    private Isomorphism<DoubleCannon, Position> doubleCannons;
    private Isomorphism<BatteryComponent, Position> batteryComponents;
    private Isomorphism<CargoHold, Position> cargoHolds;
    private Isomorphism<ShieldGenerator, Position> shieldGenerators;
    private Isomorphism<Cabin, Position> cabins;
    private Isomorphism<LifeSupportSystem, Position> lifeSupportSystems;
    private Isomorphism<RestrictedCargoHold, Position> restrictedCargoHolds;
    private Isomorphism<StructuralModule, Position> structuralModules;

    /**
     * Roots positions of disconnected ship sections, i.e., ship fragments that are no longer connected.
     * */
    private List<Position> subShipRadix;

    /** Optional listener for client updates based on {@link ClientCommand}. */
    private Consumer<ClientCommand> listener;

    /**
     * Constructs a new ship with a specified grid size.
     *
     * @param height number of rows in the ship grid
     * @param width number of columns in the ship grid
     */
    Ship(int height, int width){
        tiles = new Tile[height][width];
        this.destroyedTiles = new ArrayList<>();
        this.benchedTiles = new ArrayList<>(2);
        this.engines = new Isomorphism<>();
        this.doubleEngines = new Isomorphism<>();
        this.cannons = new Isomorphism<>();
        this.doubleCannons = new Isomorphism<>();
        this.batteryComponents = new Isomorphism<>();
        this.cargoHolds = new Isomorphism<>();
        this.shieldGenerators = new Isomorphism<>();
        this.cabins = new Isomorphism<>();
        this.lifeSupportSystems = new Isomorphism<>();
        this.restrictedCargoHolds = new Isomorphism<>();
        this.structuralModules = new Isomorphism<>();
        this.subShipRadix = new ArrayList<>();
        this.availableBoxes = new ArrayList<>();
        this.purpleAlien = false;
        this.yellowAlien = false;
        this.crewToLose = 0;
        this.boxesToLose = 0;
    }

    /**
     * Sets a listener that will be notified of ship state updates via {@code ClientCommand}.
     *
     * @param listener the consumer to receive updates
     */
    public void addListener(Consumer<ClientCommand> listener){
        this.listener = listener;
    }

    /**
     * Returns the list of tiles that have been destroyed.
     *
     * @return list of destroyed tiles
     */
    public List<Tile> getDestroyedTiles(){
        return destroyedTiles;
    }

    /**
     * Returns the list of benched tiles (temporarily removed).
     *
     * @return list of benched tiles
     */
    public List<Tile> getBenchedTiles(){
        return benchedTiles;
    }

    /**
     * Removes the tile at the specified index from the bench.
     *
     * @param i index of the tile to remove
     */
    public void removeFromBench(int i){
        benchedTiles.remove(i);
    }

    /**
     * Adds a tile to the list of destroyed tiles and notifies the listener if set.
     *
     * @param t the tile that has been destroyed
     */
    public void addToDestroyed(Tile t){
        destroyedTiles.add(t);
        if(listener != null){
            listener.accept(new ClientCommandUpdateDestroyed(destroyedTiles.size()));
        }
    }

    /**
     * Returns the list of positions that serve as roots of disconnected ship sections.
     *
     * @return list of root positions of sub-ships
     */
    public List<Position> getSubShipRadix(){
        return subShipRadix;
    }

    /**
     * Checks whether a given position is marked as unavailable.
     *
     * @param pos the position to check
     * @return true if the position is not available, false otherwise
     */
    protected boolean isNotAvailablePos(Position pos){
        for(Position p : notAvailablePositions){
            if(p.equals(pos)){
                return true;
            }
        }
        return false;
    }

    /**
     * Adds a generic tile to the ship at the specified position.
     *
     * @param tile     the tile to add
     * @param position the position where to place the tile
     * @throws InvalidArgumentException if the position is invalid or already occupied
     */
    public abstract void addTile(Tile tile, Position position) throws InvalidArgumentException;


    /**
     * Registers the given {@link Engine} and its position in the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but stores the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#addToShip(Position, Ship)},
     * after the tile has been placed on the grid.</p>
     *
     * @param engine   the component to register
     * @param position the position associated with the engine
     * @throws InvalidArgumentException if the position is invalid or already used
     */
    public void addEngine(Engine engine, Position position) throws InvalidArgumentException {
        engines.put(engine, position);
    }

    /**
     * Registers the given {@link Cannon} and its position in the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but stores the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#addToShip(Position, Ship)},
     * after the tile has been placed on the grid.</p>
     *
     * @param cannon   the component to register
     * @param position the position associated with the engine
     * @throws InvalidArgumentException if the position is invalid or already used
     */
    public void addCannon(Cannon cannon, Position position) throws InvalidArgumentException {
        cannons.put(cannon, position);
    }

    /**
     * Registers the given {@link Cabin} and its position in the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but stores the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#addToShip(Position, Ship)},
     * after the tile has been placed on the grid.</p>
     *
     * @param cabin   the component to register
     * @param position the position associated with the engine
     * @throws InvalidArgumentException if the position is invalid or already used
     */
    public void addCabin(Cabin cabin, Position position) throws InvalidArgumentException {
        cabins.put(cabin, position);
    }

    /**
     * Registers the given {@link ShieldGenerator} and its position in the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but stores the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#addToShip(Position, Ship)},
     * after the tile has been placed on the grid.</p>
     *
     * @param shield   the component to register
     * @param position the position associated with the engine
     * @throws InvalidArgumentException if the position is invalid or already used
     */
    public void addShieldGenerator(ShieldGenerator shield, Position position) throws InvalidArgumentException {
        shieldGenerators.put(shield, position);
    }

    /**
     * Registers the given {@link BatteryComponent} and its position in the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but stores the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#addToShip(Position, Ship)},
     * after the tile has been placed on the grid.</p>
     *
     * @param bc   the component to register
     * @param position the position associated with the engine
     * @throws InvalidArgumentException if the position is invalid or already used
     */
    public void addBatteryComponent(BatteryComponent bc, Position position) throws InvalidArgumentException {
        batteryComponents.put(bc, position);
    }

    /**
     * Registers the given {@link CargoHold} and its position in the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but stores the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#addToShip(Position, Ship)},
     * after the tile has been placed on the grid.</p>
     *
     * @param ch   the component to register
     * @param position the position associated with the engine
     * @throws InvalidArgumentException if the position is invalid or already used
     */
    public void addCargoHold(CargoHold ch, Position position) throws InvalidArgumentException {
        cargoHolds.put(ch, position);
    }

    /**
     * Registers the given {@link DoubleCannon} and its position in the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but stores the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#addToShip(Position, Ship)},
     * after the tile has been placed on the grid.</p>
     *
     * @param dc   the component to register
     * @param position the position associated with the engine
     * @throws InvalidArgumentException if the position is invalid or already used
     */
    public void addDoubleCannon(DoubleCannon dc, Position position) throws InvalidArgumentException {
        doubleCannons.put(dc, position);
    }

    /**
     * Registers the given {@link DoubleEngine} and its position in the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but stores the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#addToShip(Position, Ship)},
     * after the tile has been placed on the grid.</p>
     *
     * @param de   the component to register
     * @param position the position associated with the engine
     * @throws InvalidArgumentException if the position is invalid or already used
     */
    public void addDoubleEngine(DoubleEngine de, Position position) throws InvalidArgumentException {
        doubleEngines.put(de, position);
    }

    /**
     * Registers the given {@link LifeSupportSystem} and its position in the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but stores the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#addToShip(Position, Ship)},
     * after the tile has been placed on the grid.</p>
     *
     * @param lss   the component to register
     * @param position the position associated with the engine
     * @throws InvalidArgumentException if the position is invalid or already used
     */
    public void addLifeSupportSystem(LifeSupportSystem lss, Position position) throws InvalidArgumentException {
        lifeSupportSystems.put(lss, position);
    }

    /**
     * Registers the given {@link RestrictedCargoHold} and its position in the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but stores the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#addToShip(Position, Ship)},
     * after the tile has been placed on the grid.</p>
     *
     * @param rch   the component to register
     * @param position the position associated with the engine
     * @throws InvalidArgumentException if the position is invalid or already used
     */
    public void addRestrictedCargoHold(RestrictedCargoHold rch, Position position) throws InvalidArgumentException {
        restrictedCargoHolds.put(rch, position);
    }

    /**
     * Registers the given {@link StructuralModule} and its position in the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but stores the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#addToShip(Position, Ship)},
     * after the tile has been placed on the grid.</p>
     *
     * @param sm   the component to register
     * @param position the position associated with the engine
     * @throws InvalidArgumentException if the position is invalid or already used
     */
    public void addStructuralModule(StructuralModule sm, Position position) throws InvalidArgumentException {
        structuralModules.put(sm, position);
    }

    /**
     * Removes a tile from the grid, if present.
     *
     * @param tile the tile to remove
     * @throws ResourceNotFoundException if the tile is not currently placed on the ship
     */
    public void removeTile(Tile tile) throws ResourceNotFoundException {
        for(int i = 0; i < tiles.length; i++){
            for(int j = 0; j < tiles[i].length; j++){
                if(tiles[i][j] == tile){
                    tiles[i][j] = null;
                    return;
                }
            }
        }
        throw new ResourceNotFoundException("The tile is not in ship!");
    }

    /**
     * Removes the tile at the given position, if any, and adds it to the destroyed list.
     *
     * @param position the position of the tile to remove
     */
    public void removeTile(Position position) {
        Tile t = tiles[position.getX()][position.getY()];
        if (t != null) {
            try {
                t.removeFromShip(this);
            } catch (Exception e) {}
            this.addToDestroyed(t);
        }
    }

    /**
     * Returns the position of a given tile in the grid.
     *
     * @param tile the tile to locate
     * @return the tile's position
     * @throws ResourceNotFoundException if the tile is not found on the ship
     */
    public Position getPosition(Tile tile) throws ResourceNotFoundException {
        for(int i = 0; i < tiles.length; i++){
            for(int j = 0; j < tiles[i].length; j++){
                if(tiles[i][j] == tile){
                    return new Position(i, j);
                }
            }
        }
        throw new ResourceNotFoundException("The tile is not in ship!");
    }

    /**
     * Removes the given {@link Engine} and its position from the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but removes the association
     * between the engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#removeFromShip(Ship)},
     * after the tile has been removed from the grid.</p>
     *
     * @param engine the engine to remove
     */
    public void removeEngine(Engine engine){
        engines.defaultRemove(engine);
    }

    /**
     * Removes the given {@link Cannon} and its position from the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but removes the association
     * between the cannon and its position.</p>
     * <p>
     * This method is called from within {@link Tile#removeFromShip(Ship)},
     * after the tile has been removed from the grid.</p>
     *
     * @param cannon the cannon to remove
     */
    public void removeCannon(Cannon cannon){
        cannons.defaultRemove(cannon);
    }

    /**
     * Removes the given {@link Cabin} and its position from the isomorphism,
     * and, if a listener is registered, it will be notified of removal of hall humans and aliens
     * associated with the removed cabin.
     *
     * <p>
     * This method does not modify the ship grid directly, but removes the association
     * between the cabin and its position.</p>
     * <p>
     * This method is called from within {@link Tile#removeFromShip(Ship)},
     * after the tile has been removed from the grid.</p>
     *
     * @param cabin the cabin to remove
     */
    public void removeCabin(Cabin cabin){
        if(listener != null){
            listener.accept(new ClientCommandUpdateHumans(cabins.defaultGet(cabin), 0, ""));
            listener.accept(new ClientCommandUpdateAlien(cabins.defaultGet(cabin), null, ""));
        }
        cabins.defaultRemove(cabin);
    }

    /**
     * Removes the given {@link ShieldGenerator} and its position from the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but removes the association
     * between the shield generator and its position.</p>
     * <p>
     * This method is called from within {@link Tile#removeFromShip(Ship)},
     * after the tile has been removed from the grid.</p>
     *
     * @param shield the shield generator to remove
     */
    public void removeShieldGenerator(ShieldGenerator shield){
        shieldGenerators.defaultRemove(shield);
    }

    /**
     * Removes the given {@link BatteryComponent} and its position from the isomorphism,
     * and, if a listener is registered, it will be notified of removal of all batteries associated
     * with the battery component.
     *
     * <p>
     * This method does not modify the ship grid directly, but removes the association
     * between the battery component and its position.</p>
     * <p>
     * This method is called from within {@link Tile#removeFromShip(Ship)},
     * after the tile has been removed from the grid.</p>
     *
     * @param bp the battery component to remove
     */
    public void removeBatteryComponent(BatteryComponent bp){
        if(listener != null){
            listener.accept(new ClientCommandUpdateBatteries(batteryComponents.defaultGet(bp), 0, ""));
        }
        batteryComponents.defaultRemove(bp);
    }

    /**
     * Removes the given {@link CargoHold} and its position from the isomorphism,
     * and, if a listener is registered, it will be notified of removal of all boxes associated
     * with the restricted cargo hold.
     *
     * <p>
     * This method does not modify the ship grid directly, but removes the association
     * between the cargoHold and its position.
     * </p>
     * <p>
     * This method is called from within {@link Tile#removeFromShip(Ship)},
     * after the tile has been removed from the grid.
     * </p>
     *
     * @param ch the cargo hold to remove
     */
    public void removeCargoHold(CargoHold ch){
        if(listener != null){
            listener.accept(new ClientCommandUpdateBoxes(cargoHolds.defaultGet(ch), new BoxType[ch.getBoxes().length], ""));
        }
        cargoHolds.defaultRemove(ch);
    }

    /**
     * Removes the given {@link DoubleCannon} and its position from the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but removes the association
     * between the double cannon and its position.</p>
     * <p>
     * This method is called from within {@link Tile#removeFromShip(Ship)},
     * after the tile has been removed from the grid.</p>
     *
     * @param dc the double cannon to remove
     */
    public void removeDoubleCannon(DoubleCannon dc){
        doubleCannons.defaultRemove(dc);
    }

    /**
     * Removes the given {@link DoubleEngine} and its position from the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but removes the association
     * between the double engine and its position.</p>
     * <p>
     * This method is called from within {@link Tile#removeFromShip(Ship)},
     * after the tile has been removed from the grid.</p>
     *
     * @param de the double engine to remove
     */
    public void removeDoubleEngine(DoubleEngine de){
        doubleEngines.defaultRemove(de);
    }

    /**
     * Removes the given {@link LifeSupportSystem} and its position from the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but removes the association
     * between the life support system and its position.</p>
     * <p>
     * After removal, it checks the adjacent cabins: if any cabin hosts an alien
     * matching the type of the removed life support system, that crew member is removed
     * (lost). If a listener is registered, it will be notified of this alien removal.</p>
     * <p>
     * This method is called from within {@link Tile#removeFromShip(Ship)},
     * after the tile has been removed from the grid.</p>
     *
     * @param lss the life support system to remove
     */
    public void removeLifeSupportSystem(LifeSupportSystem lss){
        Position p = lifeSupportSystems.defaultGet(lss);
        lifeSupportSystems.defaultRemove(lss);
        List<Position> pos = List.of(new Position(p.getX() - 1, p.getY()), new Position(p.getX() + 1, p.getY()), new Position(p.getX(), p.getY() - 1), new Position(p.getX(), p.getY() + 1));
        for (Position po : pos) {
            Cabin c = cabins.inverseGet(po);
            if(c != null && c.getAlien() != null){
                if(lss.getType().equals(c.getAlien())){
                    c.loseCrew(this);
                    if(listener != null){
                        listener.accept(new ClientCommandUpdateAlien(po, null, ""));
                    }
                    return;
                }
            }
        }

    }

     /**
     * Removes the given {@link RestrictedCargoHold} and its position from the isomorphism,
     * and, if a listener is registered, it will be notified of removal of all boxes associated
     * with the restricted cargo hold
     *
     * <p>
     * This method does not modify the ship grid directly, but removes the association
     * between the restricted cargo hold and its position.
     * </p>
      * <p>
     * This method is called from within {@link Tile#removeFromShip(Ship)},
     * after the tile has been removed from the grid.
     * </p>
     *
     * @param rch the cargo hold to remove
     */
    public void removeRestrictedCargoHold(RestrictedCargoHold rch){
        if(listener != null){
            listener.accept(new ClientCommandUpdateBoxes(restrictedCargoHolds.defaultGet(rch), new BoxType[rch.getBoxes().length], ""));
        }
        restrictedCargoHolds.defaultRemove(rch);
    }

    /**
     * Removes the given {@link StructuralModule} and its position from the isomorphism.
     * <p>
     * This method does not modify the ship grid directly, but removes the association
     * between the structural module and its position.</p>
     * <p>
     * This method is called from within {@link Tile#removeFromShip(Ship)},
     * after the tile has been removed from the grid.</p>
     *
     * @param sm the structural module to remove
     */
    public void removeStructuralModule(StructuralModule sm){
        structuralModules.defaultRemove(sm);
    }

    /**
     * Getters for the {@link Engine} isomorphism mapping each component to its position on the ship grid and vice versa.
     * <p>
     * The method returns the {@link Isomorphism} managing the association between a specific component
     * and its position, allowing bidirectional lookup between components and their locations.</p>
     *
     * @return engines of the ship
     * @see Isomorphism
     */
    public Isomorphism<Engine, Position> getEngines() {
        return engines;
    }

    /**
     * Getters for the {@link DoubleEngine} isomorphism mapping each component to its position on the ship grid and vice versa.
     * <p>
     * The method returns the {@link Isomorphism} managing the association between a specific component
     * and its position, allowing bidirectional lookup between components and their locations. </p>
     *
     * @return doubleEngines of the ship
     * @see Isomorphism
     */
    public Isomorphism<DoubleEngine, Position> getDoubleEngines() {
        return doubleEngines;
    }

    /**
     * Getters for the {@link Cannon} isomorphism mapping each component to its position on the ship grid and vice versa.
     * <p>
     * The method returns the {@link Isomorphism} managing the association between a specific component
     * and its position, allowing bidirectional lookup between components and their locations.</p>
     * @return cannons of the ship
     * @see Isomorphism
     */
    public Isomorphism<Cannon, Position> getCannons() {
        return cannons;
    }

    /**
     * Getters for the {@link DoubleCannon} isomorphism mapping each component to its position on the ship grid and vice versa.
     * <p>
     * The method returns the {@link Isomorphism} managing the association between a specific component
     * and its position, allowing bidirectional lookup between components and their locations. </p>
     *
     * @return doubleCannons of the ship
     * @see Isomorphism
     */
    public Isomorphism<DoubleCannon, Position> getDoubleCannons() {
        return doubleCannons;
    }

    /**
     * Getters for the {@link Cabin} isomorphism mapping each component to its position on the ship grid and vice versa.
     * <p>
     * The method returns the {@link Isomorphism} managing the association between a specific component
     * and its position, allowing bidirectional lookup between components and their locations.
     *</p>
     *
     * @return cabins of the ship
     * @see Isomorphism
     */
    public Isomorphism<Cabin, Position> getCabins() {
        return cabins;
    }

    /**
     * Getters for the {@link ShieldGenerator} isomorphism mapping each component to its position on the ship grid and vice versa.
     * <p>
     * The method returns the {@link Isomorphism} managing the association between a specific component
     * and its position, allowing bidirectional lookup between components and their locations.
     * </p>
     *
     * @return shieldGenerators of the ship
     * @see Isomorphism
     */
    public Isomorphism<ShieldGenerator, Position> getShieldGenerators() {
        return shieldGenerators;
    }

    /**
     * Getters for the {@link BatteryComponent} isomorphism mapping each component to its position on the ship grid and vice versa.
     * <p>
     * The method returns the {@link Isomorphism} managing the association between a specific component
     * and its position, allowing bidirectional lookup between components and their locations. </p>
     *
     * @return batteryComponents of the ship
     *
     * @see Isomorphism
     */
    public Isomorphism<BatteryComponent, Position> getBatteryComponents() {
        return batteryComponents;
    }

    /**
     * Getters for the {@link CargoHold} isomorphism mapping each component to its position on the ship grid and vice versa.
     * <p>
     * The method returns the {@link Isomorphism} managing the association between a specific component
     * and its position, allowing bidirectional lookup between components and their locations.</p>
     *
     * @return cargoHolds of the ship
     * @see Isomorphism
     */
    public Isomorphism<CargoHold, Position> getCargoHolds() {
        return cargoHolds;
    }

    /**
     * Getters for the {@link LifeSupportSystem} isomorphism mapping each component to its position on the ship grid and vice versa.
     * <p>
     * The method returns the {@link Isomorphism} managing the association between a specific component
     * and its position, allowing bidirectional lookup between components and their locations.</p>
     *
     * @return lifeSupportSystems of the ship
     * @see Isomorphism
     */
    public Isomorphism<LifeSupportSystem, Position> getLifeSupportSystems() {return lifeSupportSystems;}

    /**
     * Getters for the {@link RestrictedCargoHold} isomorphism mapping each component to its position on the ship grid and vice versa.
     * <p>
     * The method returns the {@link Isomorphism} managing the association between a specific component
     * and its position, allowing bidirectional lookup between components and their locations.</p>
     *
     * @return restrictedCargoHolds of the ship
     * @see Isomorphism
     */
    public Isomorphism<RestrictedCargoHold, Position> getRestrictedCargoHolds() {return restrictedCargoHolds;}

    /**
     * Getters for the {@link StructuralModule} isomorphism mapping each component to its position on the ship grid and vice versa.
     * <p>
     * The method returns the {@link Isomorphism} managing the association between a specific component
     * and its position, allowing bidirectional lookup between components and their locations.</p>
     *
     * @return structuralModules of the ship
     * @see Isomorphism
     */
    public Isomorphism<StructuralModule, Position> getStructuralModules() {return structuralModules;}


    /**
     * method called from cabins to set the purple alien, so that we immediately know if the ship has a purple alien
     * @param bool boolean value for the alien
     * @throws InvalidArgumentException if the action is not permitted
     */
    public void setPurpleAlien(boolean bool) throws InvalidArgumentException {
        this.purpleAlien = bool;
    }
    /**
     * method called from cabins to set the yellow alien, so that we immediately know if the ship has a yellow alien
     * @param bool boolean value for the alien
     * @throws InvalidArgumentException if the action is not permitted
     */
    public void setYellowAlien(boolean bool) throws InvalidArgumentException {
        this.yellowAlien = bool;
    }

    /**
     * method to get whether the ship has a purple alien or not
     * @return the boolean value purpleAlien
     */
    public boolean getPurpleAlien(){
        return purpleAlien;
    }
    /**
     * method to get whether the ship has a yellow alien or not
     * @return boolean value yellowAlien
     */
    public boolean getYellowAlien(){
        return yellowAlien;
    }

    /**
     * method to set an Alien in a position
     * @param pos position of the cabin in the ship
     * @param alienType type of alien the client wants to set
     * @throws InvalidArgumentException if something goes wrong
     */
    public void setAlien(Position pos, AlienType alienType) throws InvalidArgumentException {
        if(cabins.inverseContainsKey(pos)){
            if(alienType == AlienType.PURPLE) {
                cabins.inverseGet(pos).setPurpleAlien(this);
            }
            if(alienType == AlienType.YELLOW) {
                cabins.inverseGet(pos).setYellowAlien(this);
            }
        } else{
            throw new InvalidArgumentException("This is not a cabin!");
        }
    }

    /**
     * method to set the crew in a Cabin
     * @param pos position of the cabin in the ship
     * @throws InvalidArgumentException if something goes wrong
     */
    public void setHuman(Position pos) throws InvalidArgumentException {
        if(cabins.inverseContainsKey(pos)){
            cabins.inverseGet(pos).setHumanCrew(this);
        } else{
            throw new InvalidArgumentException("This is not a cabin!");
        }
    }

    /**
     * checks if the junctions are compatible to check if the ship has been well-built
     * @param j1 first junction
     * @param j2 second junction
     * @return a boolean value whether the junction are compatible or not
     */
    private boolean areJunctionsCompatible(Junction j1, Junction j2){
        if(j1==Junction.SMOOTH && j2!=Junction.SMOOTH){
            return false;
        }
        if(j1==Junction.SINGLE && j2!=Junction.SINGLE && j2!=Junction.UNIVERSAL){
            return false;
        }
        if(j1==Junction.DOUBLE && j2!=Junction.DOUBLE && j2!=Junction.UNIVERSAL){
            return false;
        }
        if(j1==Junction.UNIVERSAL && j2!=Junction.SINGLE && j2!=Junction.DOUBLE && j2!=Junction.UNIVERSAL){
            return false;
        }
        if(j1==Junction.CANNON || j1 == Junction.ENGINE){
            return false;
        }
        return true;
    }

    /**
     * checks if the junctions are compatible in case there was a desease, so that
     * it is possible to discover subships
     * @param j1 first junction
     * @param j2 second junction
     * @return a boolean value whether the junction are compatible or not
     */
    private boolean areJunctionsCompatibleDisease(Junction j1, Junction j2){
        if(j1==Junction.SMOOTH || j2==Junction.SMOOTH){
            return false;
        }
        if(j1==Junction.SINGLE && j2!=Junction.SINGLE && j2!=Junction.UNIVERSAL){
            return false;
        }
        if(j1==Junction.DOUBLE && j2!=Junction.DOUBLE && j2!=Junction.UNIVERSAL){
            return false;
        }
        if(j1==Junction.UNIVERSAL && j2!=Junction.SINGLE && j2!=Junction.DOUBLE && j2!=Junction.UNIVERSAL){
            return false;
        }
        if(j1==Junction.CANNON || j1 == Junction.ENGINE){
            return false;
        }
        return true;
    }

    /**
     * checks if the ship is wellBuilt, it is not possible to go on if one ship
     * fails the check
     *
     * @return boolean value (true = the ship is well-built, false = there are problems)
     */
    public boolean isShipWellBuilt(){
        /* At first it is important to check the disconnection of the ship
           the method clears the list of subShipRadix and then the position of
           every first tile in the subShip, so if the size is greater than 1,
           more than one ship is present for this player.
         */
        checkDisconnection();
        if(subShipRadix.size() > 1){
            return false;
        }

        AtomicBoolean isValid = new AtomicBoolean(true);
        engines.forEach((e, position) -> {
            if(e.getBottomSide()!=Junction.ENGINE) {
                isValid.set(false);
            }
        });

        doubleEngines.forEach((de, position) -> {
            if(de.getBottomSide()!=Junction.ENGINE) {
                isValid.set(false);
            }
        });

        if(!isValid.get()){
            return false;
        }

        int i, j;
        for(i=0; i<tiles.length; i++){
            if(i%2==0){
                j = 0;
            }
            else{
                j = 1;
            }
            while(j<tiles[i].length){
                if(tiles[i][j]!=null) {
                    //TopCheck
                    if (!indexOutOfBound(i - 1, j) && tiles[i - 1][j] != null) {
                        if (!(areJunctionsCompatible(tiles[i][j].getTopSide(), tiles[i - 1][j].getBottomSide()))) {
                            return false;
                        }
                    }
                    //RightCheck
                    if (!indexOutOfBound(i, j + 1) && tiles[i][j + 1] != null) {
                        if (!(areJunctionsCompatible(tiles[i][j].getRightSide(), tiles[i][j + 1].getLeftSide()))) {
                            return false;
                        }
                    }
                    //BottomCheck
                    if (!indexOutOfBound(i + 1, j) && tiles[i + 1][j] != null) {
                        if (!(areJunctionsCompatible(tiles[i][j].getBottomSide(), tiles[i + 1][j].getTopSide()))) {
                            return false;
                        }
                    }
                    //LeftCheck
                    if (!indexOutOfBound(i, j - 1) && tiles[i][j - 1] != null) {
                        if (!(areJunctionsCompatible(tiles[i][j].getLeftSide(), tiles[i][j - 1].getRightSide()))) {
                            return false;
                        }
                    }
                }
                j+=2;
            }
        }
        return true;
    }

    /**
     * Checks if the position (x, y) is of the ship or not
     * @param x value of x
     * @param y value of y
     * @return whether it is a valid position or not
     */
    protected boolean indexOutOfBound(int x, int y){
        if(x<0 || y<0 || x>tiles.length-1 || y>tiles[0].length-1){
            return true;
        }
        return false;
    }


    /**
     * Identifies disconnected sections of the ship using Depth-First Search (DFS) algorithm.
     *
     * This method analyzes the ship's tile grid to find all separate connected components
     * (subships) that may have formed due to damage or disease spread. Each disconnected
     * section is represented by adding its starting position to the subShipRadix list.
     * The method uses disease-compatible junction connections to determine connectivity.
     *
     * @see #visitSubShipDFS(int[][], int, int)
     * @see #areJunctionsCompatibleDisease(Junction, Junction)
     */
    private void checkDisconnection(){
        subShipRadix.clear(); //clears the sunShipRadix list
        int[][] visitedPos = new int[tiles.length][tiles[0].length];

        for (int i = 0; i < tiles.length; i++){
            for (int j = 0; j < tiles[i].length; j++){
                if(tiles[i][j] != null && visitedPos[i][j] == 0){
                    subShipRadix.add(new Position(i,j));
                    visitSubShipDFS(visitedPos, i, j);
                }
            }
        }
    }

    /**
     * Performs a recursive Depth-First Search traversal to visit all tiles connected
     * to the current position through disease-compatible junctions.
     *
     * This method is used by checkDisconnection() to explore connected components
     * of the ship. It checks all four cardinal directions (up, down, left, right)
     * and recursively visits adjacent tiles that are connected through compatible
     * junctions for disease transmission purposes.
     *
     * The method marks visited positions to avoid infinite loops and uses the
     * disease-specific junction compatibility rules to determine valid connections.
     *
     * @param visitedPos 2D array tracking which positions have been visited (1 = visited, 0 = unvisited)
     * @param x the current x-coordinate (row) in the tile grid
     * @param y the current y-coordinate (column) in the tile grid
     *
     * @see #checkDisconnection()
     * @see #areJunctionsCompatibleDisease(Junction, Junction)
     * @see #indexOutOfBound(int, int)
     */
    private void visitSubShipDFS(int[][] visitedPos, int x, int y){
        Tile next = null;
        if(!indexOutOfBound(x, y)){
            Tile current = tiles[x][y];

            if (current == null || visitedPos[x][y] == 1){
                return;
            }

            visitedPos[x][y] = 1;
            if(!indexOutOfBound(x+1, y)) {
                next = tiles[x + 1][y];
                if (next != null && areJunctionsCompatibleDisease(current.getBottomSide(), next.getTopSide())) {
                    visitSubShipDFS(visitedPos, x + 1, y);
                }
            }
            if(!indexOutOfBound(x-1, y)) {
                next = tiles[x - 1][y];
                if (next != null && areJunctionsCompatibleDisease(current.getTopSide(), next.getBottomSide())) {
                    visitSubShipDFS(visitedPos, x - 1, y);
                }
            }
            if(!indexOutOfBound(x, y+1)) {
                next = tiles[x][y + 1];
                if (next != null && areJunctionsCompatibleDisease(current.getRightSide(), next.getLeftSide())) {
                    visitSubShipDFS(visitedPos, x, y + 1);
                }
            }
            if(!indexOutOfBound(x, y-1)) {
                next = tiles[x][y - 1];
                if (next != null && areJunctionsCompatibleDisease(current.getLeftSide(), next.getRightSide())) {
                    visitSubShipDFS(visitedPos, x, y - 1);
                }
            }
        }
    }

    /**
     * Calculates the total number of exposed junction connectors across the entire ship.
     *
     * An exposed connector is one that faces an empty space (either the edge of the
     * ship grid or a position with no tile). This method iterates through all tiles
     * and checks each of their four sides. If a side faces an empty space, its
     * connector count is added to the total.
     *
     * @return the total count of exposed junction connectors on the ship
     *
     * @see Junction#getJunctionConnectors()
     * @see #indexOutOfBound(int, int)
     */
    public int getTotalExposedConnectors(){
        int totalExposedConnectors = 0;
        for(int i = 0; i < tiles.length; i++){
            for(int j = 0; j < tiles[i].length; j++){
                if(tiles[i][j] != null) {
                    //TopCheck
                    if (indexOutOfBound(i - 1, j)) {
                        totalExposedConnectors += (tiles[i][j].getTopSide().getJunctionConnectors());
                    } else {
                        if (tiles[i - 1][j] == null) {
                            totalExposedConnectors += (tiles[i][j].getTopSide().getJunctionConnectors());
                        }
                    }
                    //RightCheck
                    if (indexOutOfBound(i, j + 1)) {
                        totalExposedConnectors += (tiles[i][j].getRightSide().getJunctionConnectors());
                    } else {
                        if (tiles[i][j + 1] == null) {
                            totalExposedConnectors += (tiles[i][j].getRightSide().getJunctionConnectors());
                        }
                    }
                    //BottomCheck
                    if (indexOutOfBound(i + 1, j)) {
                        totalExposedConnectors += (tiles[i][j].getBottomSide().getJunctionConnectors());
                    } else {
                        if (tiles[i + 1][j] == null) {
                            totalExposedConnectors += (tiles[i][j].getBottomSide().getJunctionConnectors());
                        }
                    }
                    //LeftCheck
                    if (indexOutOfBound(i, j - 1)) {
                        totalExposedConnectors += (tiles[i][j].getLeftSide().getJunctionConnectors());
                    } else {
                        if (tiles[i][j - 1] == null) {
                            totalExposedConnectors += (tiles[i][j].getLeftSide().getJunctionConnectors());
                        }
                    }
                }
            }
        }
        return totalExposedConnectors;
    }

    /**
     * Calculates the total number of exposed non-smooth junction sides on the ship.
     *
     * This method counts junction sides that are exposed (facing empty space) and
     * are not SMOOTH, ENGINE, or CANNON junctions.
     *
     * @return the count of exposed functional junction sides
     *
     * @see #indexOutOfBound(int, int)
     */
    public int getTotalNotSmoothSides(){
        int totalNotSmoothSides = 0;
        for(int i = 0; i < tiles.length; i++){
            for(int j = 0; j < tiles[i].length; j++){
                if(tiles[i][j] != null) {
                    Junction jun;
                    //TopCheck
                    jun = tiles[i][j].getTopSide();
                    if (indexOutOfBound(i - 1, j)) {
                        totalNotSmoothSides += (jun.equals(Junction.SMOOTH) || jun.equals(Junction.ENGINE) || jun.equals(Junction.CANNON) ? 0 : 1);
                    } else {
                        if (tiles[i - 1][j] == null) {
                            totalNotSmoothSides += (jun.equals(Junction.SMOOTH) || jun.equals(Junction.ENGINE) || jun.equals(Junction.CANNON) ? 0 : 1);
                        }
                    }
                    //RightCheck
                    jun = tiles[i][j].getRightSide();
                    if (indexOutOfBound(i, j + 1)) {
                        totalNotSmoothSides += (jun.equals(Junction.SMOOTH) || jun.equals(Junction.ENGINE) || jun.equals(Junction.CANNON) ? 0 : 1);
                    } else {
                        if (tiles[i][j + 1] == null) {
                            totalNotSmoothSides += (jun.equals(Junction.SMOOTH) || jun.equals(Junction.ENGINE) || jun.equals(Junction.CANNON) ? 0 : 1);
                        }
                    }
                    //BottomCheck
                    jun = tiles[i][j].getBottomSide();
                    if (indexOutOfBound(i + 1, j)) {
                        totalNotSmoothSides += (jun.equals(Junction.SMOOTH) || jun.equals(Junction.ENGINE) || jun.equals(Junction.CANNON) ? 0 : 1);
                    } else {
                        if (tiles[i + 1][j] == null) {
                            totalNotSmoothSides += (jun.equals(Junction.SMOOTH) || jun.equals(Junction.ENGINE) || jun.equals(Junction.CANNON) ? 0 : 1);
                        }
                    }
                    //LeftCheck
                    jun = tiles[i][j].getLeftSide();
                    if (indexOutOfBound(i, j - 1)) {
                        totalNotSmoothSides += (jun.equals(Junction.SMOOTH) || jun.equals(Junction.ENGINE) || jun.equals(Junction.CANNON) ? 0 : 1);
                    } else {
                        if (tiles[i][j - 1] == null) {
                            totalNotSmoothSides += (jun.equals(Junction.SMOOTH) || jun.equals(Junction.ENGINE) || jun.equals(Junction.CANNON) ? 0 : 1);
                        }
                    }
                }
            }
        }
        return totalNotSmoothSides;
    }

    /**
     * Checks if a life support system of the specified alien type is adjacent to the given cabin.
     *
     * This method searches the four cardinal directions (up, right, down, left) around
     * the cabin's position to determine if there is a life support system that matches
     * the required alien type. This is typically used to verify that aliens have access
     * to compatible life support systems.
     *
     * <p>The search checks positions that are:</p>
     * <ul>
     * <li>Within the ship's grid boundaries</li>
     * <li>Contain a life support system</li>
     * <li>Have a life support system matching the specified alien type</li>
     *</ul>
     *
     * @param c the cabin to check around
     * @param rightType the alien type that the life support system must support
     * @return true if a compatible life support system is found adjacent to the cabin, false otherwise
     *
     * @see AlienType
     * @see Cabin
     * @see Position
     * @see #indexOutOfBound(int, int)
     */
    public boolean isRightLifeSupportSystemAround(Cabin c, AlienType rightType){
        Position cpos = cabins.defaultGet(c);
        //Topcheck
        Position temp = new Position(cpos.getX(), (cpos.getY())-1);
        if(!indexOutOfBound(temp.getX(), temp.getY())){
            if(lifeSupportSystems.inverseContainsKey(temp) && lifeSupportSystems.inverseGet(temp).getType() == rightType){
                return true;
            }
        }
        //Rightcheck
        temp = new Position((cpos.getX())+1, cpos.getY());
        if(!indexOutOfBound(temp.getX(), temp.getY())){
            if(lifeSupportSystems.inverseContainsKey(temp) && lifeSupportSystems.inverseGet(temp).getType() == rightType){
                return true;
            }
        }
        //BottomCheck
        temp = new Position(cpos.getX(), (cpos.getY())+1);
        if(!indexOutOfBound(temp.getX(), temp.getY())){
            if(lifeSupportSystems.inverseContainsKey(temp) && lifeSupportSystems.inverseGet(temp).getType() == rightType){
                return true;
            }
        }
        //Leftcheck
        temp = new Position((cpos.getX())-1, cpos.getY());
        if(!indexOutOfBound(temp.getX(), temp.getY())){
            if(lifeSupportSystems.inverseContainsKey(temp) && lifeSupportSystems.inverseGet(temp).getType() == rightType){
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if there is an active shield generator that covers the specified orientation.
     *
     * This method iterates through all shield generators on the ship and determines
     * if any active shield generator provides protection in the given direction.
     *
     * @param orientation the direction to check for shield coverage
     * @return true if an active shield covers the specified orientation, false otherwise
     *
     * @see Orientation
     * @see AtomicBoolean
     */
    public boolean isRightShieldActive(Orientation orientation){
        AtomicBoolean isActive = new AtomicBoolean(false);
        shieldGenerators.forEach((s, position) -> {
            if(s.getStatus() && s.doesShieldCover(orientation)){
                isActive.set(true);
            }
        });
        return isActive.get();
    }

    /**
     * Checks if there is an active double cannon at the specified position that can
     * destroy meteors coming from the given orientation.
     *
     * This method verifies if a double cannon exists at the specified coordinates,
     * is currently active, and has the capability to intercept meteors
     * approaching from the specified direction.
     *
     * @param orientation the direction from which meteors are approaching
     * @param row the row coordinate to check for a double cannon
     * @param column the column coordinate to check for a double cannon
     * @return true if an active double cannon at the position can destroy meteors from the orientation, false otherwise
     *
     * @see DoubleCannon
     * @see Position
     * @see Orientation
     */
    public boolean isRightDoubleCannonActive(Orientation orientation, int row, int column){
        Position pos = new Position(row, column);
        if(doubleCannons.inverseContainsKey(pos)){
            DoubleCannon dc = doubleCannons.inverseGet(pos);
            if(dc.getStatus() && dc.doesDestroyMeteor(orientation)){
                return true;
            }
        }
        return false;
    }

    /**
     * Scans horizontally from left to right starting at the given position to find the first non-null tile.
     *
     * @param r the row to scan
     * @param c the starting column position
     * @return the first non-null tile found, or null if no tile is found within bounds
     * @throws ResourceNotFoundException if a resource-related error occurs during scanning
     */
    private Tile scanFromLeftToRight(int r, int c) throws ResourceNotFoundException {
        while (c < tiles[r].length && tiles[r][c] == null) {
            c++;
        }
        return (c < tiles.length) ? tiles[r][c] : null;
    }

    /**
     * Scans horizontally from right to left starting at the given position to find the first non-null tile.
     *
     * @param r the row to scan
     * @param c the starting column position
     * @return the first non-null tile found, or null if no tile is found within bounds
     * @throws ResourceNotFoundException if a resource-related error occurs during scanning
     */
    private Tile scanFromRightToLeft(int r, int c) throws ResourceNotFoundException {
        while (c>=0 && tiles[r][c] == null) {
            c--;
        }
        return (c >= 0) ? tiles[r][c] : null;
    }

    /**
     * Scans vertically from top to bottom starting at the given position to find the first non-null tile.
     *
     * @param r the starting row position
     * @param c the column to scan
     * @return the first non-null tile found, or null if no tile is found within bounds
     * @throws ResourceNotFoundException if a resource-related error occurs during scanning
     */
    private Tile scanFromTopToBottom(int r, int c) throws ResourceNotFoundException {
        while (r < tiles.length && tiles[r][c] == null) {
            r++;
        }
        return (r < tiles.length) ? tiles[r][c] : null;
    }

    /**
     * Scans vertically from bottom to top starting at the given position to find the first non-null tile.
     *
     * @param r the starting row position
     * @param c the column to scan
     * @return the first non-null tile found, or null if no tile is found within bounds
     * @throws ResourceNotFoundException if a resource-related error occurs during scanning
     */
    private Tile scanFromBottomToTop(int r, int c) throws ResourceNotFoundException {
        while (r>=0 && tiles[r][c] == null) {
            r--;
        }
        return (r >= 0) ? tiles[r][c] : null;
    }

    /**
     * Calculates the column position based on dice position and ship width.
     *
     * This helper method converts a dice position into a column coordinate,
     * accounting for different ship widths (4 or 5 tiles wide).
     *
     * @param dicePosition the position value from dice roll
     * @return the corresponding column coordinate
     */
    private int giveC(int dicePosition){
        int r = 0;
        if(tiles[r].length == 5){
            return dicePosition - 5;
        }
        else
            return dicePosition - 4;
    }

    /**
     * Removes the first tile found when scanning from the specified orientation and dice position.
     *
     * This method is used by various attack methods to remove tiles from the ship.
     * It determines the starting position based on orientation and dice position,
     * then scans in the appropriate direction to find the first tile to remove.
     * After removal, it notifies listeners and checks ship integrity.
     *
     * @param orientation the direction from which to scan for tiles
     * @param dicePosition the position determined by dice roll
     * @return true if the ship is no longer well-built after tile removal, false otherwise
     *
     * @see #scanFromLeftToRight(int, int)
     * @see #scanFromRightToLeft(int, int)
     * @see #scanFromTopToBottom(int, int)
     * @see #scanFromBottomToTop(int, int)
     * @see #isShipWellBuilt()
     */
    protected boolean removeFirstFound(Orientation orientation, int dicePosition){
        int r = -1;
        int c = -1;
        Tile tile;

        try {
            if (orientation == (Orientation.LEFT)) {
                r = dicePosition - tiles.length;
                c = 0;
                if (!indexOutOfBound(r, c)) {
                    tile = scanFromLeftToRight(r, c);
                    if (tile != null) {
                        Position targetPos = getPosition(tile);
                        tile.removeFromShip(this);
                        addToDestroyed(tile);
                        if(listener != null){
                            listener.accept(new ClientCommandUpdateShip(targetPos.getX(), targetPos.getY(), -1, "", orientation));
                        }
                    }
                }
            } else if (orientation == (Orientation.RIGHT)) {
                r = dicePosition - tiles.length;
                if (!indexOutOfBound(r, 0)) {
                    c = tiles[r].length - 1;
                    tile = scanFromRightToLeft(r, c);
                    if (tile != null) {
                        Position targetPos = getPosition(tile);
                        tile.removeFromShip(this);
                        addToDestroyed(tile);
                        if(listener != null){

                            listener.accept(new ClientCommandUpdateShip(targetPos.getX(), targetPos.getY(), -1, "", orientation));
                        }
                    }
                }
            } else if (orientation == (Orientation.BOTTOM)) {
                r = tiles.length - 1;
                c = giveC(dicePosition);
                if (!indexOutOfBound(r, c)) {
                    tile = scanFromBottomToTop(r, c);
                    if (tile != null) {
                        Position targetPos = getPosition(tile);
                        tile.removeFromShip(this);
                        addToDestroyed(tile);
                        if(listener != null){
                            listener.accept(new ClientCommandUpdateShip(targetPos.getX(), targetPos.getY(), -1, "", orientation));
                        }
                    }
                }
            } else /*(orientation==(Orientation.TOP))*/ {
                r = 0;
                c = giveC(dicePosition);
                if (!indexOutOfBound(r, c)) {
                    tile = scanFromTopToBottom(r, c);
                    if (tile != null) {
                        Position targetPos = getPosition(tile);
                        tile.removeFromShip(this);
                        addToDestroyed(tile);
                        if(listener != null){
                            listener.accept(new ClientCommandUpdateShip(targetPos.getX(), targetPos.getY(), -1, "", orientation));
                        }
                    }
                }
            }
        }catch(ResourceNotFoundException e){
            //never reached, tile always in ship
        }

        return !isShipWellBuilt();
    }

    /**
     * Processes a small meteorite attack on the ship from the specified orientation.
     *
     * Small meteorites can be blocked by active shields. If no shield is active in the
     * attack direction, the method finds the first tile in the impact trajectory and
     * removes it, but only if the tile's junction facing the attack direction is not
     * SMOOTH, CANNON, or ENGINE (these provide natural protection).
     *
     * @param orientation the direction from which the meteorite approaches
     * @param dicePosition the position determined by dice roll for impact location
     * @return true if the ship is no longer well-built after the attack, false otherwise
     *
     * @see #isRightShieldActive(Orientation)
     * @see Junction#SMOOTH
     * @see Junction#CANNON
     * @see Junction#ENGINE
     */
    public boolean smallMeteoriteAttack(Orientation orientation, int dicePosition) {
        try {
            if (!isRightShieldActive(orientation)) {
                int r, c;
                Tile hitTile;

                if (orientation == (Orientation.LEFT)) {
                    r = dicePosition - tiles.length;
                    c = 0;
                    if (!indexOutOfBound(r, c)) {
                        hitTile = scanFromLeftToRight(r, c);
                        if (hitTile != null && !(hitTile.getLeftSide() == (Junction.SMOOTH)) && !(hitTile.getLeftSide() == (Junction.CANNON)) && !(hitTile.getBottomSide() == (Junction.ENGINE))) {
                            Position targetPos = getPosition(hitTile);
                            hitTile.removeFromShip(this);
                            addToDestroyed(hitTile);
                            if(listener != null){
                                listener.accept(new ClientCommandUpdateShip(targetPos.getX(), targetPos.getY(), -1, "", orientation));
                            }
                        }
                    }
                } else if (orientation == (Orientation.RIGHT)) {
                    r = dicePosition - tiles.length;
                    if (!indexOutOfBound(r, 0)) {
                        c = tiles[r].length - 1;
                        hitTile = scanFromRightToLeft(r, c);
                        if (hitTile != null && !(hitTile.getRightSide() == (Junction.SMOOTH)) && !(hitTile.getRightSide() == (Junction.CANNON)) && !(hitTile.getBottomSide() == (Junction.ENGINE))) {
                            Position targetPos = getPosition(hitTile);
                            hitTile.removeFromShip(this);
                            addToDestroyed(hitTile);
                            if(listener != null){
                                listener.accept(new ClientCommandUpdateShip(targetPos.getX(), targetPos.getY(), -1, "", orientation));
                            }
                        }
                    }
                } else if (orientation == (Orientation.BOTTOM)) {
                    r = tiles.length - 1;
                    c = giveC(dicePosition);
                    if (!indexOutOfBound(r, c)) {
                        hitTile = scanFromBottomToTop(r, c);
                        if (hitTile != null && !(hitTile.getBottomSide() == (Junction.SMOOTH)) && !(hitTile.getBottomSide() == (Junction.CANNON)) && !(hitTile.getBottomSide() == (Junction.ENGINE))) {
                            Position targetPos = getPosition(hitTile);
                            hitTile.removeFromShip(this);
                            addToDestroyed(hitTile);
                            if(listener != null){
                                listener.accept(new ClientCommandUpdateShip(targetPos.getX(), targetPos.getY(), -1, "", orientation));
                            }
                        }
                    }
                } else /*(orientation==(Orientation.TOP))*/ {
                    r = 0;
                    c = giveC(dicePosition);
                    if (!indexOutOfBound(r, c)) {
                        hitTile = scanFromTopToBottom(r, c);
                        if (hitTile != null && !(hitTile.getTopSide() == (Junction.SMOOTH)) && !(hitTile.getTopSide() == (Junction.CANNON)) && !(hitTile.getBottomSide() == (Junction.ENGINE))) {
                            Position targetPos = getPosition(hitTile);
                            hitTile.removeFromShip(this);
                            addToDestroyed(hitTile);
                            if(listener != null){
                                listener.accept(new ClientCommandUpdateShip(targetPos.getX(), targetPos.getY(), -1, "", orientation));
                            }
                        }
                    }
                }
            }
        }
        catch (ResourceNotFoundException e){}

        return !isShipWellBuilt();
    }

    /**
     * Processes a big meteorite attack on the ship, specifically targeting from the top.
     *
     * Big meteorites are more dangerous and can only be stopped by double cannons or
     * regular cannons. The method first searches for active double cannons that can
     * intercept the meteorite from the top orientation. If no double cannon is found,
     * it looks for regular cannons with top-facing CANNON junctions. If no defensive
     * measures are found, it falls back to removing the first tile found.
     *
     *
     * @param orientation the direction from which the meteorite approaches (currently only TOP is fully supported)
     * @param dicePosition the position determined by dice roll for impact location
     * @return true if the ship is no longer well-built after the attack, false if the attack was successfully defended
     *
     * @see #isRightDoubleCannonActive(Orientation, int, int)
     * @see #removeFirstFound(Orientation, int)
     * @see Junction#CANNON
     */
    public boolean bigMeteoriteAttack(Orientation orientation, int dicePosition){
        int r = 0;
        int c = giveC(dicePosition);

        if(!indexOutOfBound(r, c)) {
            while (r < tiles.length && !isRightDoubleCannonActive(Orientation.TOP, r, c)) {
                r++;
            }
            if (r == tiles.length){
                r = 0;
                while (r < tiles.length && (tiles[r][c] == null || !(tiles[r][c].getTopSide() == (Junction.CANNON) && cannons.inverseContainsKey(new Position(r, c))))) {
                    r++;
                }
            }
            if (r == tiles.length) {
                return removeFirstFound(Orientation.TOP, dicePosition);
            }
        }
        return false;
    }

    /**
     * Processes a small projectile attack on the ship from the specified orientation.
     *
     * Small projectile attacks can be blocked by active shields. If no shield is active
     * in the attack direction, the method removes the first tile found in the impact
     * trajectory. This attack type is less sophisticated than meteorite attacks and
     * doesn't check for junction-specific protections.
     *
     * @param orientation the direction from which the projectile approaches
     * @param dicePosition the position determined by dice roll for impact location
     * @return true if the ship is no longer well-built after the attack, false if the attack was blocked or caused no structural damage
     *
     * @see #isRightShieldActive(Orientation)
     * @see #removeFirstFound(Orientation, int)
     */
    public boolean smallShootAttack(Orientation orientation, int dicePosition){
        System.out.println("[INFO] Small shot at " + orientation + " at " + dicePosition);
        if(!isRightShieldActive(orientation)){
            System.out.println("[INFO] no shield activate");
            return removeFirstFound(orientation, dicePosition);
        }
        return false;
    }

    /**
     * Processes a big projectile attack on the ship from the specified orientation.
     *
     * Big projectile attacks are powerful enough to bypass shields and always remove
     * the first tile found in the impact trajectory. This represents the most dangerous
     * type of attack that cannot be defended against.
     *
     * @param orientation the direction from which the projectile approaches
     * @param dicePosition the position determined by dice roll for impact location
     * @return true if the ship is no longer well-built after the attack, false if no tile was destroyed
     *
     * @see #removeFirstFound(Orientation, int)
     */
    public boolean bigShootAttack(Orientation orientation, int dicePosition) {
        System.out.println("[INFO] Big shot at " + orientation + " at " + dicePosition);
        return removeFirstFound(orientation, dicePosition);
    }

    /**
     * Calculates the total number of crew members across all cabins on the ship.
     *
     * @return the total crew count including all alien types
     *
     * @see Cabin#getCrew()
     */
    public int getNumCrew(){
        return cabins.entrySet().stream().mapToInt(x -> x.getKey().getCrew()).sum();
    }

    /**
     * Calculates the total number of human crew members across all cabins on the ship.
     *
     * @return the total human crew count
     *
     * @see Cabin#getHumanCrew()
     */
    public int getNumHumanCrew(){
        return cabins.entrySet().stream().mapToInt(x -> x.getKey().getHumanCrew()).sum();
    }

    /**
     * Sets the number of crew members that need to be lost due to game events.
     *
     * @param crewToLose the number of crew members to lose
     */
    public void setCrewToLose(int crewToLose){
        this.crewToLose = crewToLose;
    }

    /**
     * Gets the number of crew members that need to be lost due to game events.
     *
     * @return the number of crew members to lose
     */
    public int getCrewToLose(){
        return crewToLose;
    }

    /**
     * Gets the number of cargo boxes that need to be lost due to game events.
     *
     * @return the number of boxes to lose
     */
    public int getCargoToLose() {
        return boxesToLose;
    }

    /**
     * Gets the list of cargo boxes currently available on the ship.
     *
     * @return the list of available boxes
     */
    public List<Box> getAvailableBoxes() {
        return availableBoxes;
    }

    /**
     * Sets the number of cargo boxes that need to be lost due to game events.
     *
     * @param boxesToLose the number of boxes to lose
     */
    public void setBoxesToLose(int boxesToLose){
        this.boxesToLose = boxesToLose;
    }

    /**
     * Gets the number of cargo boxes that need to be lost due to game events.
     *
     * @return the number of boxes to lose
     */
    public int getBoxesToLose(){
        return boxesToLose;
    }

    /**
     * Clears the list of available cargo boxes and notifies listeners of the change.
     *
     * This method removes all boxes from the available boxes list and sends an
     * update command to connected clients to reflect the change in the UI.
     *
     * @see ClientCommandUpdateAvailableBoxes
     */
    public void clearAvailableBoxes(){
        availableBoxes.clear();
        if(listener != null){
            listener.accept(new ClientCommandUpdateAvailableBoxes(new ArrayList<>()));
        }
    }

    /**
     * Removes a crew member from the cabin at the specified position.
     * Notifies listeners of the crew update and decrements the crew loss counter.
     *
     * @param position the position of the cabin to lose crew from
     * @throws InvalidArgumentException if there is no crew at the specified position
     */
    public void loseCrew(Position position) throws InvalidArgumentException {
        Cabin c = (cabins.inverseGet(position));
        if(c!=null){
            c.loseCrew(this);
            if(listener != null){
                listener.accept(new ClientCommandUpdateHumans(position, c.getCrew(), ""));
            }
            this.crewToLose -= 1;
            return;
        }
        throw new InvalidArgumentException("There is no crew with this position");
    }

    /**
     * Sets the available boxes from a planet and updates the client with the new box types.
     * Clears the current available boxes and adds all boxes from the provided list.
     *
     * @param planetBoxes the list of boxes available from the planet; can be null
     */
    public void setAvailableBoxes(List<Box> planetBoxes) {
        availableBoxes.clear();
        if (planetBoxes != null) {
            availableBoxes.addAll(planetBoxes);
        }
        List<BoxType> clientBoxes = new ArrayList<>();
        for(Box box : availableBoxes){
            clientBoxes.add(box.getType());
        }
        if(this.listener != null) {
            listener.accept(new ClientCommandUpdateAvailableBoxes(clientBoxes));
        }
    }

    /**
     * Adds a box from the available boxes to a cargo hold at the specified position.
     * Updates the client with the new cargo hold contents after the addition.
     *
     * @param position the position of the cargo hold to add the box to
     * @param b the index of the box in the available boxes list
     * @throws InvalidArgumentException if the position does not contain a cargo hold
     * @throws CapacityException if the cargo hold is at full capacity
     */
    public void gainBox(Position position, int b) throws InvalidArgumentException, CapacityException {
        Box boxToLoad = availableBoxes.get(b);
        if(boxToLoad != null) {
            if (cargoHolds.inverseContainsKey(position)) {
                cargoHolds.inverseGet(position).addBox(boxToLoad);
                removeFromAvailableBoxes(b);
                BoxType[] clientBoxesToGain = new BoxType[cargoHolds.inverseGet(position).getBoxes().length];
                int i = 0;
                for (Box box : cargoHolds.inverseGet(position).getBoxes()) {
                    clientBoxesToGain[i] = box != null ? box.getType() : null;
                    i++;
                }

                if (listener != null) {
                    listener.accept(new ClientCommandUpdateBoxes(position, clientBoxesToGain, ""));
                }

                return;
            } else if (restrictedCargoHolds.inverseContainsKey(position)) {
                restrictedCargoHolds.inverseGet(position).addBox(boxToLoad);
                removeFromAvailableBoxes(b);
                BoxType[] clientBoxesToGain = new BoxType[restrictedCargoHolds.inverseGet(position).getBoxes().length];
                int i = 0;
                for (Box box : restrictedCargoHolds.inverseGet(position).getBoxes()) {
                    clientBoxesToGain[i] = box != null ? box.getType() : null;
                    i++;
                }

                if (listener != null) {
                    listener.accept(new ClientCommandUpdateBoxes(position, clientBoxesToGain, ""));
                }
                return;
            }
            throw new InvalidArgumentException("This is not a CargoHold!");
        }
    }

    /**
     * Automatically removes a box from a cargo hold without adding it back to available boxes.
     * This is used internally for operations that require box removal without making it available again.
     *
     * @param position the position of the cargo hold to remove the box from
     * @param b the index of the box to remove from the cargo hold
     * @return the removed box
     * @throws InvalidArgumentException if the position does not contain a cargo hold
     */
    private Box autoRemoveBox(Position position, int b) throws InvalidArgumentException {
        if(cargoHolds.inverseContainsKey(position)){
            CargoHold c = (cargoHolds.inverseGet(position));
            if(c != null) {
                Box toRemove = c.removeBox(b);
                BoxType[] clientBoxesToShow = new BoxType[c.getBoxes().length];
                int i = 0;
                for (Box box : cargoHolds.inverseGet(position).getBoxes()) {
                    clientBoxesToShow[i] = box != null ? box.getType() : null;
                    i++;
                }

                if (listener != null) {
                    listener.accept(new ClientCommandUpdateBoxes(position, clientBoxesToShow, ""));
                }
                return toRemove;
            }
        }
        else if(restrictedCargoHolds.inverseContainsKey(position)){
            RestrictedCargoHold r = (restrictedCargoHolds.inverseGet(position));
            if(r != null) {
                Box toRemove = r.removeBox(b);
                BoxType[] clientBoxesToShow = new BoxType[r.getBoxes().length];
                int i = 0;
                for (Box box : restrictedCargoHolds.inverseGet(position).getBoxes()) {
                    clientBoxesToShow[i] = box != null ? box.getType() : null;
                    i++;
                }

                if (listener != null) {
                    listener.accept(new ClientCommandUpdateBoxes(position, clientBoxesToShow, ""));
                }
                return toRemove;
            }
        }
        throw new InvalidArgumentException("This is not a CargoHold!");
    }

    /**
     * Removes a box from a cargo hold and adds it back to the available boxes.
     * Updates the client with both the cargo hold contents and available boxes.
     *
     * @param position the position of the cargo hold to remove the box from
     * @param b the index of the box to remove from the cargo hold
     * @return the removed box
     * @throws InvalidArgumentException if the position does not contain a cargo hold
     */
    public Box removeBox(Position position, int b) throws InvalidArgumentException {
        if(cargoHolds.inverseContainsKey(position)){
            CargoHold c = (cargoHolds.inverseGet(position));
            if(c != null) {
                Box toRemove = c.removeBox(b);
                if(toRemove != null) {
                    addToAvailableBoxes(toRemove);
                }
                BoxType[] clientBoxesToShow = new BoxType[c.getBoxes().length];
                int i = 0;
                for (Box box : cargoHolds.inverseGet(position).getBoxes()) {
                    clientBoxesToShow[i] = box != null ? box.getType() : null;
                    i++;
                }

                if (listener != null) {
                    listener.accept(new ClientCommandUpdateBoxes(position, clientBoxesToShow, ""));
                }
                return toRemove;
            }
        }
        else if(restrictedCargoHolds.inverseContainsKey(position)){
            RestrictedCargoHold r = (restrictedCargoHolds.inverseGet(position));
            if(r != null) {
                Box toRemove = r.removeBox(b);
                if(toRemove != null) {
                    addToAvailableBoxes(toRemove);
                }
                BoxType[] clientBoxesToShow = new BoxType[r.getBoxes().length];
                int i = 0;
                for (Box box : restrictedCargoHolds.inverseGet(position).getBoxes()) {
                    clientBoxesToShow[i] = box != null ? box.getType() : null;
                    i++;
                }

                if (listener != null) {
                    listener.accept(new ClientCommandUpdateBoxes(position, clientBoxesToShow, ""));
                }
                return toRemove;
            }
        }
        throw new InvalidArgumentException("This is not a CargoHold!");
    }

    /**
     * Switches boxes between two cargo hold positions.
     * Removes boxes from both positions and places them in the opposite cargo holds.
     *
     * @param source the position of the source cargo hold
     * @param s the index of the box in the source cargo hold
     * @param dest the position of the destination cargo hold
     * @param d the index of the box in the destination cargo hold
     * @throws CapacityException if either cargo hold cannot accommodate the switched box
     * @throws InvalidArgumentException if either position does not contain a cargo hold
     */
    public void switchBoxes(Position source, int s, Position dest, int d) throws CapacityException, InvalidArgumentException {
        Box sourceBox = removeBox(source, s);
        try {
            Box destBox = removeBox(dest, d);
            gainBox(source, availableBoxes.size()-1);
        }catch (InvalidArgumentException e){
            // Handle case where destination position has no box
        }

        if(sourceBox != null){
            gainBox(dest,availableBoxes.size()-1);
        }
    }

    /**
     * Finds and manages the most precious boxes on the ship based on their color hierarchy.
     * Red boxes are most precious, followed by yellow, green, and blue.
     * Automatically removes boxes if the number to lose matches or exceeds available precious boxes.
     *
     * @return a pair containing the list of most precious box positions and the remaining number of boxes to lose
     */
    public Pair<List<Pair<Position, Integer>>, Integer> getMostPreciousBoxes() {
        List<Pair<Position, Integer>> redBoxes = new ArrayList<>();
        List<Pair<Position, Integer>> yellowBoxes = new ArrayList<>();
        List<Pair<Position, Integer>> greenBoxes = new ArrayList<>();
        List<Pair<Position, Integer>> blueBoxes = new ArrayList<>();

        List<Pair<Position, Integer>> mostPrecious;

        if (cargoHolds.defaultSize() >= 0){
            cargoHolds.forEach((c, position) -> {
                for (int i = 0; i < c.getBoxes().length; i++) {
                    if (c.getBoxes()[i] != null && c.getBoxes()[i].getType().equals(BoxType.RED))
                        redBoxes.add(new Pair<>(position, i));
                    else if (c.getBoxes()[i] != null && c.getBoxes()[i].getType().equals(BoxType.YELLOW))
                        yellowBoxes.add(new Pair<>(position, i));
                    else if (c.getBoxes()[i] != null && c.getBoxes()[i].getType().equals(BoxType.GREEN))
                        greenBoxes.add(new Pair<>(position, i));
                    else if(c.getBoxes()[i] != null && c.getBoxes()[i].getType().equals(BoxType.BLUE))
                        blueBoxes.add(new Pair<>(position, i));
                }
            });
        }

        if(restrictedCargoHolds.defaultSize() >= 0) {
            restrictedCargoHolds.forEach((rc, position) -> {
                for (int i = 0; i < rc.getBoxes().length; i++) {
                    if (rc.getBoxes()[i] != null && rc.getBoxes()[i].getType().equals(BoxType.YELLOW))
                        yellowBoxes.add(new Pair<>(position, i));
                    else if (rc.getBoxes()[i] != null && rc.getBoxes()[i].getType().equals(BoxType.GREEN))
                        greenBoxes.add(new Pair<>(position, i));
                    else if(rc.getBoxes()[i] != null && rc.getBoxes()[i].getType().equals(BoxType.BLUE))
                        blueBoxes.add(new Pair<>(position, i));
                }
            });
        }

        if(!redBoxes.isEmpty())
            mostPrecious = redBoxes;
        else if(!yellowBoxes.isEmpty())
            mostPrecious = yellowBoxes;
        else if(!greenBoxes.isEmpty())
            mostPrecious = greenBoxes;
        else if(!blueBoxes.isEmpty())
            mostPrecious = blueBoxes;
        else
            return new Pair<>(null, this.boxesToLose);

        if(mostPrecious.size() > this.boxesToLose )
            return new Pair<>(mostPrecious, this.boxesToLose);
        else if(mostPrecious.size() == this.boxesToLose) {
            for (Pair<Position, Integer> p : mostPrecious) {
                try {
                    autoRemoveBox(p.getLeft(), p.getRight());
                    if(listener != null){
                        ClientCommand c = new ClientCommandShowInfo("Boxes removed", "All the most precious boxes were automatically removed");
                        c.setSenderName("own");
                        listener.accept(c);
                    }
                } catch (Exception e) {
                    // This should never be reachable
                }
            }
            return new Pair<>(null, 0);
        }
        else{
            for (Pair<Position, Integer> p : mostPrecious) {
                try {
                    autoRemoveBox(p.getLeft(), p.getRight());
                    if(listener != null){
                        ClientCommand c = new ClientCommandShowInfo("Boxes removed", "Some most precious boxes were automatically removed");
                        c.setSenderName("own");
                        listener.accept(c);
                    }
                    this.boxesToLose--;
                } catch (Exception e) {
                    // This should never be reachable
                }
            }
            return getMostPreciousBoxes();
        }
    }

    /**
     * Retrieves all remaining batteries from battery components on the ship.
     *
     * @return a list of pairs containing the position and remaining battery count for each battery component
     */
    public List<Pair<Position, Integer>> getAllRemainingBatteries(){
        List<Pair<Position, Integer>> remainingBatteries = new ArrayList<>();

        batteryComponents.forEach((b, position) -> {
            Pair<Position, Integer> pair = new Pair<>(position, b.getRemainingBatteries());
            remainingBatteries.add(pair);
        });

        return remainingBatteries;
    }

    /**
     * Removes a specified number of batteries from a battery component at the given position.
     * Updates the client with the new battery count after removal.
     *
     * @param position the position of the battery component
     * @param batteryLoss the number of batteries to remove
     * @return the actual number of batteries removed
     */
    public int removeBatteries(Position position, int batteryLoss){
        int removedBatteries = 0;
        try {
            if (batteryComponents.inverseContainsKey(position)) {
                if (batteryComponents.inverseGet(position).getRemainingBatteries() >= batteryLoss) {
                    for (int i = 0; i < batteryLoss; i++) {
                        batteryComponents.inverseGet(position).consumeBattery();
                        removedBatteries++;
                        if(listener != null){
                            listener.accept(new ClientCommandUpdateBatteries(position, batteryComponents.inverseGet(position).getRemainingBatteries(), ""));
                        }
                    }
                }
            }
        }catch (Exception e){
            // This should be unreachable
        }
        return removedBatteries;
    }

    /**
     * Calculates the total cannon power of the ship.
     * Includes power from regular cannons, double cannons, and alien bonuses.
     *
     * @return the total cannon power as a float value
     */
    public float getTotalCannonPower(){
        AtomicReference<Float> totalCPower = new AtomicReference<>(0.0f);
        cannons.forEach((c, position) -> {
            if (c.getTopSide() == Junction.CANNON) {
                totalCPower.updateAndGet(v -> v + 0.5f);
            }
            totalCPower.updateAndGet(v -> v + 0.5f);
        });

        doubleCannons.forEach((dc, position) -> {
            if (dc.getStatus()) {
                totalCPower.updateAndGet(v -> v + 1f);
                if (dc.getTopSide() == Junction.CANNON) {
                    totalCPower.updateAndGet(v -> v + 1f);
                }
            }
        });
        if(purpleAlien && totalCPower.get() > 0f){
            totalCPower.updateAndGet(v -> v + 2f);
        }

        return totalCPower.get();
    }

    /**
     * Calculates the total engine power of the ship.
     * Includes power from regular engines, double engines, and alien bonuses.
     *
     * @return the total engine power as an integer value
     */
    public int getTotalEnginePower(){
        AtomicInteger totalEPower = new AtomicInteger(engines.defaultSize());
        doubleEngines.forEach((de, position) -> {
            if (de.getStatus()) {
                totalEPower.addAndGet(2);
            }
        });

        if(yellowAlien && totalEPower.get() > 0f){
            totalEPower.addAndGet(2);
        }
        return totalEPower.get();
    }

    /**
     * Calculates the total number of remaining batteries across all battery components.
     *
     * @return the total number of batteries available on the ship
     */
    public int getTotalBatteries(){
        AtomicInteger totalBatteries = new AtomicInteger(0);
        batteryComponents.forEach((bc, position) -> {
            totalBatteries.addAndGet(bc.getRemainingBatteries());
        });

        return totalBatteries.get();
    }

    /**
     * Manages the spread of disease among crew members in connected cabins.
     * Marks cabins for crew loss based on disease transmission through compatible junctions.
     * Updates all affected cabins and notifies listeners of crew changes.
     */
    public void manageDisease(){
        Set<Position> markedPos = new HashSet<>();
        Cabin cabin;
        Position top, right, bottom, left, current;

        for(int i=0; i<tiles.length; i++){
            for(int j=0; j<tiles[i].length; j++){
                current = new Position(i, j);
                if(cabins.inverseContainsKey(current)){
                    cabin = cabins.inverseGet(current);
                    if(cabin.getCrew() != 0){
                        top = new Position(i-1, j);
                        right = new Position(i, j+1);
                        bottom = new Position(i+1, j);
                        left = new Position(i, j-1);
                        markEpidemicCabin(markedPos, top, current, Orientation.TOP);
                        markEpidemicCabin(markedPos, right, current,  Orientation.RIGHT);
                        markEpidemicCabin(markedPos, bottom, current, Orientation.BOTTOM);
                        markEpidemicCabin(markedPos, left, current, Orientation.LEFT);
                    }
                }
            }
        }

        for(Position p : markedPos){
            Cabin c = cabins.inverseGet(p);
            c.loseCrew(this);
            if(listener != null){
                listener.accept(new ClientCommandUpdateHumans(p, c.getCrew(), ""));
            }
        }
    }

    /**
     * Marks a cabin for epidemic spread if it meets the conditions for disease transmission.
     * Checks junction compatibility between adjacent cabins with crew.
     *
     * @param markedPos the set of positions marked for crew losses
     * @param next the position of the adjacent cabin to check
     * @param current the position of the current cabin with crew
     * @param orientation the direction of the adjacent cabin relative to current
     */
    private void markEpidemicCabin(Set<Position> markedPos, Position next, Position current, Orientation orientation) {
        if(cabins.inverseContainsKey(next) && cabins.inverseGet(next).getCrew() != 0) {
            Junction j1 = null;
            Junction j2 = null;
            switch(orientation){
                case TOP:
                    j1 = cabins.inverseGet(current).getTopSide();
                    j2 = cabins.inverseGet(next).getBottomSide();
                    break;
                case RIGHT:
                    j1 = cabins.inverseGet(current).getRightSide();
                    j2 = cabins.inverseGet(next).getLeftSide();
                    break;
                case BOTTOM:
                    j1 = cabins.inverseGet(current).getBottomSide();
                    j2 = cabins.inverseGet(next).getBottomSide();
                    break;
                case LEFT:
                    j1 = cabins.inverseGet(current).getLeftSide();
                    j2 = cabins.inverseGet(next).getRightSide();
                    break;
            }
            if(areJunctionsCompatibleDisease(j1, j2)) {
                markedPos.add(next);
                markedPos.add(current);
            }
        }
    }

    /**
     * Displays the ship visually. This method is currently empty and serves as a placeholder
     * for future implementation of ship display functionality.
     */
    public void displayShip(){}

    /**
     * Prints a visual representation of the ship to the specified player proxy.
     * Creates a detailed ASCII art representation showing tiles, their colors, and connections.
     *
     * @param playerProxy the player proxy to send the ship representation to; can be null
     */
    public void printShip(PlayerProxy playerProxy) {
        int numRows = tiles.length;
        int numCols = tiles[0].length;
        String reset = "\u001B[0m";
        StringBuilder sb = new StringBuilder();
        Tile tile;
        int height = 7; // internal height
        int width = 21; // internal width
        int a = 5;
        int b = 5;
        String space = "          ";

        sb.append("      ");
        for(int i = 0; i<numCols; i++){
            sb.append(space).append(a).append(space).append("       ");
            a++;
        }
        sb.append("\n\n");

        for (int r = 0; r < numRows; r++) {
            // Top row of cells
            for (int c = 0; c < numCols; c++) {
                tile = tiles[r][c];

                if(tile!=null) {
                    String color = tile.getTileColor(); // Tile color

                    sb.append(color); // Add tile color

                    sb.append("   ").append("  ┌");
                    for (int i = 0; i < width; i++) {
                        sb.append("─");
                    }
                    sb.append("┐");
                }
                else{
                    for (int i = 0; i < width+7; i++) {
                        sb.append(" ");
                    }
                }
                sb.append(reset);
            }
            sb.append("\n");

            // Central part
            for (int i = 0; i < height; i++) {
                for (int c = 0; c < numCols; c++) {
                    tile = tiles[r][c];
                    if(c == 0 && i == 3){
                        sb.append(reset).append(b).append("   ");
                    }
                    else{
                        sb.append(" ").append("   ");
                    }
                    getCentralLine(tile, sb, width, i);
                    if(c == numCols - 1 && i == 3){
                        sb.append(reset).append(" ").append("   ").append(b);
                        b++;
                    }
                }

                sb.append("\n");
            }

            // Bottom row of cells
            for (int c = 0; c < numCols; c++) {
                tile = tiles[r][c];
                if(tile!=null) {
                    String color = tile.getTileColor(); // Tile color

                    sb.append(color); // Add tile color
                    sb.append("   ").append("  └");
                    for (int i = 0; i < width; i++) {
                        sb.append("─");
                    }
                    sb.append("┘");
                }
                else{
                    for (int i = 0; i < width+7; i++) {
                        sb.append(" ");
                    }
                }
            }
            sb.append("\n");
        }
        a = 5;
        sb.append("\n");
        sb.append("      ");
        for(int i = 0; i<numCols; i++){
            sb.append(reset).append(space).append(a).append(space).append("       ");
            a++;
        }
        sb.append("\n\n\n");

        // Add color reset at the end
        sb.append(reset);

        // Print the complete result
        if(playerProxy != null) {
            playerProxy.sendMessage(sb.toString());
        }
    }

    /**
     * Generates the central line content for a tile in the ship display.
     * Handles different line positions within each tile, showing junctions and tile information.
     *
     * @param tile the tile to generate content for
     * @param sb the StringBuilder to append content to
     * @param width the width of the tile display
     * @param i the line number within the tile (0-6)
     */
    private void getCentralLine(Tile tile, StringBuilder sb, int width, int i){
        if(tile!=null) {
            String color = tile.getTileColor(); // Tile color
            sb.append(color); // Add tile color
            sb.append(" │");

            switch (i) {
                case 0:
                    int top = tile.getTopSide().getJunctionConnectors();
                    sb.append("          ").append(top).append("          ");
                    sb.append("│");
                    break;
                case 1:
                    for (int j = 0; j < width; j++) {
                        sb.append(" ");
                    }
                    sb.append("│");
                    break;
                case 2:
                    for (int j = 0; j < width; j++) {
                        sb.append(" ");
                    }
                    sb.append("│");
                    break;

                case 3:
                    int right = tile.getRightSide().getJunctionConnectors();
                    int left = tile.getLeftSide().getJunctionConnectors();
                    String center = tile.getTileName();
                    sb.append(left).append(center).append(right);
                    sb.append("│");
                    break;

                case 4:
                    for (int j = 0; j < width; j++) {
                        sb.append(" ");
                    }
                    sb.append("│");
                    break;

                case 5:
                    for (int j = 0; j < width; j++) {
                        sb.append(" ");
                    }
                    sb.append("│");
                    break;

                case 6:
                    int bottom = tile.getBottomSide().getJunctionConnectors();
                    sb.append("          ").append(bottom).append("          ");
                    sb.append("│");
                    break;
            }
        }
        else{
            for (int x = 0; x < width+3; x++) {
                sb.append(" ");
            }
        }
    }

    /**
     * Gets the tiles array representing the ship layout.
     *
     * @return a 2D array of tiles representing the ship structure
     */
    public Tile[][] getTiles() {
        return tiles;
    }

    /**
     * Chooses a sub-ship by removing all tiles except those connected to the specified sub-ship radix.
     * Uses DFS to identify connected components and removes tiles not connected to the chosen sub-ship.
     *
     * @param index the index of the sub-ship radix to keep
     * @return a list of positions that were removed from the ship
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    public List<Position> chooseSubShip(int index) throws IndexOutOfBoundsException {
        if(index < 0 || index > subShipRadix.size()){
            throw new IndexOutOfBoundsException();
        }

        int[][] visitedPos = new int[tiles.length][tiles[0].length];
        for (int i = 0; i < tiles.length; i++){
            for (int j = 0; j < tiles[i].length; j++){
                visitedPos[i][j] = 0;
            }
        }

        for(int h = 0; h < subShipRadix.size(); h++){
            if(h != index){
                visitSubShipDFS(visitedPos, subShipRadix.get(h).getX(), subShipRadix.get(h).getY());
            }
        }
        List<Position> toBeRemoved = new ArrayList<>();
        for (int i = 0; i < tiles.length; i++){
            for (int j = 0; j < tiles[i].length; j++){
                if(visitedPos[i][j] == 1){
                    Tile t = tiles[i][j];
                    try {
                        addToDestroyed(t);
                        t.removeFromShip(this);

                        toBeRemoved.add(new Position(i, j));
                    }catch (Exception e){
                        System.out.println("This statement is unreachable!!");
                    }
                }
            }
        }
        return toBeRemoved;
    }

    /**
     * Calculates the total points from boxes in cargo holds.
     * Points are based on box colors: red=4, yellow=3, green=2, blue=1.
     * If the ship is destroyed, points are halved (rounded up).
     *
     * @param isAlive whether the ship is still alive
     * @return the total box points
     */
    public int getBoxPoints(boolean isAlive){
        AtomicInteger boxPoints = new AtomicInteger();
        boxPoints.set(0);

        cargoHolds.forEach((ch, position) -> {
            boxPoints.addAndGet(ch.getCargoHoldPoints());
        });

        restrictedCargoHolds.forEach((rch, position) -> {
            boxPoints.addAndGet(rch.getCargoHoldPoints());
        });

        int points = boxPoints.get();

        if(!isAlive){           // If dead, take half points (rounded up)
            if(points%2 != 0){
                points = (points+1)/2;
            }
            else{
                points = points/2;
            }
        }

        return points;
    }

    /**
     * Adds a box to the available boxes list and notifies listeners of the update.
     *
     * @param box the box to add to available boxes
     */
    private void addToAvailableBoxes(Box box){
        availableBoxes.add(box);
        List<BoxType> clientAvailableBoxes = new ArrayList<>();
        for(Box avBox : availableBoxes){
            clientAvailableBoxes.add(avBox.getType());
        }
        if(listener != null){
            listener.accept(new ClientCommandUpdateAvailableBoxes(clientAvailableBoxes));
        }
    }

    /**
     * Removes a box from the available boxes list at the specified index and notifies listeners.
     *
     * @param index the index of the box to remove
     * @return the removed box
     */
    private Box removeFromAvailableBoxes(int index){
        Box removed = availableBoxes.remove(index);
        List<BoxType> clientAvailableBoxes = new ArrayList<>();
        for(Box avBox : availableBoxes){
            clientAvailableBoxes.add(avBox.getType());
        }
        if(listener != null){
            listener.accept(new ClientCommandUpdateAvailableBoxes(clientAvailableBoxes));
        }
        return removed;
    }


}