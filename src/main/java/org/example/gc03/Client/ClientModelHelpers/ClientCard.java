package org.example.gc03.Client.ClientModelHelpers;

import java.util.*;

/**
 * Represents a client-side card in a space-themed card game with text-based user interface (TUI) rendering capabilities.
 * This class handles the visual representation of various card types
 *
 * <p> Each card contains information about its identity, visual properties, conditions, and possible actions.
 * The class provides methods to render cards as ASCII art with appropriate symbols, colors, and formatting
 * for terminal-based display.</p>
 *
 */
public class ClientCard {
    /** Unique identifier for the card */
    private int cardID;

    /** File path to the card's image resource */
    private String path;

    /** Display name of the card */
    private String name;

    /** Name of the condition associated with this card, if any */
    private String conditionName;

    /** Value of the condition associated with this card, if any */
    private Object conditionValue;

    /** List of base actions that can be performed with this card */
    private List<Map<String, Object>> baseCardActions;

    /** List of alternative actions available for this card */
    private List<Map<String, Object>> alternativeCardActions;

    /** List of base options/choices available for this card */
    private List<Map<String, Object>> baseCardOptions;

    /** ANSI color code used for rendering this card */
    private String color;

    /**
     * Constructs a fully initialized ClientCard with all properties specified.
     *
     * @param cardID unique identifier for the card
     * @param path file path to the card's image resource
     * @param name display name of the card
     * @param conditionName name of the condition associated with this card
     * @param conditionValue value of the condition associated with this card
     * @param baseCardActions list of base actions available for this card
     * @param alternativeCardActions list of alternative actions available for this card
     * @param baseCardOptions list of base options/choices available for this card
     * @param color ANSI color code for rendering this card
     */
    public ClientCard(int cardID, String path, String name,
                      String conditionName, Object conditionValue,
                      List<Map<String, Object>> baseCardActions,
                      List<Map<String, Object>> alternativeCardActions,
                      List<Map<String, Object>> baseCardOptions,
                      String color) {
        this.cardID = cardID;
        this.path = path;
        this.name = name;
        this.conditionName = conditionName;
        this.conditionValue = conditionValue;
        this.baseCardActions = baseCardActions;
        this.alternativeCardActions = alternativeCardActions;
        this.baseCardOptions = baseCardOptions;
        this.color = color;
    }

    /**
     * Constructs a minimal ClientCard with only ID and path specified.
     * All other properties are set to default values ("Unknown" for name, null for others).
     *
     * @param cardID unique identifier for the card
     * @param path file path to the card's image resource
     */
    //FIXME: rimuovere
    public ClientCard(int cardID, String path) {
        this(cardID, path, "Unknown", null, null, null, null, null, null);
    }

    /**
     * Gets the unique identifier of this card.
     *
     * @return the card ID
     */
    public int getId() { return cardID; }

    /**
     * Gets the file path to the card's image resource.
     *
     * @return the image path
     */
    public String getImgPath() { return path; }

    /**
     * Gets the display name of this card.
     *
     * @return the card name
     */
    public String getName() { return name; }

    /**
     * Gets the name of the condition associated with this card.
     *
     * @return the condition name, or null if no condition exists
     */
    public String getConditionName() { return conditionName; }

    /**
     * Gets the value of the condition associated with this card.
     *
     * @return the condition value, or null if no condition exists
     */
    public Object getConditionValue() { return conditionValue; }

    /**
     * Gets the list of base actions available for this card.
     *
     * @return list of base card actions, or null if none exist
     */
    public List<Map<String, Object>> getBaseCardActions() { return baseCardActions; }

    /**
     * Gets the list of alternative actions available for this card.
     *
     * @return list of alternative card actions, or null if none exist
     */
    public List<Map<String, Object>> getAlternativeCardActions() { return alternativeCardActions; }

    /**
     * Gets the list of base options/choices available for this card.
     *
     * @return list of base card options, or null if none exist
     */
    public List<Map<String, Object>> getBaseCardOptions() { return baseCardOptions; }

    /**
     * Gets the ANSI color code used for rendering this card.
     *
     * @return the color code string
     */
    public String getColor() { return color; }

    /**
     * Sets the card ID. Note: This method has a bug - it assigns the field to itself.
     *
     * @param cardID the new card ID
     */
    public void setCardID(int cardID) {this.cardID = ClientCard.this.cardID;}

    /**
     * Sets the file path to the card's image resource.
     *
     * @param path the new image path
     */
    public void setPath(String path) {this.path = path;}

    /**
     * Generates a text-based user interface representation of this card within the specified dimensions.
     * The representation varies based on the card type and includes appropriate ASCII art, symbols,
     * and formatting for terminal display.
     *
     * <p>Supported card types include:</p>
     * <ul>
     * <li>SCHIAVISTI (Slavers)
     * <li>CONTRABBANDIERI (Smugglers)
     * <li>PIRATI (Pirates)
     * <li>PIOGGIA DI METEORITI (Meteoric Swarm)
     * <li>ZONA DI GUERRA (Combat Zone)
     * <li>SPAZIO APERTO (Open Space)
     * <li>POLVERE STELLARE (Stardust)
     * <li>EPIDEMIA (Epidemic)
     * <li>SABOTAGGIO (Sabotage)
     * <li>STAZIONE ABBANDONATA (Abandoned Station)
     * <li>PIANETI (Planets)
     * <li>NAVE ABBANDONATA (Abandoned Ship)
     * </ul>
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return a string containing the TUI representation of the card, or empty string if card type is unknown
     */
    public String getTuiRepresentation(int targetWidth, int targetHeight) {
        return switch (name) {
            case "SCHIAVISTI" -> getTuiRepresentationSlavers(targetWidth, targetHeight);
            case "CONTRABBANDIERI" -> getTuiRepresentationSmugglers(targetWidth, targetHeight);
            case "PIRATI" -> getTuiRepresentationPirates(targetWidth, targetHeight);
            case "PIOGGIA DI METEORITI" -> getTuiRepresentationMeteoricSwarm(targetWidth, targetHeight);
            case "ZONA DI GUERRA" -> getTuiRepresentationCombatZone(targetWidth, targetHeight);
            case "SPAZIO APERTO" -> getTuiRepresentationOpenSpace(targetWidth, targetHeight);
            case "POLVERE STELLARE" -> getTuiRepresentationStardust(targetWidth, targetHeight);
            case "EPIDEMIA" -> getTuiRepresentationEpidemic(targetWidth, targetHeight);
            case "SABOTAGGIO" -> getTuiRepresentationSabotage(targetWidth, targetHeight);
            case "STAZIONE ABBANDONATA" -> getTuiRepresentationAbandonedStation(targetWidth, targetHeight);
            case "PIANETI" -> getTuiRepresentationPlanets(targetWidth, targetHeight);
            case "NAVE ABBANDONATA" -> getTuiRepresentationAbandonedShip(targetWidth, targetHeight);
            default -> "";
        };
    }


