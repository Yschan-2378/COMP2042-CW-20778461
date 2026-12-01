package com.comp2042.view;

import com.comp2042.controller.GameController;
import com.comp2042.model.*;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Region;
import javafx.scene.paint.*;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * Renders the cyber-arcade game board, glowing dark-emerald neon snake, coins,
 * obstacles, wormhole portals, and responsive HUD overlays onto a JavaFX {@link Canvas}.
 */
public class GameView {

    private static final Color TILE_INNER_DARK = Color.web("#040912", 0.55);
    private static final Color OBSTACLE_FILL = Color.web("#ff3b5c");
    private static final Color OBSTACLE_GLOW = Color.web("#ff3b5c", 0.35);

    private Canvas gridCanvas;
    private GraphicsContext gc;

    private Label gameOverLabel;
    private Label gameWonLabel;
    private Label scoreLabel;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;

    private Game game;
    private double initX;
    private double initY;
    private double fullScale = 1;
    private boolean fullsize = false;
    private int[][] turnArray;

    /**
     * Creates a view bound to the given game configuration.
     *
     * @param game the {@link Game} model supplying board dimensions and state
     */
    public GameView(Game game) {
        this.game = game;
        this.turnArray = new int[game.getWidth()][game.getHeight()];
    }

    /**
     * Initializes the canvas, responsive HUD labels, stylesheets, and initial board render.
     *
     * @param scene the gameplay {@link Scene}
     * @param snek  the initial {@link Snake}
     * @param coin  the initial {@link Coin}
     */
    public void makeScene(Scene scene, Snake snek, Coin coin) {
        initX = game.getWidth() * game.getMultiplier();
        initY = game.getHeight() * game.getMultiplier();
        gridCanvas = new Canvas(initX, initY);
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snek, gc);

        String css = "resources/views/styling.css";

        gameOverLabel = new Label("GAME OVER  (TAB to Retry)");
        gameOverLabel.setId("gameOverLabel");
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setMinWidth(Region.USE_PREF_SIZE);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!  (TAB to Replay)");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setMinWidth(Region.USE_PREF_SIZE);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label();
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setMinWidth(Region.USE_PREF_SIZE);
        updateScoreLabel();
        scoreLabel.setVisible(true);

