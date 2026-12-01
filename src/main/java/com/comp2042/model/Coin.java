package com.comp2042.model;

import java.awt.Point;
import java.util.Random;

/**
 * Standard collectible coin that spawns on an empty tile and adds points when eaten.
 */
public class Coin {
    private Point pos;
    private final int points;

    /**
     * Spawns a standard coin worth 5 points.
     *
     * @param x        board width
     * @param y        board height
     * @param snek     current snake
     * @param obstacle current obstacles
     */
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        this(x, y, snek, obstacle, 5);
    }

    /**
     * Spawns a coin with a custom point value on a free tile.
     *
     * @param x        board width
     * @param y        board height
     * @param snek     current snake
     * @param obstacle current obstacles
     * @param points   points awarded when eaten
     */
    protected Coin(int x, int y, Snake snek, Obstacle obstacle, int points) {
        this.points = points;
        int tx;
        int ty;
        Random rnd = new Random();

        do {
            tx = rnd.nextInt(x);
            ty = rnd.nextInt(y);
            pos = new Point(tx, ty);
        } while (snek.getHead().equals(pos) || snek.getBody().contains(pos) || obstacle.getObstacles().contains(pos));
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
}