    /**
     * Generates the TUI representation for pirate encounter cards.
     * Shows meteor-like attacks with directional indicators and potential rewards/penalties.
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of a pirate encounter
     */
    private String getTuiRepresentationPirates(int targetWidth, int targetHeight) {
        String RESET = "\u001B[0m";
        String PURPLE = "\u001B[35m";

        StringBuilder sb = new StringBuilder();

        int innerWidth = targetWidth - 2;
        int innerHeight = targetHeight - 2;

        int currentRow = 0;
        int lenghtToCenter = innerWidth;

        sb.append(getCenteredName(innerHeight, innerWidth));
        sb.append(" ".repeat(innerWidth));
        currentRow+=2;

        String content = null;

        //if (currentRow < innerHeight && conditionName != null) {
        List<Integer> allSwarms = new ArrayList<>();

        if (currentRow < innerHeight) {
            content = conditionValue.toString();
            int lengthToCenter = innerWidth;
            sb.append(" ".repeat(innerWidth / 5)).append(content).append(" ".repeat(innerWidth - (innerWidth / 5) - 1)).append("\n");
            currentRow++;
        }

        sb.append(" ".repeat(innerWidth));
        currentRow++;
        StringBuilder swarm = new StringBuilder();

        if (currentRow < innerHeight && alternativeCardActions != null && !alternativeCardActions.isEmpty()) {

            for (int m = alternativeCardActions.size() - 1; m >= 0; m--) {
                Map<String, Object> action = alternativeCardActions.get(m);

                currentRow++;

                String dim = action.get("name") != null ? (action.get("name").toString().toLowerCase().contains("small") ? "small" : "big") : " ";

                switch (dim) {
                    case "small":
                        swarm.append("☄\uFE0F");
                        break;
                    case "big":
                        swarm.append("☄\uFE0F☄\uFE0F");
                        break;
                }

                String o = action.get("value") != null ? action.get("value").toString().toLowerCase() : " ";

                switch (o) {
                    case "top":
                        swarm.append(" ↓");
                        break;
                    case "right":
                        swarm.append(" ←");
                        break;
                    case "left":
                        swarm.append(" →");
                        break;
                    case "bottom":
                        swarm.append(" ↑");
                        break;
                }
                swarm.append("\n");
                //sb.append(centerString(swarm.toString(), targetWidth));

            }
            content = swarm.toString();
        }

        int remainingHeight = innerHeight - currentRow - 3;
        sb.append(getVerticallyCenteredContent(content, remainingHeight, innerWidth, color));

        //sb.append(centerString(content, innerWidth));
        currentRow += 2;

        if (currentRow < innerHeight - 1) {
            sb.append(centerString(" ".repeat(innerWidth), innerWidth)).append("\n");

            StringBuilder piratesAction = null;
            if (currentRow < innerHeight && baseCardActions != null && !baseCardActions.isEmpty()) {
                piratesAction = new StringBuilder();


                for (Map<String, Object> action : baseCardActions) {
                    String reward = action.get("name") != null ? action.get("name").toString() : " ";

                    switch (reward) {
                        case "LOSE DAYS":
                            piratesAction.append("▼ ");
                            break;
                        case "CREDITS":
                            piratesAction.append("  $ ");
                            break;
                        default:
                            break;
                    }

                    String value = action.get("value") != null ? action.get("value").toString() : " ";
                    piratesAction.append(value);

                }
                piratesAction.append("\n");
            }

            content = piratesAction.toString();
            currentRow += 2;

            /*remainingHeight = innerHeight - currentRow;
            sb.append(getVerticallyCenteredContent(content, remainingHeight, innerWidth, color));*/
        }

        sb.append(" ".repeat(innerWidth));
        currentRow ++ ;
        sb.append(centerString(content, innerWidth));
        currentRow ++ ;

        //sb.append(getVerticallyCenteredContent(" ", remainingHeight, innerWidth, color));

        return sb.toString();

    }

    /**
     * Alternative implementation for pirate card representation.
     * This method provides a different layout structure for pirate encounters.
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of a pirate encounter (alternative layout)
     */

