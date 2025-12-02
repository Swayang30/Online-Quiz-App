
package com.example.onlinequizapp.controller;

import com.example.onlinequizapp.dao.QuizDAO;
import com.example.onlinequizapp.model.Quiz;
import com.example.onlinequizapp.model.User;
import com.example.onlinequizapp.service.CurrentUserService;
import com.example.onlinequizapp.service.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class DashboardController {

    @FXML
    private Label welcomeLabel;
    @FXML
    private ListView<Quiz> quizListView;
    @FXML
    private VBox adminPane;
    @FXML
    private Button startQuizButton;
    @FXML
    private Button editQuizButton;
    @FXML
    private Button deleteQuizButton;

    private final QuizDAO quizDAO = new QuizDAO();
    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = CurrentUserService.getInstance().getCurrentUser();
        if (currentUser == null) {
            // This shouldn't happen if the login flow is correct
            SceneManager.loadScene("LoginView.fxml");
            return;
        }

        welcomeLabel.setText("Welcome, " + currentUser.getUsername() + "!");

        // Show admin controls if the user is an admin
        if (currentUser.getRole() == User.Role.ADMIN) {
            adminPane.setVisible(true);
            adminPane.setManaged(true);
        }

        // Buttons should be disabled until a quiz is selected
        startQuizButton.setDisable(true);
        editQuizButton.setDisable(true);
        deleteQuizButton.setDisable(true);

        quizListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean isQuizSelected = newSelection != null;
            startQuizButton.setDisable(!isQuizSelected);
            editQuizButton.setDisable(!isQuizSelected);
            deleteQuizButton.setDisable(!isQuizSelected);
        });


        setupQuizListView();
        loadQuizzes();
    }

    private void setupQuizListView() {
        quizListView.setCellFactory(param -> new ListCell<Quiz>() {
            @Override
            protected void updateItem(Quiz item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getTitle() + " - " + item.getDescription());
                }
            }
        });
    }

    private void loadQuizzes() {
        quizListView.getItems().setAll(quizDAO.getAllQuizzes());
    }

    @FXML
    private void handleStartQuiz() {
        Quiz selectedQuiz = quizListView.getSelectionModel().getSelectedItem();
        if (selectedQuiz == null) {
            showAlert("No Quiz Selected", "Please select a quiz to start.");
            return;
        }
        
        QuizController controller = new QuizController(selectedQuiz);
        SceneManager.loadScene("QuizView.fxml", controller);
    }

    @FXML
    private void handleLogout() {
        CurrentUserService.getInstance().clearCurrentUser();
        SceneManager.loadScene("LoginView.fxml");
    }

    @FXML
    private void handlePastResults() {
        SceneManager.loadScene("PastResultsView.fxml");
    }

    @FXML
    private void handleLeaderboard() {
        SceneManager.loadScene("LeaderboardView.fxml");
    }

    // --- Admin-only handlers ---

    @FXML
    private void handleCreateQuiz() {
        SceneManager.loadScene("QuizManagementView.fxml", new QuizManagementController(null));
    }

    @FXML
    private void handleEditQuiz() {
        Quiz selectedQuiz = quizListView.getSelectionModel().getSelectedItem();
        if (selectedQuiz == null) {
            showAlert("No Quiz Selected", "Please select a quiz to edit.");
            return;
        }
        SceneManager.loadScene("QuizManagementView.fxml", new QuizManagementController(selectedQuiz));
    }

    @FXML
    private void handleDeleteQuiz() {
        Quiz selectedQuiz = quizListView.getSelectionModel().getSelectedItem();
        if (selectedQuiz == null) {
            showAlert("No Quiz Selected", "Please select a quiz to delete.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Deletion");
        confirmation.setHeaderText("Delete Quiz: " + selectedQuiz.getTitle());
        confirmation.setContentText("Are you sure you want to permanently delete this quiz and all its questions?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            quizDAO.deleteQuiz(selectedQuiz.getId());
            loadQuizzes(); // Refresh the list
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
