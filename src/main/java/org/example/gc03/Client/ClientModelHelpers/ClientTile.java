package org.example.gc03.Client.ClientModelHelpers;

import javafx.scene.image.ImageView;
import org.example.gc03.Client.Views.TUI.Components.TUIBuffer;
import org.example.gc03.Client.Views.TUI.ViewTUI;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.Junction;
import org.example.gc03.Model.Orientation;
import org.example.gc03.Model.Tiles.ShieldGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a client-side tile in the game, containing information about spaceship components
 * and their visual representation in the Text User Interface (TUI).
 *
 * <p>A ClientTile encapsulates various properties of a game tile including its type, orientation,
 * junctions, cargo capacity, power systems, and crew/alien occupancy. It provides methods for
 * rendering the tile in a text-based interface with appropriate visual symbols and colors.</p>
 *
 * <p>Supported tile types include:</p>
 * <ul>
 * <li>BatteryComponent - Power storage with battery indicators</li>
 * <li>CargoHold/RestrictedCargoHold - Storage areas with colored boxes</li>
 * <li>Cabin - Living cabin for crew and aliens</li>
 * <li>Engine/DoubleEngine - Propulsion systems</li>
 * <li>Cannon/DoubleCannon - Weapon systems</li>
 * <li>LifeSupportSystem - Environmental control with alien type support</li>
 * <li>ShieldGenerator - Defensive systems with directional indicators</li>
 * <li>StructuralModule - Basic structural components</li>
 * </ul>
 *
 */
public class ClientTile {
    /** Unique identifier for this tile */
    private int tileID;

    /** Current orientation of the tile (TOP, RIGHT, BOTTOM, LEFT) */
    private Orientation orientation;

    /** File path for the tile's visual asset */
    private String path;

    /** Type of the tile (e.g., "BatteryComponent", "Cannon", etc.) */
    private String type;

    /** List of junctions on each side of the tile */
    private List<Junction> junctions;

    /** List of box types stored in cargo holds */
    private List<BoxType> boxes;

    /** Number of batteries for power components */
    private Integer batteries;

    /** Number of charged batteries inside battery components */
    private int chargedBatteries;

    /** Storage capacity for cargo holds */
    private Integer size;

    /** Type of alien supported by life support systems */
    private String alienType;

    /** Color identifier for tile rendering */
    private String colour;

    /** Flag indicating presence of purple alien */
    private boolean purpleAlien;

    /** Flag indicating presence of yellow alien */
    private boolean yellowAlien;

    /** Number of human crew members */
    private int humanCrew;
    private int batteriesOn;

    /**
     * Constructs a fully specified ClientTile with all properties.
     *
     * @param tileID unique identifier for the tile
     * @param path file path for the tile's visual asset
     * @param type type of the tile component
     * @param junctions list of junctions on the tile's sides
     * @param batteries number of batteries for power components
     * @param size storage capacity for cargo holds
     * @param alienType type of alien supported by life support
     * @param colour color identifier for rendering
     */
    public ClientTile(int tileID, String path, String type, List<Junction> junctions, Integer batteries, Integer size, String alienType, String colour) {
        this.tileID = tileID;
        this.path = path;
        this.type = type;
        this.junctions = junctions;
        this.boxes = new ArrayList<>();
        this.batteries = batteries;
        this.size = size;
        this.alienType = alienType;
        this.orientation = Orientation.TOP;
        this.colour = colour;

        this.yellowAlien = false;
        this.purpleAlien = false;
        this.humanCrew = 0;
    }

    /**
     * Constructs a basic ClientTile with only ID and path, using default values for other properties.
     *
     * @param tileID unique identifier for the tile
     * @param path file path for the tile's visual asset
     */
    public ClientTile(int tileID, String path) {
        this(tileID, path, null, null, null, null, null, null);
    }

    /**
     * Gets the unique identifier of this tile.
     *
     * @return the tile ID
     */
    public int getTileID() {return tileID;}

