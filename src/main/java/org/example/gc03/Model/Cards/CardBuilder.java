package org.example.gc03.Model.Cards;


import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.Cards.Decorators.*;
import org.example.gc03.Model.Cards.PlayerSelectors.ConditionalPlayerSelector;
import org.example.gc03.Model.Cards.PlayerSelectors.ReversePlayerSelector;
import org.example.gc03.Exceptions.*;
import org.example.gc03.Model.Orientation;
import org.json.*;

/**
 * Factory class responsible for building Card objects from JSON configuration files.
 * This class implements the Builder pattern to construct complex card hierarchies with
 * decorators, selectors, and various card types from JSON definitions.
 *
 * <p>The CardBuilder supports multiple card types including:
 * <ul>
 *   <li>Basic cards with conditional logic</li>
 *   <li>Planet cards with sub-cards</li>
 *   <li>Progressive cards (like ZONA_DI_GUERRA)</li>
 *   <li>Cards with special player selectors</li>
 * </ul>
 *
 * <p>The builder applies the Decorator pattern to add various effects to cards
 * such as day modifications, crew changes, shots, meteorites, and cargo operations.
 *
 */
public class CardBuilder {

    /**
     * Builds a list of Card objects from a JSON resource file.
     * Parses the JSON configuration and creates the appropriate card types with
     * their decorators and special properties based on the card definitions.
     *
     * <p>The method handles different card types:
     * <ul>
     *   <li><strong>Conditional cards:</strong> PIRATI, CONTRABBANDIERI, SCHIAVISTI, STAZIONE_ABBANDONATA</li>
     *   <li><strong>Standard cards:</strong> NAVE_ABBANDONATA, PIOGGIA_DI_METEORITI, SPAZIO_APERTO, EPIDEMIA</li>
     *   <li><strong>Special selector cards:</strong> POLVERE_STELLARE (uses ReversePlayerSelector)</li>
     *   <li><strong>Planet cards:</strong> PIANETI (with sub-cards)</li>
     *   <li><strong>Progressive cards:</strong> ZONA_DI_GUERRA (with conditional sub-cards)</li>
     * </ul>
     *
     * @param resourcePath the classpath resource path to the JSON file containing card definitions
     * @param index the starting index for card ID assignment
     * @return a list of constructed Card objects based on the JSON configuration
     * @throws RuntimeException if the resource file cannot be found or read
     * @see #createConditionalCard(Card, JSONObject)
     * @see #createCard(Card, JSONObject)
     */
    public static List<Card> build(String resourcePath, int index){
        ArrayList<Card> cards = new ArrayList<>();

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
            JSONArray JSONCards = obj.getJSONArray("cards");


            for (int i = 0; i < JSONCards.length(); i++) {
                String name = JSONCards.getJSONObject(i).getString("name");
                String imgPath = JSONCards.getJSONObject(i).getString("img");
                int level = JSONCards.getJSONObject(i).getInt("level");

                if(name.equals("PIRATI") || name.equals("CONTRABBANDIERI") || name.equals("SCHIAVISTI") || name.equals("STAZIONE_ABBANDONATA")){
                    Card card = new BaseCard(name, level, imgPath, i+index);
                    cards.add(createConditionalCard(card, JSONCards.getJSONObject(i)));
                }
                else if(name.equals("NAVE_ABBANDONATA") || name.equals("PIOGGIA_DI_METEORITI") || name.equals("SPAZIO_APERTO") || name.equals("EPIDEMIA")){
                    Card card = new BaseCard(name,level, imgPath, i+index);
                    cards.add(createCard(card, JSONCards.getJSONObject(i)));
                }
                else if(name.equals("POLVERE_STELLARE")){
                    BaseCard card = new BaseCard(name,level, imgPath, i+index);
                    card.setPlayerSelector(new ReversePlayerSelector());
                    cards.add(createCard(card, JSONCards.getJSONObject(i)));
                }
                else if(name.equals("PIANETI")){
                    PlanetCard card = new PlanetCard(name, level, imgPath, i+index);
                    cards.add(card);

                    int j;
                    for(j = 0; j < JSONCards.getJSONObject(i).getJSONArray("baseCards").length(); j++){
                        Card subCard = new BaseCard(name, level, imgPath, i+index);
                        card.addSubCard(createCard(subCard, JSONCards.getJSONObject(i).getJSONArray("baseCards").getJSONObject(j)));
                    }
                }
                else if(name.equals("ZONA_DI_GUERRA")) {
                    ProgressiveCard card = new ProgressiveCard(name, level, imgPath, i+index);

                    cards.add(card);
                    ConditionalPlayerSelector selector = new ConditionalPlayerSelector(card);
                    card.setConditionalPlayerSelector(selector);


                    for(int j = 0; j < JSONCards.getJSONObject(i).getJSONArray("baseCards").length(); j++){
                        BaseCard subCard;
                        JSONObject sub = JSONCards.getJSONObject(i).getJSONArray("baseCards").getJSONObject(j);
                        selector.addCondition(sub.getString("name"));
                        subCard = new BaseCard(sub.getString("name"), level, imgPath, i+index);
                        subCard.setPlayerSelector(selector);
                        card.addSubCard(createCard(subCard, JSONCards.getJSONObject(i).getJSONArray("baseCards").getJSONObject(j)));
                    }
                }
                else{
                    throw new InvalidArgumentException("Invalid card name '" + name + "'");
                }
            }


        } catch (Exception e){
            System.err.println("[ERROR]: CARD BUILDER FAILED TO PARSE JSON: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

        return cards;
    }

    /**
     * Creates a conditional card that can have different behaviors based on conditions.
     * Conditional cards have a base behavior and potentially an alternative behavior
     * that is triggered when certain conditions are met.
     *
     * @param baseCard the base card to decorate with conditional logic
     * @param json the JSON object containing the conditional card configuration
     * @return a Card with conditional behavior applied
     * @throws InvalidArgumentException if the JSON configuration is invalid
     * @see #createDecorator(Card, Card, JSONObject)
     */
    private static Card createConditionalCard(Card baseCard, JSONObject json) throws InvalidArgumentException{
        Card alternativeCard = new BaseCard(baseCard);
        JSONArray baseCardProps = json.getJSONArray("baseCard");
        for(int i = 0; i < baseCardProps.length(); i++){
            baseCard = createDecorator(baseCard, baseCardProps.getJSONObject(i));
        }
        JSONObject condition = json.getJSONObject("condition");
        if (json.has("alternativeCard")) {
            JSONArray alternativeCardProps = json.getJSONArray("alternativeCard");
            for (int i = 0; i < alternativeCardProps.length(); i++) {
                alternativeCard = createDecorator(alternativeCard, alternativeCardProps.getJSONObject(i));
            }
            return createDecorator(baseCard, alternativeCard, condition);
        }
        return createDecorator(baseCard,condition);

    }

    /**
     * Creates a standard card by applying decorators from the JSON configuration.
     * This method processes the baseCard properties array and applies each decorator
     * in sequence to build the final card behavior.
     *
     * @param baseCard the base card to decorate
     * @param json the JSON object containing the card's decorator configuration
     * @return a Card with all specified decorators applied
     * @throws InvalidArgumentException if any decorator configuration is invalid
     * @see #createDecorator(Card, JSONObject)
     */
    private static Card createCard(Card baseCard, JSONObject json) throws InvalidArgumentException{
        JSONArray baseCardProps = json.getJSONArray("baseCard");
        for(int i = 0; i < baseCardProps.length(); i++){
            baseCard = createDecorator(baseCard, baseCardProps.getJSONObject(i));
        }
        return baseCard;
    }

    /**
     * Creates a decorator for a card based on the provided JSON property configuration.
     * This method implements the factory pattern to create the appropriate decorator
     * based on the property name and value.
     *
     * <p>Supported decorators include:
     * <ul>
     *   <li><strong>LOSE_DAYS/GAIN_DAYS:</strong> Modify player's days (accepts int or string values)</li>
     *   <li><strong>CREDITS:</strong> Add credits to player</li>
     *   <li><strong>LOSE_CREW:</strong> Remove crew members (accepts int or string values)</li>
     *   <li><strong>SMALL_SHOT/BIG_SHOT:</strong> Apply directional shots</li>
     *   <li><strong>GAIN_CARGO/LOSE_CARGO:</strong> Modify player's cargo</li>
     *   <li><strong>MIN_CREW:</strong> Set minimum crew requirement</li>
     *   <li><strong>SMALL_METEORITE/BIG_METEORITE:</strong> Apply directional meteorite effects</li>
     *   <li><strong>GAIN_REWARD_DECISION:</strong> Add reward decision capability</li>
     * </ul>
     *
     * @param baseCard the card to decorate
     * @param prop the JSON object containing the decorator property configuration
     * @return a new Card with the specified decorator applied
     * @throws InvalidArgumentException if the decorator name is invalid or the value type is unsupported
     * @see #getOrientation(String)
     * @see #getBoxes(JSONObject)
     */
    private static Card createDecorator(Card baseCard, JSONObject prop) throws InvalidArgumentException{
        String name = prop.getString("name");
        switch (name) {
            case "LOSE_DAYS" -> {
                Object value = prop.get("value");
                if (value instanceof Integer) {
                    return new DeltaDayDecorator(baseCard, -prop.getInt("value"));
                } else if (value instanceof String) {
                    return new DeltaDayDecorator(baseCard, prop.getString("value"));
                } else {
                    throw new InvalidArgumentException("Invalid value type'" + prop.getString("value") + "'");
                }
            }
            case "GAIN_DAYS" -> {
                Object value = prop.get("value");
                if (value instanceof Integer) {
                    return new DeltaDayDecorator(baseCard, prop.getInt("value"));
                } else if (value instanceof String) {
                    return new DeltaDayDecorator(baseCard, prop.getString("value"));
                } else {
                    throw new InvalidArgumentException("Invalid value type'" + prop.getString("value") + "'");
                }
            }
            case "CREDITS" -> {
                return new GainCreditsDecorator(baseCard, prop.getInt("value"));
            }
            case "LOSE_CREW" -> {
                Object value = prop.get("value");
                if (value instanceof Integer) {
                    return new LoseCrewDecorator(baseCard, -prop.getInt("value"));
                } else if (value instanceof String) {
                    return new LoseCrewDecorator(baseCard, prop.getString("value"));
                } else {
                    throw new InvalidArgumentException("Invalid value type'" + prop.getString("value") + "'");
                }
            }
            case "SMALL_SHOT" -> {
                return new SmallShotDecorator(baseCard, getOrientation(prop.getString("value")));
            }
            case "BIG_SHOT" -> {
                return new BigShotDecorator(baseCard, getOrientation(prop.getString("value")));
            }
            case "GAIN_CARGO" -> {
                return new GainCargoDecorator(baseCard, getBoxes(prop.getJSONObject("value")));
            }
            case "LOSE_CARGO" -> {
                return new LoseCargoDecorator(baseCard, prop.getInt("value"));
            }
            case "MIN_CREW" -> {
                return new MinCrewDecorator(baseCard, prop.getInt("value"));
            }
            case "SMALL_METEORITE" -> {
                return new SmallMeteoriteDecorator(baseCard, getOrientation(prop.getString("value")));
            }
            case "BIG_METEORITE" -> {
                return new BigMeteoriteDecorator(baseCard, getOrientation(prop.getString("value")));
            }
            case "GAIN_REWARD_DECISION" -> {
                return new GainRewardDecisionDecorator(baseCard);
            }
            default -> throw new InvalidArgumentException("Invalid value name '" + name + "'");
        }
    }

    /**
     * Creates a conditional decorator that applies different behaviors based on a condition.
     * Currently supports MIN_CANNON_POWER condition which switches between base and alternative
     * card behaviors based on the player's cannon power.
     *
     * @param baseCard the primary card behavior
     * @param alternativeCard the alternative card behavior when condition is not met
     * @param condition the JSON object defining the condition type and parameters
     * @return a Card with conditional logic applied
     * @throws InvalidArgumentException if the condition name is not supported
     */
    private static Card createDecorator(Card baseCard, Card alternativeCard, JSONObject condition) throws InvalidArgumentException{
        String type = condition.getString("name");
        if (type.equals("MIN_CANNON_POWER")){
            return new MinCannonPowerDecorator(baseCard, alternativeCard, condition.getInt("value"), condition.getBoolean("delay_defeated"));
        }
        else{
            throw new InvalidArgumentException("Invalid condition name");
        }
    }

    /**
     * Converts a string representation of orientation to an Orientation enum value.
     * Supported orientations are TOP, BOTTOM, LEFT, and RIGHT.
     *
     * @param orientation the string representation of the orientation
     * @return the corresponding Orientation enum value
     * @throws InvalidArgumentException if the orientation string is not recognized
     */
    private static Orientation getOrientation(String orientation) throws InvalidArgumentException {
        return switch (orientation) {
            case "TOP" -> Orientation.TOP;
            case "BOTTOM" -> Orientation.BOTTOM;
            case "LEFT" -> Orientation.LEFT;
            case "RIGHT" -> Orientation.RIGHT;
            default -> throw new InvalidArgumentException("Invalid orientation: " + orientation);
        };
    }

    /**
     * Creates a list of Box objects from a JSON configuration specifying box quantities by color.
     * The JSON object should contain integer fields for "yellow", "red", "green", and "blue"
     * representing the number of boxes of each color to create.
     *
     * @param obj the JSON object containing box quantity configuration with color-based counts
     * @return a List of Box objects with the specified quantities and colors
     * @throws InvalidArgumentException if the JSON structure is invalid or contains invalid box types
     */
    private static List<Box> getBoxes(JSONObject obj) throws InvalidArgumentException {
        List<Box> boxes = new ArrayList<>();
        for(int i = 0; i<obj.getInt("yellow"); i++){
            boxes.add(new Box(BoxType.YELLOW));
        }
        for(int i = 0; i<obj.getInt("red"); i++){
            boxes.add(new Box(BoxType.RED));
        }
        for(int i = 0; i<obj.getInt("green"); i++){
            boxes.add(new Box(BoxType.GREEN));
        }
        for(int i = 0; i<obj.getInt("blue"); i++){
            boxes.add(new Box(BoxType.BLUE));
        }
        return boxes;
    }

}