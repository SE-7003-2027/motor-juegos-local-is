package org.voidteam.games.tanks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.voidteam.engine.api.Bounds2D;
import org.voidteam.engine.api.Collisions2D;

/*
 * Controla el estado y las reglas de la partida de tanques.
 * Cada jugador tiene tres vidas y gana quien deje al otro sin vidas.
 */
final class TankMatch {
    static final float ARENA_WIDTH = 640f;
    static final float ARENA_HEIGHT = 400f;
    static final int STEPS_PER_SECOND = 120;
    private static final float TANK_SPEED = 180f;

    enum Result { PLAYING, PLAYER_1, PLAYER_2, DRAW }

    /** Sin dirección se conserva la orientación del último movimiento. */
    record Controls(Tank.Direction direction, boolean fire) {
        static final Controls IDLE = new Controls(null, false);
    }

    private final Tank player1 = new Tank(80f, 80f);
    private final Tank player2 = new Tank(520f, 280f);
    static final int WALL_HITS = 5;
    private final Map<Bounds2D, Integer> wallDamage = new LinkedHashMap<>();
    private final List<Projectile> shots = new ArrayList<>();
    private Result result = Result.PLAYING;
    private double pendingSteps;
    private boolean fire1;
    private boolean fire2;

    TankMatch() {
        wallDamage.put(new Bounds2D(200f, 120f, 40f, 120f), 0);
        wallDamage.put(new Bounds2D(400f, 160f, 40f, 120f), 0);
        wallDamage.put(new Bounds2D(290f, 300f, 60f, 40f), 0);
    }

    int getWallDamage(Bounds2D wall) {
        return wallDamage.getOrDefault(wall, 0);
    }

    Tank getPlayer1() {
        return player1;
    }

    Tank getPlayer2() {
        return player2;
    }

    List<Bounds2D> getObstacles() {
        return List.copyOf(wallDamage.keySet());
    }

    List<Projectile> getShots() {
        return Collections.unmodifiableList(shots);
    }

    Result getResult() {
        return result;
    }

    void update(float deltaTime, Controls first, Controls second) {
        if (result != Result.PLAYING || !Float.isFinite(deltaTime) || deltaTime <= 0f) {
            return;
        }

        // Conserva una pulsación breve si todavía no se completa un paso.
        fire1 |= first.fire();
        fire2 |= second.fire();

        // Tras una pausa prolongada, evita intentar simular minutos de golpe.
        pendingSteps += Math.min(deltaTime, 3f) * STEPS_PER_SECOND;
        while (pendingSteps >= 1 && result == Result.PLAYING) {
            pendingSteps--;
            move(player1, player2, first.direction());
            move(player2, player1, second.direction());

            if (player1.tryFire(fire1 || first.fire())) {
                shots.add(new Projectile(player1));
            }
            if (player2.tryFire(fire2 || second.fire())) {
                shots.add(new Projectile(player2));
            }
            fire1 = false;
            fire2 = false;

            // Resolver todos los impactos antes de decidir si hubo empate.
            shots.removeIf(this::advanceAndCheckImpact);
            // Los disparos simultáneos ven la misma pared hasta terminar el paso.
            wallDamage.values().removeIf(hits -> hits >= WALL_HITS);
            resolveResult();
        }
    }

    private void move(Tank tank, Tank other, Tank.Direction direction) {
        if (direction == null) {
            return;
        }
        tank.face(direction);
        float distance = TANK_SPEED / STEPS_PER_SECOND;
        Bounds2D current = tank.getBounds();
        float x = current.x() + direction.dx * distance;
        float y = current.y() + direction.dy * distance;
        Bounds2D next = new Bounds2D(x, y, Tank.SIZE, Tank.SIZE);

        if (!outside(next) && wallAt(next) == null && !Collisions2D.overlaps(next, other.getBounds())) {
            tank.setPosition(x, y);
        }
    }

    private boolean outside(Bounds2D box) {
        return box.x() < 0f || box.y() < 0f
                || box.x() + box.width() > ARENA_WIDTH
                || box.y() + box.height() > ARENA_HEIGHT;
    }

    private Bounds2D wallAt(Bounds2D box) {
        for (Bounds2D wall : wallDamage.keySet()) {
            if (Collisions2D.overlaps(box, wall)) {
                return wall;
            }
        }
        return null;
    }

    private boolean advanceAndCheckImpact(Projectile shot) {
        // También comprueba el punto de salida al disparar pegado a una pared.
        if (hits(shot)) {
            return true;
        }
        shot.advance();
        return hits(shot);
    }

    private boolean hits(Projectile shot) {
        Bounds2D box = shot.getBounds();
        if (outside(box)) {
            return true;
        }
        Bounds2D wall = wallAt(box);
        if (wall != null) {
            wallDamage.merge(wall, 1, Integer::sum);
            return true;
        }
        Tank target = shot.getOwner() == player1 ? player2 : player1;
        if (Collisions2D.overlaps(box, target.getBounds())) {
            target.takeHit();
            return true;
        }
        return false;
    }

    private void resolveResult() {
        if (player1.getLives() == 0 && player2.getLives() == 0) {
            result = Result.DRAW;
        } else if (player1.getLives() == 0) {
            result = Result.PLAYER_2;
        } else if (player2.getLives() == 0) {
            result = Result.PLAYER_1;
        }
    }
}