package com.comp2042.model;

/**
 * Special coin worth 10 points that activates a linked pair of wormhole portals.
 */
public class PortalCoin extends Coin {

    /**
     * Creates a portal coin on a random unoccupied tile.
     *
     * @param x        grid width in tiles
     * @param y        grid height in tiles
     * @param snek     the player snake to avoid
     * @param obstacle active obstacles to avoid
     */
    public PortalCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, 10);
    }

    /**
     * Awards 10 points and spawns a linked wormhole portal pair on the board.
     *
     * @param game     the current game state
     * @param snek     the player snake
     * @param obstacle the obstacle manager
     */
    @Override
    public void applyEffect(Game game, Snake snek, Obstacle obstacle) {
        super.applyEffect(game, snek, obstacle);
        game.getPortalPair().spawn(snek, obstacle, this);
    }
}