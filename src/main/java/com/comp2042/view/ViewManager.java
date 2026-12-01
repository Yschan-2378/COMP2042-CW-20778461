package com.comp2042.view;

import com.comp2042.Main;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Manages JavaFX {@link Stage} creation and transitions between the main menu
 * and the active gameplay window.
 */
public class ViewManager {

    private Stage primaryStage = new Stage();
    private AnchorPane root;
    private Stage gameStage;
    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /**
     * Loads {@code MainMenu.fxml} and displays the primary main menu stage.
     */
    public void initalizeMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            exception.printStackTrace();
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /**
     * Returns the main menu stage.
     *
     * @return the primary {@link Stage}
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Initializes a fresh non-resizable stage for a new game session.
     */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
    }

    /**
     * Returns the active gameplay stage.
     *
     * @return the game {@link Stage}
     */
    public Stage getGameStage() {
        return gameStage;
    }
}