package org.example.gc03;

import org.example.gc03.Exceptions.InvalidArgumentException;
import org.example.gc03.Model.Color;
import org.example.gc03.Model.Ships.SecondLevelShip;
import org.example.gc03.Model.Tiles.Tile;
import org.example.gc03.utils.Position;

public class TestSecondLevelShip extends SecondLevelShip {
    public TestSecondLevelShip(Color color){
        super(color);
    }

    @Override
    public void addTile(Tile tile, Position position) throws InvalidArgumentException {
        if(!(isNotAvailablePos(position)) && !(indexOutOfBound(position.getX(), position.getY())) && tiles[position.getX()][position.getY()] == null) {
            tiles[position.getX()][position.getY()] = tile;
            return;
        }
        throw new InvalidArgumentException("Invalid Position!");
    }
}
