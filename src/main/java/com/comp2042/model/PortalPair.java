package com.comp2042.model;

import java.awt.Point;
import java.util.Random;

/**
 * Manages two linked portals that teleport the snake between opposite sides of the board.
 */
public class PortalPair {
    private final int width;
    private final int height;
    private Point portalA;
    private Point portalB;
    private boolean active = false;

    /**
     * Creates a portal manager for the given board size.
     *
     * @param width  board width
     * @param height board height
     */
    public PortalPair(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Spawns two portals on free tiles spaced at least (width + height) / 2 apart.
     *
     * @param snek     current snake
     * @param obstacle current obstacles
     * @param coin     active coin
     */
    public void spawn(Snake snek, Obstacle obstacle, Coin coin) {
        Random rnd = new Random();
        int minDistance = (width + height) / 2;
        Point bestA = null;
        Point bestB = null;
        int bestDist = -1;

        for (int pairAttempt = 0; pairAttempt < 20; pairAttempt++) {
            Point candidateA = findFreeTile(rnd, snek, obstacle, coin, null, 0);
            Point candidateB = findFreeTile(rnd, snek, obstacle, coin, candidateA, minDistance);
            int dist = manhattanDistance(candidateA, candidateB);
            if (dist >= minDistance) {
                portalA = candidateA;
                portalB = candidateB;
                active = true;
                return;
            }
            if (dist > bestDist) {
                bestDist = dist;
                bestA = candidateA;
                bestB = candidateB;
            }
        }
        portalA = bestA;
        portalB = bestB;
        active = true;
    }

    /**
     * Places both portals at fixed coordinates and activates them.
     *
     * @param a first portal position
     * @param b second portal position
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
     * Calculates the Manhattan distance between two points.
     *
     * @param a first point
     * @param b second point
     * @return |a.x - b.x| + |a.y - b.y|
     */
    public int manhattanDistance(Point a, Point b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }

    /**
     * Returns the exit portal if the snake head is on either active portal.
     *
     * @param head current snake head position
     * @return exit position, or null if no portal was entered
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
     * Checks if portals are currently active.
     *
     * @return true if active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Gets portal A's position.
     *
     * @return portal A coordinates, or null if inactive
     */
    public Point getPortalA() {
        return portalA == null ? null : new Point(portalA);
    }

    /**
     * Gets portal B's position.
     *
     * @return portal B coordinates, or null if inactive
     */
    public Point getPortalB() {
        return portalB == null ? null : new Point(portalB);
    }

    /**
     * Clears and deactivates both portals.
     */
    public void reset() {
        portalA = null;
        portalB = null;
        active = false;
    }
}