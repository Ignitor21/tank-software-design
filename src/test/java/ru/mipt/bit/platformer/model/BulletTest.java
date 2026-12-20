package ru.mipt.bit.platformer.model;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BulletTest {

    private static final float TANK_SPEED = 0.4f;
    private static final float BULLET_SPEED = 0.1f;

    @Test
    void tankShotSpawnsBulletInFrontOfTank() {
        Tank tank = new Tank(new GridPoint2(1, 1), Direction.RIGHT, TANK_SPEED);
        Level level = new Level(5, 5, singletonList(tank));

        tank.shoot(level);

        assertEquals(1, bulletsAt(level, new GridPoint2(2, 1)).size());
    }

    @Test
    void bulletFliesInTankDirection() {
        Tank tank = new Tank(new GridPoint2(1, 1), Direction.RIGHT, TANK_SPEED, Tank.DEFAULT_HEALTH,
                Tank.DEFAULT_BULLET_DAMAGE, BULLET_SPEED);
        Level level = new Level(6, 5, singletonList(tank));
        tank.shoot(level);
        Bullet bullet = bulletsAt(level, new GridPoint2(2, 1)).get(0);

        bullet.update(0f);
        bullet.update(BULLET_SPEED);

        assertEquals(new GridPoint2(3, 1), bullet.getCoordinates());
    }

    @Test
    void bulletRemainsVisibleBeforeReachingTreeAcrossFreeTile() {
        Tank tank = new Tank(new GridPoint2(1, 1), Direction.RIGHT, TANK_SPEED);
        Tree tree = new Tree(new GridPoint2(3, 1));
        Level level = new Level(5, 5, asList(tank, tree));
        tank.shoot(level);
        Bullet bullet = bulletsAt(level, new GridPoint2(2, 1)).get(0);

        level.update(1f / 60f);

        assertTrue(bullet.isAlive());
        assertTrue(level.objectsAt(new GridPoint2(2, 1)).contains(bullet));

        level.update(TANK_SPEED);

        assertFalse(bullet.isAlive());
        assertEquals(singletonList(tree), level.objectsAt(new GridPoint2(3, 1)));
    }

    @Test
    void bulletRemainsVisibleWhenSpawnedOnLastTile() {
        Tank tank = new Tank(new GridPoint2(3, 1), Direction.RIGHT, TANK_SPEED);
        Level level = new Level(5, 5, singletonList(tank));
        tank.shoot(level);
        Bullet bullet = bulletsAt(level, new GridPoint2(4, 1)).get(0);

        level.update(1f / 60f);

        assertTrue(bullet.isAlive());
        assertTrue(level.objectsAt(new GridPoint2(4, 1)).contains(bullet));

        level.update(TANK_SPEED);

        assertFalse(bullet.isAlive());
        assertTrue(level.isFree(new GridPoint2(4, 1)));
    }

    @Test
    void bulletLeavesLevelThroughBorder() {
        Tank tank = new Tank(new GridPoint2(4, 1), Direction.RIGHT, TANK_SPEED);
        Level level = new Level(6, 5, singletonList(tank));
        tank.shoot(level);
        Bullet bullet = bulletsAt(level, new GridPoint2(5, 1)).get(0);

        bullet.update(0f);
        assertTrue(bullet.isAlive());
        bullet.update(TANK_SPEED);

        assertFalse(bullet.isAlive());
    }

    @Test
    void bulletVanishesOnTreeCollision() {
        Tank tank = new Tank(new GridPoint2(1, 1), Direction.RIGHT, TANK_SPEED);
        Tree tree = new Tree(new GridPoint2(2, 1));
        Level level = new Level(5, 5, asList(tank, tree));

        tank.shoot(level);

        assertTrue(bulletsAt(level, new GridPoint2(2, 1)).isEmpty());
        assertEquals(singletonList(tree), level.objectsAt(new GridPoint2(2, 1)));
    }

    @Test
    void adjacentTankIsHitImmediately() {
        Tank shooter = new Tank(new GridPoint2(1, 1), Direction.RIGHT, TANK_SPEED, 100, 30);
        Tank target = new Tank(new GridPoint2(2, 1), Direction.LEFT, TANK_SPEED);
        Level level = new Level(5, 5, asList(shooter, target));

        shooter.shoot(level);

        assertEquals(70, target.getHealth());
        assertTrue(bulletsAt(level, new GridPoint2(2, 1)).isEmpty());
    }

    @Test
    void bulletDamagesTankItRunsInto() {
        Tank shooter = new Tank(new GridPoint2(0, 1), Direction.RIGHT, TANK_SPEED, 100, 40, BULLET_SPEED);
        Tank target = new Tank(new GridPoint2(3, 1), Direction.LEFT, TANK_SPEED);
        Level level = new Level(5, 5, asList(shooter, target));
        shooter.shoot(level);
        Bullet bullet = bulletsAt(level, new GridPoint2(1, 1)).get(0);

        bullet.update(0f);
        bullet.update(BULLET_SPEED);
        bullet.update(0f);

        assertEquals(100, target.getHealth());
        assertTrue(bullet.isAlive());
        bullet.update(BULLET_SPEED);

        assertEquals(60, target.getHealth());
        assertFalse(bullet.isAlive());
    }

    @Test
    void tanksWithZeroHealthAreRemovedAfterUpdate() {
        Tank shooter = new Tank(new GridPoint2(1, 1), Direction.RIGHT, TANK_SPEED, 100, 100);
        Tank target = new Tank(new GridPoint2(2, 1), Direction.LEFT, TANK_SPEED);
        Level level = new Level(5, 5, asList(shooter, target));

        shooter.shoot(level);
        level.update(0f);

        assertTrue(level.isFree(new GridPoint2(2, 1)));
    }

    @Test
    void bulletsDestroyEachOtherOnCollision() {
        Level level = new Level(5, 1, emptyList());
        Bullet first = new Bullet(new GridPoint2(1, 0), Direction.RIGHT, BULLET_SPEED, 10, level, null);
        Bullet second = new Bullet(new GridPoint2(3, 0), Direction.LEFT, BULLET_SPEED, 10, level, null);
        level.addObject(first);
        level.addObject(second);

        level.update(0f);

        assertTrue(first.isAlive());
        assertTrue(second.isAlive());
        level.update(BULLET_SPEED);

        assertFalse(first.isAlive());
        assertFalse(second.isAlive());
    }

    @Test
    void damageIsIndependentOfHowOneSecondIsSplit() {
        assertEquals(75, healthAfterFlight(1, 1f));
        assertEquals(75, healthAfterFlight(10, 0.1f));
    }

    private int healthAfterFlight(int frames, float deltaTime) {
        Tank shooter = new Tank(new GridPoint2(0, 0), Direction.RIGHT, TANK_SPEED, 100, 25, BULLET_SPEED);
        Tank target = new Tank(new GridPoint2(6, 0), Direction.LEFT, TANK_SPEED);
        Level level = new Level(10, 1, asList(shooter, target));
        shooter.shoot(level);

        for (int i = 0; i < frames; i++) {
            level.update(deltaTime);
        }

        return target.getHealth();
    }

    @Test
    void wholeStepsDoNotStartAnExtraStepDueToRounding() {
        Level level = new Level(10, 1, emptyList());
        Bullet bullet = new Bullet(new GridPoint2(0, 0), Direction.RIGHT, BULLET_SPEED, 10, level, null);
        level.addObject(bullet);

        level.update(0.3f);

        assertEquals(new GridPoint2(3, 0), bullet.getCoordinates());
        assertFalse(bullet.isMoving());
    }

    @Test
    void partialStepCarriesOverAfterCrossingSeveralTiles() {
        Level level = new Level(10, 1, emptyList());
        Bullet bullet = new Bullet(new GridPoint2(0, 0), Direction.RIGHT, BULLET_SPEED, 10, level, null);
        level.addObject(bullet);

        bullet.update(0.25f);

        assertEquals(new GridPoint2(2, 0), bullet.getCoordinates());
        assertEquals(new GridPoint2(3, 0), bullet.getDestinationCoordinates());
        assertEquals(0.5f, bullet.getMovementProgress(), 1e-6f);
        bullet.update(0.75f);
        assertFalse(bullet.isAlive());
    }

    @Test
    void longFrameStopsBulletAtFirstObstacle() {
        Tree tree = new Tree(new GridPoint2(3, 0));
        Tank target = new Tank(new GridPoint2(4, 0), Direction.LEFT, TANK_SPEED);
        Level level = new Level(6, 1, asList(tree, target));
        Bullet bullet = new Bullet(new GridPoint2(0, 0), Direction.RIGHT, BULLET_SPEED, 10, level, null);
        level.addObject(bullet);

        level.update(1f);

        assertFalse(bullet.isAlive());
        assertEquals(new GridPoint2(3, 0), bullet.getCoordinates());
        assertEquals(100, target.getHealth());
    }

    @Test
    void bulletsFollowingEachOtherKeepTheirDistanceInEitherUpdateOrder() {
        for (boolean rearFirst : asList(true, false)) {
            Level level = new Level(10, 1, emptyList());
            Bullet rear = new Bullet(new GridPoint2(1, 0), Direction.RIGHT, BULLET_SPEED, 10, level, null);
            Bullet front = new Bullet(new GridPoint2(2, 0), Direction.RIGHT, BULLET_SPEED, 10, level, null);
            level.addObject(rearFirst ? rear : front);
            level.addObject(rearFirst ? front : rear);

            level.update(0.05f);
            level.update(0.25f);

            assertTrue(rear.isAlive());
            assertTrue(front.isAlive());
            assertEquals(new GridPoint2(4, 0), rear.getCoordinates());
            assertEquals(new GridPoint2(5, 0), front.getCoordinates());
        }
    }

    @Test
    void opposingBulletsMeetBetweenAdjacentTiles() {
        Level level = new Level(5, 1, emptyList());
        Bullet left = new Bullet(new GridPoint2(1, 0), Direction.RIGHT, BULLET_SPEED, 10, level, null);
        Bullet right = new Bullet(new GridPoint2(2, 0), Direction.LEFT, BULLET_SPEED, 10, level, null);
        level.addObject(left);
        level.addObject(right);

        level.update(BULLET_SPEED / 4);
        assertTrue(left.isAlive());
        assertTrue(right.isAlive());
        level.update(BULLET_SPEED / 4);

        assertFalse(left.isAlive());
        assertFalse(right.isAlive());
    }

    @Test
    void fasterBulletCatchesSlowerBulletBetweenTiles() {
        Level level = new Level(8, 1, emptyList());
        Bullet rear = new Bullet(new GridPoint2(0, 0), Direction.RIGHT, BULLET_SPEED, 10, level, null);
        Bullet front = new Bullet(new GridPoint2(1, 0), Direction.RIGHT, 3 * BULLET_SPEED, 10, level, null);
        level.addObject(rear);
        level.addObject(front);

        level.update(BULLET_SPEED);
        assertTrue(rear.isAlive());
        assertTrue(front.isAlive());
        level.update(BULLET_SPEED);

        assertFalse(rear.isAlive());
        assertFalse(front.isAlive());
    }

    @Test
    void oneLongFrameDoesNotLetOpposingBulletsPassThroughEachOther() {
        Level level = new Level(12, 1, emptyList());
        Bullet left = new Bullet(new GridPoint2(2, 0), Direction.RIGHT, BULLET_SPEED, 10, level, null);
        Bullet right = new Bullet(new GridPoint2(7, 0), Direction.LEFT, BULLET_SPEED, 10, level, null);
        level.addObject(left);
        level.addObject(right);

        level.update(0.4f);

        assertFalse(left.isAlive());
        assertFalse(right.isAlive());
    }

    @Test
    void changingReturnedCoordinatesCannotRedirectBullet() {
        Level level = new Level(5, 1, emptyList());
        Bullet bullet = new Bullet(new GridPoint2(0, 0), Direction.RIGHT, BULLET_SPEED, 10, level, null);
        level.addObject(bullet);
        level.update(BULLET_SPEED / 2);

        bullet.getCoordinates().set(-1, -1);
        bullet.getDestinationCoordinates().set(4, 0);

        assertEquals(new GridPoint2(0, 0), bullet.getCoordinates());
        assertEquals(new GridPoint2(1, 0), bullet.getDestinationCoordinates());
        level.update(BULLET_SPEED / 2);
        assertEquals(new GridPoint2(1, 0), bullet.getCoordinates());
    }

    private static List<Bullet> bulletsAt(Level level, GridPoint2 coordinates) {
        return bullets(level.objectsAt(coordinates));
    }

    private static List<Bullet> bullets(List<GameObject> objects) {
        List<Bullet> result = new ArrayList<>();
        for (GameObject object : objects) {
            if (object instanceof Bullet) {
                result.add((Bullet) object);
            }
        }
        return result;
    }
}
