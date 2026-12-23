package org.voidteam.games.tanks;

import static org.junit.jupiter.api.Assertions.*;
import static org.voidteam.games.tanks.TankMatch.Controls.IDLE;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.voidteam.engine.api.Bounds2D;
import org.voidteam.games.tanks.TankMatch.Controls;

class WallDamageTest {
    private final TankMatch match = new TankMatch();
    private final Bounds2D wall = match.getObstacles().getFirst();
    private static final Controls FIRE = new Controls(null, true);
    private static final Controls RIGHT = new Controls(Tank.Direction.RIGHT, false);

    @BeforeEach
    void alignPlayers() {
        match.getPlayer1().setPosition(80, 140);
        match.getPlayer1().face(Tank.Direction.RIGHT);
        match.getPlayer2().setPosition(320, 140);
        match.getPlayer2().face(Tank.Direction.LEFT);
    }

    @Test
    void fifthShotRemovesWallAndSixthReachesOpponent() {
        for (int hits = 1; hits <= 4; hits++) {
            match.update(0.4f, FIRE, IDLE);
            assertEquals(hits, match.getWallDamage(wall));
            assertTrue(match.getObstacles().contains(wall));
        }
        match.update(0.4f, FIRE, IDLE);
        assertFalse(match.getObstacles().contains(wall));
        assertEquals(2, match.getObstacles().size());
        assertEquals(3, match.getPlayer2().getLives());
        assertTrue(match.getShots().isEmpty());
        match.update(0.1f, FIRE, IDLE);
        match.update(0.5f, IDLE, IDLE);
        assertEquals(2, match.getPlayer2().getLives());
    }

    @Test
    void contactDoesNotDamageWallAndTankCanUseTheGap() {
        match.update(1f, RIGHT, IDLE);
        assertEquals(0, match.getWallDamage(wall));
        assertTrue(match.getPlayer1().getBounds().x() <= 160f);
        match.update(2f, FIRE, IDLE);
        match.update(0.6f, RIGHT, IDLE);
        assertTrue(match.getPlayer1().getBounds().x() > 240f);
    }

    @Test
    void simultaneousShotsAreBothAbsorbedAndNewRoundRestoresMap() {
        match.update(1.6f, FIRE, IDLE);
        assertEquals(4, match.getWallDamage(wall));
        match.update(0.4f, FIRE, FIRE);
        assertTrue(match.getShots().isEmpty());
        assertFalse(match.getObstacles().contains(wall));
        TankMatch next = new TankMatch();
        assertTrue(next.getObstacles().contains(wall));
        assertEquals(0, next.getWallDamage(wall));
    }
}