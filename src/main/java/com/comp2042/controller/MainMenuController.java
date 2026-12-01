package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.Coin;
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
 * FXML controller for {@code MainMenu.fxml}.
 * Handles difficulty, grid size, and power-up configuration, displays the persisted
 * high score, and launches the configured game session.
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
     * Populates the best score label from {@link HighScoreManager} when the menu loads.
     */
    @FXML
    public void initialize() {
        if (highScoreLabel != null) {
            highScoreLabel.setText("Best Score: " + HighScoreManager.getInstance().getHighScore());
        }
    }

    /**
     * Reads the selected menu options, initializes the game stage, and starts gameplay.
     */
    @FXML
    public void handleStart() {
        char difficulty = 'N';
        if (diffEasy != null && diffEasy.isSelected()) difficulty = 'E';
        else if (diffHard != null && diffHard.isSelected()) difficulty = 'H';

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

    private void launchSnake(Stage gameStage, char difficulty, boolean powerUp) {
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
     * Returns the {@link ViewManager} used by this menu controller.
     *
     * @return the shared view manager
     */
    public ViewManager getViewManager() {
        return viewManager;
    }

    /**
     * Returns the currently selected grid width in tiles.
     *
     * @return selected grid width
     */
    public static int getxValue() {
        return xValue;
    }

    /**
     * Returns the currently selected grid height in tiles.
     *
     * @return selected grid height
     */
    public static int getyValue() {
        return yValue;
    }
}