package org.example.gc03.Client.ClientModelHelpers;

import org.example.gc03.Model.Cards.CardBuilder;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Builder class responsible for creating ClientCard objects from JSON configuration files.
 * This class handles the parsing of card data, including actions, conditions, and visual properties,
 * and constructs properly initialized ClientCard instances for use in the game client.
 *
 * <p>The builder supports parsing of complex card structures including:</p>
 * <ul>
 * <li>Base card actions with cargo rewards and penalties</li>
 * <li>Alternative card actions for different gameplay scenarios</li>
 * <li>Conditional card effects and values</li>
 * <li>Multiple card options for cards like planets with various destinations</li>
 * <li>Color-coded card types for terminal display</li>
 * </ul>
 *
 * <p>The JSON structure expected by this builder should contain a "cards" array where each
 * card object can have properties like name, img, condition, baseCard, alternativeCard, and baseCards.</p>
 */
public class ClientCardBuilder {

    /**
     * Builds a list of ClientCard objects from a JSON file containing card definitions.
     * Each card in the JSON file is parsed and converted into a ClientCard object with
     * appropriate properties, actions, and visual formatting.
     *
     * <p>The method performs the following operations:</p>
     * <ul>
     * <li>Reads and parses the JSON file at the specified path</li>
     * <li>Extracts card properties including name, image path, and conditions</li>
     * <li>Parses card actions for base and alternative scenarios</li>
     * <li>Handles card options for multi-choice cards like planets</li>
     * <li>Assigns appropriate colors based on card types</li>
     * <li>Creates ClientCard objects with sequential IDs starting from the given index</li>
     * </ul>
     *
     * @param resourcePath the path to the JSON file containing card definitions
     * @param index the starting index for card ID assignment
     * @return a list of ClientCard objects parsed from the JSON file, or empty list if parsing fails
     * @throws RuntimeException if the file cannot be read or JSON parsing fails (exceptions are caught and logged)
     */
    public static List<ClientCard> build(String resourcePath, int index) {
        ArrayList<ClientCard> cards = new ArrayList<>();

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
            JSONArray arr = obj.getJSONArray("cards");

            for (int i = 0; i < arr.length(); i++) {
                JSONObject cardJson = arr.getJSONObject(i);

                String imgPath = cardJson.getString("img");
                String name = cardJson.getString("name").replace("_", " ");

                String conditionName = null;
                Object conditionValue = null;
                if (cardJson.has("condition")) {
                    JSONObject conditionJson = cardJson.getJSONObject("condition");
                    conditionName = conditionJson.getString("name").replace("_", " ");
                    conditionValue = conditionJson.get("value");
                }

                List<Map<String, Object>> baseCardActions = cardJson.has("baseCard") ? parseCardActions(cardJson.getJSONArray("baseCard")) : null;
                List<Map<String, Object>> alternativeCardActions = cardJson.has("alternativeCard") ? parseCardActions(cardJson.getJSONArray("alternativeCard")) : null;

                List<Map<String, Object>> baseCardOptions = cardJson.has("baseCards") ? parseCardOptions(cardJson.getJSONArray("baseCards")) : null;

                ClientCard card = new ClientCard(i+index, imgPath, name,
                        conditionName, conditionValue,
                        baseCardActions, alternativeCardActions, baseCardOptions,
                        getCardColor(name));
                cards.add(card);
            }
        } catch (Exception e) {
            System.err.println("[ERROR]: CARD BUILDER FAILED TO PARSE JSON: " + e.getMessage());
            e.printStackTrace();
        }
        return cards;
    }

    /**
     * Parses a JSON array of card actions into a list of action maps.
     * Each action can contain a name and a value, where the value can be either
     * a simple primitive type or a complex cargo object with color-coded resources.
     *
     * <p>The method handles two types of action values:</p>
     * <ul>
     * <li><strong>Cargo objects:</strong> JSON objects containing colored resource amounts
     *     (yellow, green, blue, red) which are converted to a Map&lt;String, Integer&gt;</li>
     * <li><strong>Simple values:</strong> Primitive types like integers or strings representing
     *     direct action effects (credits, days, crew, etc.)</li>
     * </ul>
     *
     * <p>All underscores in action names are replaced with spaces for display purposes.</p>
     *
     * @param actionsArray the JSON array containing action definitions
     * @return a list of maps, each representing a parsed action with "name" and "value" keys
     */
    private static List<Map<String, Object>> parseCardActions(JSONArray actionsArray) {
        List<Map<String, Object>> actions = new ArrayList<>();
        for (int i = 0; i < actionsArray.length(); i++) {
            JSONObject actionJson = actionsArray.getJSONObject(i);
            Map<String, Object> action = new HashMap<>();

            action.put("name", actionJson.getString("name").replace("_", " "));

            if (actionJson.has("value")) {
                try {
                    JSONObject cargoJson = actionJson.getJSONObject("value");
                    //it's a JSONObject, handle as cargo
                    Map<String, Integer> cargo = new HashMap<>();
                    cargo.put("yellow", cargoJson.optInt("yellow", 0));
                    cargo.put("green", cargoJson.optInt("green", 0));
                    cargo.put("blue", cargoJson.optInt("blue", 0));
                    cargo.put("red", cargoJson.optInt("red", 0));
                    action.put("value", cargo);
                } catch (Exception e) {
                    //it's not a JSONObject, get it as generic value
                    action.put("value", actionJson.get("value"));
                }
            }

            actions.add(action);
        }
        return actions;
    }

    /**
     * Parses a JSON array of card options into a list of option maps.
     * This method is primarily used for cards that have multiple choices or destinations,
     * such as planet cards where each option represents a different planetary destination.
     *
     * <p>Each option can contain:</p>
     * <ul>
     * <li><strong>name:</strong> An optional display name for the option</li>
     * <li><strong>baseCard:</strong> An array of actions associated with this option,
     *     parsed using the same logic as regular card actions</li>
     * </ul>
     *
     * <p>Underscores in option names are replaced with spaces for display purposes.</p>
     *
     * @param optionsArray the JSON array containing option definitions
     * @return a list of maps, each representing a parsed option with potential "name" and "baseCard" keys
     */
    private static List<Map<String, Object>> parseCardOptions(JSONArray optionsArray) {
        List<Map<String, Object>> options = new ArrayList<>();
        for (int i = 0; i < optionsArray.length(); i++) {
            JSONObject optionJson = optionsArray.getJSONObject(i);
            Map<String, Object> option = new HashMap<>();

            if (optionJson.has("name")) {
                option.put("name", optionJson.getString("name").replace("_", " "));
            }

            if (optionJson.has("baseCard")) {
                option.put("baseCard", parseCardActions(optionJson.getJSONArray("baseCard")));
            }

            options.add(option);
        }
        return options;
    }

    /**
     * Determines the appropriate ANSI color code for a card based on its name/type.
     * Colors are used for terminal-based display to help distinguish different card categories.
     *
     * <p>Color mappings:</p>
     * <ul>
     * <li><strong>Purple :</strong> Encounter cards (SCHIAVISTI, CONTRABBANDIERI, PIRATI)</li>
     * <li><strong>Red :</strong> Hazard cards (PIOGGIA DI METEORITI, ZONA DI GUERRA)</li>
     * <li><strong>Blue :</strong> Safe travel cards (SPAZIO APERTO)</li>
     * <li><strong>Yellow :</strong> Special effect cards (POLVERE STELLARE, EPIDEMIA, SABOTAGGIO)</li>
     * <li><strong>Dim Yellow :</strong> Exploration cards (STAZIONE ABBANDONATA)</li>
     * <li><strong>Green :</strong> Resource cards (PIANETI)</li>
     * <li><strong>Gray :</strong> Salvage cards (NAVE ABBANDONATA)</li>
     * <li><strong>Reset :</strong> Default color for unknown card types</li>
     * </ul>
     *
     * @param name the name of the card
     * @return the ANSI color code string appropriate for the card type
     */
    private static String getCardColor(String name) {
        return switch (name) {
            case "SCHIAVISTI", "CONTRABBANDIERI", "PIRATI" -> "\u001B[35m";
            case "PIOGGIA DI METEORITI", "ZONA DI GUERRA" -> "\u001B[31m";
            case "SPAZIO APERTO" -> "\u001B[34m";
            case "POLVERE STELLARE", "EPIDEMIA", "SABOTAGGIO" -> "\u001B[33m";
            case "STAZIONE ABBANDONATA" -> "\u001B[0;33m";
            case "PIANETI" -> "\u001B[32m";
            case "NAVE ABBANDONATA" -> "\u001B[90m";
            default -> "\u001B[0m";
        };
    }

}