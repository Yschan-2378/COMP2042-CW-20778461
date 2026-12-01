package com.comp2042.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;



/**
 * Singleton manager that tracks and persists the player's highest score
 * to a local file ({@code snake_highscore.txt}).
 */
public class HighScoreManager {

    private static HighScoreManager uniqueInstance;

    private Path storagePath = Path.of("snake_highscore.txt");
    private int highScore = 0;

    private HighScoreManager() {
        loadHighScore();
    }


    /**
     * Returns the single shared {@link HighScoreManager} instance.
     *
     * @return the singleton instance
     */
    public static HighScoreManager getInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new HighScoreManager();
        }
        return uniqueInstance;
    }


    /**
     * Returns the current highest recorded score.
     *
     * @return the best score
     */
    public int getHighScore() {
        return highScore;
    }


    /**
     * Updates and persists the high score if the given score exceeds the current record.
     *
     * @param score the latest score to evaluate
     * @return {@code true} if a new high score was recorded, {@code false} otherwise
     */
    public boolean updateHighScore(int score) {
        if (score > highScore) {
            highScore = score;
            saveHighScore();
            return true;
        }
        return false;
    }


    /**
     * Loads the saved high score from disk, defaulting to {@code 0} if missing or invalid.
     */
    public void loadHighScore() {
        if (!Files.exists(storagePath)) {
            highScore = 0;
            return;
        }
        try {
            String content = Files.readString(storagePath).trim();
            int parsed = Integer.parseInt(content);
            highScore = Math.max(0, parsed);
        } catch (IOException | NumberFormatException e) {
            highScore = 0;
        }
    }

    private void saveHighScore() {
        try {
            Files.writeString(storagePath, String.valueOf(highScore));
        } catch (IOException ignored) {
            // Keep running even if disk is read-only
        }
    }

    void useTestFile(Path testPath) {
        this.storagePath = testPath;
        this.highScore = 0;
        loadHighScore();
    }
}