    /**
     * Gets the file path for the tile's visual asset.
     *
     * @return the file path
     */
    public String getPath() {return path;}

    /**
     * Gets the type of this tile component.
     *
     * @return the tile type
     */
    public String getType() { return type; }

    /**
     * Sets the type of this tile component.
     *
     * @param type the new tile type
     */
    public void setType(String type) { this.type = type; }

    /**
     * Gets the current orientation of the tile.
     *
     * @return the orientation
     */
    public Orientation getOrientation() {return orientation;}

    /**
     * Gets the storage capacity of cargo holds.
     *
     * @return the storage size, or null if not applicable
     */
    public Integer getSize() { return size; }

    /**
     * Gets the number of batteries for power components.
     *
     * @return the battery count, or null if not applicable
     */
    public Integer getBatteries() { return batteries; }

    /**
     * Gets the list of junctions on this tile.
     *
     * @return the junction list
     */
    public List<Junction> getJunctions() { return junctions; }

    /**
     * Sets the unique identifier of this tile.
     *
     * @param tileID the new tile ID
     */
    public void setTileID(int tileID) {this.tileID = tileID;}

    /**
     * Sets the orientation of this tile.
     *
     * @param orientation the new orientation
     */
    public void setOrientation(Orientation orientation){this.orientation = orientation;}

    /**
     * Sets the file path for the tile's visual asset.
     *
     * @param path the new file path
     */
    public void setPath(String path) {this.path = path;}

    /**
     * Gets the alien type supported by life support systems.
     *
     * @return the alien type
     */
    public String getAlienType() { return alienType; }

    /**
     * Rotates the junction list to match the current tile orientation.
     *
     * @param junctions the original junction list
     * @param orientation the current orientation
     * @return a new list with junctions arranged clockwise from the top
     */
    private List<Junction> getJunctionsClockwise(List<Junction> junctions, Orientation orientation) {
        if(junctions != null) {
            List<Junction> junctionsClockwise = new ArrayList<>();
            junctionsClockwise.add(junctions.get(orientation.ordinal()));
            junctionsClockwise.add(junctions.get((1 + orientation.ordinal()) % 4));
            junctionsClockwise.add(junctions.get((2 + orientation.ordinal()) % 4));
            junctionsClockwise.add(junctions.get((3 + orientation.ordinal()) % 4));
            return junctionsClockwise;
        }
        return junctions;
    }

