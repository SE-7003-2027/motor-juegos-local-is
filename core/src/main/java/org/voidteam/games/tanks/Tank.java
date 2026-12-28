package org.voidteam.games.tanks;

import org.voidteam.engine.api.Bounds2D;

final class Tank {
    static final float SIZE = 40f;

    // El mismo dato orienta la imagen, el movimiento y el disparo.
    enum Direction {
        UP(0, 1, 0), DOWN(0, -1, 180), LEFT(-1, 0, 90), RIGHT(1, 0, -90);

        final int dx;
        final int dy;
        final int degrees;

        Direction(int dx, int dy, int degrees) {
            this.dx = dx;
            this.dy = dy;
            this.degrees = degrees;
        }
    }

    private float x;
    private float y;
    private Direction direction = Direction.UP;
    private int lives = 3;
    private int cooldown;

    Tank(float x, float y) {
        setPosition(x, y);
    }

    Bounds2D getBounds() {
        return new Bounds2D(x, y, SIZE, SIZE);
    }

    void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    Direction getDirection() {
        return direction;
    }

    void face(Direction direction) {
        this.direction = direction;
    }

    int getLives() {
        return lives;
    }

    void takeHit() {
        lives = Math.max(0, lives - 1);
    }

    boolean tryFire(boolean pressed) {
        if (cooldown > 0) {
            cooldown--;
        }
        if (!pressed || cooldown > 0) {
            return false;
        }
        cooldown = TankMatch.STEPS_PER_SECOND * 4 / 10; // 0.4 segundos
        return true;
    }
}
