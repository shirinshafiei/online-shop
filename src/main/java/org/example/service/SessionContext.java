package org.example.service;

import org.example.model.User;
import org.example.service.exception.AccessDeniedException;
import org.example.service.exception.AuthenticationException;

public class SessionContext {

    private User currentUser;

    public void login(User user) {
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public User requireLogin() {
        if (currentUser == null) {
            throw new AuthenticationException("Please log in first.");
        }
        return currentUser;
    }

    public User requireAdmin() {
        User user = requireLogin();
        if (!user.isAdmin()) {
            throw new AccessDeniedException("Only an admin can do this.");
        }
        return user;
    }
}
