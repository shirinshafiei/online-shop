package org.example.service.port;

import org.example.model.Cart;

import java.util.Optional;

/** Storage of carts; every user has at most one cart. */
public interface CartRepository extends Repository<Cart> {

    Optional<Cart> findByUserId(Long userId);
}
