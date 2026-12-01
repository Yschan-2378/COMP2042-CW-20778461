package com.comp2042.model;

/**
 * Identifies the category of a coin so views can style it without instanceof checks.
 */
public enum CoinType {
    /** Default 5-point apple/coin. */
    STANDARD,
    /** High-value 15-point bonus coin. */
    GOLD,
    /** Temporary border-wrapping coin. */
    BLUE,
    /** Hazard coin that spawns obstacle blocks. */
    SILVER,
    /** Speed-boost coin. */
    RAINBOW,
    /** Wormhole portal spawner coin. */
    PORTAL
}