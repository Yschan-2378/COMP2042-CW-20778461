package com.comp2042.model;

import java.util.Random;

/**
 * Simple Factory responsible for instantiating standard and power-up {@link Coin} subclasses.
 */
public class CoinFactory {

    private static final Random RANDOM = new Random();

    private CoinFactory() {
    }

    /**
     * Creates a coin appropriate for the current game mode, randomly selecting a power-up
     * subtype when power-ups are enabled.
     *
     * @param game     the current game configuration
     * @param snek     the player snake to avoid when spawning
     * @param obstacle active obstacles to avoid when spawning
     * @return a newly instantiated {@link Coin}
     */
    public static Coin createCoin(Game game, Snake snek, Obstacle obstacle) {
        if (!game.isPowerUp()) {
            return new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
        }

        int roll = RANDOM.nextInt(10);
        return createCoinByRoll(roll, game.getWidth(), game.getHeight(), snek, obstacle);
    }

    /**
     * Deterministically instantiates a {@link Coin} subtype based on an integer roll ({@code 0..9}).
     *
     * @param roll     selector determining which coin type to create
     * @param width    grid width in tiles
     * @param height   grid height in tiles
     * @param snek     the player snake to avoid
     * @param obstacle active obstacles to avoid
     * @return the corresponding {@link Coin} instance
     */
    public static Coin createCoinByRoll(int roll, int width, int height, Snake snek, Obstacle obstacle) {
        switch (roll) {
            case 1:
                return new GoldCoin(width, height, snek, obstacle);
            case 2:
                return new RainbowCoin(width, height, snek, obstacle);
            case 3:
                return new BlueCoin(width, height, snek, obstacle);
            case 4:
                if (obstacle.getObstacles().isEmpty()) {
                    return new SilverCoin(width, height, snek, obstacle);
                }
                return new Coin(width, height, snek, obstacle);
            case 5:
            case 6:
                return new PortalCoin(width, height, snek, obstacle);
            default:
                return new Coin(width, height, snek, obstacle);
        }
    }
}