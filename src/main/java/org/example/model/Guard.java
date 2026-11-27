package org.example.model;

import java.math.BigDecimal;

/**
 * Package-private helper that protects the invariants of model classes.
 * Format validation of user input is NOT done here; it belongs to the service layer.
 */
final class Guard {

    private Guard() {
    }

    static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
    }

    static void requirePositive(int value, String fieldName) {
        if (value < 1) {
            throw new IllegalArgumentException(fieldName + " must be at least 1.");
        }
    }

    static void requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative.");
        }
    }

    static void requireNonNegative(BigDecimal value, String fieldName) {
        if (value == null || value.signum() < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative.");
        }
    }
}
