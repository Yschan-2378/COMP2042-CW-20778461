package com.comp2042.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void testDifficultyConfigurations() {
        Game easyGame = new Game(20, 20, true, Difficulty.EASY);
        assertEquals(8.5, easyGame.getSpeed());
        assertTrue(easyGame.isNoBorder());
        assertTrue(easyGame.isPowerUp());

        Game normalGame = new Game(20, 20, false, Difficulty.NORMAL);
        assertEquals(8.5, normalGame.getSpeed());
        assertFalse(normalGame.isNoBorder());
        assertFalse(normalGame.isPowerUp());

        Game hardGame = new Game(20, 20, true, Difficulty.HARD);
        assertEquals(13.0, hardGame.getSpeed());
        assertFalse(hardGame.isNoBorder());
    }

    @Test
    void testGridDimensionsAndMultiplier() {
        Game standardGame = new Game(20, 20, true, Difficulty.NORMAL);
        assertEquals(20, standardGame.getWidth());
        assertEquals(20, standardGame.getHeight());
        assertEquals(20.0, standardGame.getMultiplier());

        Game largeGame = new Game(60, 60, true, Difficulty.NORMAL);
        assertEquals(10.0, largeGame.getMultiplier());
    }

    @Test
    void testScoreTrackingAndWinCondition() {
        Game game = new Game(4, 4, true, Difficulty.NORMAL); // maxScore = (4 * 4) / 2 = 8
        assertFalse(game.gameWon());

        for (int i = 0; i < 8; i++) {
            game.incScore();
        }
        assertTrue(game.gameWon());

        game.addPoints(15);
        assertEquals(15, game.getScorePoints());

        game.resetScore();
        assertEquals(0, game.getScorePoints());
        assertFalse(game.gameWon());
    }

    @Test
    void testDecMaxScoreAdjustsWinThreshold() {
        Game game = new Game(4, 4, true, Difficulty.NORMAL); // initial maxScore = 8
        game.decMaxScore(4); // subtracts (4 - 1) = 3 -> new maxScore = 5
        for (int i = 0; i < 5; i++) {
            game.incScore();
        }
        assertTrue(game.gameWon());
    }

    @Test
    void testResetScoreRestoresInitialMaxScoreAndHandlesOvershoot() {
        Game game = new Game(4, 4, true, Difficulty.NORMAL); // initial maxScore = 8
        game.decMaxScore(4); // temporarily lowers maxScore to 5
        game.resetScore();   // should restore maxScore back to 8

        for (int i = 0; i < 5; i++) {
            game.incScore();
        }
        assertFalse(game.gameWon());

        for (int i = 0; i < 4; i++) {
            game.incScore(); // total = 9 (> 8)
        }
        assertTrue(game.gameWon());
    }
}