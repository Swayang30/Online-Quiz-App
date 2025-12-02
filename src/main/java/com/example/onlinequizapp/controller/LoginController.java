
package com.example.onlinequizapp.controller;

import com.example.onlinequizapp.dao.UserDAO;
import com.example.onlinequizapp.model.User;
import com.example.onlinequizapp.service.CurrentUserService;
import com.example.onlinequizapp.service.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.Optional;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button loginButton;
    @FXML
    private Button signUpButton;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username and password cannot be empty.");
            return;
        }

        Optional<User> userOptional = userDAO.findByUsername(username);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (userDAO.checkPassword(password, user.getPasswordHash())) {
                // Password is correct
                CurrentUserService.getInstance().setCurrentUser(user);
                SceneManager.loadScene("DashboardView.fxml");
            } else {
                showError("Invalid username or password.");
            }
        } else {
            showError("Invalid username or password.");
        }
    }

    @FXML
    private void handleShowSignUp() {
        SceneManager.loadScene("SignUpView.fxml");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
