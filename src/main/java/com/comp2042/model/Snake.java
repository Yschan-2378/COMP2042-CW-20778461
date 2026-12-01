package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;

/**
 * Represents the snake's position, movement, growth, and collision checks.
 */
public class Snake {
    private boolean dead = false;
    private final Point head = new Point();
    private final ArrayList<Point> body = new ArrayList<>();
    private final int gx;
    private final int gy;
    private boolean ignoreBorders = false;
    private boolean noBorder;
    private Obstacle obstacle;
    private int snakeDir = Direction.LEFT.getAngle();

    /**
     * Spawns the snake in the middle of the grid facing left.
     *
     * @param x        board width
     * @param y        board height
     * @param noBorder true if the snake wraps across edges
     * @param obstacle obstacle manager for collision checks
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

    /**
     * Moves the snake one tile and checks for wall, obstacle, and self-collisions.
     *
     * @param dir movement direction
     */
    public void move(Direction dir) {
        Point previousHead = new Point(head);
        body.add(previousHead);
        snakeDir = dir.getAngle();
        head.translate(dir.getDx(), dir.getDy());

        if (borderControl()) {
            if (ignoreBorders || noBorder) {
                head.setLocation((head.x + gx) % gx, (head.y + gy) % gy);
            } else {
                head.setLocation(previousHead);
                dead = true;
            }
        }

        if (!dead && obstacle.getObstacles().contains(head)) {
            head.setLocation(previousHead);
            dead = true;
        }

        if (body.size() > 4 && hitSelf() && !body.get(0).equals(head)) {
            dead = true;
        }
    }

    /**
     * Checks if the snake ate the coin; removes the tail if not.
     *
     * @param coin active coin
     * @return true if the head is on the coin
     */
    public boolean ateCoin(Coin coin) {
        if (!head.equals(coin.getPos())) {
            body.remove(0);
        }
        return head.equals(coin.getPos());
    }

    private boolean borderControl() {
        return head.getX() < 0 || head.getY() < 0 || head.getX() >= gx || head.getY() >= gy;
    }

    /**
     * Checks if the head is colliding with the body.
     *
     * @return true on self-collision
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * Gets a copy of the snake's body segments.
     *
     * @return list of body points
     */
    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    /**
     * Gets a copy of the snake's head position.
     *
     * @return head coordinates
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * Checks if the snake is dead.
     *
     * @return true if dead
     */
    public boolean getDead() {
        return dead;
    }

    /**
     * Toggles temporary border wrapping.
     *
     * @param ignoreBorders true to allow passing through walls
     */
    public void setIgnoreBorders(boolean ignoreBorders) {
        this.ignoreBorders = ignoreBorders;
    }

    /**
     * Moves the snake's head directly to a portal exit.
     *
     * @param destination target tile
     */
    public void teleportTo(Point destination) {
        this.head.setLocation(destination);
    }

    /**
     * Gets the current head rotation angle in degrees.
     *
     * @return 0, 90, 180, or 270
     */
    public int getSnakeDir() {
        return snakeDir;
    }
}