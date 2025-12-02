
package com.example.onlinequizapp.controller;

import com.example.onlinequizapp.dao.QuizAttemptDAO;
import com.example.onlinequizapp.model.QuizAttempt;
import com.example.onlinequizapp.service.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

import java.util.List;

public class LeaderboardController {

    @FXML
    private ListView<QuizAttempt> leaderboardListView;

    private final QuizAttemptDAO attemptDAO = new QuizAttemptDAO();

    @FXML
    public void initialize() {
        List<QuizAttempt> leaderboard = attemptDAO.getLeaderboard();
        leaderboardListView.getItems().setAll(leaderboard);

        leaderboardListView.setCellFactory(param -> new ListCell<QuizAttempt>() {
            @Override
            protected void updateItem(QuizAttempt item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    // The getIndex() method provides the 0-based index of the cell.
                    // Adding 1 to display a 1-based rank.
                    int rank = getIndex() + 1;
                    setText(String.format("#%d - %s : Average Score %.1f%%",
                            rank, item.getUsername(), (double)item.getScore()));
                }
            }
        });
    }

    @FXML
    private void handleBack() {
        SceneManager.loadScene("DashboardView.fxml");
    }
}
