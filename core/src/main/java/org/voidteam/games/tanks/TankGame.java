package org.voidteam.games.tanks;

import org.voidteam.engine.api.Bounds2D;
import org.voidteam.engine.api.GameContext;
import org.voidteam.engine.api.LocalGame;
import org.voidteam.engine.api.PlayerAction;
import org.voidteam.engine.api.PlayerInput;
import org.voidteam.engine.api.Renderer2D;

/*
 * Juego local de tanques.
 */
public final class TankGame implements LocalGame {
    private static final float HIT_DURATION = 0.28f;
    private final HitEffect hit1 = new HitEffect();
    private final HitEffect hit2 = new HitEffect();

    private static final class HitEffect {
        private float remaining;
        private int damage;

        void start(int lostLives) {
            damage = lostLives;
            remaining = HIT_DURATION;
        }

        void tick(float seconds) {
            remaining = Math.max(0f, remaining - seconds);
        }
    }

    private PlayerInput input;
    private Renderer2D renderer;
    private TankMatch match;
    private boolean previousFire1;
    private boolean previousFire2;
    private boolean waitRelease1;
    private boolean waitRelease2;

    @Override
    public void create(GameContext context) {
        input = context.input();
        renderer = context.renderer();
        startMatch();
        previousFire1 = previousFire2 = false;
        waitRelease1 = waitRelease2 = false;
    }

    private void startMatch() {
        match = new TankMatch();
        hit1.remaining = hit2.remaining = 0f;
    }

    @Override
    public void update(float deltaTime) {
        if (Float.isFinite(deltaTime) && deltaTime > 0f) {
            hit1.tick(deltaTime);
            hit2.tick(deltaTime);
        }
        boolean fire1 = input.isPressed(1, PlayerAction.FIRE);
        boolean fire2 = input.isPressed(2, PlayerAction.FIRE);
        boolean newPress = (fire1 && !previousFire1) || (fire2 && !previousFire2);
        previousFire1 = fire1;
        previousFire2 = fire2;

        if (match.getResult() != TankMatch.Result.PLAYING) {
            if (newPress) {
                startMatch();
                // La pulsación de reinicio no se convierte en un disparo.
                waitRelease1 = fire1;
                waitRelease2 = fire2;
            }
            return;
        }

        waitRelease1 = waitRelease1 && fire1;
        waitRelease2 = waitRelease2 && fire2;
        int lives1 = match.getPlayer1().getLives();
        int lives2 = match.getPlayer2().getLives();
        match.update(deltaTime,
            new TankMatch.Controls(direction(1), fire1 && !waitRelease1),
            new TankMatch.Controls(direction(2), fire2 && !waitRelease2));

        if (match.getPlayer1().getLives() < lives1) {
            hit1.start(lives1 - match.getPlayer1().getLives());
        }
        if (match.getPlayer2().getLives() < lives2) {
            hit2.start(lives2 - match.getPlayer2().getLives());
        }
    }

    private Tank.Direction direction(int player) {
        if (input.isPressed(player, PlayerAction.UP)) {
            return Tank.Direction.UP;
        }
        if (input.isPressed(player, PlayerAction.DOWN)) {
            return Tank.Direction.DOWN;
        }
        if (input.isPressed(player, PlayerAction.LEFT)) {
            return Tank.Direction.LEFT;
        }
        if (input.isPressed(player, PlayerAction.RIGHT)) {
            return Tank.Direction.RIGHT;
        }
        return null;
    }

