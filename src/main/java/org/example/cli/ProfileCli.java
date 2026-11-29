package org.example.cli;

import java.util.List;
import org.example.model.Address;
import org.example.model.User;
import org.example.service.AddressService;
import org.example.service.UserService;

/** Console screens for the profile and the address book of the logged-in user. */
public class ProfileCli {

    private final UserService userService;
    private final AddressService addressService;
    private final ConsoleIO io;
    private final ConsoleFormatter formatter;

    public ProfileCli(UserService userService, AddressService addressService, ConsoleIO io, ConsoleFormatter formatter) {
        this.userService = userService;
        this.addressService = addressService;
        this.io = io;
        this.formatter = formatter;
    }

    public void showProfile() {
        io.println(formatter.formatProfile(userService.getMyProfile()));
    }

    public void editProfile() {
        User user = userService.getMyProfile();
        io.println("Press Enter to keep the current value.");
        String name = io.readLineOrKeep("Name", user.getName());
        String email = io.readLineOrKeep("Email", user.getEmail());
        String phone = io.readLineOrKeep("Phone number", user.getPhoneNumber());
        userService.updateMyProfile(name, email, phone);
        io.println("Your profile was updated.");
    }

    public void showAddresses() {
        List<Address> addresses = addressService.listMyAddresses();
        if (addresses.isEmpty()) {
            io.println("You have no saved addresses.");
            return;
        }
        for (Address address : addresses) {
            io.println(formatter.formatAddress(address));
        }
    }

    public void addAddress() {
        String title = io.readLine("Address title (e.g. Home): ");
        String recipient = io.readLine("Recipient name: ");
        String phone = io.readLine("Recipient phone: ");
        String country = io.readLine("Country: ");
        String city = io.readLine("City: ");
        String addressLine = io.readLine("Address: ");
        String postalCode = io.readLine("Postal code: ");
        boolean makeDefault = io.readYesNo("Use as default address?");
        addressService.addMyAddress(title, recipient, phone, country, city, addressLine, postalCode, makeDefault);
        io.println("The address was added.");
    }

    public void editAddress() {
        showAddresses();
        long addressId = io.readLong("Address id to edit: ");
        Address current = addressService.listMyAddresses().stream()
                .filter(address -> address.getId().equals(addressId))
                .findFirst()
                .orElse(null);
        if (current == null) {
            io.printError("Address not found.");
            return;
        }
        io.println("Press Enter to keep the current value.");
        String title = io.readLineOrKeep("Title", current.getTitle());
        String recipient = io.readLineOrKeep("Recipient name", current.getRecipientName());
        String phone = io.readLineOrKeep("Recipient phone", current.getPhoneNumber());
        String country = io.readLineOrKeep("Country", current.getCountry());
        String city = io.readLineOrKeep("City", current.getCity());
        String addressLine = io.readLineOrKeep("Address", current.getAddressLine());
        String postalCode = io.readLineOrKeep("Postal code", current.getPostalCode());
        addressService.updateMyAddress(addressId, title, recipient, phone, country, city, addressLine, postalCode);
        io.println("The address was updated.");
    }

    public void deleteAddress() {
        showAddresses();
        long addressId = io.readLong("Address id to delete: ");
        addressService.removeMyAddress(addressId);
        io.println("The address was deleted.");
    }

    public void chooseDefaultAddress() {
        showAddresses();
        long addressId = io.readLong("Address id to use as default: ");
        addressService.setMyDefaultAddress(addressId);
        io.println("The default address was changed.");
    }
}
