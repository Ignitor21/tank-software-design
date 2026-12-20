package ru.mipt.bit.platformer.generation;

import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RandomLevelGenerator implements LevelGenerator {

    private final int widthInTiles;
    private final int heightInTiles;
    private final int treeCount;
    private final Random random;

    public RandomLevelGenerator(int widthInTiles, int heightInTiles, int treeCount, Random random) {
        if (widthInTiles <= 0 || heightInTiles <= 0) {
            throw new IllegalArgumentException("Level dimensions must be positive");
        }
        if (treeCount < 0) {
            throw new IllegalArgumentException("Tree count must not be negative: " + treeCount);
        }
        this.widthInTiles = widthInTiles;
        this.heightInTiles = heightInTiles;
        this.treeCount = treeCount;
        this.random = random;
    }

    @Override
    public LevelLayout generate() {
        if (treeCount + 1L > (long) widthInTiles * heightInTiles) {
            throw new IllegalArgumentException("Level " + widthInTiles + "x" + heightInTiles
                    + " can't fit a player and " + treeCount + " trees");
        }
        List<GridPoint2> tiles = allTiles(widthInTiles, heightInTiles);
        Collections.shuffle(tiles, random);
        return new LevelLayout(widthInTiles, heightInTiles, tiles.get(0), tiles.subList(1, treeCount + 1));
    }

    private static List<GridPoint2> allTiles(int widthInTiles, int heightInTiles) {
        List<GridPoint2> tiles = new ArrayList<>();
        for (int x = 0; x < widthInTiles; x++) {
            for (int y = 0; y < heightInTiles; y++) {
                tiles.add(new GridPoint2(x, y));
            }
        }
        return tiles;
    }
}
