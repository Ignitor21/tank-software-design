package ru.mipt.bit.platformer.generation;

import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static java.util.Collections.unmodifiableList;

public class LevelLayout {

    private final int widthInTiles;
    private final int heightInTiles;
    private final GridPoint2 playerPosition;
    private final List<GridPoint2> treePositions;

    public LevelLayout(int widthInTiles, int heightInTiles, GridPoint2 playerPosition,
                       Collection<GridPoint2> treePositions) {
        this.widthInTiles = widthInTiles;
        this.heightInTiles = heightInTiles;
        this.playerPosition = new GridPoint2(playerPosition);
        this.treePositions = copyOf(treePositions);
    }

    public int getWidthInTiles() {
        return widthInTiles;
    }

    public int getHeightInTiles() {
        return heightInTiles;
    }

    public GridPoint2 getPlayerPosition() {
        return new GridPoint2(playerPosition);
    }

    public List<GridPoint2> getTreePositions() {
        return unmodifiableList(copyOf(treePositions));
    }

    private static List<GridPoint2> copyOf(Collection<GridPoint2> positions) {
        List<GridPoint2> copy = new ArrayList<>();
        for (GridPoint2 position : positions) {
            copy.add(new GridPoint2(position));
        }
        return copy;
    }
}