    private String getTuiRepresentationPirates2(int targetWidth, int targetHeight) {
        String RESET = "\u001B[0m";
        String PURPLE = "\u001B[35m";

        StringBuilder sb = new StringBuilder();

        int innerWidth = targetWidth - 2;
        int innerHeight = targetHeight - 2;


        int currentRow = 0;
        int remainingHeight = 0;

        sb.append(getCenteredName(innerHeight, innerWidth));
        currentRow++;

        StringBuilder temp = new StringBuilder();
        String content = null;

        //if (currentRow < innerHeight && conditionName != null) {
            List<Integer> allSwarms = new ArrayList<>();

            if(currentRow < innerHeight-1){
                currentRow++;
                content = " ".repeat(innerWidth) + "\n";
                content += " ".repeat(innerWidth/5) + conditionValue.toString()+ " ".repeat(innerWidth-(innerWidth/5)-1) + "\n";
                currentRow++;
            }

            content += " ".repeat(innerWidth) + "\n";
            currentRow++;
            content += " ".repeat(innerWidth) + "\n";
            currentRow++;

        if ( alternativeCardActions != null && !alternativeCardActions.isEmpty() && currentRow < innerHeight - alternativeCardActions.size()+2) {
                StringBuilder swarm = new StringBuilder();

                for (Map<String, Object> action : alternativeCardActions) {
                    currentRow++;
                    String dim = action.get("name") != null ? (action.get("name").toString().toLowerCase().contains("small") ? "small" : "big") : " ";

                    switch (dim) {
                        case "small":
                            swarm.append("☄\uFE0F");
                            break;
                        case "big":
                            swarm.append("☄\uFE0F☄\uFE0F");
                            break;
                    }

                    String o = action.get("value") != null ? action.get("value").toString().toLowerCase() : " ";

                    switch (o) {
                        case "top":
                            swarm.append(" ↓");
                            break;
                        case "right":
                            swarm.append(" ←");
                            break;
                        case "left":
                            swarm.append(" →");
                            break;
                        case "bottom":
                            swarm.append(" ↑");
                            break;
                    }
                    swarm.append("\n");
                }
                content += swarm.toString();
            }


            temp.append(centerString(" ".repeat(innerWidth), innerWidth));
            currentRow++;
            temp.append("\n");
            content += " ".repeat(innerWidth) + "\n";
            currentRow++;


            if (baseCardActions != null && !baseCardActions.isEmpty()) {

                for (Map<String, Object> action : baseCardActions) {
                    String reward = action.get("name") != null ? action.get("name").toString() : " ";

                    switch (reward) {
                        case "LOSE DAYS":
                            temp.append("▼ ");
                            break;
                        case "CREDITS":
                            temp.append("  $ ");
                            break;
                        default: break;
                    }

                    String value = action.get("value") != null ? action.get("value").toString() : " ";
                    temp.append(value);

                }
                temp.append("\n");
            }

            content += temp.toString();
            currentRow++;

            remainingHeight = targetHeight - currentRow;
            sb.append(getVerticallyCenteredContent(content, remainingHeight, innerWidth, color));


        return sb.toString();
    }

    /**
     * Generates the TUI representation for meteoric swarm encounter cards.
     * Shows meteor patterns with size indicators and directional movement arrows.
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of a meteoric swarm encounter
     */

    private String getTuiRepresentationMeteoricSwarm(int targetWidth, int targetHeight) {
        StringBuilder sb = new StringBuilder();

        int innerWidth = targetWidth - 2;
        int innerHeight = targetHeight - 2;


        int currentRow = 0;

        sb.append(getCenteredName(innerHeight, innerWidth));
        currentRow++;


        String content = null;
        if (currentRow < innerHeight && baseCardActions != null && !baseCardActions.isEmpty()) {
            StringBuilder swarm = new StringBuilder();

            for (int i = baseCardActions.size() - 1; i >= 0; i--) {
                Map<String, Object> action = baseCardActions.get(i);
                String dim = action.get("name") != null ? (action.get("name").toString().toLowerCase().contains("small") ? "small" : "big") : " ";

                switch (dim) {
                    case "small":
                        swarm.append("☄\uFE0F");
                        break;
                    case "big":
                        swarm.append("☄\uFE0F☄\uFE0F");
                        break;
                }

                String o = action.get("value") != null ? action.get("value").toString().toLowerCase() : " ";

                switch (o) {
                    case "top":
                        swarm.append(" ↓");
                        break;
                    case "right":
                        swarm.append(" ←");
                        break;
                    case "left":
                        swarm.append(" →");
                        break;
                    case "bottom":
                        swarm.append(" ↑");
                        break;
                }
                swarm.append("\n");
            }
            content = swarm.toString();
        }

        //fill remaining rows with vertically centered content
        int remainingHeight = innerHeight - currentRow;
        sb.append(getVerticallyCenteredContent(content, remainingHeight, innerWidth, color));

        return sb.toString();
    }

    /**
     * Generates the TUI representation for combat zone encounter cards.
     * Shows different combat options (crew, engine, cannon) with associated risks and outcomes.
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of a combat zone encounter
     */
    private String getTuiRepresentationCombatZone(int targetWidth, int targetHeight) {
        StringBuilder sb = new StringBuilder();

        int innerWidth = targetWidth - 2;
        int innerHeight = targetHeight - 2;


        int currentRow = 0;

        sb.append(getCenteredName(innerHeight, innerWidth));
        sb.append("\n");
        currentRow+=2;

        String content = null;
        if (currentRow < targetHeight - 6 && baseCardOptions != null && !baseCardOptions.isEmpty()) {
            StringBuilder combatContent = new StringBuilder();

            List<Object> allElements = new ArrayList<>();

            for (Map<String, Object> option : baseCardOptions) {
                for (Map.Entry<String, Object> entry : option.entrySet()) {
                    allElements.add(entry.getValue());
                }
            }

            boolean first = true;
            //Process pairs: name (even index) and baseCard actions (odd index)
            for (int i = 0; i < allElements.size(); i += 2) {
                if (i + 1 < allElements.size()) {
                    String optionName = (String) allElements.get(i);
                    List<Map<String, Object>> actions = (List<Map<String, Object>>) allElements.get(i + 1);

                    // Format the line based on option type
                    if (optionName.toLowerCase().contains("crew")) {
                        combatContent.append("↓ crew");
                    } else if (optionName.toLowerCase().contains("engine")) {
                        combatContent.append("↓ engine");
                    } else if (optionName.toLowerCase().contains("cannon")) {
                        combatContent.append("↓ cannon");
                    }
                    combatContent.append("\n");
                    currentRow++;

                    // Add values
                    if (actions != null && !actions.isEmpty()) {
                        combatContent.append("  ");
                        for (int j = actions.size()-1; j >= 0; j--) {
                            currentRow++;
                            Map<String, Object> action = actions.get(j);
                            String actionName = action.get("name") != null ? action.get("name").toString() : "";
                            Object value = action.get("value");

                            // Handle different action types
                            if (actionName.toLowerCase().contains("lose days")) {
                                combatContent.append("▼");
                                currentRow++;
                            } else if (actionName.toLowerCase().contains("lose crew")) {
                                combatContent.append("×◉-◉");
                                currentRow++;
                            } else if (actionName.toLowerCase().contains("lose cargo")) {
                                combatContent.append("×■");
                                currentRow++;
                            } else if (actionName.toLowerCase().contains("shot")) {
                                // Handle shot like meteoric swarm
                                if (actionName.toLowerCase().contains("small")) {
                                    currentRow++;
                                    if(!first) {
                                        combatContent.append("   ");
                                    }
                                        combatContent.append("☄️");
                                        first = false;
                                } else if (actionName.toLowerCase().contains("big")) {
                                    currentRow++;
                                    if(!first) {
                                        combatContent.append("   ");
                                    }
                                    combatContent.append("☄️☄️");
                                    first = false;
                                }

                                if (value != null) {
                                    String direction = value.toString().toLowerCase();
                                    switch (direction) {
                                        case "top":
                                            combatContent.append(" ↓");
                                            break;
                                        case "right":
                                            combatContent.append(" ←");
                                            break;
                                        case "left":
                                            combatContent.append(" →");
                                            break;
                                        case "bottom":
                                            combatContent.append(" ↑");
                                            break;
                                    }
                                }
                            }

                            // Add value if present
                            if (value != null && !actionName.toLowerCase().contains("shot")) {
                                combatContent.append(" ").append(value.toString());
                            }

                            if (j < actions.size() - 1) {
                                combatContent.append("  ");
                            }
                            combatContent.append("\n");
                        }
                        combatContent.append("\n\n");
                    }
                    //combatContent.append("\n");
                }
            }
            content = combatContent.toString();
        }

        currentRow +=3;

        // Fill remaining rows with vertically centered content
        int remainingHeight = innerHeight - currentRow;
        sb.append(getVerticallyCenteredContent(content, remainingHeight, innerWidth, color));


        return sb.toString();
    }

