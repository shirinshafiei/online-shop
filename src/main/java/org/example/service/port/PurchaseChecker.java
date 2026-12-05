package org.example.service.port;

/** Lets reviews ask whether a customer bought a product. */
public interface PurchaseChecker {

    boolean hasUserPurchased(Long userId, Long productId);
}
