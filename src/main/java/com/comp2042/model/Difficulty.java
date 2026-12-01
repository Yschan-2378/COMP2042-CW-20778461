package com.comp2042.model;

/**
 * Game difficulty presets controlling tick speed and border wrapping.
 */
public enum Difficulty {
    /** Standard speed with wrap-around borders. */
    EASY(8.5, true),
    /** Standard speed with solid walls. */
    NORMAL(8.5, false),
    /** Faster speed with solid walls. */
    HARD(13.0, false);

    private final double speed;
    private final boolean noBorder;

    Difficulty(double speed, boolean noBorder) {
        this.speed = speed;
        this.noBorder = noBorder;
    }

    /**
     * Gets the base tick speed for this difficulty.
     *
     * @return animation rate
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Checks whether borders wrap around in this difficulty.
     *
     * @return true if walls wrap around
     */
    public boolean isNoBorder() {
        return noBorder;
    }
}