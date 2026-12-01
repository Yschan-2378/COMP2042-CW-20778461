package com.comp2042;

import com.comp2042.view.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main JavaFX application class that sets up the view manager and opens the menu.
 */
public class Main extends Application {

    private static ViewManager viewManager;

    /**
     * Default constructor required by JavaFX.
     */
    public Main() {
    }

    /**
     * Initializes the view manager and shows the main menu window.
     *
     * @param primaryStage primary stage provided by JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initializeMainMenu();
    }

    /**
     * Launches the JavaFX runtime.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Gets the shared view manager.
     *
     * @return active ViewManager instance
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}