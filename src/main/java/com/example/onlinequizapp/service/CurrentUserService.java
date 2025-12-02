
package com.example.onlinequizapp.service;

import com.example.onlinequizapp.model.User;

/**
 * A service to manage the currently logged-in user's state.
 */
public class CurrentUserService {
    private static CurrentUserService instance;
    private User currentUser;

    private CurrentUserService() {}

    public static synchronized CurrentUserService getInstance() {
        if (instance == null) {
            instance = new CurrentUserService();
        }
        return instance;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void clearCurrentUser() {
        this.currentUser = null;
    }
}
