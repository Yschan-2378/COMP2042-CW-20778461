package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Random;

/**
 * Tracks obstacle tiles on the board and spawns new ones safely away from the snake.
 */
public class Obstacle {

    private ArrayList<Point> obstacles = new ArrayList<>();
    private int x;
    private int y;

    /**
     * Creates an obstacle manager for the given board size.
     *
     * @param x board width
     * @param y board height
     */
    public Obstacle(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Spawns new obstacle tiles on free positions outside a 3-tile buffer around the snake head.
     *
     * @param snek   current snake
     * @param coin   active coin
     * @param amount number of obstacles to add
     */
    public void newObstacles(Snake snek, Coin coin, int amount) {
        if (obstacles.size() > 20) {
            return;
        }
        Random rnd = new Random();
        Point p;
        for (int i = 0; i < amount; i++) {
            do {
                p = new Point(rnd.nextInt(x), rnd.nextInt(y));
            } while (isInvalidSpawn(p, snek, coin));
            obstacles.add(p);
        }
    }

    private boolean isInvalidSpawn(Point p, Snake snek, Coin coin) {
        boolean nearHead = Math.abs(p.x - snek.getHead().x) <= 3 && Math.abs(p.y - snek.getHead().y) <= 3;
        return nearHead
                || coin.getPos().equals(p)
                || snek.getBody().contains(p)
                || obstacles.contains(p);
    }

    /**
     * Package-private helper for placing a fixed obstacle tile in tests.
     */
    void addObstacle(Point p) {
        if (p != null) {
            obstacles.add(new Point(p));
        }
    }

    /**
     * Gets a copy of the current obstacle coordinates.
     *
     * @return list of obstacle positions
     */
    public ArrayList<Point> getObstacles() {
        return new ArrayList<>(obstacles);
    }

    /**
     * Clears all obstacles from the board.
     */
    public void reset() {
        obstacles.clear();
    }
}