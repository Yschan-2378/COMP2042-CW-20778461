package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.Coin;
import com.comp2042.model.CoinSpawner;
import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.HighScoreManager;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.view.GameView;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.awt.Point;
import java.util.Objects;

/**
 * Runs the game loop and handles keyboard input, scoring, and round resets.
 */
public class GameController {
    private Snake snek;
    private Coin coin;
    private final GameView gameView;
    private final Game game;
    private final Stage stage;
    private final Obstacle obstacle;
    private final CoinSpawner coinSpawner;
    private final HighScoreManager highScoreManager;
    private final Runnable onReturnToMenu;
    private final Timeline animation;

    private Direction direction = Direction.LEFT;
    private boolean keyPressed = false;

    /**
     * Sets up the controller using default coin spawning, high-score persistence, and menu navigation.
     *
     * @param snek     player snake
     * @param coin     starting coin
     * @param game     game state
     * @param gameView board view
     * @param obstacle obstacle manager
     * @param stage    game window
     */
    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this(snek, coin, game, gameView, obstacle, stage,
                CoinSpawner.createDefault(),
                HighScoreManager.getInstance(),
                () -> Main.getViewManager().initializeMainMenu());
    }

    /**
     * Sets up the controller with injectable collaborators for coin spawning, high scores, and menu navigation.
     *
     * @param snek             player snake
     * @param coin             starting coin
     * @param game             game state
     * @param gameView         board view
     * @param obstacle         obstacle manager
     * @param stage            game window
     * @param coinSpawner      spawner strategy for generating coins
     * @param highScoreManager high-score persistence manager
     * @param onReturnToMenu   callback invoked when returning to the main menu
     */
    public GameController(
            Snake snek,
            Coin coin,
            Game game,
            GameView gameView,
            Obstacle obstacle,
            Stage stage,
            CoinSpawner coinSpawner,
            HighScoreManager highScoreManager,
            Runnable onReturnToMenu
    ) {
        this.snek = Objects.requireNonNull(snek, "Snake must not be null");
        this.coin = Objects.requireNonNull(coin, "Coin must not be null");
        this.gameView = Objects.requireNonNull(gameView, "GameView must not be null");
        this.game = Objects.requireNonNull(game, "Game must not be null");
        this.stage = Objects.requireNonNull(stage, "Stage must not be null");
        this.obstacle = Objects.requireNonNull(obstacle, "Obstacle must not be null");
        this.coinSpawner = Objects.requireNonNull(coinSpawner, "CoinSpawner must not be null");
        this.highScoreManager = Objects.requireNonNull(highScoreManager, "HighScoreManager must not be null");
        this.onReturnToMenu = Objects.requireNonNull(onReturnToMenu, "Menu callback must not be null");

        this.animation = createAnimation();
        this.animation.setCycleCount(Animation.INDEFINITE);
        this.animation.setRate(game.getSpeed());
    }

    private Timeline createAnimation() {
        return new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (snek.getDead()) {
                return;
            }

            snek.move(direction);

            if (!snek.getDead()) {
                Point portalExit = game.getPortalPair().getExitIfEntered(snek.getHead());
                if (portalExit != null) {
                    snek.teleportTo(portalExit);
                }
            }

            if (!snek.getDead() && snek.ateCoin(coin)) {
                powerCoin();
                game.incScore();
                highScoreManager.updateHighScore(game.getScorePoints());
                if (game.gameWon()) {
                    animation.stop();
                    gameView.drawGrid(coin, snek, obstacle, gameView.getGc());
                    gameView.gameWon();
                    gameView.updateScoreLabel();
                    return;
                }
                newCoin();
            }

            keyPressed = false;

            if (!snek.getDead() || snek.hitSelf()) {
                gameView.drawGrid(coin, snek, obstacle, gameView.getGc());
            }

            gameView.gameWon();
            gameView.gameOver(snek);
            gameView.updateScoreLabel();
        }));
    }

    /**
     * Handles key presses for movement, pause (P), restart (TAB), and menu (ESC).
     *
     * @param event key event from the scene
     */
    public void handle(KeyEvent event) {
        Direction nextDir = toDirection(event.getCode());
        if (nextDir != null) {
            if (!game.gameWon()) {
                animation.play();
            }
            if (!keyPressed && !nextDir.isOpposite(direction)) {
                direction = nextDir;
                keyPressed = true;
            }
        }

        if (event.getCode().equals(KeyCode.P)) {
            animation.stop();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
            gameView.updateScoreLabel();
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            animation.stop();
            onReturnToMenu.run();
            stage.close();
        }
    }

    private Direction toDirection(KeyCode code) {
        return switch (code) {
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }

    private void reset() {
        animation.jumpTo(Duration.ZERO);
        animation.stop();

        obstacle.reset();
        game.resetScore();
        game.getPortalPair().reset();

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        animation.setRate(game.getSpeed());
        direction = Direction.LEFT;
        keyPressed = false;

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();

        gameView.drawGrid(coin, snek, obstacle, gameView.getGc());
    }

    private void powerCoin() {
        snek.setIgnoreBorders(false);
        coin.applyEffect(game, snek, obstacle);
        animation.setRate(game.getSpeed() + coin.getSpeedModifier());
    }

    private void newCoin() {
        coin = coinSpawner.spawn(game, snek, obstacle);
    }

    /**
     * Gets the current movement direction.
     *
     * @return active direction
     */
    public Direction getDirection() {
        return direction;
    }
}