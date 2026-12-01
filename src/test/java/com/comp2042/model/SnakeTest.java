package com.comp2042.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class SnakeTest {

    private Obstacle obstacle;
    private Snake snake;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(20, 20);
        snake = new Snake(20, 20, false, obstacle);
    }

    @Test
    void testInitialStateAndDefensiveCopies() {
        assertEquals(new Point(10, 10), snake.getHead());
        assertEquals(1, snake.getBody().size());
        assertEquals(new Point(11, 10), snake.getBody().get(0));
        assertFalse(snake.getDead());
        assertEquals(270, snake.getSnakeDir());

        Point mutatedHead = snake.getHead();
        mutatedHead.translate(99, 99);
        assertEquals(new Point(10, 10), snake.getHead());

        ArrayList<Point> mutatedBody = snake.getBody();
        mutatedBody.clear();
        assertEquals(1, snake.getBody().size());
    }

    @Test
    void testDirectionalMovementAndHeadRotation() {
        snake.move(Direction.LEFT);
        assertEquals(new Point(9, 10), snake.getHead());
        assertEquals(270, snake.getSnakeDir());

        snake.move(Direction.UP);
        assertEquals(new Point(9, 9), snake.getHead());
        assertEquals(0, snake.getSnakeDir());

        snake.move(Direction.RIGHT);
        assertEquals(new Point(10, 9), snake.getHead());
        assertEquals(90, snake.getSnakeDir());

        snake.move(Direction.DOWN);
        assertEquals(new Point(10, 10), snake.getHead());
        assertEquals(180, snake.getSnakeDir());
    }

    @Test
    void testOppositeDirectionCheck() {
        assertTrue(Direction.LEFT.isOpposite(Direction.RIGHT));
        assertTrue(Direction.UP.isOpposite(Direction.DOWN));
        assertFalse(Direction.LEFT.isOpposite(Direction.UP));
        assertFalse(Direction.RIGHT.isOpposite(null));
    }

    @Test
    void testWallCollisionKillsSnakeWhenBordersActive() {
        Snake smallBoardSnake = new Snake(4, 4, false, obstacle);
        smallBoardSnake.move(Direction.LEFT);
        smallBoardSnake.move(Direction.LEFT);
        assertFalse(smallBoardSnake.getDead());

        smallBoardSnake.move(Direction.LEFT);
        assertTrue(smallBoardSnake.getDead());
        assertEquals(new Point(0, 2), smallBoardSnake.getHead());
    }

    @Test
    void testBorderWrapAroundWithIgnoreBordersPowerUp() {
        Snake smallBoardSnake = new Snake(4, 4, false, obstacle);
        smallBoardSnake.setIgnoreBorders(true);

        smallBoardSnake.move(Direction.LEFT);
        smallBoardSnake.move(Direction.LEFT);
        smallBoardSnake.move(Direction.LEFT);
        assertFalse(smallBoardSnake.getDead());
        assertEquals(new Point(3, 2), smallBoardSnake.getHead());
    }
}