    /**
     * Generates the TUI representation for stardust encounter cards.
     * Shows a simple resource collection scenario with movement indicators.
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of a stardust encounter
     */
    private String getTuiRepresentationStardust(int targetWidth, int targetHeight) {
        String content = "1▼  \uD83D\uDD29  ▼1";
        return getTuiRepresentationOnlyCentralDraw(targetWidth, targetHeight, content);
    }


    /**
     * Generates the TUI representation for epidemic encounter cards.
     * Shows the effects of disease on crew members with appropriate symbols.
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of an epidemic encounter
     */
    private String getTuiRepresentationEpidemic(int targetWidth, int targetHeight) {
        StringBuilder sb = new StringBuilder();

        int innerWidth = targetWidth - 2;
        int innerHeight = targetHeight - 2;


        int currentRow = 0;

        sb.append(getCenteredName(innerHeight, innerWidth));
        currentRow++;

        int start = ((innerHeight - 1) / 2) ;


        for (int r = currentRow; r < innerHeight; r++) {
            if (r == start) {
                sb.append(centerString("× ◉-◉", innerWidth));
            } else if(r == start + 2){
                sb.append(centerString("× ¤-¤", innerWidth));
            }else {
                sb.append(" ".repeat(innerWidth));

            }
        }


        return sb.toString();
    }

    /**
     * Generates the TUI representation for sabotage encounter cards.
     * Currently returns an empty string (not implemented).
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return empty string (placeholder implementation)
     */ //FIXME
    private String getTuiRepresentationSabotage(int targetWidth, int targetHeight) {
        return "";
    }

    /**
     * Generates the TUI representation for abandoned station encounter cards.
     * Shows potential cargo rewards and associated time costs for exploration.
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of an abandoned station encounter
     */
    private String getTuiRepresentationAbandonedStation(int targetWidth, int targetHeight) {
        String RESET = "\u001B[0m";
        String PURPLE = "\u001B[35m";

        StringBuilder sb = new StringBuilder();

        int innerWidth = targetWidth - 2;
        int innerHeight = targetHeight - 2;

        int currentRow = 0;
        int remainingHeight = 0;

        sb.append(getCenteredName(innerHeight, innerWidth));
        currentRow++;

        String content = null;

        //if (currentRow < innerHeight && conditionName != null) {
        List<Integer> allSwarms = new ArrayList<>();

        StringBuilder temp = new StringBuilder();
        if(currentRow < innerHeight-1){
            content = conditionValue.toString();
            sb.append(" ".repeat(innerWidth));
            sb.append(" ".repeat(innerWidth/5)).append(content).append(" ".repeat(innerWidth-(innerWidth/5)-1));
            currentRow+=2;
        }

        String loseDays = null;
        String cargoString = null;

        if(currentRow < innerHeight-1) {
            sb.append(centerString(" ".repeat(innerWidth), innerWidth)).append("\n\n");
            currentRow+=3;

            StringBuilder cargo = new StringBuilder("");

            if (currentRow < innerHeight && baseCardActions != null && !baseCardActions.isEmpty()) {
                cargo = new StringBuilder();


                for (Map<String, Object> action : baseCardActions) {
                    String a = action.get("name") != null ? action.get("name").toString() : " ";

                    if(a.equals("LOSE DAYS")){
                        loseDays = "▼ " + action.get("value").toString();
                    }
                    else{
                        Map<String, Integer> cargos;
                        cargos = (Map<String, Integer>) action.get("value");

                        int lenghtToCenter = innerWidth;

                        if (cargos != null && !cargos.isEmpty()) {
                            int lengthToCenterTemp = innerWidth;

                            String RED = "\u001B[31m";
                            String GREEN = "\u001B[32m";
                            String BLUE = "\u001B[34m";
                            String YELLOW = "\u001B[33m";
                            RESET = color;
                            boolean first = false;

                            if (cargos.get("red") != 0) {
                                for (int i = 0; i < cargos.get("red"); i++) {
                                    if (!first) {
                                        first = true;
                                        cargo.append(RED).append("■").append(RESET);
                                        //cargo.append("■");
                                    } else {
                                        cargo.append(RED).append(" ■").append(RESET);
                                        //cargo.append(" ■");
                                    }
                                    lengthToCenterTemp += RED.length() + RESET.length();
                                }
                            }

                            if (cargos.get("blue") != 0) {
                                for (int i = 0; i < cargos.get("blue"); i++) {
                                    if (!first) {
                                        first = true;
                                        cargo.append(BLUE).append("■").append(RESET);
                                        //cargo.append("■");
                                    } else {
                                        cargo.append(BLUE).append(" ■").append(RESET);
                                        //cargo.append(" ■");
                                    }
                                    lengthToCenterTemp += BLUE.length() + RESET.length();
                                }
                            }

                            if (cargos.get("yellow") != 0) {
                                for (int i = 0; i < cargos.get("yellow"); i++) {
                                    if (!first) {
                                        first = true;
                                        cargo.append(YELLOW).append("■").append(RESET);
                                        //cargo.append("■");
                                    } else {
                                        cargo.append(YELLOW).append(" ■").append(RESET);
                                        //cargo.append(" ■");
                                    }
                                    lengthToCenterTemp += YELLOW.length() + RESET.length();
                                }
                            }

                            if (cargos.get("green") != 0) {
                                for (int i = 0; i < cargos.get("green"); i++) {
                                    if (!first) {
                                        first = true;
                                        cargo.append(GREEN).append("■").append(RESET);
                                        //cargo.append("■");
                                    } else {
                                        cargo.append(GREEN).append(" ■").append(RESET);
                                        //cargo.append(" ■");
                                    }
                                    lengthToCenterTemp += GREEN.length() + RESET.length();
                                }
                            }

                            if (lengthToCenterTemp > lenghtToCenter) {
                                lenghtToCenter = lengthToCenterTemp;
                            }

                            content = cargo.toString();
                            sb.append(centerString(content, lengthToCenterTemp));

                        }
                    }
                }
            }

            currentRow ++;
            sb.append("\n");
            currentRow++;
            remainingHeight = innerHeight - currentRow;
            sb.append(getVerticallyCenteredContent(loseDays, remainingHeight, innerWidth, color));
        }


        return sb.toString();

    }

