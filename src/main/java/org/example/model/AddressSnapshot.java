package org.example.model;

import java.util.Objects;

/**
 * Immutable copy of an address taken when an order is placed.
 * Later edits or deletion of the user's address never change old orders.
 */
public final class AddressSnapshot {

    private final String recipientName;
    private final String phoneNumber;
    private final String country;
    private final String city;
    private final String addressLine;
    private final String postalCode;

    public AddressSnapshot(String recipientName, String phoneNumber, String country,
                           String city, String addressLine, String postalCode) {
        this.recipientName = recipientName;
        this.phoneNumber = phoneNumber;
        this.country = country;
        this.city = city;
        this.addressLine = addressLine;
        this.postalCode = postalCode;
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

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AddressSnapshot)) {
            return false;
        }
        AddressSnapshot that = (AddressSnapshot) other;
        return Objects.equals(recipientName, that.recipientName)
                && Objects.equals(phoneNumber, that.phoneNumber)
                && Objects.equals(country, that.country)
                && Objects.equals(city, that.city)
                && Objects.equals(addressLine, that.addressLine)
                && Objects.equals(postalCode, that.postalCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recipientName, phoneNumber, country, city, addressLine, postalCode);
    }

    @Override
    public String toString() {
        return recipientName + ", " + addressLine + ", " + city + ", " + country
                + " (" + postalCode + "), tel: " + phoneNumber;
    }
}
