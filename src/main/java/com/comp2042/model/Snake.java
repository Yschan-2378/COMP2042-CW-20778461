package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;

/**
 * Models the player snake's head, body segments, movement direction,
 * border-wrapping behavior, wormhole teleportation, and collision detection.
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
    private int snakeDir = 270;

    /**
     * Spawns a new snake near the center of the board facing left.
     *
     * @param x        grid width in tiles
     * @param y        grid height in tiles
     * @param noBorder {@code true} if the snake wraps across board edges
     * @param obstacle obstacle manager used for collision checks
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
     * Advances the snake one tile in the given direction and evaluates border,
     * obstacle, and self-collisions.
     *
     * @param dir direction code ({@code 'U'}, {@code 'D'}, {@code 'L'}, or {@code 'R'})
     */
    public void move(char dir) {
        body.add(new Point(head));
        switch (dir) {
            case 'U':
                snakeDir = 0;
                head.translate(0, -1);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(0, 1);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(head.getX(), gy - 1);
                }
                break;

            case 'D':
                snakeDir = 180;
                head.translate(0, 1);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(0, -1);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(head.getX(), 0);
                }
                break;

            case 'L':
                snakeDir = 270;
                head.translate(-1, 0);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(1, 0);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(gx - 1, head.getY());
                }
                break;

            case 'R':
                snakeDir = 90;
                head.translate(1, 0);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(-1, 0);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(0, head.getY());
                }
                break;
        }

        if (body.size() > 4 && hitSelf() && !body.get(0).equals(head)) {
            dead = true;
        }
    }

    /**
     * Returns the sprite rotation angle in degrees for the specified body segment.
     *
     * @param bodyCount index of the body segment in the body list
     * @return rotation angle ({@code 0} for vertical, {@code 270} for horizontal)
     */
    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

    /**
     * Checks whether the snake's head is on the given coin, growing the snake if collected
     * and removing the tail segment otherwise.
     *
     * @param coin the active coin on the board
     * @return {@code true} if the coin was collected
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
     * Checks whether the snake's head overlaps any of its own body segments.
     *
     * @return {@code true} on self-collision
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * Returns a defensive copy of the snake's body segment positions.
     *
     * @return list of body {@link Point} coordinates
     */
    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    /**
     * Returns a defensive copy of the snake's head position.
     *
     * @return head {@link Point} coordinates
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * Checks whether the snake has collided and ended the round.
     *
     * @return {@code true} if the snake is dead
     */
    public boolean getDead() {
        return dead;
    }

    /**
     * Temporarily enables or disables border-wrapping (triggered by {@link BlueCoin}).
     *
     * @param ignoreBorders {@code true} to allow passing through board edges
     */
    public void setIgnoreBorders(boolean ignoreBorders) {
        this.ignoreBorders = ignoreBorders;
    }

    /**
     * Teleports the snake's head to a destination tile while body segments continue following naturally.
     *
     * @param destination target exit coordinates
     */
    public void teleportTo(Point destination) {
        this.head.setLocation(destination);
    }

    /**
     * Returns the snake head's current sprite rotation angle in degrees.
     *
     * @return rotation angle ({@code 0}, {@code 90}, {@code 180}, or {@code 270})
     */
    public int getSnakeDir() {
        return snakeDir;
    }
}