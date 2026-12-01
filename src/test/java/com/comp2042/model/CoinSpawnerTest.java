package com.comp2042.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.*;

class CoinSpawnerTest {

    private Game game;
    private Obstacle obstacle;
    private Snake snake;
    private CoinSpawner spawner;

    @BeforeEach
    void setUp() {
        game = new Game(20, 20, true, Difficulty.NORMAL);
        obstacle = new Obstacle(20, 20);
        snake = new Snake(20, 20, false, obstacle);
        spawner = CoinSpawner.createDefault();
    }

    @Test
    void testDefaultWeightedTableDeterministicRolls() {
        assertEquals(10, spawner.getTotalWeight());

        Coin standard = spawner.spawnByRoll(0, 20, 20, snake, obstacle);
        assertEquals(Coin.class, standard.getClass());
        assertEquals(CoinType.STANDARD, standard.getType());
        assertEquals(5, standard.getPoints());
        assertEquals(0.0, standard.getSpeedModifier());

        Coin gold = spawner.spawnByRoll(4, 20, 20, snake, obstacle);
        assertInstanceOf(GoldCoin.class, gold);
        assertEquals(CoinType.GOLD, gold.getType());
        assertEquals(15, gold.getPoints());

        Coin rainbow = spawner.spawnByRoll(5, 20, 20, snake, obstacle);
        assertInstanceOf(RainbowCoin.class, rainbow);
        assertEquals(CoinType.RAINBOW, rainbow.getType());
        assertEquals(5.0, rainbow.getSpeedModifier());

        Coin blue = spawner.spawnByRoll(6, 20, 20, snake, obstacle);
        assertInstanceOf(BlueCoin.class, blue);
        assertEquals(CoinType.BLUE, blue.getType());
        assertEquals(5, blue.getPoints());

        Coin silver = spawner.spawnByRoll(7, 20, 20, snake, obstacle);
        assertInstanceOf(SilverCoin.class, silver);
        assertEquals(CoinType.SILVER, silver.getType());

        Coin portal = spawner.spawnByRoll(8, 20, 20, snake, obstacle);
        assertInstanceOf(PortalCoin.class, portal);
        assertEquals(CoinType.PORTAL, portal.getType());
    }

    @Test
    void testSilverCoinRollFallsBackWhenObstaclesAlreadyExist() {
        Coin seedCoin = new Coin(20, 20, snake, obstacle);
        obstacle.newObstacles(snake, seedCoin, 3);
        assertFalse(obstacle.getObstacles().isEmpty());

        Coin fallbackCoin = spawner.spawnByRoll(7, 20, 20, snake, obstacle);
        assertEquals(Coin.class, fallbackCoin.getClass());
    }

    @Test
    void testCustomCoinRegistrationExtendsSpawnerWithoutModifyingLogic() {
        CoinSpawner customSpawner = new CoinSpawner();
        customSpawner.register(3, obs -> true, GoldCoin::new);
        assertEquals(3, customSpawner.getTotalWeight());

        Coin spawned = customSpawner.spawn(game, snake, obstacle);
        assertInstanceOf(GoldCoin.class, spawned);

        assertThrows(IllegalArgumentException.class,
                () -> customSpawner.register(0, obs -> true, Coin::new));
    }

    @Test
    void testPolymorphicCoinEffects() {
        GoldCoin goldCoin = new GoldCoin(20, 20, snake, obstacle);
        goldCoin.applyEffect(game, snake, obstacle);
        assertEquals(15, game.getScorePoints());

        BlueCoin blueCoin = new BlueCoin(20, 20, snake, obstacle);
        blueCoin.applyEffect(game, snake, obstacle);
        assertEquals(20, game.getScorePoints());

        SilverCoin silverCoin = new SilverCoin(20, 20, snake, obstacle);
        silverCoin.applyEffect(game, snake, obstacle);
        assertEquals(30, game.getScorePoints());
        assertTrue(obstacle.getObstacles().size() >= 3 && obstacle.getObstacles().size() <= 5);
    }

    @Test
    void testCoinPositionWithinBoundsAndDefensiveCopy() {
        Coin coin = new Coin(20, 20, snake, obstacle);
        Point pos = coin.getPos();
        assertTrue(pos.x >= 0 && pos.x < 20);
        assertTrue(pos.y >= 0 && pos.y < 20);
        assertNotEquals(snake.getHead(), pos);
        assertFalse(snake.getBody().contains(pos));

        pos.translate(100, 100);
        assertNotEquals(pos, coin.getPos());
    }
}