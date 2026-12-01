package com.comp2042.model;

/**
 * Power-up coin worth 5 points that temporarily enables border-wrapping
 * so the snake can pass through screen edges.
 */
public class BlueCoin extends Coin {

    /**
     * Creates a blue coin on a random unoccupied tile.
     *
     * @param x        grid width in tiles
     * @param y        grid height in tiles
     * @param snek     the player snake to avoid
     * @param obstacle active obstacles to avoid
     */
    public BlueCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, 5);
    }

    /**
     * Awards 5 points and allows the snake to ignore board borders until the next coin is eaten.
     *
     * @param game     the current game state
     * @param snek     the player snake
     * @param obstacle the obstacle manager
     */
    @Override
    public void applyEffect(Game game, Snake snek, Obstacle obstacle) {
        super.applyEffect(game, snek, obstacle);
        snek.setIgnoreBorders(true);
    }
}