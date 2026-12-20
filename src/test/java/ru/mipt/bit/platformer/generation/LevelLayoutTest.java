package ru.mipt.bit.platformer.generation;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.Test;

import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LevelLayoutTest {

    @Test
    void changingReturnedPlayerPositionDoesNotChangeLayout() {
        LevelLayout layout = new LevelLayout(3, 3, new GridPoint2(0, 0), singletonList(new GridPoint2(1, 1)));

        layout.getPlayerPosition().set(-1, -1);

        assertEquals(new GridPoint2(0, 0), layout.getPlayerPosition());
    }

    @Test
    void changingReturnedTreePositionDoesNotChangeLayout() {
        LevelLayout layout = new LevelLayout(3, 3, new GridPoint2(0, 0), singletonList(new GridPoint2(1, 1)));

        layout.getTreePositions().get(0).set(-1, -1);

        assertEquals(new GridPoint2(1, 1), layout.getTreePositions().get(0));
    }

    @Test
    void treePositionsAreUnmodifiable() {
        LevelLayout layout = new LevelLayout(3, 3, new GridPoint2(0, 0), singletonList(new GridPoint2(1, 1)));

        assertThrows(UnsupportedOperationException.class, () -> layout.getTreePositions().clear());
    }
}