    /**
     * Generates a text-based visual representation of the tile for the TUI.
     *
     * <p>Creates a rectangular representation with:</p>
     * <ul>
     * <li>Junction symbols on each side</li>
     * <li>Component-specific content in the center</li>
     * <li>Additional visual elements like batteries, cargo boxes, crew indicators</li>
     * <li>Appropriate colors and special symbols</li>
     * </ul>
     *
     * @param targetWidth the desired width of the representation
     * @param targetHeight the desired height of the representation
     * @return a formatted string representing the tile
     */
    public String getTuiRepresentation(int targetWidth, int targetHeight) {
        List<Junction> junctionsClockwise = getJunctionsClockwise(junctions, orientation);
        String RESET = "\u001B[0m";

        if (targetWidth <= 2 || targetHeight <= 2) {
            return centerContent(getCenterContent(), targetWidth, targetHeight);
        }

        int width = targetWidth-2;
        int height = targetHeight-2;
        StringBuilder sb = new StringBuilder();

        //middle rows of the rectangle
        for (int i = 0; i < height; i++) {
            sb.append(colour);

            if (i == 0) {
                String topStr;
                Junction top = junctionsClockwise.getFirst();
                if(top == Junction.CANNON || top == Junction.ENGINE){
                    topStr = getSpecialJunction("top", type.toLowerCase().contains("double") ? 2:1);
                } else {
                    topStr = String.valueOf(top.getJunctionConnectors());
                }
                sb.append(centerJunctionOnSide(topStr, topStr.length() == 2 ? width-1 : width));
            }
            else if (i == height - 1) {
                String bottomStr;
                Junction bottom = junctionsClockwise.get(2);
                if(bottom == Junction.CANNON || bottom == Junction.ENGINE){
                    bottomStr = getSpecialJunction("bottom", type.toLowerCase().contains("double") ? 2:1);
                } else {
                    bottomStr = String.valueOf(bottom.getJunctionConnectors());
                }
                sb.append(centerJunctionOnSide(bottomStr, bottomStr.length() == 2 ? width-1 : width));
            }
            else if (i == (height + 1) / 2 - 1) { // middle row (rounded up)
                Junction left = junctionsClockwise.get(3);
                Junction right = junctionsClockwise.get(1);
                String leftStr;
                String rightStr;
                if(left == Junction.CANNON || left == Junction.ENGINE){
                    leftStr = getSpecialJunction("left", type.toLowerCase().contains("double") ? 2:1);
                } else {
                    leftStr = String.valueOf(left.getJunctionConnectors());
                }
                if(right == Junction.CANNON || right == Junction.ENGINE){
                    rightStr = getSpecialJunction("right", type.toLowerCase().contains("double") ? 2:1);
                } else {
                    rightStr = String.valueOf(right.getJunctionConnectors());
                }

                String centerContent = getCenterContent();

                String extraOnCenterRow = getExtraContentForCenterRow();
                if (!extraOnCenterRow.isEmpty()) {
                    int extraPosition = getExtraContentPosition(); // 0 = left, 1 = right

                    if (extraPosition == 0) {
                        centerContent = extraOnCenterRow + " " + centerContent;
                    } else if(extraPosition == 1) {
                        centerContent = centerContent + " " + extraOnCenterRow;
                    }
                }

                //truncate content if too long (leave space for side junctions)
                int availableSpace = width - 2; // -2 for left and right junction
                if(leftStr.length() == 2 || rightStr.length() == 2){
                    availableSpace--;
                }
                if (centerContent.length() > availableSpace - 2) {
                    if(availableSpace > 5){
                        centerContent = centerContent.substring(0, availableSpace - 5) + "...";
                    }
                    else{
                        centerContent = centerContent.charAt(0) + "...";
                    }
                }

                String paddedContent = centerString(centerContent, availableSpace);
                sb.append(leftStr).append(paddedContent).append(rightStr);
            }
            else {
                //rows for extra content
                String rowContent = getRowContent(i, height, width);
                sb.append(rowContent);
            }

        }



        return sb.toString();
    }

    /**
     * Generates special junction symbols for cannon and engine components.
     *
     * @param orientation the direction of the junction ("top", "bottom", "left", "right")
     * @param quantity the number of symbols to repeat (1 for single, 2 for double)
     * @return the appropriate directional symbol(s)
     */
    private String getSpecialJunction(String orientation, int quantity){
        return switch (orientation) {
            case "top" -> ("^".repeat(quantity));
            case "bottom" -> ("v".repeat(quantity));
            case "left" -> ("<".repeat(quantity));
            case "right" -> (">".repeat(quantity));
            default -> "";
        };
    }

    /**
     * Generates content for a specific row in the tile representation.
     *
     * @param currentRow the current row being processed
     * @param totalHeight the total height of the tile
     * @param width the width available for content
     * @return the content string for this row
     */
    private String getRowContent(int currentRow, int totalHeight, int width) {
        int centerRow = (totalHeight + 1) / 2 - 1; //middle row (rounded up)

        //row above or under the center
        if (currentRow == centerRow - 1) {
            return getExtraContentAboveCenter(width);
        }
        if (currentRow == centerRow + 1) {
            return getExtraContentBelowCenter(width);
        }

        return " ".repeat(width);
    }

