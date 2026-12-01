package com.comp2042.model;

/**
 * Coin worth 5 points that lets the snake pass through borders until the next coin is eaten.
 */
public class BlueCoin extends Coin {

    /**
     * Spawns a blue coin on an empty tile.
     *
     * @param x        board width
     * @param y        board height
     * @param snek     current snake
     * @param obstacle current obstacles
     */
    public BlueCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, 5, CoinType.BLUE);
    }

    /**
     * Adds 5 points and turns on temporary border wrapping.
     *
     * @param game     game state
     * @param snek     player snake
     * @param obstacle obstacle manager
     */
    @Override
    public void applyEffect(Game game, Snake snek, Obstacle obstacle) {
        super.applyEffect(game, snek, obstacle);
        snek.setIgnoreBorders(true);
    }
}