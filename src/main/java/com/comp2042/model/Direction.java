package com.comp2042.model;

/**
 * Cardinal movement directions with grid offsets and head rotation angles.
 */
public enum Direction {
    /** Move one tile up. */
    UP(0, -1, 0),
    /** Move one tile down. */
    DOWN(0, 1, 180),
    /** Move one tile left. */
    LEFT(-1, 0, 270),
    /** Move one tile right. */
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int angle;

    Direction(int dx, int dy, int angle) {
        this.dx = dx;
        this.dy = dy;
        this.angle = angle;
    }

    /**
     * Gets the horizontal tile step.
     *
     * @return -1, 0, or 1
     */
    public int getDx() {
        return dx;
    }

    /**
     * Gets the vertical tile step.
     *
     * @return -1, 0, or 1
     */
    public int getDy() {
        return dy;
    }

    /**
     * Gets the head rotation angle in degrees.
     *
     * @return rotation angle
     */
    public int getAngle() {
        return angle;
    }

    /**
     * Checks if another direction is directly opposite to this one.
     *
     * @param other direction to compare
     * @return true if reversing directly into the snake body
     */
    public boolean isOpposite(Direction other) {
        return other != null && (this.dx + other.dx == 0) && (this.dy + other.dy == 0);
    }
}