    @Override
    public void render() {
        renderer.clear(0.06f, 0.08f, 0.12f, 1f);
        renderer.drawImage("tanks/floor.png", 0f, 0f, TankMatch.ARENA_WIDTH, TankMatch.ARENA_HEIGHT);
        for (Bounds2D wall : match.getObstacles()) {
            renderer.drawImage("tanks/obstacle.png", wall.x(), wall.y(), wall.width(), wall.height());
            int damage = match.getWallDamage(wall);
            if (damage > 0) {
                float alpha = (float) damage / TankMatch.WALL_HITS;
                renderer.drawRect(wall.x(), wall.y(), wall.width(), wall.height(),
                    1f, 0.04f, 0.02f, alpha);
            }
        }

        drawTank("tanks/player1.png", match.getPlayer1());
        drawTank("tanks/player2.png", match.getPlayer2());
        for (Projectile shot : match.getShots()) {
            Bounds2D b = shot.getBounds();
            renderer.drawRect(b.x() - 1, b.y() - 1, b.width() + 2, b.height() + 2, 0.2f, 0.1f, 0f, 1f);
            renderer.drawRect(b.x(), b.y(), b.width(), b.height(), 1f, 0.86f, 0.18f, 1f);
        }

        drawHit(match.getPlayer1(), hit1);
        drawHit(match.getPlayer2(), hit2);
        drawStatus();
        if (match.getResult() != TankMatch.Result.PLAYING) {
            drawResult();
        }
    }

    private void drawTank(String image, Tank tank) {
        Bounds2D b = tank.getBounds();
        renderer.drawImage(image, b.x(), b.y(), b.width(), b.height(), tank.getDirection().degrees);
    }

    private void drawHit(Tank tank, HitEffect hit) {
        if (hit.remaining <= 0f) {
            return;
        }
        Bounds2D b = tank.getBounds();
        float strength = hit.remaining / HIT_DURATION;
        // Deja visible el contorno del tanque y su color original.
        renderer.drawRect(b.x() + 3f, b.y() + 3f, b.width() - 6f, b.height() - 6f,
            1f, 0.03f, 0.03f, 0.75f * strength);

        // Si falta espacio arriba, muestra el daño debajo del tanque.
        float x = b.x() + b.width() / 2f - 7f;
        float rise = (1f - strength) * 12f;
        float top = b.y() + b.height();
        float y = top + 34f <= TankMatch.ARENA_HEIGHT ? top + 22f + rise : b.y() - 4f - rise;
        String label = "-" + hit.damage;
        float alpha = Math.min(1f, strength * 2f);
        renderer.drawText(label, x + 1f, y - 1f, 0.15f, 0f, 0f, alpha);
        renderer.drawText(label, x, y, 1f, 0.85f, 0.75f, alpha);
    }

    private void drawStatus() {
        renderer.drawText("J1 AZUL   Vidas: " + match.getPlayer1().getLives(),
            20f, 462f, 0.45f, 0.8f, 1f, 1f);
        renderer.drawText("J2 VERDE   Vidas: " + match.getPlayer2().getLives(),
            340f, 462f, 0.4f, 1f, 0.7f, 1f);
        renderer.drawText("WASD   /   Espacio para disparar", 20f, 432f, 1f, 1f, 1f, 1f);
        renderer.drawText("Flechas   /   Enter para disparar", 340f, 432f, 1f, 1f, 1f, 1f);
    }

    private void drawResult() {
        String result = switch (match.getResult()) {
            case PLAYER_1 -> "GANA JUGADOR 1";
            case PLAYER_2 -> "GANA JUGADOR 2";
            case DRAW -> "EMPATE";
            case PLAYING -> throw new IllegalStateException("La partida sigue activa");
        };
        renderer.drawRect(0f, 0f, TankMatch.ARENA_WIDTH, TankMatch.ARENA_HEIGHT,
            0.02f, 0.04f, 0.08f, 0.8f);
        renderer.drawText(result, match.getResult() == TankMatch.Result.DRAW ? 290f : 255f,
            225f, 1f, 0.85f, 0.25f, 1f);
        renderer.drawText("Pulsa Espacio o Enter para reiniciar", 185f, 190f, 1f, 1f, 1f, 1f);
    }

    @Override
    public void dispose() {
        // El motor administra las texturas.
    }
}