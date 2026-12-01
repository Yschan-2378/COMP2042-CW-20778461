package com.comp2042.model;

/**
 * Bonus coin worth 15 points.
 */
public class GoldCoin extends Coin {

    /**
     * Spawns a gold coin on an empty tile.
     *
     * @param x        board width
     * @param y        board height
     * @param snek     current snake
     * @param obstacle current obstacles
     */
    public GoldCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, 15, CoinType.GOLD);
    }
}