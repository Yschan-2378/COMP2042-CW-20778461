package com.comp2042.view;

import com.comp2042.controller.GameController;
import com.comp2042.model.BlueCoin;
import com.comp2042.model.Coin;
import com.comp2042.model.Game;
import com.comp2042.model.GoldCoin;
import com.comp2042.model.HighScoreManager;
import com.comp2042.model.Obstacle;
import com.comp2042.model.PortalCoin;
import com.comp2042.model.PortalPair;
import com.comp2042.model.RainbowCoin;
import com.comp2042.model.SilverCoin;
import com.comp2042.model.Snake;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.Point;

/**
 * Renders the game board, snake sprites, coins, obstacles, wormhole portals,
 * and HUD overlays (score, best score, win/game-over banners) onto a JavaFX {@link Canvas}.
 */
public class GameView {

    private static final Color BOARD_LIGHT = Color.web("feffe4");
    private static final Color BOARD_DARK = Color.web("f3f5d0");
    private static final Color OBSTACLE_COLOR = Color.web("222831");

    private final Image redCoinImage = new Image("resources/views/res/redcoin.png");
    private final Image blueCoinImage = new Image("resources/views/res/bluecoin.png");
    private final Image goldCoinImage = new Image("resources/views/res/goldcoin.png");
    private final Image silverCoinImage = new Image("resources/views/res/silvercoin.png");
    private final Image rainbowCoinImage = new Image("resources/views/res/rainbowcoin.png");

    private final ImageView imageHead = new ImageView(new Image("resources/views/res/snakehead.png"));
    private final ImageView imageBody = new ImageView(new Image("resources/views/res/snakebody.png"));
    private final ImageView imageTurn = new ImageView(new Image("resources/views/res/snaketurnleft.png"));
    private final ImageView imageTail = new ImageView(new Image("resources/views/res/snaketail.png"));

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
     * @param game the {@link Game} model supplying board dimensions and state
     */
    public GameView(Game game) {
        this.game = game;
        this.turnArray = new int[game.getWidth()][game.getHeight()];
    }

    /**
     * Initializes the canvas, HUD labels, stylesheets, and initial board render.
     * @param scene the gameplay {@link Scene}
     * @param snek  the initial {@link Snake}
     * @param coin  the initial {@link Coin}
     */
    public void makeScene(Scene scene, Snake snek, Coin coin) {
        gridCanvas = new Canvas(scene.getWidth(), scene.getHeight());
        initX = scene.getWidth();
        initY = scene.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snek, gc);

        String css = "resources/views/styling.css";