    /**
     * Gets the color code for the tile border based on its type.
     *
     * @return the TUI color constant for this tile type
     */
    public short getSideColor(){
        return switch (type) {
            case "BatteryComponent", "ShieldGenerator" -> TUIBuffer.FG_GREEN;
            case "CargoHold", "Cannon", "DoubleCannon" -> TUIBuffer.FG_MAGENTA;
            case "RestrictedCargoHold" -> TUIBuffer.FG_CYAN;
            case "Engine", "DoubleEngine" -> TUIBuffer.FG_YELLOW;
            case "LifeSupportSystem" -> getSideLSSColor();
            case "StructuralModule" -> TUIBuffer.FG_WHITE;
            case "Cabin" -> getSideCabinColor();
            default -> TUIBuffer.FG_WHITE;
        };
    }

    /**
     * Gets the color for Life Support System tiles based on alien type.
     *
     * @return the appropriate color for the LSS alien type
     */
    private short getSideLSSColor(){
        if(alienType == "YELLOW"){
            return TUIBuffer.FG_YELLOW;
        } else if(alienType == "PURPLE"){
            return TUIBuffer.FG_MAGENTA;
        }
        return TUIBuffer.FG_WHITE;
    }

    /**
     * Gets the color for Cabin tiles if they are central ones.
     *
     * @return the appropriate color for the cabin
     */
    private short getSideCabinColor(){
        return switch(colour){
            case "\u001B[34m" -> TUIBuffer.FG_BLUE;
            case "\u001B[31m" -> TUIBuffer.FG_RED;
            case "\u001B[33m" -> TUIBuffer.FG_YELLOW;
            case "\u001B[32m" -> TUIBuffer.FG_GREEN;
            default -> TUIBuffer.FG_WHITE;

        };
    }

    /**
     * Generates extra content to display below the center row.
     * This includes batteries, cargo boxes, crew indicators, and component-specific symbols.
     *
     * @param width the available width for content
     * @return the formatted content string with appropriate colors and symbols
     */
    private String getExtraContentBelowCenter(int width) {
        String RED = "\u001B[31m";
        String GREEN = "\u001B[32m";
        String BLUE = "\u001B[34m";
        String YELLOW = "\u001B[33m";
        String RESET = "\u001B[0m";
        String PURPLE = "\u001B[35m";
        int lengthToCenter = width;
        StringBuilder content = new StringBuilder();

        // Shield Generator
        if (type.equals("ShieldGenerator")) {
            if (orientation == Orientation.BOTTOM || orientation == Orientation.LEFT) {
                return centerString("v", width);
            }
        }

        /*//Cannon - Engine
        if (type.equals("Cannon") || type.equals("DoubleCannon") || type.equals("Engine") || type.equals("DoubleEngine")) {
            if (junctions.get(2) == Junction.CANNON || junctions.get(2) == Junction.ENGINE) {
                return centerString("v", width);
            }
        }*/

        //Battery
        if (type.equals("BatteryComponent") && batteries != null && batteries > 0) {
            //content.append(GREEN);
            for(int i=0; i<chargedBatteries; i++){
                content.append("⬮");
            }
            for (int i = 0; i < batteries-chargedBatteries; i++) {
                content.append("⬯");
            }
            //content.append(RESET);
            return centerString(content.toString(), width);
        }


        //Cabin
        if (type.equals("Cabin")) {
            if(purpleAlien){
                content.append(PURPLE).append("■").append(RESET);
                lengthToCenter += PURPLE.length() + RESET.length();
            }

            if(yellowAlien){
                content.append(YELLOW).append("■").append(RESET);
                lengthToCenter += PURPLE.length() + RESET.length();
            }

            if(humanCrew > 0){
                for(int i=humanCrew; i>0; i--) {
                    content.append("■");
                    lengthToCenter = width;
                }
            }


            return centerString(content.toString(), lengthToCenter);
        }

        //CargoHold and RestrictedCargoHold
        if ((type.equals("CargoHold") || type.equals("RestrictedCargoHold")) && size != null && size > 0) {
            StringBuilder boxes = new StringBuilder();
            lengthToCenter = width;
            for (int i = 0; i < size; i++) {
                if (this.boxes != null && i < this.boxes.size() && this.boxes.get(i) != null) {
                    BoxType box = this.boxes.get(i);
                    String color = getBoxColor(box);
                    boxes.append(color).append("■").append(RESET);
                    lengthToCenter += color.length() + RESET.length();
                } else {
                    boxes.append("□"); //empty
                }
            }
            return centerString(boxes.toString(), lengthToCenter);
        }

        //Life Support System - alien type
        if (type.equals("LifeSupportSystem") && alienType != null && !alienType.isEmpty()) {
            return centerString("(" + alienType + ")", width);
        }

        return " ".repeat(width);
    }

