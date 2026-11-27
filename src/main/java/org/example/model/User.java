package org.example.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class User {

    private final Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String passwordHash;
    private final UserRole role;
    private boolean active;
    private final List<Address> addresses = new ArrayList<>();

    public User(Long id, String name, String email, String phoneNumber, String passwordHash, UserRole role) {
        this.id = Objects.requireNonNull(id, "id");
        Guard.requireText(name, "Name");
        Guard.requireText(passwordHash, "Password hash");
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.passwordHash = passwordHash;
        this.role = Objects.requireNonNull(role, "role");
        this.active = true;
    }

    public void changePassword(String newPasswordHash) {
        Guard.requireText(newPasswordHash, "Password hash");
        this.passwordHash = newPasswordHash;
    }

    public void updateName(String name) {
        Guard.requireText(name, "Name");
        this.name = name;
    }

    public void updateEmail(String email) {
        this.email = email;
    }

    public void updatePhoneNumber(String phone) {
        this.phoneNumber = phone;
    }

    public void addAddress(Address address) {
        Objects.requireNonNull(address, "address");
        if (address.getUser() != this) {
            throw new IllegalArgumentException("The address belongs to another user.");
        }
        addresses.add(address);
        if (addresses.size() == 1) {
            address.setAsDefault();
        } else if (address.isDefault()) {
            makeOnlyDefault(address);
        }
    }

    public void removeAddress(Long addressId) {
        Address address = findAddress(addressId);
        addresses.remove(address);
        if (address.isDefault() && !addresses.isEmpty()) {
            addresses.get(0).setAsDefault();
        }
    }

    public Address findAddress(Long addressId) {
        for (Address address : addresses) {
            if (address.getId().equals(addressId)) {
                return address;
            }
        }
        throw new IllegalArgumentException("Address not found.");
    }

    public void setDefaultAddress(Long addressId) {
        makeOnlyDefault(findAddress(addressId));
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private void makeOnlyDefault(Address chosen) {
        for (Address address : addresses) {
            if (address == chosen) {
                address.setAsDefault();
            } else {
                address.removeDefault();
            }
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public List<Address> getAddresses() {
        return Collections.unmodifiableList(addresses);
    }
}
