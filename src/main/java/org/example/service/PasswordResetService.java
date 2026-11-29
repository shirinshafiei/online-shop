package org.example.service;

import org.example.model.User;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;
import org.example.service.port.PasswordHasher;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

/** Use case: recover a forgotten password with a one-time code. */
public class PasswordResetService {

    private static final int RESET_CODE_BOUND = 1_000_000;

    private final UserService userService;
    private final PasswordHasher passwordHasher;
    private final Map<String, Long> resetCodes = new HashMap<>();
    private final SecureRandom random = new SecureRandom();

    public PasswordResetService(UserService userService, PasswordHasher passwordHasher) {
        this.userService = userService;
        this.passwordHasher = passwordHasher;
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
        Validator.requireValidPassword(newRawPassword);
        Long userId = resetCodes.get(code.trim());
        if (userId == null) {
            throw new ValidationException("The reset code is not valid.");
        }
        userService.updatePasswordHash(userId, passwordHasher.hash(newRawPassword));
        resetCodes.remove(code.trim());
    }
}
