
package com.example.onlinequizapp.model;

import java.util.ArrayList;
import java.util.List;

public class Question {
    private int id;
    private int quizId;
    private String questionText;
    private List<Option> options;

    public Question(int id, int quizId, String questionText) {
        this.id = id;
        this.quizId = quizId;
        this.questionText = questionText;
        this.options = new ArrayList<>();
    }

    public Question(int quizId, String questionText) {
        this.quizId = quizId;
        this.questionText = questionText;
        this.options = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getQuizId() {
        return quizId;
    }

    public void setQuizId(int quizId) {
        this.quizId = quizId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public List<Option> getOptions() {
        return options;
    }

    public void setOptions(List<Option> options) {
        this.options = options;
    }

    public void addOption(Option option) {
        this.options.add(option);
    }

    public Option getCorrectOption() {
        for (Option option : options) {
            if (option.isCorrect()) {
                return option;
            }
        }
        return null; // Should not happen in a valid question
    }

    @Override
    public String toString() {
        return getQuestionText();
    }
}