    /**
     * Centers a string within a specified width by adding appropriate padding.
     *
     * @param content the string content to center
     * @param width the target width for centering
     * @return the centered string with padding, or truncated string if content exceeds width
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
     * Calculates and returns the number of planets available on a planet card.
     * This method is only applicable to cards with the name "PIANETI".
     *
     * @return the number of planets found in the card's base options, or 0 if not a planet card
     */
    public int getNumOfPlanets(){
        int planetCounter = 0;
        if(name.equals("PIANETI")){

            for (Map<String, Object> option : baseCardOptions) {
                for (Map.Entry<String, Object> entry : option.entrySet()) {
                    if (entry.getKey().startsWith("baseCard") && entry.getValue() instanceof List) {
                        planetCounter ++;
                    }
                }
            }

        }

        return planetCounter;
    }

    /**
     * Generates the TUI representation for planet cards showing multiple planetary destinations.
     * Each planet displays its cargo rewards and exploration time costs.
     *
     * <p>The rendering includes:</p>
     * <ul>
     * <li>Card name centered at the top</li>
     * <li>Multiple planet entries vertically centered</li>
     * <li>Colored cargo symbols for each planet's resources</li>
     * <li>Trip's days costs displayed at the bottom</li>
     * </ul>
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of planet destinations
     */
    private String getTuiRepresentationPlanets(int targetWidth, int targetHeight) {
        StringBuilder sb = new StringBuilder();

        int innerWidth = targetWidth - 2;
        int innerHeight = targetHeight - 2;


        int currentRow = 0;

        sb.append(getCenteredName(innerHeight, innerWidth));
        currentRow++;


        int lenghtToCenter = innerWidth;
        String content = null;

        List<Map<String, Object>> allPlanetActions = new ArrayList<>();
        List<Integer> allLoseDays = new ArrayList<>();

        if (currentRow < innerHeight && baseCardOptions != null && !baseCardOptions.isEmpty()) {
            StringBuilder planets = new StringBuilder();

            for (Map<String, Object> option : baseCardOptions) {
                for (Map.Entry<String, Object> entry : option.entrySet()) {
                    if (entry.getKey().startsWith("baseCard") && entry.getValue() instanceof List) {
                        List<Map<String, Object>> actions = (List<Map<String, Object>>) entry.getValue();

                        Map<String, Object> cargoAction = null;
                        Integer loseDays = null;

                        for (Map<String, Object> action : actions) {
                            if (action.get("name").equals("GAIN CARGO")) {
                                cargoAction = action;
                            } else if (action.get("name").equals("LOSE DAYS")) {
                                loseDays = (Integer) action.get("value");
                            }
                        }

                        if (cargoAction != null) {
                            allPlanetActions.add(cargoAction);
                            allLoseDays.add(loseDays != null ? loseDays : 0);
                        }
                    }

                }
            }

            //in base all innerHeight-2 (calcolo la i centrale e da li -size chiamo center string)
            int center = ((innerHeight - 1) / 2) + 1;
            //se ho n pianeti, ne metto n/2 (che arrotonda per difetto sopra e n-n/2 sotto), quindi la
            int start = center - allPlanetActions.size()/2;

            for (int r = currentRow; r < innerHeight-2; r++) {
                if(r<start || r>=start+(allPlanetActions.size())){
                    sb.append(" ".repeat(innerWidth));
                }
                else {
                    if (allPlanetActions != null && !allPlanetActions.isEmpty()) {
                        int lengthToCenterTemp = 0;

                        for (int p = 0; p < allPlanetActions.size(); p++) {
                            Map<String, Object> action = allPlanetActions.get(p);

                            Map<String, Integer> cargos = action.get("value") != null ? (Map<String, Integer>) action.get("value") : null;
                            planets = new StringBuilder("");
                            int cont = 0;

                            String RED = "\u001B[31m";
                            String GREEN = "\u001B[32m";
                            String BLUE = "\u001B[34m";
                            String YELLOW = "\u001B[33m";
                            String RESET = color;

                            boolean first = false;
                            lengthToCenterTemp = innerWidth;

                            if (cargos.get("red") != null) {
                                for (int i = 0; i < cargos.get("red"); i++) {
                                    if (!first) {
                                        first = true;
                                        planets.append(RED).append("■").append(RESET);
                                        //planets.append("■");
                                    } else {
                                        planets.append(RED).append(" ■").append(RESET);
                                        //planets.append(" ■");
                                    }
                                    lengthToCenterTemp += RED.length() + RESET.length();
                                }
                            }

                            if (cargos.get("blue") != null) {
                                for (int i = 0; i < cargos.get("blue"); i++) {
                                    if (!first) {
                                        first = true;
                                        planets.append(BLUE).append("■").append(RESET);
                                        //planets.append("■");
                                    } else {
                                        planets.append(BLUE).append(" ■").append(RESET);
                                        //planets.append(" ■");
                                    }
                                    lengthToCenterTemp += BLUE.length() + RESET.length();
                                }
                            }

                            if (cargos.get("yellow") != null) {
                                for (int i = 0; i < cargos.get("yellow"); i++) {
                                    if (!first) {
                                        first = true;
                                        planets.append(YELLOW).append("■").append(RESET);
                                        //planets.append("■");
                                    } else {
                                        planets.append(YELLOW).append(" ■").append(RESET);
                                        //planets.append(" ■");
                                    }
                                    lengthToCenterTemp += YELLOW.length() + RESET.length();
                                }
                            }

                            if (cargos.get("green") != null) {
                                for (int i = 0; i < cargos.get("green"); i++) {
                                    if (!first) {
                                        first = true;
                                        planets.append(GREEN).append("■").append(RESET);
                                        //planets.append("■");
                                    } else {
                                        planets.append(GREEN).append(" ■").append(RESET);
                                        //planets.append(" ■");
                                    }
                                    lengthToCenterTemp += GREEN.length() + RESET.length();
                                }
                            }

                            cont++;

                            if (lengthToCenterTemp > lenghtToCenter) {
                                lenghtToCenter = lengthToCenterTemp;
                            }

                            content = planets.toString();
                            sb.append(centerString(content, lengthToCenterTemp));

                            r++;

                        }
                    }
                    r--;
                }
            }
        }

        if(currentRow<innerHeight){
            sb.append(centerString("▼" + allLoseDays.get(0).toString(), innerWidth));
        }

        return sb.toString();
    }


