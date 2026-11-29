package org.example.service;

import org.example.model.User;
import org.example.service.exception.AccessDeniedException;
import org.example.service.exception.AuthenticationException;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.SessionManager;

/** Holds the user who is currently logged in (one session per running program). */
public class SessionContext implements CurrentUserProvider, SessionManager {

    private User currentUser;

    @Override
    public void login(User user) {
        this.currentUser = user;
    }

    @Override
    public void logout() {
        this.currentUser = null;
    }

    @Override
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    @Override
    public User getCurrentUser() {
        return currentUser;
    }

    @Override
    public User requireLogin() {
        if (currentUser == null) {
            throw new AuthenticationException("Please log in first.");
        }
        return currentUser;
    }

    @Override
    public User requireAdmin() {
        User user = requireLogin();
        if (!user.isAdmin()) {
            throw new AccessDeniedException("Only an admin can do this.");
        }
        return user;
    }
}
