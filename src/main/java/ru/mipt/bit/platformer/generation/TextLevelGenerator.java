package ru.mipt.bit.platformer.generation;

import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.List;

/**
 * LevelGenerator adapter. Reads a level layout from text rows.
 */
public class TextLevelGenerator implements LevelGenerator {

    private static final char TREE = 'T';
    private static final char PLAYER = 'X';
    private static final char EMPTY = '_';

    private final List<String> rows;

    public TextLevelGenerator(List<String> lines) {
        this.rows = withoutTrailingBlankLines(lines);
    }

    @Override
    public LevelLayout generate() {
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Level is empty");
        }
        int width = rows.get(0).length();
        int height = rows.size();

        GridPoint2 playerPosition = null;
        List<GridPoint2> treePositions = new ArrayList<>();
        for (int row = 0; row < height; row++) {
            String line = rows.get(row);
            if (line.length() != width) {
                throw new IllegalArgumentException("Row " + (row + 1) + " has length " + line.length()
                        + ", expected " + width);
            }
            int y = height - 1 - row;
            for (int x = 0; x < width; x++) {
                char cell = line.charAt(x);
                GridPoint2 position = new GridPoint2(x, y);
                if (cell == TREE) {
                    treePositions.add(position);
                } else if (cell == PLAYER) {
                    if (playerPosition != null) {
                        throw new IllegalArgumentException("Level has more than one player position");
                    }
                    playerPosition = position;
                } else if (cell != EMPTY) {
                    throw new IllegalArgumentException("Unknown cell '" + cell + "' at row " + (row + 1)
                            + ", column " + (x + 1));
                }
            }
        }
        if (playerPosition == null) {
            throw new IllegalArgumentException("Level has no player position");
        }
        return new LevelLayout(width, height, playerPosition, treePositions);
    }

    private static List<String> withoutTrailingBlankLines(List<String> lines) {
        List<String> result = new ArrayList<>(lines);
        while (!result.isEmpty() && result.get(result.size() - 1).trim().isEmpty()) {
            result.remove(result.size() - 1);
        }
        return result;
    }
}
