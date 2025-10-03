package org.example.gc03.Client.ClientModelHelpers;
import org.example.gc03.Model.Cards.CardBuilder;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Junction;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Factory class for building ClientTile objects from JSON configuration files.
 *
 * <p>This class provides static methods to parse JSON tile and create
 * corresponding ClientTile instances with appropriate properties and visual styling.
 * It handles the deserialization of tile data including type, junctions, batteries,
 * size, and alien type specifications.</p>
 *
 * <p>Expected JSON structure:</p>
 * <pre>
 * {
 *   "tiles": [
 *     {
 *       "image": "path/to/image.png",
 *       "type": "BatteryComponent" | ecc.,
 *       "junctions": ["UNIVERSAL", "DOUBLE", "SMOOTH", "SINGLE"],
 *       "batteries": x,
 *       "size": y,
 *       "alientype": "YELLOW" | "PURPLE"
 *     }
 *   ]
 * }
 * </pre>
 *
 * <p>The builder automatically assigns ANSI color codes based on tile types for
 * consistent visual representation in text-based interfaces.</p>
 *
 */
public class ClientTileBuilder {

    /**
     * Builds a list of ClientTile objects from a JSON configuration file.
     *
     * <p>Parses the specified JSON file and creates ClientTile instances for each
     * tile definition found. The method handles both required and optional fields
     * gracefully, using null values for missing optional properties.</p>
     *
     * <p>Required JSON fields per tile:</p>
     * <ul>
     * <li><code>image</code> - Path to the tile's image asset</li>
     * <li><code>type</code> - Type of the tile component</li>
     * <li><code>junctions</code> - Array of junction types (SMOOTH, SINGLE, DOUBLE, UNIVERSAL)</li>
     * </ul>
     *
     * <p>Optional JSON fields per tile:</p>
     * <ul>
     * <li><code>batteries</code> - Number of batteries for power components</li>
     * <li><code>size</code> - Storage capacity for cargo holds</li>
     * <li><code>alientype</code> - Type of alien supported by life support systems</li>
     * </ul>
     *
     * @param resourcePath the path to the JSON file containing tile definitions
     * @return a list of ClientTile objects created from the JSON data, or an empty list if parsing fails
     *
     * @throws RuntimeException if the file cannot be read or contains invalid JSON
     *
     * @see #getTileColor(String, boolean, Color)
     * @see ClientTile#ClientTile(int, String, String, List, Integer, Integer, String, String)
     */
    public static List<ClientTile> build(String resourcePath) {
        ArrayList<ClientTile> tiles = new ArrayList<>();

        try {

            InputStream inputStream = CardBuilder.class.getResourceAsStream(resourcePath);

            if (inputStream == null) {
                String errorMessage = "[ERROR]: Resource not found on classpath: " + resourcePath;
                System.err.println(errorMessage);
                throw new RuntimeException(errorMessage);
            }
            String text = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            inputStream.close();
            JSONObject obj = new JSONObject(text);
            JSONArray arr = obj.getJSONArray("tiles");

            for (int i = 0; i < arr.length(); i++) {
                JSONObject tileJson = arr.getJSONObject(i);

                String imgPath = tileJson.getString("image");
                String type = tileJson.getString("type");

                List<Junction> junctions = new ArrayList<>();
                if (tileJson.has("junctions")) {
                    JSONArray junctionsArray = tileJson.getJSONArray("junctions");
                    for (int j = 0; j < junctionsArray.length(); j++) {
                        junctions.add(Junction.valueOf(junctionsArray.getString(j).toUpperCase()));
                    }
                }

                // Extract optional fields with null defaults
                Integer batteries = tileJson.has("batteries") ? tileJson.getInt("batteries") : null;
                Integer size = tileJson.has("size") ? tileJson.getInt("size") : null;
                String alienType = tileJson.has("alientype") ? tileJson.getString("alientype") : null;

                ClientTile tile = new ClientTile(i, imgPath, type, junctions, batteries, size, alienType, getTileColor(type, false, null));
                tiles.add(tile);
            }
        } catch (Exception e) {
            System.err.println("[ERROR]: TILE BUILDER FAILED TO PARSE JSON: " + e.getMessage());
            e.printStackTrace();
            // Return empty list rather than crashing the application
        }
        return tiles;
    }

    /**
     * Determines the ANSI color code for a tile based on its type.
     *
     * <p>Assigns consistent colors to different tile categories for visual
     * differentiation in text-based interfaces:</p>
     *
     * <ul>
     * <li><strong>Green</strong>: BatteryComponent, ShieldGenerator</li>
     * <li><strong>Magenta</strong>: RestrictedCargoHold, Cannon, DoubleCannon</li>
     * <li><strong>Cyan</strong>: CargoHold</li>
     * <li><strong>White</strong>: Cabin, LifeSupportSystem, StructuralModule</li>
     * <li><strong>Yellow</strong>: Engine, DoubleEngine</li>
     * <li><strong>Reset </strong>: Unknown or default types</li>
     * </ul>
     *
     * @param type the type string of the tile (case-sensitive)
     * @param center true if the tile is a central one
     * @param playerColor the color of the player (to get the color of his central cabin)
     * @return the ANSI escape sequence for the appropriate color
     *
     * @see ClientTile#getSideColor()
     */
    public static String getTileColor(String type, boolean center, Color playerColor) {
        return switch (type) {
            case "BatteryComponent", "ShieldGenerator" -> "\u001B[32m";
            case "CargoHold", "Cannon", "DoubleCannon" -> "\u001B[35m";
            case "RestrictedCargoHold" -> "\u001B[36m";
            case "LifeSupportSystem", "StructuralModule" -> "\u001B[37m";
            case "Engine", "DoubleEngine" -> "\u001B[33m";
            case "Cabin" -> getCabinColor(center, playerColor);
            default -> "\u001B[0m";
        };
    }

    /**
     * Determines the ANSI color code for a cabin based on if it is the central one or not.
     **
     * @param center true if the cabin is a central one
     * @param playerColor the color of the player (to get the color of his central cabin)
     * @return the ANSI escape sequence for the appropriate color
     *
     */
    public static String getCabinColor(boolean center, Color playerColor) {
        if (center) {
            return switch (playerColor) {
                case BLUE -> "\u001B[34m";
                case RED -> "\u001B[31m";
                case YELLOW -> "\u001B[33m";
                case GREEN -> "\u001B[32m";
            };
        }
        else{
            return "\u001B[37m";
        }
    }

}

