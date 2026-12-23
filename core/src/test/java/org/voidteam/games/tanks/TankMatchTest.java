package org.voidteam.games.tanks;

import static org.junit.jupiter.api.Assertions.*;
import static org.voidteam.games.tanks.Tank.Direction.*;
import static org.voidteam.games.tanks.TankMatch.Controls.IDLE;

import org.junit.jupiter.api.Test;
import org.voidteam.engine.api.Bounds2D;
import org.voidteam.engine.api.Collisions2D;
import org.voidteam.games.tanks.TankMatch.Controls;
import org.voidteam.games.tanks.TankMatch.Result;

class TankMatchTest {
    private static final float STEP = 1f / TankMatch.STEPS_PER_SECOND;
    private static final Controls FIRE = new Controls(null, true);
    private final TankMatch match = new TankMatch();
    private final Tank first = match.getPlayer1();
    private final Tank second = match.getPlayer2();

    @Test
    void playersStartAtDifferentPositionsWithThreeLives() {
        assertEquals(new Bounds2D(80, 80, 40, 40), first.getBounds());
        assertEquals(new Bounds2D(520, 280, 40, 40), second.getBounds());
        assertEquals(3, first.getLives());
        assertEquals(3, second.getLives());
        assertEquals(Result.PLAYING, match.getResult());
    }

    @Test
    void playersMoveIndependentlyAndKeepTheirDirection() {
        match.update(0.25f, new Controls(RIGHT, false), new Controls(DOWN, false));
        match.update(0.25f, IDLE, IDLE);
        assertEquals(new Bounds2D(125, 80, 40, 40), first.getBounds());
        assertEquals(new Bounds2D(520, 235, 40, 40), second.getBounds());
        assertEquals(RIGHT, first.getDirection());
        assertEquals(DOWN, second.getDirection());
    }

    @Test
    void tankCannotLeaveArena() {
        match.update(1f, new Controls(LEFT, false), new Controls(UP, false));
        assertTrue(first.getBounds().x() >= 0 && first.getBounds().x() < 2);
        assertEquals(360f, second.getBounds().y(), 1.5f);
        assertTrue(second.getBounds().y() + Tank.SIZE <= TankMatch.ARENA_HEIGHT);
    }

    @Test
    void tankCannotCrossObstacleEvenInALongFrame() {
        first.setPosition(160, 120);
        Bounds2D start = first.getBounds();
        assertFalse(Collisions2D.overlaps(start, match.getObstacles().get(0)));
        match.update(0.5f, new Controls(RIGHT, false), IDLE);
        assertEquals(start, first.getBounds());
    }

    @Test
    void tanksCannotCrossEachOtherInALongFrame() {
        first.setPosition(460, 280);
        match.update(0.6f, new Controls(RIGHT, false), IDLE);
        assertTrue(first.getBounds().x() > 460);
        assertTrue(first.getBounds().x() + Tank.SIZE <= second.getBounds().x());
    }

    @Test
    void fireUsesLastDirectionAndTurningDoesNotRedirectAnExistingShot() {
        match.update(STEP, new Controls(RIGHT, false), IDLE);
        match.update(STEP, FIRE, IDLE);
        Projectile shot = match.getShots().getFirst();
        assertSame(first, shot.getOwner());
        Bounds2D before = shot.getBounds();
        match.update(STEP, new Controls(UP, false), IDLE);
        assertTrue(shot.getBounds().x() > before.x());
        assertEquals(before.y(), shot.getBounds().y());
    }

    @Test
    void cooldownIsIndependentAndHeldFireRepeatsEvery48Steps() {
        match.update(47 * STEP, FIRE, IDLE);
        match.update(STEP, FIRE, FIRE);
        assertEquals(2, match.getShots().size());
        assertSame(second, match.getShots().get(1).getOwner());
        match.update(STEP, FIRE, IDLE);
        assertEquals(3, match.getShots().size());
        assertSame(first, match.getShots().getLast().getOwner());
    }

    @Test
    void shortPressSurvivesAFrameShorterThanOneStep() {
        match.update(STEP / 2, FIRE, IDLE);
        match.update(STEP / 2, IDLE, IDLE);
        assertEquals(1, match.getShots().size());
    }

    @Test
    void shotCannotHurtItsOwnerEvenWhenTheyOverlap() {
        match.update(STEP, FIRE, IDLE);
        first.setPosition(80, 120);
        assertTrue(Collisions2D.overlaps(first.getBounds(), match.getShots().getFirst().getBounds()));
        match.update(STEP, IDLE, IDLE);
        assertEquals(3, first.getLives());
        assertEquals(1, match.getShots().size());
    }

    @Test
    void shotStopsAtWallBeforeReachingTheOpponent() {
        first.setPosition(80, 140);
        second.setPosition(280, 140);
        first.face(RIGHT);
        match.update(STEP, FIRE, IDLE);
        assertEquals(1, match.getShots().size());
        match.update(0.8f, IDLE, IDLE);
        assertTrue(match.getShots().isEmpty());
        assertEquals(3, second.getLives());
    }

    @Test
    void shotDisappearsWhenLeavingArena() {
        match.update(STEP, IDLE, FIRE);
        assertEquals(1, match.getShots().size());
        match.update(0.3f, IDLE, IDLE);
        assertTrue(match.getShots().isEmpty());
    }

    @Test
    void oneShotOnlyDealsOneHitEvenInALongFrame() {
        second.setPosition(280, 80);
        first.face(RIGHT);
        match.update(STEP, FIRE, IDLE);
        match.update(1f, IDLE, IDLE);
        assertEquals(2, second.getLives());
        assertTrue(match.getShots().isEmpty());
        assertEquals(Result.PLAYING, match.getResult());
    }

    @Test
    void lastLifeEndsMatchAndFreezesIt() {
        second.setPosition(200, 80);
        first.face(RIGHT);
        match.update(1.2f, FIRE, IDLE);
        assertEquals(Result.PLAYER_1, match.getResult());
        assertEquals(0, second.getLives());
        var start = first.getBounds();
        match.update(1f, new Controls(UP, true), FIRE);
        assertEquals(start, first.getBounds());
        assertEquals(3, first.getLives());
        assertTrue(match.getShots().isEmpty());
    }

    @Test
    void secondPlayerCanWin() {
        second.setPosition(200, 80);
        second.face(LEFT);
        match.update(1.2f, IDLE, FIRE);
        assertEquals(Result.PLAYER_2, match.getResult());
        assertEquals(0, first.getLives());
    }

    @Test
    void simultaneousLastHitsAreADraw() {
        second.setPosition(200, 80);
        first.face(RIGHT);
        second.face(LEFT);
        match.update(1.2f, FIRE, FIRE);
        assertEquals(0, first.getLives());
        assertEquals(0, second.getLives());
        assertEquals(Result.DRAW, match.getResult());
    }

    @Test
    void differentImpactTimesInOneLongFrameDoNotCauseADraw() {
        second.setPosition(200, 80);
        first.face(RIGHT);
        second.face(LEFT);
        match.update(STEP, FIRE, IDLE);
        match.update(1.2f, FIRE, FIRE);
        assertEquals(Result.PLAYER_1, match.getResult());
        assertEquals(1, first.getLives());
    }
}