
package com.example.onlinequizapp.dao;

import com.example.onlinequizapp.model.QuizAttempt;
import com.example.onlinequizapp.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuizAttemptDAO {

    public void saveAttempt(QuizAttempt attempt) {
        String sql = "INSERT INTO quiz_attempts (user_id, quiz_id, score, total_questions) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, attempt.getUserId());
            pstmt.setInt(2, attempt.getQuizId());
            pstmt.setInt(3, attempt.getScore());
            pstmt.setInt(4, attempt.getTotalQuestions());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<QuizAttempt> getAttemptsForUser(int userId) {
        List<QuizAttempt> attempts = new ArrayList<>();
        // Join with quizzes table to get the quiz title
        String sql = "SELECT qa.*, q.title FROM quiz_attempts qa JOIN quizzes q ON qa.quiz_id = q.id WHERE qa.user_id = ? ORDER BY qa.attempted_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                QuizAttempt attempt = new QuizAttempt(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("quiz_id"),
                        rs.getInt("score"),
                        rs.getInt("total_questions"),
                        rs.getTimestamp("attempted_at")
                );
                attempt.setQuizTitle(rs.getString("title"));
                attempts.add(attempt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attempts;
    }

    public List<QuizAttempt> getLeaderboard() {
        List<QuizAttempt> leaderboard = new ArrayList<>();
        // This query calculates the average score per user and orders by it.
        // It's a simple leaderboard logic; can be made more complex (e.g., top score per quiz).
        String sql = "SELECT u.username, AVG(qa.score * 100.0 / qa.total_questions) as avg_score " +
                     "FROM quiz_attempts qa " +
                     "JOIN users u ON qa.user_id = u.id " +
                     "GROUP BY u.username " +
                     "ORDER BY avg_score DESC " +
                     "LIMIT 20"; // Limit to top 20 for performance

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                // We reuse QuizAttempt to hold leaderboard data, which is a common practice
                // Here, score holds the average score and total_questions can be 0 or 1
                QuizAttempt entry = new QuizAttempt(0, 0, 0, (int) Math.round(rs.getDouble("avg_score")), 100, null);
                entry.setUsername(rs.getString("username"));
                leaderboard.add(entry);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return leaderboard;
    }
}
