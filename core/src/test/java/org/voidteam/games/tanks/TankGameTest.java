package org.voidteam.games.tanks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.voidteam.engine.api.PlayerAction.*;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.voidteam.engine.api.GameContext;
import org.voidteam.engine.api.PlayerAction;
import org.voidteam.engine.api.Renderer2D;

class TankGameTest {
    private final TankGame game = new TankGame();
    private final EnumSet<PlayerAction> first = EnumSet.noneOf(PlayerAction.class);
    private final EnumSet<PlayerAction> second = EnumSet.noneOf(PlayerAction.class);
    private final Screen screen = new Screen();

    @BeforeEach
    void createGame() {
        game.create(new GameContext(
            (player, action) -> (player == 1 ? first : second).contains(action), screen));
    }

    @Test
    void twoDirectionsDoNotCauseDiagonalMovement() {
        first.addAll(EnumSet.of(UP, RIGHT));
        second.add(LEFT);
        game.update(0.25f);
        game.render();
        assertEquals(80f, screen.x1);
        assertEquals(125f, screen.y1);
        assertEquals(90f, screen.angle2);
    }

    @Test
    void holdingFireDoesNotRestartAndNewPressDoesNotShoot() {
        finishMatch();
        game.update(0.5f);
        game.render();
        assertTrue(screen.text.contains("GANA JUGADOR 1"));
        assertTrue(screen.text.contains("J2 VERDE   Vidas: 0"));

        first.clear();
        game.update(0.1f);
        game.render();
        assertTrue(screen.text.contains("GANA JUGADOR 1"));

        first.add(FIRE);
        game.update(0.1f);
        game.update(0.1f);
        game.render();
        assertNewMatch();

        first.clear();
        game.update(0.1f);
        first.add(FIRE);
        game.update(0.1f);
        game.render();
        assertEquals(1, screen.projectiles);
    }

    @Test
    void secondPlayerCanRestartWhileFirstStillHoldsFire() {
        finishMatch();
        second.add(FIRE);
        game.update(0.1f);
        game.update(0.1f);
        game.render();
        assertNewMatch();
    }

    @Test
    void onlyTheDamagedTankFlashesAndTheEffectFades() {
        aimAtSecondPlayer();
        game.update(1f / 60f);
        first.clear();
        game.update(1f);
        game.render();
        assertTrue(screen.text.contains("J2 VERDE   Vidas: 2"));
        assertTrue(screen.text.contains("-1"));
        assertEquals(List.of(523f), screen.flashX);
        float initial = screen.flashAlpha;

        game.update(0.14f);
        game.render();
        assertTrue(screen.flashAlpha > 0f && screen.flashAlpha < initial);
        game.update(0.16f);
        game.render();
        assertTrue(screen.flashX.isEmpty());
        assertTrue(!screen.text.contains("-1"));
        assertTrue(screen.text.contains("J2 VERDE   Vidas: 2"));
    }

    private void aimAtSecondPlayer() {
        // J2 baja hasta el carril inferior. J1 apunta a la derecha y dispara.
        second.add(DOWN);
        game.update(133f / 120f);
        second.clear();
        first.add(RIGHT);
        game.update(1f / 60f);
        first.clear();
        first.add(FIRE);
    }

    private void finishMatch() {
        aimAtSecondPlayer();
        game.update(2f);
        game.render();
        assertTrue(screen.text.contains("GANA JUGADOR 1"));
    }

    private void assertNewMatch() {
        assertTrue(screen.flashX.isEmpty());
        assertTrue(screen.text.contains("J1 AZUL   Vidas: 3"));
        assertTrue(screen.text.contains("J2 VERDE   Vidas: 3"));
        assertEquals(80f, screen.x1);
        assertEquals(80f, screen.y1);
        assertEquals(0, screen.projectiles);
    }

    /** Registra lo que el juego solicita dibujar sin abrir una ventana. */
    private static final class Screen implements Renderer2D {
        final List<String> text = new ArrayList<>();
        final List<Float> flashX = new ArrayList<>();
        float flashAlpha;
        float x1;
        float y1;
        float angle2;
        int projectiles;

        @Override
        public void clear(float r, float g, float b, float a) {
            text.clear();
            flashX.clear();
            flashAlpha = 0f;
            projectiles = 0;
        }

        @Override
        public void drawImage(String path, float x, float y, float w, float h, float angle) {
            if (path.equals("tanks/player1.png")) {
                x1 = x;
                y1 = y;
            }
            if (path.equals("tanks/player2.png")) {
                angle2 = angle;
            }
        }

        @Override
        public void drawText(String value, float x, float y, float r, float g, float b, float a) {
            text.add(value);
        }

        @Override
        public void drawRect(float x, float y, float w, float h, float r, float g, float b, float a) {
            if (w == 34f && h == 34f && r == 1f && g < 0.1f) {
                flashX.add(x);
                flashAlpha = a;
            }
            if (w == 8f && h == 8f) {
                projectiles++;
            }
        }
    }
}