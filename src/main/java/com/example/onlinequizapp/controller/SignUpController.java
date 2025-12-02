
package com.example.onlinequizapp.controller;

import com.example.onlinequizapp.dao.UserDAO;
import com.example.onlinequizapp.model.User;
import com.example.onlinequizapp.service.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class SignUpController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private CheckBox adminCheckBox;
    @FXML
    private Label errorLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleSignUp() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        User.Role role = adminCheckBox.isSelected() ? User.Role.ADMIN : User.Role.USER;

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("All fields must be filled.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match.");
            return;
        }

        if (userDAO.findByUsername(username).isPresent()) {
            showError("Username is already taken.");
            return;
        }
        
        int userId = userDAO.createUser(username, password, role);

        if (userId != -1) {
            // Success
            SceneManager.loadScene("LoginView.fxml");
        } else {
            // Fail
            showError("Failed to create account. Please try again.");
        }
    }

    @FXML
    private void handleBackToLogin() {
        SceneManager.loadScene("LoginView.fxml");
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
