
package com.example.onlinequizapp.service;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class SceneManager {
    private static Stage primaryStage;

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static void loadScene(String fxmlFile, Object controller) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/com/example/onlinequizapp/view/" + fxmlFile));
            if (controller != null) {
                loader.setController(controller);
            }
            Parent root = loader.load();
            primaryStage.setScene(new Scene(root));
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
     public static void loadScene(String fxmlFile) {
        loadScene(fxmlFile, null);
    }
}