        gameOverLabel = new Label("GAME OVER  (TAB to Retry)");
        gameOverLabel.setId("gameOverLabel");
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!  (TAB to Replay)");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label();
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        updateScoreLabel();
        scoreLabel.setVisible(true);
    }

    /**
     * Toggles fullscreen mode and rescales the canvas and overlay labels to fit the display.
     * @param fullScreen   {@code true} to enter fullscreen, {@code false} to restore default size
     * @param primaryStage the active game stage
     * @param obstacle     current obstacle state to redraw
     * @param snek         current snake state to redraw
     * @param coin         current coin state to redraw
     */
    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snek, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double xScaling = Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double yScaling = Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize) {
            fullScale = Math.min(xScaling, yScaling);
            gridCanvas.setWidth(gridCanvas.getWidth() * fullScale);
            gridCanvas.setHeight(gridCanvas.getHeight() * fullScale);
            fullsize = true;
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
        }

        gameOverLabel.setFont(new Font("Arial", 25 * fullScale));
        gameWonLabel.setFont(new Font("Arial", 25 * fullScale));
        drawGrid(coin, snek, obstacle, gc);
    }

    private Image getCoinImage(Coin coin) {
        if (coin instanceof GoldCoin) {
            return goldCoinImage;
        } else if (coin instanceof RainbowCoin) {
            return rainbowCoinImage;
        } else if (coin instanceof BlueCoin) {
            return blueCoinImage;
        } else if (coin instanceof SilverCoin) {
            return silverCoinImage;
        }
        return redCoinImage;
    }

    private void drawBoardBackground(GraphicsContext gc) {
        double tile = game.getMultiplier() * fullScale;
        for (int gx = 0; gx < game.getWidth(); gx++) {
            for (int gy = 0; gy < game.getHeight(); gy++) {
                gc.setFill((gx + gy) % 2 == 0 ? BOARD_LIGHT : BOARD_DARK);
                gc.fillRect(gx * tile, gy * tile, tile, tile);
            }
        }
    }

    private void drawPortalRing(GraphicsContext gc, Point p, Color outerColor, Color innerColor, double tile) {
        double px = p.x * tile;
        double py = p.y * tile;
        gc.setStroke(outerColor);
        gc.setLineWidth(3.5 * fullScale);
        gc.strokeOval(px + 1 * fullScale, py + 1 * fullScale, tile - 2 * fullScale, tile - 2 * fullScale);

        gc.setStroke(innerColor);
        gc.setLineWidth(1.8 * fullScale);
        gc.strokeOval(px + 4 * fullScale, py + 4 * fullScale, tile - 8 * fullScale, tile - 8 * fullScale);
    }

    /**
     * Redraws the checkerboard arena, active wormhole portals, coin, snake segments, and obstacles.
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

        gc.drawImage(getCoinImage(coin), (coin.getPos().x * game.getMultiplier()) * fullScale,
                (coin.getPos().y * game.getMultiplier()) * fullScale,
                tile + 3 * fullScale, tile + 3 * fullScale);

        if (coin instanceof PortalCoin) {
            drawPortalRing(gc, coin.getPos(), Color.MEDIUMPURPLE, Color.PLUM, tile);
        }

        int bodyIndex = 0;
        for (Point point : snek.getBody()) {
            drawBody(snek, point, bodyIndex);
            bodyIndex++;
        }

        drawHead(snek);

        gc.setFill(OBSTACLE_COLOR);
        for (Point point : obstacle.getObstacles()) {
            gc.fillRoundRect(point.x * tile + 1, point.y * tile + 1, tile - 2, tile - 2, 4 * fullScale, 4 * fullScale);
        }
    }

    private void drawGrid(Coin coin, Snake snek, GraphicsContext gc) {
        double tile = game.getMultiplier() * fullScale;
        drawBoardBackground(gc);

        gc.drawImage(getCoinImage(coin), (coin.getPos().x * game.getMultiplier()) * fullScale,
                (coin.getPos().y * game.getMultiplier()) * fullScale,
                tile + 3 * fullScale, tile + 3 * fullScale);

        int bodyIndex = 0;
        for (Point point : snek.getBody()) {
            drawBody(snek, point, bodyIndex);
            bodyIndex++;
        }

        drawHead(snek);
    }

    private void drawHead(Snake snek) {
        imageHead.setRotate(snek.getSnakeDir());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = imageHead.snapshot(params, null);
        gc.drawImage(rotatedImage, (snek.getHead().x * game.getMultiplier()) * fullScale, (snek.getHead().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale + fullScale, game.getMultiplier() * fullScale + fullScale);
    }

    private void drawBody(Snake snek, Point point, int index) {
        Image rotatedImage;
        if (snek.getBody().size() <= 1) {
            imageTail.setRotate(snek.getSnakeDir());
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = imageTail.snapshot(params, null);
        } else if (index == 0) {
            int rotateTail;
            if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() - 1) {
                rotateTail = 0;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() + 1) {
                rotateTail = 180;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() - 1 && snek.getBody().get(1).getY() == snek.getBody().get(0).getY()) {
                rotateTail = 270;
            } else {
                rotateTail = 90;
            }
            imageTail.setRotate(rotateTail);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = imageTail.snapshot(params, null);
        } else if (index > 0 && (turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()] != 0)) {
            imageTurn.setRotate(90 * turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()]);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = imageTurn.snapshot(params, null);
        } else {
            imageBody.setRotate(snek.getBodyDir(index));
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = imageBody.snapshot(params, null);
        }

        if (turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] != 0) {
            turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] = 0;
        }

        gc.drawImage(rotatedImage, (point.x * game.getMultiplier()) * fullScale, (point.y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale + fullScale, game.getMultiplier() * fullScale + fullScale);
    }

    /**
     * Records the corner rotation index at the snake's current head tile for curved body rendering.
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
     * @return the game board {@link Canvas}
     */
    public Canvas getGridCanvas() {
        return gridCanvas;
    }

    /**
     * Returns the graphics context associated with the game canvas.
     * @return the canvas {@link GraphicsContext}
     */
    public GraphicsContext getGc() {
        return gc;
    }

    /**
     * Returns the game-over banner label.
     * @return the game-over {@link Label}
     */
    public Label getGameOverLabel() {
        return gameOverLabel;
    }

    /**
     * Returns the victory banner label.
     * @return the game-won {@link Label}
     */
    public Label getGameWonLabel() {
        return gameWonLabel;
    }

    /**
     * Returns the HUD label displaying the current score and best score.
     * @return the score {@link Label}
     */
    public Label getScoreLabel() {
        return scoreLabel;
    }
}