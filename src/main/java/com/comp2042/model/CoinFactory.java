package com.comp2042.model;

import java.util.Random;

/**
 * Factory class for creating regular and power-up coins.
 */
public class CoinFactory {

    private static final Random RANDOM = new Random();

    private CoinFactory() {
    }

    /**
     * Creates a standard coin, or a random power-up coin if power-ups are enabled.
     *
     * @param game     game settings
     * @param snek     current snake
     * @param obstacle current obstacles
     * @return newly created coin
     */
    public static Coin createCoin(Game game, Snake snek, Obstacle obstacle) {
        if (!game.isPowerUp()) {
            return new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
        }

        int roll = RANDOM.nextInt(10);
        return createCoinByRoll(roll, game.getWidth(), game.getHeight(), snek, obstacle);
    }

    /**
     * Creates a specific coin type based on a roll from 0 to 9.
     *
     * @param roll     number from 0 to 9 choosing the coin type
     * @param width    board width
     * @param height   board height
     * @param snek     current snake
     * @param obstacle current obstacles
     * @return the created coin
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