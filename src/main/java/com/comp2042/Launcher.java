package com.comp2042;

/**
 * Non-JavaFX entry point that delegates startup to {@link Main}.
 * Required to launch JavaFX applications cleanly from Maven and fat JARs.
 */

public class Launcher {
    public static void main(String[] args) {
        Main.main(args);
    }
}