
package com.example.onlinequizapp.controller;

import com.example.onlinequizapp.dao.QuestionDAO;
import com.example.onlinequizapp.dao.QuizDAO;
import com.example.onlinequizapp.model.Option;
import com.example.onlinequizapp.model.Question;
import com.example.onlinequizapp.model.Quiz;
import com.example.onlinequizapp.service.CurrentUserService;
import com.example.onlinequizapp.service.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuizManagementController {

    @FXML private Label viewTitle;
    @FXML private TextField quizTitleField;
    @FXML private TextArea quizDescriptionArea;
    @FXML private ListView<Question> questionsListView;
    @FXML private TextArea questionTextArea;
    @FXML private TextField option1Field, option2Field, option3Field, option4Field;
    @FXML private RadioButton option1Radio, option2Radio, option3Radio, option4Radio;
    @FXML private ToggleGroup correctOptionToggleGroup;

    private final QuizDAO quizDAO = new QuizDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private Quiz existingQuiz; // Null if creating a new quiz
    private final ObservableList<Question> questions = FXCollections.observableArrayList();

    public QuizManagementController(Quiz existingQuiz) {
        this.existingQuiz = existingQuiz;
    }

    @FXML
    public void initialize() {
        questionsListView.setItems(questions);

        if (existingQuiz != null) {
            viewTitle.setText("Edit Quiz");
            quizTitleField.setText(existingQuiz.getTitle());
            quizDescriptionArea.setText(existingQuiz.getDescription());
            // Load existing questions
            List<Question> existingQuestions = questionDAO.getQuestionsForQuiz(existingQuiz.getId());
            questions.setAll(existingQuestions);
        } else {
            viewTitle.setText("Create New Quiz");
        }
    }

    @FXML
    private void handleAddQuestion() {
        String questionText = questionTextArea.getText().trim();
        if (questionText.isEmpty()) {
            showAlert("Question text cannot be empty.");
            return;
        }

        List<TextField> optionFields = Arrays.asList(option1Field, option2Field, option3Field, option4Field);
        List<RadioButton> radioButtons = Arrays.asList(option1Radio, option2Radio, option3Radio, option4Radio);
        List<Option> options = new ArrayList<>();
        
        RadioButton selectedRadio = (RadioButton) correctOptionToggleGroup.getSelectedToggle();
        if (selectedRadio == null) {
            showAlert("You must select a correct answer.");
            return;
        }

        int correctIndex = radioButtons.indexOf(selectedRadio);

        for (int i = 0; i < optionFields.size(); i++) {
            String optionText = optionFields.get(i).getText().trim();
            if (!optionText.isEmpty()) {
                options.add(new Option(0, optionText, i == correctIndex));
            }
        }

        if (options.size() < 2) {
            showAlert("A question must have at least two options.");
            return;
        }

        Question newQuestion = new Question(0, questionText);
        newQuestion.setOptions(options);
        questions.add(newQuestion);
        handleClearFields();
    }

    @FXML
    private void handleSaveQuiz() {
        String title = quizTitleField.getText().trim();
        String description = quizDescriptionArea.getText().trim();
        if (title.isEmpty() || questions.isEmpty()) {
            showAlert("Quiz title and at least one question are required.");
            return;
        }

        if (existingQuiz == null) {
            // Create new quiz
            int creatorId = CurrentUserService.getInstance().getCurrentUser().getId();
            Quiz newQuiz = new Quiz(title, description, creatorId);
            int quizId = quizDAO.createQuiz(newQuiz);
            if (quizId != -1) {
                saveQuestions(quizId);
            }
        } else {
            // Update existing quiz
            existingQuiz.setTitle(title);
            existingQuiz.setDescription(description);
            quizDAO.updateQuiz(existingQuiz);
            // For simplicity, we delete all old questions and add the new list
            questionDAO.deleteQuestionsByQuizId(existingQuiz.getId());
            saveQuestions(existingQuiz.getId());
        }
        
        SceneManager.loadScene("DashboardView.fxml");
    }

    private void saveQuestions(int quizId) {
        for (Question q : questions) {
            q.setQuizId(quizId);
            questionDAO.addQuestion(q);
        }
    }

    @FXML
    private void handleCancel() {
        SceneManager.loadScene("DashboardView.fxml");
    }
    
    @FXML
    private void handleClearFields() {
        questionTextArea.clear();
        option1Field.clear();
        option2Field.clear();
        option3Field.clear();
        option4Field.clear();
        if (correctOptionToggleGroup.getSelectedToggle() != null) {
            correctOptionToggleGroup.getSelectedToggle().setSelected(false);
        }
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validation Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
