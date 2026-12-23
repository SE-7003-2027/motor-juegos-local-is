package org.voidteam.games.tanks;

import java.util.List;

import org.voidteam.engine.api.Bounds2D;
import org.voidteam.engine.api.Collisions2D;

/**
 * Controla el estado y las reglas de la partida de tanques.
 */
final class TankMatch {

    static final float ARENA_WIDTH = 640f;
    static final float ARENA_HEIGHT = 400f;

    static final float TANK_SPEED = 180f;

    private final Tank player1;
    private final Tank player2;

    private final List<Bounds2D> obstacles;

    TankMatch() {
        player1 = new Tank(80f, 80f);
        player2 = new Tank(520f, 280f);

        obstacles = List.of(
            new Bounds2D(200f, 120f, 40f, 120f),
            new Bounds2D(400f, 160f, 40f, 120f),
            new Bounds2D(290f, 300f, 60f, 40f)
        );
    }

    Tank getPlayer1() {
        return player1;
    }

    Tank getPlayer2() {
        return player2;
    }

    List<Bounds2D> getObstacles() {
        return obstacles;
    }

    void moveTank(Tank tank, float dx, float dy, float deltaTime) {
        if (tank == null || deltaTime <= 0f) {
            return;
        }

        // El movimiento siempre será horizontal o vertical.
        if (dx != 0f && dy != 0f) {
            return;
        }

        if (dx == 0f && dy == 0f) {
            return;
        }

        float distance = TANK_SPEED * deltaTime;
        float newX = tank.getX() + dx * distance;
        float newY = tank.getY() + dy * distance;

        Bounds2D candidate = new Bounds2D(
            newX,
            newY,
            Tank.SIZE,
            Tank.SIZE
        );

        // Evita que el tanque salga de la arena.
        if (newX < 0f || newY < 0f
                || newX + Tank.SIZE > ARENA_WIDTH
                || newY + Tank.SIZE > ARENA_HEIGHT) {
            return;
        }

        // Evita atravesar obstáculos.
        for (Bounds2D obstacle : obstacles) {
            if (Collisions2D.overlaps(candidate, obstacle)) {
                return;
            }
        }

        // Evita que los tanques se atraviesen entre sí.
        Tank otherTank = tank == player1 ? player2 : player1;

        if (Collisions2D.overlaps(candidate, otherTank.getBounds())) {
            return;
        }

        tank.setPosition(newX, newY);
    }
}