package com.comp2042.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Singleton that loads and saves the all-time high score in snake_highscore.txt.
 */
public class HighScoreManager {

    private static HighScoreManager uniqueInstance;

    private Path storagePath = Path.of("snake_highscore.txt");
    private int highScore = 0;

    private HighScoreManager() {
        loadHighScore();
    }

    /**
     * Gets the shared HighScoreManager instance.
     *
     * @return singleton instance
     */
    public static synchronized HighScoreManager getInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new HighScoreManager();
        }
        return uniqueInstance;
    }

    /**
     * Gets the saved high score.
     *
     * @return highest score recorded
     */
    public int getHighScore() {
        return highScore;
    }

    /**
     * Saves a new high score if the given score is positive and beats the current record.
     *
     * @param score score to check
     * @return true if the high score was updated
     */
    public boolean updateHighScore(int score) {
        if (score > 0 && score > highScore) {
            highScore = score;
            saveHighScore();
            return true;
        }
        return false;
    }

    /**
     * Reads the high score from disk, defaulting to 0 if the file is missing or unreadable.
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