    /**
     * Generates the TUI representation for abandoned ship encounter cards.
     * Shows the risks and rewards of salvaging derelict vessels.
     *
     * <p>The rendering includes:</p>
     * <ul>
     * <li>Crew loss indicators (ʘ-ʘ)</li>
     * <li>Time penalties (▼)</li>
     * <li>Credit rewards ($)</li>
     * </ul>
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of an abandoned ship encounter
     */
    private String getTuiRepresentationAbandonedShip(int targetWidth, int targetHeight) {
        String content = null;
        if (baseCardActions != null && !baseCardActions.isEmpty()) {

            StringBuilder abandonedShip = new StringBuilder();

            for (Map<String, Object> action : baseCardActions) {
                String name = action.get("name") != null ? (action.get("name").toString().toLowerCase()) : " ";

                switch (name) {
                    case "lose crew":
                        abandonedShip.append(" ×ʘ-ʘ");
                        break;
                    case "lose days":
                        abandonedShip.append(" ▼");
                        break;
                    case "credits":
                        abandonedShip.append(" $");
                        break;
                }

                String o = action.get("value") != null ? action.get("value").toString() : " ";

                abandonedShip.append(o);
            }
            content = abandonedShip.toString();
        }


        return getTuiRepresentationOnlyCentralDraw(targetWidth, targetHeight, content);
    }



    /**
     * Creates a centered card name display within the specified dimensions.
     * The name is colored using the card's color property and truncated if necessary.
     *
     * @param innerHeight the available height for the name display
     * @param innerWidth the available width for the name display
     * @return formatted string containing the centered card name
     */
    private String getCenteredName(int innerHeight, int innerWidth) {
        StringBuilder sbName = new StringBuilder();
        String nameString = getCardName();
        if (innerHeight > 0 && nameString != null) {
            sbName.append(color);
            String displayName = nameString.length() > innerWidth ? nameString.substring(0, innerWidth) : nameString;
            int padding = (innerWidth - displayName.length()) / 2;
            int rightPadding = innerWidth - displayName.length() - padding;

            sbName.append(" ".repeat(padding));
            sbName.append(displayName);
            sbName.append(" ".repeat(Math.max(0, rightPadding)));

        }

        return sbName.toString();
    }

    /**
     * Returns the name of the card for Tui representatioin
     *
     * @return string containing the card name
     */
    private String getCardName() {
        return switch (name) {
            case "SCHIAVISTI" -> "SLAVERS";
            case "CONTRABBANDIERI" -> "SMUGGLERS";
            case "PIRATI" -> "PIRATES";
            case "PIOGGIA DI METEORITI" -> "METEORIC SWARM";
            case "ZONA DI GUERRA" -> "COMBAT ZONE";
            case "SPAZIO APERTO" -> "OPEN SPACE";
            case "POLVERE STELLARE" -> "STARDUST";
            case "EPIDEMIA" -> "EPIDEMIC";
            case "SABOTAGGIO" -> "SABOTAGE";
            case "STAZIONE ABBANDONATA" -> "ABANDONED STATION";
            case "PIANETI" -> "PLANETS";
            case "NAVE ABBANDONATA" -> "ABANDONED SHIP";
            default -> "";
        };
    }

