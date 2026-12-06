package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Random;

/**
 * Tracks obstacle tiles on the board and spawns new ones safely away from the snake.
 */
public class Obstacle {

    private final ArrayList<Point> obstacles = new ArrayList<>();
    private final int x;
    private final int y;

    /**
     * Creates an obstacle manager for the given board size.
     *
     * @param x board width
     * @param y board height
     */
    public Obstacle(int x, int y) {
        if (x <= 0 || y <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive");
        }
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
        newObstacles(snek, coin, null, amount);
    }

    /**
     * Spawns new obstacle tiles on free positions avoiding the snake, active coin, and active portals.
     *
     * @param snek    current snake
     * @param coin    active coin
     * @param portals active portal pair, or null if portals do not need to be checked
     * @param amount  number of obstacles to add
     */
    public void newObstacles(Snake snek, Coin coin, PortalPair portals, int amount) {
        if (obstacles.size() > 20 || amount <= 0) {
            return;
        }
        Random rnd = new Random();
        int maxAttempts = Math.max(1, x * y * 2);

        for (int i = 0; i < amount; i++) {
            Point p = null;
            int attempts = 0;
            while (attempts < maxAttempts) {
                Point candidate = new Point(rnd.nextInt(x), rnd.nextInt(y));
                attempts++;
                if (!isInvalidSpawn(candidate, snek, coin, portals)) {
                    p = candidate;
                    break;
                }
            }
            if (p == null) {
                break;
            }
            obstacles.add(p);
        }
    }

    private boolean isInvalidSpawn(Point p, Snake snek, Coin coin, PortalPair portals) {
        boolean nearHead = Math.abs(p.x - snek.getHead().x) <= 3 && Math.abs(p.y - snek.getHead().y) <= 3;
        boolean onPortal = portals != null && portals.isActive()
                && (p.equals(portals.getPortalA()) || p.equals(portals.getPortalB()));
        return nearHead
                || coin.getPos().equals(p)
                || snek.getBody().contains(p)
                || obstacles.contains(p)
                || onPortal;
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