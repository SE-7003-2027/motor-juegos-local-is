package org.voidteam.games.tanks;

import org.voidteam.engine.api.Bounds2D;

/**
 * Representa un tanque dentro de la partida.
 */
final class Tank {

    static final float SIZE = 40f;

    private float x;
    private float y;
    private float rotation;

    Tank(float x, float y) {
        this.x = x;
        this.y = y;
        this.rotation = 0f;
    }

    float getX() {
        return x;
    }

    float getY() {
        return y;
    }

    float getRotation() {
        return rotation;
    }

    Bounds2D getBounds() {
        return new Bounds2D(x, y, SIZE, SIZE);
    }

    void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    void setRotation(float rotation) {
        this.rotation = rotation;
    }
}