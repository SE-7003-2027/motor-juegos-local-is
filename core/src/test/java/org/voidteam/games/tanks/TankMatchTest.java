package org.voidteam.games.tanks;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TankMatchTest {

    private TankMatch match;
    private Tank player1;
    private Tank player2;

    @BeforeEach
    void setUp() {
        match = new TankMatch();
        player1 = match.getPlayer1();
        player2 = match.getPlayer2();
    }

    @Test
    void playersStartAtDifferentPositions() {
        assertEquals(80f, player1.getX());
        assertEquals(80f, player1.getY());

        assertEquals(520f, player2.getX());
        assertEquals(280f, player2.getY());
    }

    @Test
    void tankMovesHorizontally() {
        match.moveTank(player1, 1f, 0f, 0.25f);

        assertEquals(125f, player1.getX());
        assertEquals(80f, player1.getY());
    }

    @Test
    void tankMovesVertically() {
        match.moveTank(player1, 0f, 1f, 0.25f);

        assertEquals(80f, player1.getX());
        assertEquals(125f, player1.getY());
    }

    @Test
    void tankCannotMoveDiagonally() {
        match.moveTank(player1, 1f, 1f, 0.25f);

        assertEquals(80f, player1.getX());
        assertEquals(80f, player1.getY());
    }

    @Test
    void tankCannotLeaveArena() {
        match.moveTank(player1, -1f, 0f, 1f);

        assertEquals(80f, player1.getX());
        assertEquals(80f, player1.getY());
    }

    @Test
    void tankCannotCrossObstacle() {
        player1.setPosition(170f, 120f);

        match.moveTank(player1, 1f, 0f, 0.2f);

        assertEquals(170f, player1.getX());
        assertEquals(120f, player1.getY());
    }

    @Test
    void tanksCannotCrossEachOther() {
        player1.setPosition(460f, 280f);

        match.moveTank(player1, 1f, 0f, 0.2f);

        assertEquals(460f, player1.getX());
        assertEquals(280f, player1.getY());
    }

    @Test
    void blockedMovementDoesNotChangePosition() {
        match.moveTank(player1, -1f, 0f, 1f);

        assertEquals(80f, player1.getX());
        assertEquals(80f, player1.getY());
    }
}