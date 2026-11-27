package org.example.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.example.model.Address;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.service.exception.DuplicateException;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;

public class UserService {

    private final Map<Long, User> users = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();
    private final AtomicLong addressIdSequence = new AtomicLong();
    private final SessionContext session;

    public UserService(SessionContext session) {
        this.session = session;
    }

    public User createUser(String name, String email, String phone, String passwordHash, UserRole role) {
        Validator.requireNotBlank(name, "Name");
        Validator.requireNotBlank(passwordHash, "Password");
        String normalizedEmail = normalizeEmail(email);
        String normalizedPhone = normalizePhone(phone);
        requireValidContact(normalizedEmail, normalizedPhone);
        requireUnique(normalizedEmail, normalizedPhone, null);
        User user = new User(idSequence.incrementAndGet(), name.trim(), normalizedEmail,
                normalizedPhone, passwordHash, role);
        users.put(user.getId(), user);
        return user;
    }

    public User findById(Long userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new NotFoundException("User not found.");
        }
        return user;
    }

    public Optional<User> findByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        String email = identifier.trim();
        String phone = normalizePhone(identifier);
        return users.values().stream()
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
        String normalizedEmail = normalizeEmail(email);
        String normalizedPhone = normalizePhone(phone);
        requireValidContact(normalizedEmail, normalizedPhone);
        requireUnique(normalizedEmail, normalizedPhone, user.getId());
        user.updateName(name.trim());
        user.updateEmail(normalizedEmail);
        user.updatePhoneNumber(normalizedPhone);
        return user;
    }

    public List<Address> listMyAddresses() {
        return session.requireLogin().getAddresses();
    }

    public Address addMyAddress(String title, String recipientName, String phone, String country,
                                String city, String addressLine, String postalCode, boolean makeDefault) {
        User user = session.requireLogin();
        validateAddressFields(title, recipientName, phone, country, city, addressLine, postalCode);
        Address address = new Address(addressIdSequence.incrementAndGet(), user, title.trim(),
                recipientName.trim(), normalizePhone(phone), country.trim(), city.trim(),
                addressLine.trim(), postalCode.trim());
        user.addAddress(address);
        if (makeDefault) {
            user.setDefaultAddress(address.getId());
        }
        return address;
    }

    public Address updateMyAddress(Long addressId, String title, String recipientName, String phone,
                                   String country, String city, String addressLine, String postalCode) {
        User user = session.requireLogin();
        Address address = requireAddress(user, addressId);
        validateAddressFields(title, recipientName, phone, country, city, addressLine, postalCode);
        address.updateAddress(title.trim(), recipientName.trim(), normalizePhone(phone), country.trim(),
                city.trim(), addressLine.trim(), postalCode.trim());
        return address;
    }

    public void removeMyAddress(Long addressId) {
        User user = session.requireLogin();
        requireAddress(user, addressId);
        user.removeAddress(addressId);
    }

    public void setMyDefaultAddress(Long addressId) {
        User user = session.requireLogin();
        requireAddress(user, addressId);
        user.setDefaultAddress(addressId);
    }

    private Address requireAddress(User user, Long addressId) {
        try {
            return user.findAddress(addressId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("Address not found.");
        }
    }

    private void validateAddressFields(String title, String recipientName, String phone, String country,
                                       String city, String addressLine, String postalCode) {
        Validator.requireNotBlank(title, "Address title");
        Validator.requireNotBlank(recipientName, "Recipient name");
        Validator.requireValidPhone(normalizePhone(phone));
        Validator.requireNotBlank(country, "Country");
        Validator.requireNotBlank(city, "City");
        Validator.requireNotBlank(addressLine, "Address");
        Validator.requireValidPostalCode(postalCode == null ? null : postalCode.trim());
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
        for (User other : users.values()) {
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

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim().toLowerCase();
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        return phone.trim().replace(" ", "").replace("-", "");
    }
}
