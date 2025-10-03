package org.example.gc03.Model.Tiles;
import org.example.gc03.Model.AlienType;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Cards.CardBuilder;
import org.example.gc03.Model.Junction;
import org.json.*;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Utility class responsible for parsing a JSON file and building a list of {@link Tile} objects.
 * <p>
 * The class reads the JSON structure, validates the tile type and its parameters,
 * and instantiates the corresponding Tile subclass based on the provided data.
 * <p>
 * If any invalid value is found (e.g., incorrect junctions, out-of-range parameters),
 * an {@link InvalidArgumentException} is thrown and the program exits with an error message.
 *
 * @see org.example.gc03.Model.Tiles.Tile
 */
public class TileBuilder {

    /**
     * Set of valid junction names, used to validate input from the JSON file.
     * Derived from the names of the {@link Junction} enum constants.
     */
    private static final Set<String> junctionValues = Arrays.stream(Junction.values()).map(Enum::name).collect(Collectors.toSet());

    /**
     * Converts a string to a corresponding {@link Junction} enum value.
     *
     * @param junction the name of the junction
     * @return the matching Junction enum
     * @throws IllegalArgumentException if the junction name is invalid
     */
    private static Junction getJunction(String junction){
        return Junction.valueOf(junction.toUpperCase());
    }

    /**
     * Builds a list of Tile objects by reading and parsing a JSON file.
     * <p>
     * Validates tile types, junction values, and specific parameters (e.g., battery count, cargo hold size).
     * On error, prints the issue and terminates the program.
     *
     * @param file the path to the JSON file
     * @return a list of parsed Tile objects
     */
    public static List<Tile> build (String file) {
        ArrayList<Tile> tiles = new ArrayList<>();

        try{

            InputStream inputStream = TileBuilder.class.getResourceAsStream(file);

            if (inputStream == null) {
                String errorMessage = "[ERROR]: Resource not found on classpath: " + file;
                System.err.println(errorMessage);
                throw new RuntimeException(errorMessage);
            }

            String text = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            inputStream.close();
            JSONObject obj = new JSONObject(text);
            JSONArray arr = obj.getJSONArray("tiles");
            int index = 0;
            for(int i = 0; i < arr.length(); i++){
                String name = arr.getJSONObject(i).getString("type");
                String topStr = String.valueOf(arr.getJSONObject(i).getJSONArray("junctions").get(0));
                String rightStr = String.valueOf(arr.getJSONObject(i).getJSONArray("junctions").get(1));
                String bottomStr = String.valueOf(arr.getJSONObject(i).getJSONArray("junctions").get(2));
                String leftStr = String.valueOf(arr.getJSONObject(i).getJSONArray("junctions").get(3));
                if(!junctionValues.contains(topStr)){
                    throw new InvalidArgumentException(topStr + " is an invalid junction");
                }
                if(!junctionValues.contains(rightStr)){
                    throw new InvalidArgumentException(rightStr + " is an invalid junction");
                }
                if(!junctionValues.contains(bottomStr)){
                    throw new InvalidArgumentException(bottomStr + " is an invalid junction");
                }
                if(!junctionValues.contains(leftStr)){
                    throw new InvalidArgumentException(leftStr + " is an invalid junction");
                }

                Junction top = getJunction(topStr);
                Junction right = getJunction(rightStr);
                Junction bottom = getJunction(bottomStr);
                Junction left = getJunction(leftStr);
                if(name.equals("BatteryComponent")){
                    int batteries = arr.getJSONObject(i).getInt("batteries");
                    if(batteries < 0 || batteries > 3){
                        throw new InvalidArgumentException(batteries + " is not a valid value for battery component's batteries");
                    }
                    Tile tile = new BatteryComponent(top, right, bottom, left, batteries, index);
                    tiles.add(tile);
                }
                else if(name.equals("Cabin")){
                    Tile tile = new Cabin(top, right, bottom, left, index);
                    tiles.add(tile);
                }
                else if(name.equals("Cannon")){
                    Tile tile = new Cannon(top, right, bottom, left, index);
                    tiles.add(tile);
                }
                else if(name.equals("CargoHold")){
                    int size = arr.getJSONObject(i).getInt("size");
                    if(size < 0 || size > 3){
                        throw new InvalidArgumentException(size + " is not a valid value for cargo hold's size");
                    }
                    Tile tile = new CargoHold(top, right, bottom, left, size, index);
                    tiles.add(tile);
                }
                else if(name.equals("DoubleCannon")){
                    Tile tile = new DoubleCannon(top, right, bottom, left, index);
                    tiles.add(tile);
                }
                else if(name.equals("DoubleEngine")){
                    Tile tile = new DoubleEngine(top, right, bottom, left, index);
                    tiles.add(tile);
                }
                else if(name.equals("Engine")){
                    Tile tile = new Engine(top, right, bottom, left, index);
                    tiles.add(tile);
                }
                else if(name.equals("LifeSupportSystem")){
                    String alienStr = arr.getJSONObject(i).getString("alientype");
                    if(!(alienStr.equals("YELLOW") || alienStr.equals("PURPLE"))){
                        throw new InvalidArgumentException(alienStr + " is not a valid value for life support system's alien type");
                    }
                    AlienType alien = AlienType.valueOf(alienStr);
                    Tile tile = new LifeSupportSystem(top, right, bottom, left, alien, index);
                    tiles.add(tile);
                }
                else if(name.equals("RestrictedCargoHold")){
                    int size = arr.getJSONObject(i).getInt("size");
                    if(size < 0 || size > 3){
                        throw new InvalidArgumentException(size + " is not a valid value for cargo hold's size");
                    }
                    Tile tile = new RestrictedCargoHold(top, right, bottom, left, size, index);
                    tiles.add(tile);
                }
                else if(name.equals("ShieldGenerator")){
                    Tile tile = new ShieldGenerator(top, right, bottom, left, index);
                    tiles.add(tile);
                }
                else if(name.equals("StructuralModule")){
                    Tile tile = new StructuralModule(top, right, bottom, left, index);
                    tiles.add(tile);
                }
                else{
                    throw new InvalidArgumentException("Invalid tile name '" + name + "'");
                }
                index++;
            }
        }
        catch (Exception e) {
            System.err.println("[ERROR]: TILE BUILDER FAILED TO PARSE JSON: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
        return tiles;
    }

}
