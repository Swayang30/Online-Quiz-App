
package com.example.onlinequizapp.controller;

import com.example.onlinequizapp.dao.QuizAttemptDAO;
import com.example.onlinequizapp.model.QuizAttempt;
import com.example.onlinequizapp.service.CurrentUserService;
import com.example.onlinequizapp.service.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

import java.text.SimpleDateFormat;
import java.util.List;

public class PastResultsController {

    @FXML
    private ListView<QuizAttempt> pastResultsListView;

    private final QuizAttemptDAO attemptDAO = new QuizAttemptDAO();

    @FXML
    public void initialize() {
        int userId = CurrentUserService.getInstance().getCurrentUser().getId();
        List<QuizAttempt> attempts = attemptDAO.getAttemptsForUser(userId);

        pastResultsListView.getItems().setAll(attempts);

        pastResultsListView.setCellFactory(param -> new ListCell<QuizAttempt>() {
            @Override
            protected void updateItem(QuizAttempt item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String date = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(item.getAttemptedAt());
                    setText(String.format("Quiz: %s  |  Score: %d/%d  |  Date: %s",
                            item.getQuizTitle(), item.getScore(), item.getTotalQuestions(), date));
                }
            }
        });
    }

    @FXML
    private void handleBack() {
        SceneManager.loadScene("DashboardView.fxml");
    }
}
