package org.example.gc03.Model.Cards;

import org.example.gc03.Model.Boxes.Box;
import org.example.gc03.Model.Boxes.BoxType;
import org.example.gc03.Model.Cards.Decorators.GainCargoDecorator;
import org.example.gc03.Model.Cards.PlanetCard;
import org.example.gc03.Model.Cards.ProgressiveCard;
import org.example.gc03.Model.Color;
import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Exceptions.MissingCardDecisionException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Dice;
import org.example.gc03.Model.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class PlanetCardTest {
    BaseCard singlePlanet;
    ProgressiveCard planets;
    GainCargoDecorator decorator;
    GainCargoDecorator decorator2;
    Player player;
    Box b1, b2, b3;

    @Test
    void use() throws InvalidArgumentException, MissingCardDecisionException {
        //tests the planet card
        planets = new PlanetCard("x", 0, "x", 0);
        singlePlanet = new BaseCard("x", 0, "x", 0);
        List<Box> boxes = new ArrayList<Box>();
        b1 = new Box(BoxType.GREEN);
        b2 = new Box(BoxType.YELLOW);
        b3 = new Box(BoxType.RED);
        boxes.add(b1);
        boxes.add(b2);
        decorator = new GainCargoDecorator(singlePlanet, boxes);
        planets.addSubCard(decorator);


        player = new Player("ninja", 0, Color.BLUE, new Dice(0));

        try{
            planets.use(player);
        }catch(MissingCardDecisionException e){
            System.out.println("caught expected exception");
        }

        player.getDecisionManager().setPlanetIndex(0);
        try{
            planets.use(player);
        }catch(MissingCardDecisionException e){
            System.out.println("caught expected exception");
        }
    }
}