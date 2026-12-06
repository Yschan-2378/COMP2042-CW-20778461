package com.comp2042.model;

import java.awt.Point;
import java.util.Random;

/**
 * Standard collectible coin that spawns on an empty tile and adds points when eaten.
 */
public class Coin {
    private final Point pos;
    private final int points;
    private final CoinType type;

    /**
     * Spawns a standard coin worth 5 points.
     *
     * @param x        board width
     * @param y        board height
     * @param snek     current snake
     * @param obstacle current obstacles
     */
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        this(x, y, snek, obstacle, 5, CoinType.STANDARD);
    }

    /**
     * Spawns a coin with a custom point value and type on a free tile.
     *
     * @param x        board width
     * @param y        board height
     * @param snek     current snake
     * @param obstacle current obstacles
     * @param points   points awarded when eaten
     * @param type     coin category
     */
    protected Coin(int x, int y, Snake snek, Obstacle obstacle, int points, CoinType type) {
        if (x <= 0 || y <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive");
        }
        this.points = points;
        this.type = type;
        this.pos = findFreeTile(x, y, snek, obstacle);
    }

    private Point findFreeTile(int x, int y, Snake snek, Obstacle obstacle) {
        Random rnd = new Random();
        int maxAttempts = Math.max(1, x * y * 2);

        for (int i = 0; i < maxAttempts; i++) {
            Point candidate = new Point(rnd.nextInt(x), rnd.nextInt(y));
            if (!isOccupied(candidate, snek, obstacle)) {
                return candidate;
            }
        }

        for (int gx = 0; gx < x; gx++) {
            for (int gy = 0; gy < y; gy++) {
                Point candidate = new Point(gx, gy);
                if (!isOccupied(candidate, snek, obstacle)) {
                    return candidate;
                }
            }
        }

        return new Point(0, 0);
    }

    private boolean isOccupied(Point candidate, Snake snek, Obstacle obstacle) {
        return snek.getHead().equals(candidate)
                || snek.getBody().contains(candidate)
                || obstacle.getObstacles().contains(candidate);
    }

    /**
     * Applies this coin's score and any special effect when collected.
     *
     * @param game     game state
     * @param snek     player snake
     * @param obstacle obstacle manager
     */
    public void applyEffect(Game game, Snake snek, Obstacle obstacle) {
        game.addPoints(points);
    }

    /**
     * Gets any temporary speed change applied after eating this coin.
     *
     * @return speed offset (0.0 by default)
     */
    public double getSpeedModifier() {
        return 0.0;
    }

    /**
     * Gets the coin's position on the grid.
     *
     * @return copy of the coin position
     */
    public Point getPos() {
        return new Point(pos);
    }

    /**
     * Gets how many points this coin is worth.
     *
     * @return point value
     */
    public int getPoints() {
        return points;
    }

    /**
     * Gets the category of this coin.
     *
     * @return coin type
     */
    public CoinType getType() {
        return type;
    }
}