
package com.example.onlinequizapp;

import com.example.onlinequizapp.service.SceneManager;
import com.example.onlinequizapp.util.DatabaseConnection;
import com.example.onlinequizapp.util.DBInitializer;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.control.Alert;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Set the primary stage in the SceneManager
        SceneManager.setPrimaryStage(primaryStage);
        
        primaryStage.setTitle("Online Quiz Application");
        
        // Initialize database (create DB/tables if not present)
        try {
            DBInitializer.initDatabase();
        } catch (Exception e) {
            // Show a helpful message and proceed; the app will likely not function without DB.
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Initialization Error");
            alert.setHeaderText("Unable to initialize the database");
            alert.setContentText("Please check your MySQL server and credentials in DatabaseConnection.java, or run schema.sql manually.\n\n" + e.getMessage());
            alert.showAndWait();
        }

        // Load the initial login scene
        SceneManager.loadScene("LoginView.fxml");
        
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Close the database connection when the application closes
        DatabaseConnection.closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
