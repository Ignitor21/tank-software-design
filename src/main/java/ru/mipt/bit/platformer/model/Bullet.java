package ru.mipt.bit.platformer.model;

import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.List;

public class Bullet implements GameObject {

    private static final double STEP_EPSILON = 1e-6;

    private final GameWorld world;
    private final GameObject owner;
    private final Direction direction;
    private final float stepDuration;
    private final int damage;
    private final GridPoint2 coordinates;
    private final GridPoint2 destinationCoordinates;
    private double movementProgress;
    private boolean alive = true;

    public Bullet(GridPoint2 initialCoordinates, Direction direction, float stepDuration, int damage,
                  GameWorld world, GameObject owner) {
        if (!Float.isFinite(stepDuration) || stepDuration <= 0) {
            throw new IllegalArgumentException("Bullet step duration must be positive and finite");
        }
        if (damage < 0) {
            throw new IllegalArgumentException("Damage must not be negative: " + damage);
        }
        this.coordinates = new GridPoint2(initialCoordinates);
        this.destinationCoordinates = new GridPoint2(initialCoordinates);
        this.direction = direction;
        this.stepDuration = stepDuration;
        this.damage = damage;
        this.world = world;
        this.owner = owner;
        this.movementProgress = 1f;
    }

    public void resolveSpawnCollision() {
        if (alive) {
            resolveTileCollision();
        }
    }

    @Override
    public void update(float deltaTime) {
        if (alive) {
            List<Bullet> bullets = new ArrayList<>(1);
            bullets.add(this);
            updateAll(bullets, deltaTime);
        }
    }

    static void updateAll(List<Bullet> bullets, float deltaTime) {
        if (bullets.isEmpty() || deltaTime <= 0) {
            return;
        }
        if (!Float.isFinite(deltaTime)) {
            throw new IllegalArgumentException("Time interval must be finite");
        }
        double remaining = deltaTime;
        List<Bullet> collisions = new ArrayList<>();
        double roundingError = Math.ulp(deltaTime) * 0.5;
        while (remaining > roundingError && !bullets.isEmpty()) {
            double elapsed = remaining;
            for (Bullet bullet : bullets) {
                elapsed = Math.min(elapsed, bullet.prepareStep());
            }
            collisions.clear();
            elapsed = findFirstCollisions(bullets, elapsed, collisions);
            for (Bullet bullet : bullets) {
                bullet.advance(elapsed);
            }
            for (Bullet bullet : collisions) {
                bullet.destroy();
            }
            for (Bullet bullet : bullets) {
                if (bullet.alive && !bullet.isMoving()) {
                    bullet.resolveTileCollision();
                }
            }
            bullets.removeIf(bullet -> !bullet.alive);
            remaining -= elapsed;
        }
    }

    private double prepareStep() {
        if (!isMoving()) {
            destinationCoordinates.set(direction.apply(coordinates));
            movementProgress = 0;
        }
        return (1 - movementProgress) * stepDuration;
    }

    private static double findFirstCollisions(List<Bullet> bullets, double limit, List<Bullet> collisions) {
        for (int i = 0; i < bullets.size(); i++) {
            Bullet first = bullets.get(i);
            for (int j = i + 1; j < bullets.size(); j++) {
                Bullet second = bullets.get(j);
                double meeting = first.timeToMeetOnEdge(second);
                if (meeting < limit) {
                    collisions.clear();
                    limit = meeting;
                }
                if (meeting == limit) {
                    collisions.add(first);
                    collisions.add(second);
                }
            }
        }
        return limit;
    }

    private double timeToMeetOnEdge(Bullet other) {
        if (coordinates.equals(other.destinationCoordinates) && destinationCoordinates.equals(other.coordinates)) {
            double distance = 1 - movementProgress - other.movementProgress;
            return Math.max(0, distance) / (1.0 / stepDuration + 1.0 / other.stepDuration);
        }
        if (coordinates.equals(other.coordinates) && direction == other.direction) {
            double distance = other.movementProgress - movementProgress;
            if (distance == 0) {
                return 0;
            }
            double relativeSpeed = 1.0 / stepDuration - 1.0 / other.stepDuration;
            if (distance * relativeSpeed > 0) {
                return distance / relativeSpeed;
            }
        }
        return Double.POSITIVE_INFINITY;
    }

    private void advance(double elapsed) {
        movementProgress += elapsed / stepDuration;
        if (movementProgress >= 1 - STEP_EPSILON) {
            movementProgress = 1;
            coordinates.set(destinationCoordinates);
        }
    }

    @Override
    public boolean occupies(GridPoint2 coordinates) {
        return alive && this.coordinates.equals(coordinates);
    }

    @Override
    public boolean isAlive() {
        return alive;
    }

    private void resolveTileCollision() {
        if (!world.isInside(coordinates)) {
            destroy();
            return;
        }
        boolean hit = false;
        for (GameObject object : world.objectsAt(coordinates)) {
            if (object == this || object == owner) {
                continue;
            }
            if (object instanceof Bullet) {
                Bullet other = (Bullet) object;
                if (other.isMoving()) {
                    continue;
                }
                other.destroy();
            } else if (object instanceof Damageable) {
                ((Damageable) object).takeDamage(damage);
            }
            hit = true;
        }
        if (hit) {
            destroy();
        }
    }

    private void destroy() {
        if (!alive) {
            return;
        }
        alive = false;
        world.removeObject(this);
    }

    public boolean isMoving() {
        return movementProgress < 1;
    }

    public GridPoint2 getCoordinates() {
        return new GridPoint2(coordinates);
    }

    public GridPoint2 getDestinationCoordinates() {
        return new GridPoint2(destinationCoordinates);
    }

    public float getMovementProgress() {
        return (float) movementProgress;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getDamage() {
        return damage;
    }
}
