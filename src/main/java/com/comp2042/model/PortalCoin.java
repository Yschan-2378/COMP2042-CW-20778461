package com.comp2042.model;

/**
 * Coin worth 10 points that spawns a linked pair of portals on the board.
 */
public class PortalCoin extends Coin {

    /**
     * Spawns a portal coin on an empty tile.
     *
     * @param x        board width
     * @param y        board height
     * @param snek     current snake
     * @param obstacle current obstacles
     */
    public PortalCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle, 10, CoinType.PORTAL);
    }

    /**
     * Adds 10 points and activates a new portal pair.
     *
     * @param game     game state
     * @param snek     player snake
     * @param obstacle obstacle manager
     */
    @Override
    public void applyEffect(Game game, Snake snek, Obstacle obstacle) {
        super.applyEffect(game, snek, obstacle);
        game.getPortalPair().spawn(snek, obstacle, this);
    }
}