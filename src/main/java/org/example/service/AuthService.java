package org.example.service;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.service.exception.AuthenticationException;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;

public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int RESET_CODE_BOUND = 1_000_000;
    private static final String INVALID_LOGIN_MESSAGE = "Email/phone number or password is incorrect.";

    private final UserService userService;
    private final PasswordHasher passwordHasher;
    private final SessionContext session;
    private final Map<String, Long> resetCodes = new HashMap<>();
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserService userService, PasswordHasher passwordHasher, SessionContext session) {
        this.userService = userService;
        this.passwordHasher = passwordHasher;
        this.session = session;
    }

    public User register(String name, String email, String phone, String rawPassword) {
        requireValidPassword(rawPassword);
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

    /** Returns a one-time code. A real shop would send it by email or SMS; the CLI prints it instead. */
    public String requestPasswordReset(String identifier) {
        Validator.requireNotBlank(identifier, "Email or phone number");
        User user = userService.findByIdentifier(identifier)
                .orElseThrow(() -> new NotFoundException("No account is registered with this email or phone number."));
        String code = String.format("%06d", random.nextInt(RESET_CODE_BOUND));
        resetCodes.put(code, user.getId());
        return code;
    }

    public void resetPassword(String code, String newRawPassword) {
        Validator.requireNotBlank(code, "Reset code");
        requireValidPassword(newRawPassword);
        Long userId = resetCodes.get(code.trim());
        if (userId == null) {
            throw new ValidationException("The reset code is not valid.");
        }
        userService.findById(userId).changePassword(passwordHasher.hash(newRawPassword));
        resetCodes.remove(code.trim());
    }

    private void requireValidPassword(String rawPassword) {
        Validator.requireNotBlank(rawPassword, "Password");
        if (rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }
}
