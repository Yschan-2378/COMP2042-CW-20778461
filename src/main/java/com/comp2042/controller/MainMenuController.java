package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.Coin;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.HighScoreManager;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controller for MainMenu.fxml that reads player settings and starts the game.
 */
public class MainMenuController {
    @FXML private Label highScoreLabel;
    @FXML private RadioButton diffEasy;
    @FXML private RadioButton diffNormal;
    @FXML private RadioButton diffHard;

    @FXML private RadioButton sizeSmall;
    @FXML private RadioButton sizeMedium;
    @FXML private RadioButton sizeLarge;

    @FXML private RadioButton powerOn;
    @FXML private RadioButton powerOff;

    private static int xValue = 20;
    private static int yValue = 20;

    private Scene gameScene;
    private ViewManager viewManager = Main.getViewManager();

    /**
     * Default constructor used by FXMLLoader.
     */
    public MainMenuController() {
    }

    /**
     * Loads and displays the saved best score when the menu opens.
     */
    @FXML
    public void initialize() {
        if (highScoreLabel != null) {
            highScoreLabel.setText("Best Score: " + HighScoreManager.getInstance().getHighScore());
        }
    }

    /**
     * Reads the selected difficulty, board size, and power-up option, then opens the game window.
     */
    @FXML
    public void handleStart() {
        Difficulty difficulty = Difficulty.NORMAL;
        if (diffEasy != null && diffEasy.isSelected()) difficulty = Difficulty.EASY;
        else if (diffHard != null && diffHard.isSelected()) difficulty = Difficulty.HARD;

        xValue = 20;
        yValue = 20;
        if (sizeSmall != null && sizeSmall.isSelected()) {
            xValue = 15;
            yValue = 15;
        } else if (sizeLarge != null && sizeLarge.isSelected()) {
            xValue = 30;
            yValue = 30;
        }

        boolean powerUp = true;
        if (powerOff != null && powerOff.isSelected()) powerUp = false;

        viewManager.initGameStage();
        Stage gameStage = viewManager.getGameStage();
        launchSnake(gameStage, difficulty, powerUp);
        gameStage.setScene(gameScene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    private void launchSnake(Stage gameStage, Difficulty difficulty, boolean powerUp) {
        Game game = new Game(xValue, yValue, powerUp, difficulty);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        GameView gameView = new GameView(game);
        GameController controller = new GameController(snek, coin, game, gameView, obstacle, gameStage);

        double boardW = game.getWidth() * game.getMultiplier();
        double boardH = game.getHeight() * game.getMultiplier();

        VBox rootPane = new VBox(12);
        rootPane.setAlignment(Pos.CENTER);
        rootPane.setPadding(new Insets(14));
        rootPane.setStyle("-fx-background-color: #060c16;");

        gameScene = new Scene(rootPane, boardW + 28, boardH + 84);
        gameScene.setOnKeyPressed(controller::handle);

        gameView.makeScene(gameScene, snek, coin);

        StackPane arenaPane = new StackPane(
                gameView.getGridCanvas(),
                gameView.getGameOverLabel(),
                gameView.getGameWonLabel()
        );
        StackPane.setAlignment(gameView.getGameOverLabel(), Pos.CENTER);
        StackPane.setAlignment(gameView.getGameWonLabel(), Pos.CENTER);

        rootPane.getChildren().addAll(arenaPane, gameView.getScoreLabel());
    }

    /**
     * Gets the view manager used by this controller.
     *
     * @return the view manager
     */
    public ViewManager getViewManager() {
        return viewManager;
    }

    /**
     * Gets the selected grid width.
     *
     * @return grid width in tiles
     */
    public static int getxValue() {
        return xValue;
    }

    /**
     * Gets the selected grid height.
     *
     * @return grid height in tiles
     */
    public static int getyValue() {
        return yValue;
    }
}