package org.voidteam.games.tanks;

import org.voidteam.engine.api.GameContext;
import org.voidteam.engine.api.LocalGame;
import org.voidteam.engine.api.PlayerAction;
import org.voidteam.engine.api.PlayerInput;
import org.voidteam.engine.api.Renderer2D;

/**
 * Juego local de tanques, jugador vs jugador.
 */
public final class TankGame implements LocalGame {

    private static final String FLOOR_IMAGE = "tanks/floor.png";
    private static final String OBSTACLE_IMAGE = "tanks/obstacle.png";
    private static final String PLAYER1_IMAGE = "tanks/player1.png";
    private static final String PLAYER2_IMAGE = "tanks/player2.png";

    private GameContext context;
    private PlayerInput input;
    private Renderer2D renderer;
    private TankMatch match;

    @Override
    public void create(GameContext context) {
        this.context = context;
        this.input = context.input();
        this.renderer = context.renderer();
        this.match = new TankMatch();
    }

    @Override
    public void update(float deltaTime) {
        if (match == null || deltaTime <= 0f) {
            return;
        }

        updatePlayer(1, match.getPlayer1(), deltaTime);
        updatePlayer(2, match.getPlayer2(), deltaTime);
    }

    private void updatePlayer(int playerId, Tank tank, float deltaTime) {
        float dx = 0f;
        float dy = 0f;
        float rotation = tank.getRotation();

        if (input.isPressed(playerId, PlayerAction.UP)) {
            dy = 1f;
            rotation = 0f;
        } else if (input.isPressed(playerId, PlayerAction.DOWN)) {
            dy = -1f;
            rotation = 180f;
        } else if (input.isPressed(playerId, PlayerAction.LEFT)) {
            dx = -1f;
            rotation = 90f;
        } else if (input.isPressed(playerId, PlayerAction.RIGHT)) {
            dx = 1f;
            rotation = -90f;
        }

        if (dx != 0f || dy != 0f) {
            tank.setRotation(rotation);
            match.moveTank(tank, dx, dy, deltaTime);
        }
    }

    @Override
    public void render() {
        if (renderer == null || match == null) {
            return;
        }

        renderer.clear(0.08f, 0.08f, 0.10f, 1f);

        // Arena.
        renderer.drawImage(
            FLOOR_IMAGE,
            0f, 0f,
            TankMatch.ARENA_WIDTH,
            TankMatch.ARENA_HEIGHT
        );

        // Obstáculos.
        for (var obstacle : match.getObstacles()) {
            renderer.drawImage(
                OBSTACLE_IMAGE,
                obstacle.x(),
                obstacle.y(),
                obstacle.width(),
                obstacle.height()
            );
        }

        // Tanques.
        Tank player1 = match.getPlayer1();
        Tank player2 = match.getPlayer2();

        renderer.drawImage(
            PLAYER1_IMAGE,
            player1.getX(),
            player1.getY(),
            Tank.SIZE,
            Tank.SIZE,
            player1.getRotation()
        );

        renderer.drawImage(
            PLAYER2_IMAGE,
            player2.getX(),
            player2.getY(),
            Tank.SIZE,
            Tank.SIZE,
            player2.getRotation()
        );

        // Instrucciones.
        renderer.drawText(
            "JUGADOR 1: WASD",
            30f, 450f,
            1f, 1f, 1f, 1f
        );

        renderer.drawText(
            "JUGADOR 2: FLECHAS",
            350f, 450f,
            1f, 1f, 1f, 1f
        );

        renderer.drawText(
            "TANK BATTLE",
            260f, 420f,
            1f, 0.8f, 0.2f, 1f
        );
    }

    @Override
    public void dispose() {   
    }
}