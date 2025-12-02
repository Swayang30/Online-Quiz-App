
package com.example.onlinequizapp.controller;

import com.example.onlinequizapp.service.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ResultsController {

    @FXML
    private Label scoreLabel;
    @FXML
    private Label percentageLabel;

    private final int score;
    private final int totalQuestions;

    public ResultsController(int score, int totalQuestions) {
        this.score = score;
        this.totalQuestions = totalQuestions;
    }

    @FXML
    public void initialize() {
        scoreLabel.setText(score + " / " + totalQuestions);
        if (totalQuestions > 0) {
            double percentage = ((double) score / totalQuestions) * 100;
            percentageLabel.setText(String.format("(%.1f%%)", percentage));
        } else {
            percentageLabel.setText("(N/A)");
        }
    }

    @FXML
    private void handleBackToDashboard() {
        SceneManager.loadScene("DashboardView.fxml");
    }
}
