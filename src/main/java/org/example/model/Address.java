package org.example.model;

import java.util.Objects;

public class Address {

    private final Long id;
    private final User user;
    private String title;
    private String recipientName;
    private String phoneNumber;
    private String country;
    private String city;
    private String addressLine;
    private String postalCode;
    private boolean isDefault;

    public Address(Long id, User user, String title, String recipientName, String phoneNumber,
                   String country, String city, String addressLine, String postalCode) {
        this.id = Objects.requireNonNull(id, "id");
        this.user = Objects.requireNonNull(user, "user");
        updateAddress(title, recipientName, phoneNumber, country, city, addressLine, postalCode);
        this.isDefault = false;
    }

    public void updateAddress(String title, String recipientName, String phoneNumber, String country,
                              String city, String addressLine, String postalCode) {
        Guard.requireText(title, "Title");
        Guard.requireText(recipientName, "Recipient name");
        Guard.requireText(phoneNumber, "Phone number");
        Guard.requireText(country, "Country");
        Guard.requireText(city, "City");
        Guard.requireText(addressLine, "Address");
        Guard.requireText(postalCode, "Postal code");
        this.title = title;
        this.recipientName = recipientName;
        this.phoneNumber = phoneNumber;
        this.country = country;
        this.city = city;
        this.addressLine = addressLine;
        this.postalCode = postalCode;
    }

    public void setAsDefault() {
        this.isDefault = true;
    }

    public void removeDefault() {
        this.isDefault = false;
    }

    public AddressSnapshot toSnapshot() {
        return new AddressSnapshot(recipientName, phoneNumber, country, city, addressLine, postalCode);
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getTitle() {
        return title;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public boolean isDefault() {
        return isDefault;
    }
}
