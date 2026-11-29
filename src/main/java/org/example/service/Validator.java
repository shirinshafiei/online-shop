package org.example.service;

import java.math.BigDecimal;
import java.util.regex.Pattern;
import org.example.service.exception.ValidationException;

/** Central place for validating user input. Every method throws {@link ValidationException}. */
public final class Validator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");
    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^[0-9]{5,10}$");
    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;
    private static final int MIN_PASSWORD_LENGTH = 6;

    private Validator() {
    }

    public static void requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " must not be empty.");
        }
    }

    public static void requireValidEmail(String email) {
        requireNotBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Email format is not valid.");
        }
    }

    public static void requireValidPhone(String phone) {
        requireNotBlank(phone, "Phone number");
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new ValidationException("Phone number is not valid (10 to 15 digits, optional leading +).");
        }
    }

    public static void requireValidPostalCode(String postalCode) {
        requireNotBlank(postalCode, "Postal code");
        if (!POSTAL_CODE_PATTERN.matcher(postalCode).matches()) {
            throw new ValidationException("Postal code is not valid (5 to 10 digits).");
        }
    }

    public static void requireNonNegative(BigDecimal value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + " must not be empty.");
        }
        if (value.signum() < 0) {
            throw new ValidationException(fieldName + " must not be negative.");
        }
    }

    public static void requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new ValidationException(fieldName + " must not be negative.");
        }
    }

    public static void requirePositive(int value, String fieldName) {
        if (value < 1) {
            throw new ValidationException(fieldName + " must be at least 1.");
        }
    }

    public static void requireRatingInRange(int rating) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new ValidationException("Rating must be between 1 and 5.");
        }
    }

    public static void requireValidPassword(String rawPassword) {
        requireNotBlank(rawPassword, "Password");
        if (rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }

    public static void requireMaxLength(String value, int max, String fieldName) {
        if (value != null && value.length() > max) {
            throw new ValidationException(fieldName + " must not be longer than " + max + " characters.");
        }
    }
}