    /**
     * Generates extra content to display above the center row.
     * Currently handles shield generator directional indicators.
     *
     * @param width the available width for content
     * @return the formatted content string
     */
    private String getExtraContentAboveCenter(int width) {
        String RED = "\u001B[31m";
        String GREEN = "\u001B[32m";
        String BLUE = "\u001B[34m";
        String YELLOW = "\u001B[33m";
        String RESET = "\u001B[0m";

        StringBuilder content = new StringBuilder();

        // Shield Generator
        if (type.equals("ShieldGenerator")) {
            if (orientation == Orientation.TOP || orientation == Orientation.RIGHT) {
                content.append(centerString("^", width));
                return content.toString();
            }
        }

        return " ".repeat(width);
    }

    /**
     * Gets the ANSI color code for a specific box type.
     *
     * @param boxType the type of box
     * @return the ANSI color escape sequence
     */
    private String getBoxColor(BoxType boxType) {
        String RED = "\u001B[31m";
        String GREEN = "\u001B[32m";
        String BLUE = "\u001B[34m";
        String YELLOW = "\u001B[33m";
        String RESET = "\u001B[0m";

        return switch (boxType) {
            case RED -> RED;
            case GREEN -> GREEN;
            case BLUE -> BLUE;
            case YELLOW -> YELLOW;
            default -> "";
        };
    }

    /**
     * Gets the display text for the center of the tile based on its type.
     *
     * @return the center content string
     */
    private String getCenterContentSymbols() {
        return switch (this.type) {
            case "BatteryComponent" -> "\uD83D\uDD0B";
            case "RestrictedCargoHold" -> "\uD83D\uDCE6";
            case "CargoHold" -> "\uD83D\uDCE6";
            case "Cabin" -> "\uD83C\uDFE0";
            case "StructuralModule" -> "\uD83E\uDDF1";
            case "Engine" -> "\uD83C\uDF00";
            case "DoubleEngine" -> "\uD83D\uDCA5";
            case "Cannon" -> "\uD83D\uDD2B";
            case "DoubleCannon" -> "↠";
            case "LifeSupportSystem" -> "\uD83D\uDC93";
            case "ShieldGenerator" -> "\uD83D\uDEE1\uFE0F";
            default -> type;
        };
    }

    private String getCenterContentSymbol() {
        return switch (this.type) {
            case "BatteryComponent" -> "☇";
            case "RestrictedCargoHold" -> "▣";
            case "CargoHold" -> "▢";
            case "Cabin" -> "⌂";
            case "StructuralModule" -> "▓";
            case "Engine" -> "▷";
            case "DoubleEngine" -> "⋙";
            case "Cannon" -> "↣";
            case "DoubleCannon" -> "↠";
            case "LifeSupportSystem" -> "♥";
            case "ShieldGenerator" -> "⛨";
            default -> type;
        };
    }