    /**
     * Centers content vertically within the available space.
     * Distributes padding evenly above and below the content.
     *
     * @param content the content to center vertically
     * @param availableHeight the total height available for centering
     * @param innerWidth the width of each line
     * @param color the ANSI color code to apply
     * @return formatted string with vertically centered content
     */
    private String getVerticallyCenteredContent(String content, int availableHeight, int innerWidth, String color) {
        StringBuilder sb = new StringBuilder();

        String[] lines = content.split("\n");

        int contentHeight = lines.length;
        int topPadding = (availableHeight - contentHeight) / 2;
        int bottomPadding = availableHeight - contentHeight - topPadding;

        for (int i = 0; i < topPadding; i++) {
            sb.append(color).append(" ".repeat(innerWidth));
        }

        for (String line : lines) {
            String displayLine = line.length() > innerWidth ? line.substring(0, innerWidth) : line;

            int padding = (innerWidth - line.length()) / 2;

            int rightPadding = innerWidth - displayLine.length() - padding;
            sb.append(color)
                    .append(" ".repeat(padding))
                    .append(displayLine)
                    .append(" ".repeat(Math.max(0, rightPadding)));
        }

        for (int i = 0; i < bottomPadding; i++) {
            sb.append(color).append(" ".repeat(innerWidth));
        }

        return sb.toString();
    }

    /**
     * Generic method for rendering cards that only need central content display.
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @param content the content to display in the center
     * @return formatted string representation with centered content
     */
    private String getTuiRepresentationOnlyCentralDraw(int targetWidth, int targetHeight, String content) {
        StringBuilder sb = new StringBuilder();

        // Calculate inner dimensions (excluding borders)
        int innerWidth = targetWidth - 2;
        int innerHeight = targetHeight - 2;

        // Top border
        /*sb.append(color).append("┌");
        for (int i = 0; i < innerWidth; i++) {
            sb.append("─");
        }
        sb.append("┐\n");*/

        int currentRow = 0;

        //centered name at the top
        sb.append(color).append(getCenteredName(innerHeight, innerWidth));
        currentRow++;

        // fill remaining rows with vertically centered content
        int remainingHeight = innerHeight - currentRow;
        sb.append(getVerticallyCenteredContent(content, remainingHeight, innerWidth, color));


        /*// Bottom border
        sb.append(color).append("└");
        for (int i = 0; i < innerWidth; i++) {
            sb.append("─");
        }
        sb.append("┘");*/

        return sb.toString();
    }

    /**
     * Generates the TUI representation for open space cards.
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of open space
     */
    private String getTuiRepresentationOpenSpace(int targetWidth, int targetHeight) {
        String content = "\uD83D\uDE80  ▲";
        return getTuiRepresentationOnlyCentralDraw(targetWidth, targetHeight, content);
    }

    /**
     * Generates the TUI representation for smuggler encounter cards.
     * Shows trading opportunities with cargo exchanges and alternative actions.
     *
     * <p>The rendering includes:</p>
     * <ul>
     * <li>Condition value and alternative action multiplier</li>
     * <li>Colored cargo symbols representing trade goods</li>
     * <li>Time penalties for the encounter</li>
     * </ul>
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of a smuggler encounter
     */
    private String getTuiRepresentationSmugglers(int targetWidth, int targetHeight) {
        String RESET = "\u001B[0m";
        String PURPLE = "\u001B[35m";
        String GR = "\u001B[90m";

        StringBuilder sb = new StringBuilder();

        int innerWidth = targetWidth - 2;
        int innerHeight = targetHeight - 2;

        int currentRow = 0;
        int remainingHeight = 0;

        sb.append(getCenteredName(innerHeight, innerWidth));
        currentRow++;

        String content = null;

        //if (currentRow < innerHeight && conditionName != null) {
        List<Integer> allSwarms = new ArrayList<>();

        StringBuilder temp = new StringBuilder();
        if(currentRow < innerHeight-1){
            //content = conditionValue.toString();
            int lengthToCenter = innerWidth;
            temp.append(conditionValue);

            String q = null;
            if (currentRow < innerHeight && alternativeCardActions != null && !alternativeCardActions.isEmpty()) {
                StringBuilder alternativeCard = new StringBuilder();

                for (Map<String, Object> action : alternativeCardActions) {
                    q = action.get("value") != null ? action.get("value").toString().toLowerCase() : " ";
                }
            }

            temp.append(" ".repeat(3)).append("×").append(GR).append("■").append(color).append(" " + q);

            sb.append(" ".repeat(innerWidth)).append("\n");
            sb/*.append(" ".repeat(innerWidth/5))*/.append(centerString(temp.toString(), innerWidth + GR.length() + color.length()))/*.append(" ".repeat(innerWidth-(innerWidth/5)-1))*/.append("\n");
            currentRow+=2;
        }

        String loseDays = null;
        String cargoString = null;

        if(currentRow < innerHeight-1) {
            sb.append(centerString(" ".repeat(innerWidth), innerWidth)).append("\n");
            currentRow++;

            StringBuilder planets = new StringBuilder("");

            if (currentRow < innerHeight && baseCardActions != null && !baseCardActions.isEmpty()) {
                planets = new StringBuilder();


                for (Map<String, Object> action : baseCardActions) {
                    currentRow++;
                    String a = action.get("name") != null ? action.get("name").toString() : " ";

                    if(a.equals("LOSE DAYS")){
                        loseDays = "▼ " + action.get("value").toString();
                    }
                    else{
                        Map<String, Integer> cargos;
                        cargos = (Map<String, Integer>) action.get("value");

                        int lenghtToCenter = innerWidth;

                        if (cargos != null && !cargos.isEmpty()) {
                            int lengthToCenterTemp = innerWidth;

                            String RED = "\u001B[31m";
                            String GREEN = "\u001B[32m";
                            String BLUE = "\u001B[34m";
                            String YELLOW = "\u001B[33m";
                            RESET = color;
                            boolean first = false;

                            if (cargos.get("red") != 0) {
                                for (int i = 0; i < cargos.get("red"); i++) {
                                    if (!first) {
                                        first = true;
                                        planets.append(RED).append("■").append(RESET);
                                        //planets.append("■");
                                    } else {
                                        planets.append(RED).append(" ■").append(RESET);
                                        //planets.append(" ■");
                                    }
                                    lengthToCenterTemp += RED.length() + RESET.length();
                                }
                            }

                            if (cargos.get("blue") != 0) {
                                for (int i = 0; i < cargos.get("blue"); i++) {
                                    if (!first) {
                                        first = true;
                                        planets.append(BLUE).append("■").append(RESET);
                                        //planets.append("■");
                                    } else {
                                        planets.append(BLUE).append(" ■").append(RESET);
                                        //planets.append(" ■");
                                    }
                                    lengthToCenterTemp += BLUE.length() + RESET.length();
                                }
                            }

                            if (cargos.get("yellow") != 0) {
                                for (int i = 0; i < cargos.get("yellow"); i++) {
                                    if (!first) {
                                        first = true;
                                        planets.append(YELLOW).append("■").append(RESET);
                                        //planets.append("■");
                                    } else {
                                        planets.append(YELLOW).append(" ■").append(RESET);
                                        //planets.append(" ■");
                                    }
                                    lengthToCenterTemp += YELLOW.length() + RESET.length();
                                }
                            }

                            if (cargos.get("green") != 0) {
                                for (int i = 0; i < cargos.get("green"); i++) {
                                    if (!first) {
                                        first = true;
                                        planets.append(GREEN).append("■").append(RESET);
                                        //planets.append("■");
                                    } else {
                                        planets.append(GREEN).append(" ■").append(RESET);
                                        //planets.append(" ■");
                                    }
                                    lengthToCenterTemp += GREEN.length() + RESET.length();
                                }
                            }

                            if (lengthToCenterTemp > lenghtToCenter) {
                                lenghtToCenter = lengthToCenterTemp;
                            }

                            content = planets.toString();
                            sb.append(centerString(content, lengthToCenterTemp)).append("\n");
                            currentRow++;

                            }
                    }
                }
            }

            currentRow ++;
            remainingHeight = targetHeight - currentRow;

            int topPadding = (targetHeight - remainingHeight)/2;

            for(int i = topPadding; i > 0; i--) {
                sb.append(" ".repeat(innerWidth)).append("\n");
                currentRow++;
            }
            sb.append(centerString(loseDays, innerWidth)).append("\n");

        }

        return sb.toString();


    }

