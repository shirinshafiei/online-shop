package org.example.service.port;

/** Lets the payment flow empty the cart of the customer who just paid. */
public interface CartCleaner {

    void clearCartOfUser(Long userId);
}
