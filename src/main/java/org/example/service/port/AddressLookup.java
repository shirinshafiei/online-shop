package org.example.service.port;

import org.example.model.Address;

/** Lets checkout read one address of the logged-in user. */
public interface AddressLookup {

    /** Throws NotFoundException when the address is not one of the current user's addresses. */
    Address findMyAddress(Long addressId);
}
