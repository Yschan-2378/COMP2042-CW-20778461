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
    private final CoinSpawner coinSpawner = CoinSpawner.createDefault();
    private final Timeline animation;

    private Direction direction = Direction.LEFT;
    private boolean keyPressed = false;

    /**
     * Sets up the controller and configures the animation speed.
     *
     * @param snek     player snake
     * @param coin     starting coin
     * @param game     game state
     * @param gameView board view
     * @param obstacle obstacle manager
     * @param stage    game window
     */
    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this.snek = snek;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.obstacle = obstacle;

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
                HighScoreManager.getInstance().updateHighScore(game.getScorePoints());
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
     * Handles key presses for movement, pause (P), restart (TAB), fullscreen (+/-), and menu (ESC).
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

        if (event.getCode().equals(KeyCode.PLUS)) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coin);
            gameView.getGameOverLabel().setStyle("-fx-font-size: 50;");
            gameView.getGameWonLabel().setStyle("-fx-font-size: 50;");
            gameView.getScoreLabel().setStyle("-fx-font-size: 35;");
        }

        if (event.getCode().equals(KeyCode.MINUS)) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coin);
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            animation.stop();
            Main.getViewManager().initializeMainMenu();
            Main.getViewManager().getGameStage().close();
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

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        animation.setRate(game.getSpeed());
        direction = Direction.LEFT;
        keyPressed = false;
        game.resetScore();
        obstacle.reset();
        game.getPortalPair().reset();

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