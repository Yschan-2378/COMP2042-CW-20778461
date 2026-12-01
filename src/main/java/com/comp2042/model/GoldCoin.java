package com.comp2042.model;

/**
 * Bonus coin worth 15 points.
 */
public class GoldCoin extends Coin {

    /**
     * Creates a gold coin on a random unoccupied tile.
     *
     * @param x        grid width in tiles
     * @param y        grid height in tiles
     * @param snek     the player snake to avoid
     * @param obstacle active obstacles to avoid
     */
    public GoldCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, 15);
    }
}