    //FIXME REVIEW
    /**
     * Generates the TUI representation for slaver encounter cards.
     * Shows crew-related encounters with potential losses and credit rewards.
     *
     * <p>The rendering includes:</p>
     * <ul>
     * <li>Condition value with crew symbols (◉-◉)</li>
     * <li>Alternative action multipliers</li>
     * <li>Time penalties and credit rewards</li>
     * </ul>
     *
     * @param targetWidth the desired width of the rendered card
     * @param targetHeight the desired height of the rendered card
     * @return formatted string representation of a slaver encounter
     */
    private String getTuiRepresentationSlavers(int targetWidth, int targetHeight) {
            String RESET = "\u001B[0m";
            String PURPLE = "\u001B[35m";
            String GR = "\u001B[90m";

            StringBuilder sb = new StringBuilder();

            int innerWidth = targetWidth - 2;
            int innerHeight = targetHeight - 2;

            int currentRow = 0;
            int remainingHeight = 0;

            sb.append(getCenteredName(innerHeight, innerWidth));
            currentRow++;

            String content = null;

            //if (currentRow < innerHeight && conditionName != null) {
            List<Integer> allSwarms = new ArrayList<>();

            StringBuilder temp = new StringBuilder();
            sb.append(" ".repeat(2*innerWidth));
            currentRow+=2;

            if(currentRow < innerHeight-1){
                //content = conditionValue.toString();
                int lengthToCenter = innerWidth;
                temp.append(conditionValue);

                String q = null;
                if (currentRow < innerHeight && alternativeCardActions != null && !alternativeCardActions.isEmpty()) {
                    StringBuilder alternativeCard = new StringBuilder();

                    for (Map<String, Object> action : alternativeCardActions) {
                        q = action.get("value") != null ? action.get("value").toString().toLowerCase() : " ";
                    }
                }

                temp.append(" ".repeat(3)).append("×").append(GR).append("◉-◉").append(color).append(" " + q);


                sb.append(" ".repeat(innerWidth));
                sb/*.append(" ".repeat(innerWidth/5))*/.append(centerString(temp.toString(), innerWidth + GR.length() + color.length()))/*.append(" ".repeat(innerWidth-(innerWidth/5)-1))*/;
                currentRow+=2;
            }


        StringBuilder slavers = new StringBuilder("");

        if(currentRow < innerHeight-1) {
            sb.append(centerString(" ".repeat(innerWidth), innerWidth));
            currentRow++;

            if (currentRow < innerHeight && baseCardActions != null && !baseCardActions.isEmpty()) {
                for (Map<String, Object> action : baseCardActions) {
                    String reward = action.get("name") != null ? action.get("name").toString() : " ";

                    switch (reward) {
                        case "LOSE DAYS":
                            slavers.append("▼ ");
                            break;
                        case "CREDITS":
                            slavers.append("  $ ");
                            break;
                        default:
                            break;
                    }

                    String value = action.get("value") != null ? action.get("value").toString() : " ";
                    slavers.append(value);
                }


                remainingHeight = innerHeight - currentRow;
                sb.append(getVerticallyCenteredContent(slavers.toString(), remainingHeight, innerWidth, color));
            }
        }

            return sb.toString();
    }

    /**
     * Centers content both horizontally and vertically within specified dimensions.
     * Truncates content if it exceeds the target width.
     *
     * @param content the content to center
     * @param targetWidth the target width for the centered content
     * @param targetHeight the target height for the centered content
     * @return formatted string with centered content and appropriate padding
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
     * Compares this ClientCard with another object for equality.
     * Two ClientCard objects are considered equal if they have the same cardID.
     *
     * @param o the object to compare with this ClientCard
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ClientCard that = (ClientCard) o;
        return cardID == that.cardID;
    }

    /**
     * Returns a hash code value for this ClientCard.
     * The hash code is based on the cardID field.
     *
     * @return a hash code value for this object
     */
    @Override
    public int hashCode() {
        return Objects.hash(cardID);
    }

}
