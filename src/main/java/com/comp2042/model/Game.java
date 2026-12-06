package com.comp2042.model;

import java.util.Objects;

/**
 * Holds the board dimensions, difficulty settings, score, and active portals for a round.
 */
public class Game {

    private static final int COMPACT_GRID_THRESHOLD = 50;
    private static final double DEFAULT_TILE_SIZE = 20;
    private static final double COMPACT_TILE_SIZE = 10;

    private final int width;
    private final int height;
    private int score;
    private int maxScore;
    private final int initialMaxScore;
    private final double multiplier;
    private int scorePoints;
    private final double speed;
    private final boolean powerUp;
    private final boolean noBorder;
    private final PortalPair portalPair;

    /**
     * Creates a game configuration for the selected grid size and difficulty.
     *
     * @param x          board width in tiles
     * @param y          board height in tiles
     * @param powerUp    true if power-up coins are enabled
     * @param difficulty difficulty preset
     */
    public Game(int x, int y, boolean powerUp, Difficulty difficulty) {
        if (x <= 0 || y <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive");
        }
        Objects.requireNonNull(difficulty, "Difficulty must not be null");

        this.speed = difficulty.getSpeed();
        this.noBorder = difficulty.isNoBorder();
        this.width = x;
        this.height = y;
        this.powerUp = powerUp;
        this.maxScore = Math.max(1, (x * y) / 2);
        this.initialMaxScore = this.maxScore;
        this.portalPair = new PortalPair(x, y);
        this.multiplier = (height > COMPACT_GRID_THRESHOLD) ? COMPACT_TILE_SIZE : DEFAULT_TILE_SIZE;
    }

    /**
     * Checks if the player has eaten enough coins to win.
     *
     * @return true if the round is won
     */
    public boolean gameWon() {
        return score >= maxScore;
    }

    /**
     * Increments the number of coins collected.
     */
    public void incScore() {
        score++;
    }

    /**
     * Lowers the target coin count when obstacles take up board space, clamped to at least 1.
     *
     * @param num total number of obstacle tiles
     */
    public void decMaxScore(int num) {
        if (num > 1) {
            this.maxScore = Math.max(1, this.maxScore - (num - 1));
        }
    }

    /**
     * Gets the board width in tiles.
     *
     * @return board width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Gets the board height in tiles.
     *
     * @return board height
     */
    public int getHeight() {
        return height;
    }

    /**
     * Resets the coin count, point score, and win target to their starting values.
     */
    public void resetScore() {
        score = 0;
        scorePoints = 0;
        maxScore = initialMaxScore;
    }

    /**
     * Gets the pixel size of a single grid tile.
     *
     * @return tile size in pixels
     */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Adds points to the current score.
     *
     * @param n points to add
     */
    public void addPoints(int n) {
        scorePoints += n;
    }

    /**
     * Gets the player's current score in points.
     *
     * @return current score
     */
    public int getScorePoints() {
        return scorePoints;
    }

    /**
     * Checks whether power-up coins are enabled.
     *
     * @return true if power-ups are on
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Gets the base tick speed for the chosen difficulty.
     *
     * @return base speed
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Checks whether borders wrap around by default.
     *
     * @return true in Easy mode
     */
    public boolean isNoBorder() {
        return noBorder;
    }

    /**
     * Gets the portal pair manager for this round.
     *
     * @return active PortalPair
     */
    public PortalPair getPortalPair() {
        return portalPair;
    }
}