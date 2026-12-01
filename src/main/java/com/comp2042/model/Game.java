package com.comp2042.model;

/**
 * Encapsulates core game configuration, scoring state, difficulty speed,
 * win condition, and the active {@link PortalPair}.
 */
public class Game {

    private int width;
    private int height;
    private int score;
    private int maxScore;
    private double multiplier;
    private int scorePoints;
    private double speed;
    private boolean powerUp;
    private boolean noBorder;
    private final PortalPair portalPair;

    /**
     * Initializes a new game configuration from the selected board dimensions and difficulty.
     *
     * @param x          grid width in tiles
     * @param y          grid height in tiles
     * @param powerUp    {@code true} to enable power-up coins and wormhole portals
     * @param difficulty difficulty code ({@code 'E'}, {@code 'N'}, or {@code 'H'})
     */
    public Game(int x, int y, boolean powerUp, char difficulty) {
        if (difficulty == 'E') {
            speed = 8.5;
            noBorder = true;
        } else if (difficulty == 'N') {
            speed = 8.5;
            noBorder = false;
        } else if (difficulty == 'H') {
            speed = 13;
            noBorder = false;
        }

        this.width = x;
        this.height = y;
        this.powerUp = powerUp;
        this.maxScore = (x * y) / 2;
        this.portalPair = new PortalPair(x, y);

        if (height > 50) {
            multiplier = 10;
        } else {
            multiplier = 20;
        }
    }

    /**
     * Checks whether the player has collected enough coins to win the game.
     *
     * @return {@code true} if the collected coin count equals the win threshold
     */
    public boolean gameWon() {
        return score == maxScore;
    }

    /**
     * Increments the collected coin counter by one.
     */
    public void incScore() {
        score++;
    }

    /**
     * Reduces the maximum win threshold to account for obstacles placed on the board.
     *
     * @param num number of active obstacle tiles
     */
    public void decMaxScore(int num) {
        this.maxScore -= (num - 1);
    }

    /**
     * Returns the board width in tiles.
     *
     * @return grid width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the board height in tiles.
     *
     * @return grid height
     */
    public int getHeight() {
        return height;
    }

    /**
     * Resets both the collected coin count and total score points to zero.
     */
    public void resetScore() {
        score = 0;
        scorePoints = 0;
    }

    /**
     * Returns the pixel size multiplier per grid tile.
     *
     * @return tile size in pixels
     */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Adds points to the player's current score.
     *
     * @param n number of points to add
     */
    public void addPoints(int n) {
        scorePoints += n;
    }

    /**
     * Returns the player's current score in points.
     *
     * @return current score points
     */
    public int getScorePoints() {
        return scorePoints;
    }

    /**
     * Checks whether power-up coins are enabled for this session.
     *
     * @return {@code true} if power-ups are enabled
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Returns the base game loop tick rate for the chosen difficulty.
     *
     * @return base animation speed
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Checks whether border-wrapping is enabled by default (Easy mode).
     *
     * @return {@code true} if borders wrap around
     */
    public boolean isNoBorder() {
        return noBorder;
    }

    /**
     * Returns the {@link PortalPair} associated with this game session.
     *
     * @return the game's portal manager
     */
    public PortalPair getPortalPair() {
        return portalPair;
    }
}