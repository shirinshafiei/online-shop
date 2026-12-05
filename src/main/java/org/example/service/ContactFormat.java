package org.example.service;

/** Cleans up email addresses and phone numbers before they are validated or compared. */
final class ContactFormat {

    private ContactFormat() {
    }

    /** Trims and lower-cases the email; returns null for an empty value. */
    static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim().toLowerCase();
    }

    /** Removes spaces and dashes from the phone number; returns null for an empty value. */
    static String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        return phone.trim().replace(" ", "").replace("-", "");
    }
}
