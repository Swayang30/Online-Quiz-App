
package com.example.onlinequizapp.dao;

import com.example.onlinequizapp.model.Option;
import com.example.onlinequizapp.model.Question;
import com.example.onlinequizapp.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {

    /**
     * Adds a new question and its options to the database in a transaction.
     *
     * @param question The question object to add.
     */
    public void addQuestion(Question question) {
        String questionSql = "INSERT INTO questions (quiz_id, question_text) VALUES (?, ?)";
        String optionSql = "INSERT INTO options (question_id, option_text, is_correct) VALUES (?, ?, ?)";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // Insert the question
            try (PreparedStatement questionPstmt = conn.prepareStatement(questionSql, Statement.RETURN_GENERATED_KEYS)) {
                questionPstmt.setInt(1, question.getQuizId());
                questionPstmt.setString(2, question.getQuestionText());
                questionPstmt.executeUpdate();

                // Get the generated question ID
                try (ResultSet generatedKeys = questionPstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int questionId = generatedKeys.getInt(1);
                        question.setId(questionId);

                        // Insert the options
                        try (PreparedStatement optionPstmt = conn.prepareStatement(optionSql)) {
                            for (Option option : question.getOptions()) {
                                optionPstmt.setInt(1, questionId);
                                optionPstmt.setString(2, option.getOptionText());
                                optionPstmt.setBoolean(3, option.isCorrect());
                                optionPstmt.addBatch();
                            }
                            optionPstmt.executeBatch();
                        }
                    } else {
                        throw new SQLException("Creating question failed, no ID obtained.");
                    }
                }
            }
            
            conn.commit(); // Commit transaction
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Retrieves all questions and their options for a given quiz.
     *
     * @param quizId The ID of the quiz.
     * @return A list of questions, fully populated with their options.
     */
    public List<Question> getQuestionsForQuiz(int quizId) {
        List<Question> questions = new ArrayList<>();
        String questionSql = "SELECT * FROM questions WHERE quiz_id = ?";
        String optionSql = "SELECT * FROM options WHERE question_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement questionPstmt = conn.prepareStatement(questionSql)) {
            
            questionPstmt.setInt(1, quizId);
            ResultSet questionRs = questionPstmt.executeQuery();

            while (questionRs.next()) {
                int questionId = questionRs.getInt("id");
                Question question = new Question(
                        questionId,
                        quizId,
                        questionRs.getString("question_text")
                );

                // Fetch options for this question
                try (PreparedStatement optionPstmt = conn.prepareStatement(optionSql)) {
                    optionPstmt.setInt(1, questionId);
                    ResultSet optionRs = optionPstmt.executeQuery();
                    List<Option> options = new ArrayList<>();
                    while (optionRs.next()) {
                        options.add(new Option(
                                optionRs.getInt("id"),
                                questionId,
                                optionRs.getString("option_text"),
                                optionRs.getBoolean("is_correct")
                        ));
                    }
                    question.setOptions(options);
                }
                questions.add(question);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return questions;
    }
     public void deleteQuestionsByQuizId(int quizId) {
        String sql = "DELETE FROM questions WHERE quiz_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, quizId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
