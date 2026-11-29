package org.example.service.port;

import org.example.model.Cart;

/** Lets checkout read the cart of the logged-in user. */
public interface CartProvider {

    Cart getMyCart();
}
