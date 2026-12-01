package org.example.service;

import java.util.Optional;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.service.exception.DuplicateException;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.UserRepository;

/** Use cases about user accounts and the profile of the logged-in user. (Addresses: {@link AddressService}.) */
public class UserService {

    private final UserRepository users;
    private final CurrentUserProvider session;

    public UserService(UserRepository users, CurrentUserProvider session) {
        this.users = users;
        this.session = session;
    }

    /** Creates an account. Email or phone is required, both must be valid and not used before. */
    public User createUser(String name, String email, String phone, String passwordHash, UserRole role) {
        Validator.requireNotBlank(name, "Name");
        Validator.requireNotBlank(passwordHash, "Password");
        String normalizedEmail = ContactFormat.normalizeEmail(email);
        String normalizedPhone = ContactFormat.normalizePhone(phone);
        requireValidContact(normalizedEmail, normalizedPhone);
        requireUnique(normalizedEmail, normalizedPhone, null);
        User user = new User(users.nextId(), name.trim(), normalizedEmail, normalizedPhone, passwordHash, role);
        users.save(user);
        return user;
    }

    public User findById(Long userId) {
        return users.findById(userId).orElseThrow(() -> new NotFoundException("User not found."));
    }

    /** Finds a user by email or phone number. */
    public Optional<User> findByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        String email = identifier.trim();
        String phone = ContactFormat.normalizePhone(identifier);
        return users.findAll().stream()
                .filter(user -> email.equalsIgnoreCase(user.getEmail())
                        || (phone != null && phone.equals(user.getPhoneNumber())))
                .findFirst();
    }

    public User getMyProfile() {
        return session.requireLogin();
    }

    public User updateMyProfile(String name, String email, String phone) {
        User user = session.requireLogin();
        Validator.requireNotBlank(name, "Name");
        String normalizedEmail = ContactFormat.normalizeEmail(email);
        String normalizedPhone = ContactFormat.normalizePhone(phone);
        requireValidContact(normalizedEmail, normalizedPhone);
        requireUnique(normalizedEmail, normalizedPhone, user.getId());
        user.updateName(name.trim());
        user.updateEmail(normalizedEmail);
        user.updatePhoneNumber(normalizedPhone);
        users.save(user);
        return user;
    }

    /** Stores a new password hash (used by the password-reset use case). */
    public void updatePasswordHash(Long userId, String passwordHash) {
        User user = findById(userId);
        user.changePassword(passwordHash);
        users.save(user);
    }

    private void requireValidContact(String email, String phone) {
        if (email == null && phone == null) {
            throw new ValidationException("Email or phone number is required.");
        }
        if (email != null) {
            Validator.requireValidEmail(email);
        }
        if (phone != null) {
            Validator.requireValidPhone(phone);
        }
    }

    private void requireUnique(String email, String phone, Long excludedUserId) {
        for (User other : users.findAll()) {
            if (other.getId().equals(excludedUserId)) {
                continue;
            }
            if (email != null && email.equalsIgnoreCase(other.getEmail())) {
                throw new DuplicateException("This email is already registered.");
            }
            if (phone != null && phone.equals(other.getPhoneNumber())) {
                throw new DuplicateException("This phone number is already registered.");
            }
        }
    }
}
