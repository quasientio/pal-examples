package com.quasient.pal.examples.fraudwatch;

import com.quasient.pal.examples.fraudwatch.controller.DashboardController;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * JavaFX Application entry point.
 */
public class FraudWatchApp extends Application {

    @Override
    public void start(Stage stage) {
        DashboardController controller = new DashboardController();
        StackPane root = controller.buildUI();

        Scene scene = new Scene(root, 1200, 740);
        scene.getStylesheets().add(
                getClass().getResource("/fraudwatch.css").toExternalForm());

        stage.setTitle("FraudWatch — Transaction Risk Monitor");
        stage.setScene(scene);
        stage.show();
    }
}
