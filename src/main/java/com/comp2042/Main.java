package com.comp2042;

import com.comp2042.view.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX {@link Application} entry point responsible for initializing
 * the {@link ViewManager} and displaying the main menu stage.
 */
public class Main extends Application {

    private static ViewManager viewManager;

    /**
     * Initializes the shared view manager and opens the main menu window.
     *
     * @param primaryStage the primary stage created by the JavaFX runtime
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initalizeMainMenu();
    }

    /**
     * Starts the JavaFX application runtime.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Returns the shared {@link ViewManager} instance used to manage stages.
     *
     * @return the active {@link ViewManager}
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}