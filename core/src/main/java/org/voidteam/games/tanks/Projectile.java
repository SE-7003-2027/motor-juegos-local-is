package org.voidteam.games.tanks;

import org.voidteam.engine.api.Bounds2D;

/** Sale por el centro del lado al que apunta el tanque. */
final class Projectile {
    private static final float SIZE = 8f;
    private static final float SPEED = 420f;

    private final Tank owner;
    private final Tank.Direction direction;
    private float x;
    private float y;

    Projectile(Tank owner) {
        this.owner = owner;
        direction = owner.getDirection();
        Bounds2D tank = owner.getBounds();
        float center = (Tank.SIZE - SIZE) / 2f;
        float offset = (Tank.SIZE + SIZE) / 2f;
        x = tank.x() + center + direction.dx * offset;
        y = tank.y() + center + direction.dy * offset;
    }

    Tank getOwner() {
        return owner;
    }

    Bounds2D getBounds() {
        return new Bounds2D(x, y, SIZE, SIZE);
    }

    void advance() {
        x += direction.dx * SPEED / TankMatch.STEPS_PER_SECOND;
        y += direction.dy * SPEED / TankMatch.STEPS_PER_SECOND;
    }
}