        applyResponsiveHudStyle(initX);
    }

    private void applyResponsiveHudStyle(double canvasWidth) {
        if (canvasWidth <= 340) {
            String bannerStyle = "-fx-font-size: 12px; -fx-padding: 6px 12px;";
            gameOverLabel.setStyle(bannerStyle);
            gameWonLabel.setStyle(bannerStyle);
            scoreLabel.setStyle("-fx-font-size: 12px; -fx-padding: 5px 14px;");
        } else if (canvasWidth <= 460) {
            String bannerStyle = "-fx-font-size: 15px; -fx-padding: 8px 16px;";
            gameOverLabel.setStyle(bannerStyle);
            gameWonLabel.setStyle(bannerStyle);
            scoreLabel.setStyle("-fx-font-size: 14px; -fx-padding: 6px 18px;");
        } else {
            String bannerStyle = "-fx-font-size: 18px; -fx-padding: 10px 22px;";
            gameOverLabel.setStyle(bannerStyle);
            gameWonLabel.setStyle(bannerStyle);
            scoreLabel.setStyle("-fx-font-size: 15px; -fx-padding: 6px 20px;");
        }
    }

    /**
     * Toggles fullscreen mode and rescales the canvas and overlay labels to fit the display.
     *
     * @param fullScreen   {@code true} to enter fullscreen, {@code false} to restore default size
     * @param primaryStage the active game stage
     * @param obstacle     current obstacle state to redraw
     * @param snek         current snake state to redraw
     * @param coin         current coin state to redraw
     */
    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snek, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double xScaling = (Screen.getPrimary().getVisualBounds().getHeight() - 110) / initY;
        double yScaling = (Screen.getPrimary().getVisualBounds().getWidth() - 40) / initX;

        if (fullScreen && !fullsize) {
            fullScale = Math.min(xScaling, yScaling);
            gridCanvas.setWidth(initX * fullScale);
            gridCanvas.setHeight(initY * fullScale);
            fullsize = true;
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
            applyResponsiveHudStyle(initX);
        }

        drawGrid(coin, snek, obstacle, gc);
    }

    private void drawBoardBackground(GraphicsContext gc) {
        double w = game.getWidth() * game.getMultiplier() * fullScale;
        double h = game.getHeight() * game.getMultiplier() * fullScale;
        double tile = game.getMultiplier() * fullScale;

        LinearGradient bgGrad = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#06131c")),
                new Stop(0.5, Color.web("#0a1d2e")),
                new Stop(1.0, Color.web("#050d1a"))
        );
        gc.setFill(bgGrad);
        gc.fillRect(0, 0, w, h);

        double inset = 2.0 * fullScale;
        gc.setFill(TILE_INNER_DARK);
        for (int gx = 0; gx < game.getWidth(); gx++) {
            for (int gy = 0; gy < game.getHeight(); gy++) {
                gc.fillRoundRect(
                        gx * tile + inset,
                        gy * tile + inset,
                        tile - inset * 2,
                        tile - inset * 2,
                        3 * fullScale,
                        3 * fullScale
                );
            }
        }

        LinearGradient glowGrid = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#00ff88", 0.22)),
                new Stop(0.55, Color.web("#00e5ff", 0.20)),
                new Stop(1.0, Color.web("#00ff88", 0.22))
        );
        gc.setStroke(glowGrid);
        gc.setLineWidth(3.0 * fullScale);
        for (int gx = 0; gx <= game.getWidth(); gx++) {
            gc.strokeLine(gx * tile, 0, gx * tile, h);
        }
        for (int gy = 0; gy <= game.getHeight(); gy++) {
            gc.strokeLine(0, gy * tile, w, gy * tile);
        }

        LinearGradient neonGrid = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#39ff9c", 0.62)),
                new Stop(0.55, Color.web("#00d4ff", 0.55)),
                new Stop(1.0, Color.web("#39ff9c", 0.62))
        );
        gc.setStroke(neonGrid);
        gc.setLineWidth(1.1 * fullScale);
        for (int gx = 0; gx <= game.getWidth(); gx++) {
            gc.strokeLine(gx * tile, 0, gx * tile, h);
        }
        for (int gy = 0; gy <= game.getHeight(); gy++) {
            gc.strokeLine(0, gy * tile, w, gy * tile);
        }

        gc.setStroke(Color.web("#00ff88", 0.35));
        gc.setLineWidth(5.0 * fullScale);
        gc.strokeRect(2, 2, w - 4, h - 4);

        LinearGradient borderGrad = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#5cffb0")),
                new Stop(0.5, Color.web("#00e5ff")),
                new Stop(1.0, Color.web("#39ff9c"))
        );
        gc.setStroke(borderGrad);
        gc.setLineWidth(2.2 * fullScale);
        gc.strokeRect(1.5, 1.5, w - 3, h - 3);
    }

    private void drawPortalRing(GraphicsContext gc, Point p, Color outerColor, Color innerColor, double tile) {
        double px = p.x * tile;
        double py = p.y * tile;

        gc.setStroke(outerColor.deriveColor(0, 1, 1, 0.35));
        gc.setLineWidth(5.0 * fullScale);
        gc.strokeOval(px + 1 * fullScale, py + 1 * fullScale, tile - 2 * fullScale, tile - 2 * fullScale);

        gc.setStroke(outerColor);
        gc.setLineWidth(2.5 * fullScale);
        gc.strokeOval(px + 2 * fullScale, py + 2 * fullScale, tile - 4 * fullScale, tile - 4 * fullScale);

        gc.setStroke(innerColor);
        gc.setLineWidth(1.5 * fullScale);
        gc.strokeOval(px + 5 * fullScale, py + 5 * fullScale, tile - 10 * fullScale, tile - 10 * fullScale);
    }

    private void drawCoin(Coin coin, GraphicsContext gc, double tile) {
        double cx = coin.getPos().x * tile + tile / 2.0;
        double cy = coin.getPos().y * tile + tile / 2.0;
        double r = tile * 0.38;

        Color coreLight;
        Color coreMid;
        Color coreDark;
        Color haloColor;

        if (coin instanceof GoldCoin) {
            coreLight = Color.web("#fff7cc");
            coreMid = Color.web("#ffd166");
            coreDark = Color.web("#b8860b");
            haloColor = Color.web("#ffd166", 0.40);
        } else if (coin instanceof BlueCoin) {
            coreLight = Color.web("#e0f7ff");
            coreMid = Color.web("#00d4ff");
            coreDark = Color.web("#005f99");
            haloColor = Color.web("#00d4ff", 0.42);
        } else if (coin instanceof SilverCoin) {
            coreLight = Color.web("#ffffff");
            coreMid = Color.web("#cbd5e1");
            coreDark = Color.web("#475569");
            haloColor = Color.web("#e2e8f0", 0.38);
        } else if (coin instanceof RainbowCoin) {
            coreLight = Color.web("#ffffff");
            coreMid = Color.web("#ff4dff");
            coreDark = Color.web("#00d4ff");
            haloColor = Color.web("#ff4dff", 0.42);
        } else if (coin instanceof PortalCoin) {
            coreLight = Color.web("#f3d9ff");
            coreMid = Color.web("#c77dff");
            coreDark = Color.web("#5a189a");
            haloColor = Color.web("#c77dff", 0.45);
        } else {
            coreLight = Color.web("#ff9eb5");
            coreMid = Color.web("#ff1e4d");
            coreDark = Color.web("#8f0024");
            haloColor = Color.web("#ff2a55", 0.48);
        }

        RadialGradient halo = new RadialGradient(
                0, 0, cx, cy, tile * 0.72, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, haloColor),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(halo);
        gc.fillOval(cx - tile * 0.72, cy - tile * 0.72, tile * 1.44, tile * 1.44);

        RadialGradient bodyGrad = new RadialGradient(
                0, 0, cx - r * 0.3, cy - r * 0.3, r * 1.25, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, coreLight),
                new Stop(0.55, coreMid),
                new Stop(1.0, coreDark)
        );
        gc.setFill(bodyGrad);
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);

        gc.setFill(Color.web("#ffffff", 0.75));
        gc.fillOval(cx - r * 0.45, cy - r * 0.55, r * 0.45, r * 0.3);

        if (coin.getClass() == Coin.class) {
            gc.setStroke(Color.web("#9ef01a"));
            gc.setLineWidth(1.5 * fullScale);
            gc.strokeLine(cx, cy - r, cx + r * 0.25, cy - r * 1.35);
            gc.setFill(Color.web("#39ff9c"));
            gc.fillOval(cx + r * 0.05, cy - r * 1.3, r * 0.55, r * 0.28);
        }

        if (coin instanceof PortalCoin) {
            drawPortalRing(gc, coin.getPos(), Color.MEDIUMPURPLE, Color.PLUM, tile);
        }
    }

    /**
     * Redraws the cyber-arcade arena, active wormhole portals, coin, neon snake, and obstacles.
     *
     * @param coin     the active coin
     * @param snek     the player snake
     * @param obstacle the obstacle manager
     * @param gc       the canvas {@link GraphicsContext}
     */
    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle, GraphicsContext gc) {
        double tile = game.getMultiplier() * fullScale;
        drawBoardBackground(gc);

        PortalPair portals = game.getPortalPair();
        if (portals != null && portals.isActive()) {
            drawPortalRing(gc, portals.getPortalA(), Color.DODGERBLUE, Color.LIGHTSKYBLUE, tile);
            drawPortalRing(gc, portals.getPortalB(), Color.DARKORANGE, Color.GOLD, tile);
        }

        drawCoin(coin, gc, tile);
        drawSnake(snek, tile);

        for (Point point : obstacle.getObstacles()) {
            double ox = point.x * tile;
            double oy = point.y * tile;
            gc.setFill(OBSTACLE_GLOW);
            gc.fillRoundRect(ox - 1 * fullScale, oy - 1 * fullScale, tile + 2 * fullScale, tile + 2 * fullScale, 6 * fullScale, 6 * fullScale);
            gc.setFill(OBSTACLE_FILL);
            gc.fillRoundRect(ox + 2 * fullScale, oy + 2 * fullScale, tile - 4 * fullScale, tile - 4 * fullScale, 4 * fullScale, 4 * fullScale);
            gc.setStroke(Color.web("#ff99ac", 0.85));
            gc.setLineWidth(1.2 * fullScale);
            gc.strokeRoundRect(ox + 2 * fullScale, oy + 2 * fullScale, tile - 4 * fullScale, tile - 4 * fullScale, 4 * fullScale, 4 * fullScale);
        }
    }

    private void drawGrid(Coin coin, Snake snek, GraphicsContext gc) {
        double tile = game.getMultiplier() * fullScale;
        drawBoardBackground(gc);
        drawCoin(coin, gc, tile);
        drawSnake(snek, tile);
    }

    private void drawSnake(Snake snek, double tile) {
        List<Point> points = new ArrayList<>(snek.getBody());
        points.add(snek.getHead());

        // Build smooth interpolated spine nodes from tail (0) to head (n-1)
        List<double[]> nodes = new ArrayList<>();
        int totalSegs = Math.max(1, points.size() - 1);
        int subSteps = 5;

        for (int i = 0; i < points.size() - 1; i++) {
            Point p1 = points.get(i);
            Point p2 = points.get(i + 1);
            boolean adjacent = Math.abs(p1.x - p2.x) + Math.abs(p1.y - p2.y) == 1;
            int steps = adjacent ? subSteps : 1;

            for (int s = 0; s < steps; s++) {
                double frac = (double) s / subSteps;
                double x = (adjacent ? (p1.x + (p2.x - p1.x) * frac) : p1.x) * tile + tile / 2.0;
                double y = (adjacent ? (p1.y + (p2.y - p1.y) * frac) : p1.y) * tile + tile / 2.0;
                double progress = (i + frac) / totalSegs;
                double r = tile * (0.16 + 0.25 * Math.pow(progress, 0.55));
                nodes.add(new double[]{x, y, r});
            }
        }

        // Pass 1: Soft outer emerald-cyan aura
        gc.setFill(Color.web("#00ffaa", 0.16));
        for (double[] n : nodes) {
            double r = n[2] * 1.55;
            gc.fillOval(n[0] - r, n[1] - r, r * 2, r * 2);
        }

        // Pass 2: Bright glowing cyber-mint rim
        gc.setFill(Color.web("#66ffd1"));
        for (double[] n : nodes) {
            double r = n[2] * 1.08;
            gc.fillOval(n[0] - r, n[1] - r, r * 2, r * 2);
        }

        // Pass 3: Dark obsidian-emerald metallic core
        gc.setFill(Color.web("#042d22"));
        for (double[] n : nodes) {
            double r = n[2] * 0.90;
            gc.fillOval(n[0] - r, n[1] - r, r * 2, r * 2);
        }

        // Pass 4: Inner translucent teal-emerald sheen (3D tube depth)
        gc.setFill(Color.web("#0d7a58", 0.85));
        for (double[] n : nodes) {
            double r = n[2] * 0.56;
            gc.fillOval(n[0] - r - n[2] * 0.12, n[1] - r - n[2] * 0.14, r * 2, r * 2);
        }

        // Pass 5: Cyber-armor glowing scale ribs & specular glint per segment
        for (int i = 0; i < points.size() - 1; i++) {
            Point p1 = points.get(i);
            Point p2 = points.get(i + 1);
            if (Math.abs(p1.x - p2.x) + Math.abs(p1.y - p2.y) != 1) {
                continue;
            }
            double cx = ((p1.x + p2.x) / 2.0) * tile + tile / 2.0;
            double cy = ((p1.y + p2.y) / 2.0) * tile + tile / 2.0;
            double progress = (i + 0.5) / totalSegs;
            double r = tile * (0.16 + 0.25 * Math.pow(progress, 0.55));
            double angle = Math.toDegrees(Math.atan2(p2.y - p1.y, p2.x - p1.x));

            gc.save();
            gc.translate(cx, cy);
            gc.rotate(angle);

            // Glowing segmented armor rib across the body
            gc.setStroke(Color.web("#7affd4", 0.72));
            gc.setLineWidth(1.3 * fullScale);
            gc.strokeLine(0, -r * 0.82, 0, r * 0.82);

            // Crisp glossy white-mint specular highlight
            gc.setFill(Color.web("#e6fff8", 0.65));
            gc.fillOval(-r * 0.35, -r * 0.55, r * 0.70, r * 0.26);

            gc.restore();
        }

        // Pass 6: Sleek dark-emerald viper head
        drawHead(snek, tile);
    }

    private void drawHead(Snake snek, double tile) {
        double cx = snek.getHead().x * tile + tile / 2.0;
        double cy = snek.getHead().y * tile + tile / 2.0;

        gc.save();
        gc.translate(cx, cy);
        gc.rotate(snek.getSnakeDir());

        // Outer neon head glow
        RadialGradient headGlow = new RadialGradient(
                0, 0, 0, 0, tile * 0.78, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#39ffaa", 0.45)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(headGlow);
        gc.fillOval(-tile * 0.78, -tile * 0.78, tile * 1.56, tile * 1.56);

        // Sleek elongated viper head silhouette (local -Y is forward)
        double[] hx = {0, tile * 0.24, tile * 0.46, tile * 0.40, tile * 0.22, -tile * 0.22, -tile * 0.40, -tile * 0.46, -tile * 0.24};
        double[] hy = {-tile * 0.54, -tile * 0.40, -tile * 0.04, tile * 0.30, tile * 0.46, tile * 0.46, tile * 0.30, -tile * 0.04, -tile * 0.40};

        // Dark metallic emerald head fill
        LinearGradient headGrad = new LinearGradient(
                0, -tile * 0.54, 0, tile * 0.46, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#116e52")),
                new Stop(0.45, Color.web("#053326")),
                new Stop(1.0, Color.web("#021c15"))
        );
        gc.setFill(headGrad);
        gc.fillPolygon(hx, hy, hx.length);

        // Bright glowing neon rim around the head
        gc.setStroke(Color.web("#7affd4"));
        gc.setLineWidth(1.6 * fullScale);
        gc.strokePolygon(hx, hy, hx.length);

        // Metallic crown highlight ridge
        gc.setFill(Color.web("#b8ffea", 0.32));
        gc.fillOval(-tile * 0.14, -tile * 0.34, tile * 0.28, tile * 0.44);

        // Glowing cyan-mint cyber brow chevrons
        gc.setStroke(Color.web("#5cffc6", 0.75));
        gc.setLineWidth(1.1 * fullScale);
        gc.strokeLine(0, -tile * 0.30, -tile * 0.18, -tile * 0.10);
        gc.strokeLine(0, -tile * 0.30, tile * 0.18, -tile * 0.10);

        // Narrow angled glowing fierce viper eyes
        gc.setFill(Color.web("#e8fff8"));
        double[] leftEyeX = {-tile * 0.30, -tile * 0.14, -tile * 0.20, -tile * 0.34};
        double[] leftEyeY = {-tile * 0.16, -tile * 0.06, tile * 0.02, -tile * 0.08};
        gc.fillPolygon(leftEyeX, leftEyeY, 4);

        double[] rightEyeX = {tile * 0.30, tile * 0.14, tile * 0.20, tile * 0.34};
        double[] rightEyeY = {-tile * 0.16, -tile * 0.06, tile * 0.02, -tile * 0.08};
        gc.fillPolygon(rightEyeX, rightEyeY, 4);

        gc.restore();
    }

    /**
     * Records the corner rotation index at the snake's current head tile.
     *
     * @param snek the player snake
     */
    public void turnDir(Snake snek) {
        if ((GameController.getLastKey() == KeyCode.LEFT && GameController.getKey() == KeyCode.UP) || (GameController.getLastKey() == KeyCode.DOWN && GameController.getKey() == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 2;
        } else if ((GameController.getLastKey() == KeyCode.LEFT && GameController.getKey() == KeyCode.DOWN) || (GameController.getLastKey() == KeyCode.UP && GameController.getKey() == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 3;
        } else if ((GameController.getLastKey() == KeyCode.RIGHT && GameController.getKey() == KeyCode.UP) || (GameController.getLastKey() == KeyCode.DOWN && GameController.getKey() == KeyCode.LEFT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 1;
        } else if ((GameController.getLastKey() == KeyCode.UP && GameController.getKey() == KeyCode.LEFT) || (GameController.getLastKey() == KeyCode.RIGHT && GameController.getKey() == KeyCode.DOWN)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 4;
        } else {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 0;
        }
    }

    /**
     * Clears all stored corner turn markers when starting a fresh round.
     */
    public void clearTurns() {
        turnArray = new int[game.getWidth()][game.getHeight()];
    }

    /**
     * Updates visibility of the game-over banner based on whether the snake is dead.
     *
     * @param snek the player snake
     */
    public void gameOver(Snake snek) {
        if (snek.getDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
        } else if (!snek.getDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverVis = false;
        }
    }

    /**
     * Updates visibility of the victory banner based on whether the game win condition is met.
     */
    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

    /**
     * Refreshes the HUD label with the current score and persisted best score.
     */
    public void updateScoreLabel() {
        scoreLabel.setText("Score: " + game.getScorePoints()
                + "   |   Best: " + HighScoreManager.getInstance().getHighScore());
    }

    /**
     * Returns the canvas used to render the game board.
     *
     * @return the game board {@link Canvas}
     */
    public Canvas getGridCanvas() {
        return gridCanvas;
    }

    /**
     * Returns the graphics context associated with the game canvas.
     *
     * @return the canvas {@link GraphicsContext}
     */
    public GraphicsContext getGc() {
        return gc;
    }

    /**
     * Returns the game-over banner label.
     *
     * @return the game-over {@link Label}
     */
    public Label getGameOverLabel() {
        return gameOverLabel;
    }

    /**
     * Returns the victory banner label.
     *
     * @return the game-won {@link Label}
     */
    public Label getGameWonLabel() {
        return gameWonLabel;
    }

    /**
     * Returns the HUD label displaying the current score and best score.
     *
     * @return the score {@link Label}
     */
    public Label getScoreLabel() {
        return scoreLabel;
    }
}