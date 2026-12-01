package com.comp2042.model;

import java.awt.Point;
import java.util.Random;

/**
 * Base class representing a collectible coin on the grid with polymorphic gameplay effects.
 */
public class Coin {
    private Point pos;
    private final int points;

    /**
     * Creates a standard coin worth 5 points on a random unoccupied tile.
     *
     * @param x        grid width in tiles
     * @param y        grid height in tiles
     * @param snek     the player snake to avoid
     * @param obstacle active obstacles to avoid
     */
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        this(x, y, snek, obstacle, 5);
    }

    /**
     * Creates a coin with a custom point value on a random unoccupied tile.
     *
     * @param x        grid width in tiles
     * @param y        grid height in tiles
     * @param snek     the player snake to avoid
     * @param obstacle active obstacles to avoid
     * @param points   score points awarded when collected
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
     * Applies this coin's score and special gameplay effect when collected.
     *
     * @param game     the current game state
     * @param snek     the player snake
     * @param obstacle the obstacle manager
     */
    public void applyEffect(Game game, Snake snek, Obstacle obstacle) {
        game.addPoints(points);
    }

    /**
     * Returns the animation speed modifier applied after collecting this coin.
     *
     * @return speed delta (defaults to {@code 0.0})
     */
    public double getSpeedModifier() {
        return 0.0;
    }

    /**
     * Returns a defensive copy of the coin's grid coordinates.
     *
     * @return coin position as a {@link Point}
     */
    public Point getPos() {
        return new Point(pos);
    }

    /**
     * Returns the point value awarded by this coin.
     *
     * @return point value
     */
    public int getPoints() {
        return points;
    }
}