    private String getCenterContent() {
        return switch (this.type) {
            case "BatteryComponent" -> "Battery";
            case "RestrictedCargoHold" -> "R.Cargo";
            case "CargoHold" -> "Cargo";
            case "Cabin" -> "Cabin";
            case "StructuralModule" -> "Structure";
            case "Engine" -> "Engine";
            case "DoubleEngine" -> "Dbl Engine";
            case "Cannon" -> "Cannon";
            case "DoubleCannon" -> "Dbl Cannon";
            case "LifeSupportSystem" -> "Life Supp";
            case "ShieldGenerator" -> "Shield";
            default -> type;
        };
    }

    /**
     * Centers a string within a specified width, padding with spaces.
     *
     * @param content the string to center
     * @param width the target width
     * @return the centered string, truncated if necessary
     */
    private String centerString(String content, int width) {
        if (content.length() >= width) {
            return content.substring(0, width);
        }

        int leftPadding = (width - content.length()) / 2;
        int rightPadding = width - content.length() - leftPadding;

        return " ".repeat(leftPadding) + content + " ".repeat(rightPadding);
    }

    /**
     * Centers a junction symbol on a side of the tile.
     *
     * @param junction the junction symbol(s) to center
     * @param width the available width
     * @return a string with the junction centered and padded with spaces
     */
    private String centerJunctionOnSide(String junction, int width) {
        int junctionPos = width / 2;
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < width; i++) {
            if (i == junctionPos) {
                result.append(junction);
            } else {
                result.append(" ");
            }
        }

