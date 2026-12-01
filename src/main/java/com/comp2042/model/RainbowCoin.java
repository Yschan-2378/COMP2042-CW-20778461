package com.comp2042.model;

/**
 * Speed-boost coin worth 5 points that temporarily increases the snake's tick speed.
 */
public class RainbowCoin extends Coin {

    private static final double SPEED_BONUS = 5.0;

    /**
     * Creates a rainbow coin on a random unoccupied tile.
     *
     * @param x        grid width in tiles
     * @param y        grid height in tiles
     * @param snek     the player snake to avoid
     * @param obstacle active obstacles to avoid
     */
    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, 5);
    }

    /**
     * Returns the speed boost added to the game loop after collecting this coin.
     *
     * @return speed increase ({@code 5.0})
     */
    @Override
    public double getSpeedModifier() {
        return SPEED_BONUS;
    }

    /**
     * Returns the fixed speed bonus constant for rainbow coins.
     *
     * @return speed bonus ({@code 5.0})
     */
    public double getSpeedBonus() {
        return SPEED_BONUS;
    }
}