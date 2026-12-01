package com.comp2042.model;

import java.awt.Point;
import java.util.Random;

/**
 * Manages a linked pair of bidirectional wormhole portals on the game grid,
 * enforcing a minimum Manhattan distance between both endpoints.
 */
public class PortalPair {
    private final int width;
    private final int height;
    private Point portalA;
    private Point portalB;
    private boolean active = false;

    /**
     * Creates a portal manager for a grid of the specified dimensions.
     *
     * @param width  grid width in tiles
     * @param height grid height in tiles
     */
    public PortalPair(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Spawns two linked portals on unoccupied tiles separated by a minimum Manhattan distance.
     *
     * @param snek     the player snake to avoid
     * @param obstacle active obstacles to avoid
     * @param coin     active coin to avoid
     */
    public void spawn(Snake snek, Obstacle obstacle, Coin coin) {
        Random rnd = new Random();
        int minDistance = (width + height) / 2;
        portalA = findFreeTile(rnd, snek, obstacle, coin, null, 0);
        portalB = findFreeTile(rnd, snek, obstacle, coin, portalA, minDistance);
        active = true;
    }

    /**
     * Explicitly places both portals at the specified coordinates and activates them.
     *
     * @param a coordinates of the first portal
     * @param b coordinates of the second portal
     */
    public void setPortals(Point a, Point b) {
        this.portalA = new Point(a);
        this.portalB = new Point(b);
        this.active = true;
    }

    private Point findFreeTile(Random rnd, Snake snek, Obstacle obstacle, Coin coin, Point otherPortal, int minDistance) {
        Point bestCandidate = null;
        int bestDistance = -1;

        for (int attempt = 0; attempt < 500; attempt++) {
            Point candidate = new Point(rnd.nextInt(width), rnd.nextInt(height));
            if (isOccupied(candidate, snek, obstacle, coin, otherPortal)) {
                continue;
            }
            if (otherPortal == null) {
                return candidate;
            }
            int dist = manhattanDistance(candidate, otherPortal);
            if (dist >= minDistance) {
                return candidate;
            }
            if (dist > bestDistance) {
                bestDistance = dist;
                bestCandidate = candidate;
            }
        }
        return bestCandidate != null ? bestCandidate : new Point(0, 0);
    }

    private boolean isOccupied(Point p, Snake snek, Obstacle obstacle, Coin coin, Point otherPortal) {
        return snek.getHead().equals(p)
                || snek.getBody().contains(p)
                || obstacle.getObstacles().contains(p)
                || (coin != null && coin.getPos().equals(p))
                || (otherPortal != null && otherPortal.equals(p));
    }

    /**
     * Computes the Manhattan distance between two grid coordinates.
     *
     * @param a the first coordinate
     * @param b the second coordinate
     * @return {@code |a.x - b.x| + |a.y - b.y|}
     */
    public int manhattanDistance(Point a, Point b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }

    /**
     * Returns the paired exit coordinates if the snake's head enters either active portal.
     *
     * @param head the snake's current head position
     * @return a defensive copy of the exit portal coordinates, or {@code null} if not entered
     */
    public Point getExitIfEntered(Point head) {
        if (!active || portalA == null || portalB == null) {
            return null;
        }
        if (head.equals(portalA)) {
            return new Point(portalB);
        }
        if (head.equals(portalB)) {
            return new Point(portalA);
        }
        return null;
    }

    /**
     * Checks whether the portal pair is currently active on the board.
     *
     * @return {@code true} if both portals are active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Returns a defensive copy of the first portal's coordinates.
     *
     * @return coordinates of portal A, or {@code null} if inactive
     */
    public Point getPortalA() {
        return portalA == null ? null : new Point(portalA);
    }

    /**
     * Returns a defensive copy of the second portal's coordinates.
     *
     * @return coordinates of portal B, or {@code null} if inactive
     */
    public Point getPortalB() {
        return portalB == null ? null : new Point(portalB);
    }

    /**
     * Deactivates and clears both portals.
     */
    public void reset() {
        portalA = null;
        portalB = null;
        active = false;
    }
}