        return result.toString();
    }

    /**
     * Gets extra content to display on the center row (side arrows for shields).
     *
     * @return directional symbols or empty string
     */
    private String getExtraContentForCenterRow() {
        //side arrows for shield
        if (type.equals("ShieldGenerator")) {
            return switch (orientation) {
                case TOP -> ">"; //covers top-right sides
                case RIGHT -> "<"; //covers right-bottom sides
                case BOTTOM -> "<"; //cover bottom-left sides
                case LEFT -> ">"; //cover left-top sides
            };
        }

        /*//arrows pointing to special junctions for cannon and engine
        if (type.equals("Cannon") || type.equals("DoubleCannon") || type.equals("Engine") || type.equals("DoubleEngine")) {
            StringBuilder arrows = new StringBuilder();

            //check each side for special junctions
            if (hasSpecialJunction("left")) {
                arrows.append(" ").append(getArrowForDirection("left"));
            }
            if (hasSpecialJunction("right")) {
                arrows.append(" ").append(getArrowForDirection("right"));
            }
            return arrows.toString().trim();
        }*/

        return "";
    }

    /**
     * Gets the directional arrow for a specific side based on junction type.
     *
     * @param side the side direction ("top", "right", "bottom", "left")
     * @return the appropriate arrow symbol
     */
    private String getArrowForDirection(String side) {
        Junction junction = getJunctionForSide(side);

        if (junction == null) return "";

        //only for cannon and engine junction
        String arrow = "";
        if (junction == Junction.CANNON || junction == Junction.ENGINE) {
            switch (side){
                case "top":
                    return arrow;
                case "right":
                    return ">";
                case "bottom":
                    return "v";
                case "left":
                    return "<";
                default:
                    return "";
            }
        }
        //TODO: arrow = "^^"; // Double arrow for doublecannon or doubleengine

        return "";
    }

    /**
     * Checks if a specific side has a special junction (cannon or engine).
     *
     * @param side the side to check ("top", "right", "bottom", "left")
     * @return true if the side has a special junction
     */
    private boolean hasSpecialJunction(String side) {
        int i = switch (side) {
            case "top" -> 0;
            case "right" -> 1;
            case "bottom" -> 2;
            case "left" -> 3;
            default -> 0;
        };
        Junction junction = getJunctionsClockwise(junctions, orientation).get(i);
        return junction == Junction.CANNON || junction == Junction.ENGINE;
    }

    /**
     * Gets the junction for a specific side of the tile.
     *
     * @param side the side to get the junction for
     * @return the junction on that side
     */
    private Junction getJunctionForSide(String side) {
        int i = switch (side) {
            case "top" -> 0;
            case "right" -> 1;
            case "bottom" -> 2;
            case "left" -> 3;
            default -> 0;
        };

        Junction junction = getJunctionsClockwise(junctions, orientation).get(i);
        return junction;
    }

    /**
     * Determines the position for extra content on the center row.
     *
     * @return 0 for left position, 1 for right position, 2 for default
     */
    private int getExtraContentPosition() {
        //for cannon/engine: depends on the junction position
        if(hasSpecialJunction("left")) {
            return 0;
        } else if(hasSpecialJunction("right")) {
            return 1;
        }
        //for shield: depends on orientation
        else if (type.equals("ShieldGenerator")) {
            return (orientation == Orientation.RIGHT || orientation == Orientation.BOTTOM) ? 0:1;
        }

        return 2; //never reached
    }

    /**
     * Centers content within a specified rectangular area.
     *
     * @param content the content to center
     * @param targetWidth the target width
     * @param targetHeight the target height
     * @return the centered content with appropriate padding
     */
    private String centerContent(String content, int targetWidth, int targetHeight) {
        if (targetWidth <= 0 || targetHeight <= 0) return content;

        //truncate content if too long
        if (content.length() > targetWidth) {
            content = content.substring(0, targetWidth - 3) + "...";
        }

        //calculate horizontal padding
        int horizontalPadding = Math.max(0, (targetWidth - content.length()) / 2);

        StringBuilder result = new StringBuilder();

        //add vertical padding (top)
        int verticalPadding = Math.max(0, (targetHeight - 1) / 2);
        for (int i = 0; i < verticalPadding; i++) {
            result.append(" ".repeat(targetWidth));
        }

        //add horizontal padding and content
        result.append(" ".repeat(horizontalPadding))
                .append(content)
                .append(" ".repeat(Math.max(0, targetWidth - horizontalPadding - content.length())));

        //add vertical padding (bottom)
        for (int i = 0; i < verticalPadding; i++) {
            result.append("\n").append(" ".repeat(targetWidth));
        }

        return result.toString();
    }

    /**
     * Sets the alien occupant of this tile (for cabins and life support systems).
     * Clears any existing crew assignments.
     *
     * @param alienType the type of alien to place on this tile
     */
    public void setAlien(AlienType alienType){
        purpleAlien = false;
        yellowAlien = false;
        humanCrew = 0;

        if(alienType.equals(AlienType.PURPLE)){
            purpleAlien = true;
        }
        if(alienType.equals(AlienType.YELLOW)){
            yellowAlien = true;
        }
    }

    /**
     * Sets the number of human crew members on this tile.
     * Clears any existing alien assignments.
     *
     * @param human the number of human crew members
     */
    public void setHumanCrew(int human){
        yellowAlien = false;
        purpleAlien = false;
        humanCrew = human;
    }

    /**
     * Sets the boxes stored in cargo holds.
     *
     * @param b array of box types to store
     */
    public void setBox(BoxType[] b){
        boxes.clear();
        for(BoxType bt : b){
            boxes.add(bt);
        }
    }

    /**
     * Gets the list of boxes stored in cargo holds.
     * Note: Parameter is unused, appears to be a method signature error.
     *
     * @param b unused parameter
     * @return the list of stored boxes
     */
    public List<BoxType> getBox(BoxType[] b){
        return boxes;
    }

    /**
     * Updates the state of batteries
     * @param chargedBatteries quantity of battery charged
     */
    public void updateBatteries(int chargedBatteries){
        this.chargedBatteries = chargedBatteries;
    }

    /**
     * Determines equality based on tile ID and orientation.
     *
     * @param o the object to compare
     * @return true if the objects are equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ClientTile that = (ClientTile) o;
        return tileID == that.tileID && orientation == that.orientation;
    }

    /**
     * Generates hash code based on tile ID only.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(tileID);
    }
}