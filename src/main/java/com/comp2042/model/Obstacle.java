package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Random;

/**
 * Manages obstacle tiles on the game grid and ensures new obstacles spawn
 * outside a safe zone around the snake's head, body, and active coin.
 */
public class Obstacle {

    private ArrayList<Point> obstacles = new ArrayList<>();
    private int x;
    private int y;

    /**
     * Creates an obstacle manager for a grid of the given dimensions.
     *
     * @param x grid width in tiles
     * @param y grid height in tiles
     */
    public Obstacle(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Generates the requested number of obstacle tiles on valid free positions
     * up to the board cap.
     *
     * @param snek   the player snake to avoid
     * @param coin   the active coin to avoid
     * @param amount number of new obstacles to spawn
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
     * Returns a defensive copy of all active obstacle coordinates.
     *
     * @return list of obstacle {@link Point} positions
     */
    public ArrayList<Point> getObstacles() {
        return new ArrayList<>(obstacles);
    }

    /**
     * Removes all obstacles from the board.
     */
    public void reset() {
        obstacles.clear();
    }
}