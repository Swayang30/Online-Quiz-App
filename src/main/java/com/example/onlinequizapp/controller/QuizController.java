
package com.example.onlinequizapp.controller;

import com.example.onlinequizapp.dao.QuestionDAO;
import com.example.onlinequizapp.dao.QuizAttemptDAO;
import com.example.onlinequizapp.model.Option;
import com.example.onlinequizapp.model.Question;
import com.example.onlinequizapp.model.Quiz;
import com.example.onlinequizapp.model.QuizAttempt;
import com.example.onlinequizapp.service.CurrentUserService;
import com.example.onlinequizapp.service.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.Collections;
import java.util.List;

public class QuizController {

    @FXML private Label quizTitleLabel, questionCounterLabel, questionTextLabel, feedbackLabel;
    @FXML private VBox optionsVBox;
    @FXML private Button submitButton, nextButton;

    private final Quiz quiz;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;

    private final QuestionDAO questionDAO = new QuestionDAO();
    private final QuizAttemptDAO quizAttemptDAO = new QuizAttemptDAO();

    public QuizController(Quiz quiz) {
        this.quiz = quiz;
    }

    @FXML
    public void initialize() {
        quizTitleLabel.setText(quiz.getTitle());
        
        // Load questions for the quiz
        this.questions = questionDAO.getQuestionsForQuiz(quiz.getId());
        Collections.shuffle(this.questions); // Shuffle questions for variety

        if (questions.isEmpty()) {
            // Handle case with no questions
            questionTextLabel.setText("This quiz has no questions.");
            submitButton.setDisable(true);
            return;
        }

        displayQuestion();
    }

    private void displayQuestion() {
        Question currentQuestion = questions.get(currentQuestionIndex);
        questionCounterLabel.setText("Question " + (currentQuestionIndex + 1) + " / " + questions.size());
        questionTextLabel.setText(currentQuestion.getQuestionText());

        optionsVBox.getChildren().clear();
        ToggleGroup toggleGroup = new ToggleGroup();
        
        List<Option> options = currentQuestion.getOptions();
        Collections.shuffle(options); // Shuffle options

        for (Option option : options) {
            RadioButton rb = new RadioButton(option.getOptionText());
            rb.setUserData(option);
            rb.setToggleGroup(toggleGroup);
            optionsVBox.getChildren().add(rb);
        }

        // Reset button states
        submitButton.setVisible(true);
        submitButton.setManaged(true);
        nextButton.setVisible(false);
        nextButton.setManaged(false);
        feedbackLabel.setVisible(false);
        feedbackLabel.setManaged(false);
    }

    @FXML
    private void handleSubmitAnswer() {
        ToggleGroup toggleGroup = ((RadioButton) optionsVBox.getChildren().get(0)).getToggleGroup();
        RadioButton selectedRadio = (RadioButton) toggleGroup.getSelectedToggle();

        if (selectedRadio == null) {
            feedbackLabel.setText("Please select an answer.");
            feedbackLabel.setTextFill(Color.RED);
            feedbackLabel.setVisible(true);
            feedbackLabel.setManaged(true);
            return;
        }

        Option selectedOption = (Option) selectedRadio.getUserData();
        boolean isCorrect = selectedOption.isCorrect();

        if (isCorrect) {
            score++;
            feedbackLabel.setText("Correct!");
            feedbackLabel.setTextFill(Color.GREEN);
        } else {
            feedbackLabel.setText("Incorrect. The correct answer was: " + questions.get(currentQuestionIndex).getCorrectOption().getOptionText());
            feedbackLabel.setTextFill(Color.RED);
        }

        feedbackLabel.setVisible(true);
        feedbackLabel.setManaged(true);
        submitButton.setVisible(false);
        submitButton.setManaged(false);
        nextButton.setVisible(true);
        nextButton.setManaged(true);
    }

    @FXML
    private void handleNextQuestion() {
        currentQuestionIndex++;
        if (currentQuestionIndex < questions.size()) {
            displayQuestion();
        } else {
            finishQuiz();
        }
    }

    private void finishQuiz() {
        // Save the attempt
        int userId = CurrentUserService.getInstance().getCurrentUser().getId();
        QuizAttempt attempt = new QuizAttempt(0, userId, quiz.getId(), score, questions.size(), null);
        quizAttemptDAO.saveAttempt(attempt);

        // Load results screen
        ResultsController controller = new ResultsController(score, questions.size());
        SceneManager.loadScene("ResultsView.fxml", controller);
    }
}
