package com.comp2042.view;

import com.comp2042.Main;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Manages the main menu and game window stages.
 */
public class ViewManager {

    private final Stage primaryStage = new Stage();
    private AnchorPane root;
    private Stage gameStage;
    private final Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /**
     * Creates a view manager for switching between menu and game stages.
     */
    public ViewManager() {
    }

    /**
     * Loads MainMenu.fxml and shows the main menu window.
     */
    public void initializeMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load MainMenu.fxml", exception);
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        if (primaryStage.getIcons().isEmpty()) {
            primaryStage.getIcons().add(snakeLogo);
        }
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /**
     * Gets the main menu stage.
     *
     * @return primary stage
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Creates a new non-resizable stage for gameplay.
     */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
    }

    /**
     * Gets the active game stage.
     *
     * @return game stage
     */
    public Stage getGameStage() {
        return gameStage;
    }
}