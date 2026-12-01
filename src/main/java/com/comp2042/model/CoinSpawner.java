package com.comp2042.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

/**
 * Weighted registry spawner for creating regular and power-up coins without a switch block.
 */
public class CoinSpawner {

    /**
     * Functional creator used to instantiate a coin on the board.
     */
    @FunctionalInterface
    public interface CoinCreator {
        /**
         * Creates a coin instance on a free tile.
         *
         * @param width    board width
         * @param height   board height
         * @param snek     current snake
         * @param obstacle current obstacles
         * @return newly created coin
         */
        Coin create(int width, int height, Snake snek, Obstacle obstacle);
    }

    private record SpawnEntry(int weight, Predicate<Obstacle> condition, CoinCreator creator) {
    }

    private final List<SpawnEntry> entries = new ArrayList<>();
    private final Random random = new Random();

    /**
     * Creates an empty coin spawner.
     */
    public CoinSpawner() {
    }

    /**
     * Builds a spawner preloaded with the standard and power-up coin weights.
     *
     * @return default configured spawner
     */
    public static CoinSpawner createDefault() {
        CoinSpawner spawner = new CoinSpawner();
        spawner.register(4, obs -> true, Coin::new);
        spawner.register(1, obs -> true, GoldCoin::new);
        spawner.register(1, obs -> true, RainbowCoin::new);
        spawner.register(1, obs -> true, BlueCoin::new);
        spawner.register(1, obs -> obs.getObstacles().isEmpty(), SilverCoin::new);
        spawner.register(2, obs -> true, PortalCoin::new);
        return spawner;
    }

    /**
     * Registers a coin creator with a spawn weight and eligibility condition.
     *
     * @param weight    positive selection weight
     * @param condition predicate checked against current obstacles
     * @param creator   constructor or factory lambda for the coin
     */
    public void register(int weight, Predicate<Obstacle> condition, CoinCreator creator) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Spawn weight must be positive");
        }
        entries.add(new SpawnEntry(weight, condition, creator));
    }

    /**
     * Spawns a standard coin, or selects a weighted power-up coin if power-ups are enabled.
     *
     * @param game     game settings
     * @param snek     current snake
     * @param obstacle current obstacles
     * @return newly spawned coin
     */
    public Coin spawn(Game game, Snake snek, Obstacle obstacle) {
        if (!game.isPowerUp() || entries.isEmpty()) {
            return new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
        }
        int totalWeight = getTotalWeight();
        int roll = random.nextInt(totalWeight);
        return spawnByRoll(roll, game.getWidth(), game.getHeight(), snek, obstacle);
    }

    /**
     * Deterministically selects a coin from the weighted table for a given roll index.
     *
     * @param roll     index in [0, totalWeight)
     * @param width    board width
     * @param height   board height
     * @param snek     current snake
     * @param obstacle current obstacles
     * @return the selected coin, or a standard coin if the entry's condition is not met
     */
    public Coin spawnByRoll(int roll, int width, int height, Snake snek, Obstacle obstacle) {
        int cumulative = 0;
        for (SpawnEntry entry : entries) {
            cumulative += entry.weight();
            if (roll < cumulative) {
                if (entry.condition().test(obstacle)) {
                    return entry.creator().create(width, height, snek, obstacle);
                }
                return new Coin(width, height, snek, obstacle);
            }
        }
        return new Coin(width, height, snek, obstacle);
    }

    /**
     * Gets the combined weight of all registered coin entries.
     *
     * @return total spawn weight
     */
    public int getTotalWeight() {
        int sum = 0;
        for (SpawnEntry entry : entries) {
            sum += entry.weight();
        }
        return sum;
    }
}