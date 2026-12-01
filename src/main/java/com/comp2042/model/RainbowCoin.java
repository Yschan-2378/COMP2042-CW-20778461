package com.comp2042.model;

/**
 * Coin worth 5 points that temporarily speeds up the snake.
 */
public class RainbowCoin extends Coin {

    private static final double SPEED_BONUS = 5.0;

    /**
     * Spawns a rainbow coin on an empty tile.
     *
     * @param x        board width
     * @param y        board height
     * @param snek     current snake
     * @param obstacle current obstacles
     */
    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, 5, CoinType.RAINBOW);
    }

    /**
     * Returns the speed boost added after collecting this coin.
     *
     * @return speed boost of 5.0
     */
    @Override
    public double getSpeedModifier() {
        return SPEED_BONUS;
    }

    /**
     * Gets the fixed speed bonus for rainbow coins.
     *
     * @return speed bonus value
     */
    public double getSpeedBonus() {
        return SPEED_BONUS;
    }
}