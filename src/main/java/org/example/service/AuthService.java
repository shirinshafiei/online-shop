package org.example.service;

import org.example.model.User;
import org.example.model.UserRole;
import org.example.service.exception.AuthenticationException;
import org.example.service.port.PasswordHasher;
import org.example.service.port.SessionManager;

/** Use cases: register, log in and log out. (Forgotten passwords: {@link PasswordResetService}.) */
public class AuthService {

    private static final String INVALID_LOGIN_MESSAGE = "Email/phone number or password is incorrect.";

    private final UserService userService;
    private final PasswordHasher passwordHasher;
    private final SessionManager session;

    public AuthService(UserService userService, PasswordHasher passwordHasher, SessionManager session) {
        this.userService = userService;
        this.passwordHasher = passwordHasher;
        this.session = session;
    }

    /** Creates a customer account. The password is stored only as a hash. */
    public User register(String name, String email, String phone, String rawPassword) {
        Validator.requireValidPassword(rawPassword);
        return userService.createUser(name, email, phone, passwordHasher.hash(rawPassword), UserRole.CUSTOMER);
    }

    public User login(String identifier, String rawPassword) {
        Validator.requireNotBlank(identifier, "Email or phone number");
        Validator.requireNotBlank(rawPassword, "Password");
        User user = userService.findByIdentifier(identifier)
                .orElseThrow(() -> new AuthenticationException(INVALID_LOGIN_MESSAGE));
        if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
            throw new AuthenticationException(INVALID_LOGIN_MESSAGE);
        }
        if (!user.isActive()) {
            throw new AuthenticationException("This account is disabled.");
        }
        session.login(user);
        return user;
    }

    public void logout() {
        session.logout();
    }
}
