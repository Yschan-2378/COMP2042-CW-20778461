package com.comp2042.model;

import java.util.Random;

/**
 * Hazard coin worth 10 points that spawns 3 to 5 obstacle blocks when collected.
 */
public class SilverCoin extends Coin {

    /**
     * Creates a silver coin on a valid unoccupied tile.
     *
     * @param x        grid width in tiles
     * @param y        grid height in tiles
     * @param snek     the player snake to avoid
     * @param obstacle active obstacles to avoid
     */
    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, 10);
    }

    /**
     * Awards 10 points, spawns 3 to 5 new obstacles, and adjusts the win threshold.
     *
     * @param game     the current game state
     * @param snek     the player snake
     * @param obstacle the obstacle manager
     */
    @Override
    public void applyEffect(Game game, Snake snek, Obstacle obstacle) {
        super.applyEffect(game, snek, obstacle);
        Random rnd = new Random();
        int obstacleCount = rnd.nextInt(3) + 3; // Spawns 3 to 5 blocks instead of up to 22
        obstacle.newObstacles(snek, this, obstacleCount);
        game.decMaxScore(obstacle.getObstacles().size());
    }
}