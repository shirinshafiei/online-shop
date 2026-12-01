package org.example.service;

import org.example.model.Address;
import org.example.model.User;
import org.example.service.exception.NotFoundException;
import org.example.service.port.AddressLookup;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.UserRepository;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/** Use cases about the address book of the logged-in user. */
public class AddressService implements AddressLookup {

    private final UserRepository users;
    private final CurrentUserProvider session;
    private final AtomicLong addressIdSequence = new AtomicLong();

    public AddressService(UserRepository users, CurrentUserProvider session) {
        this.users = users;
        this.session = session;
    }

    public List<Address> listMyAddresses() {
        return session.requireLogin().getAddresses();
    }

    @Override
    public Address findMyAddress(Long addressId) {
        return requireAddress(session.requireLogin(), addressId);
    }

    public Address addMyAddress(String title, String recipientName, String phone, String country,
                                String city, String addressLine, String postalCode, boolean makeDefault) {
        User user = session.requireLogin();
        validateAddressFields(title, recipientName, phone, country, city, addressLine, postalCode);
        Address address = new Address(addressIdSequence.incrementAndGet(), user, title.trim(),
                recipientName.trim(), ContactFormat.normalizePhone(phone), country.trim(), city.trim(),
                addressLine.trim(), postalCode.trim());
        user.addAddress(address);
        if (makeDefault) {
            user.setDefaultAddress(address.getId());
        }
        users.save(user);
        return address;
    }

    public Address updateMyAddress(Long addressId, String title, String recipientName, String phone,
                                   String country, String city, String addressLine, String postalCode) {
        User user = session.requireLogin();
        Address address = requireAddress(user, addressId);
        validateAddressFields(title, recipientName, phone, country, city, addressLine, postalCode);
        address.updateAddress(title.trim(), recipientName.trim(), ContactFormat.normalizePhone(phone),
                country.trim(), city.trim(), addressLine.trim(), postalCode.trim());
        users.save(user);
        return address;
    }

    public void removeMyAddress(Long addressId) {
        User user = session.requireLogin();
        requireAddress(user, addressId);
        user.removeAddress(addressId);
        users.save(user);
    }

    public void setMyDefaultAddress(Long addressId) {
        User user = session.requireLogin();
        requireAddress(user, addressId);
        user.setDefaultAddress(addressId);
        users.save(user);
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
        Validator.requireValidPhone(ContactFormat.normalizePhone(phone));
        Validator.requireNotBlank(country, "Country");
        Validator.requireNotBlank(city, "City");
        Validator.requireNotBlank(addressLine, "Address");
        Validator.requireValidPostalCode(postalCode == null ? null : postalCode.trim());
    }
}
