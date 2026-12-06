package com.comp2042.model;

import java.util.Random;

/**
 * Coin worth 10 points that spawns 3 to 5 obstacle blocks when collected.
 */
public class SilverCoin extends Coin {

    /**
     * Spawns a silver coin on an empty tile.
     *
     * @param x        board width
     * @param y        board height
     * @param snek     current snake
     * @param obstacle current obstacles
     */
    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, 10, CoinType.SILVER);
    }

    /**
     * Adds 10 points, spawns 3 to 5 obstacles avoiding active portals, and lowers the win threshold to match.
     *
     * @param game     game state
     * @param snek     player snake
     * @param obstacle obstacle manager
     */
    @Override
    public void applyEffect(Game game, Snake snek, Obstacle obstacle) {
        super.applyEffect(game, snek, obstacle);
        Random rnd = new Random();
        int obstacleCount = rnd.nextInt(3) + 3;
        obstacle.newObstacles(snek, this, game.getPortalPair(), obstacleCount);
        game.decMaxScore(obstacle.getObstacles().size());
    }
}