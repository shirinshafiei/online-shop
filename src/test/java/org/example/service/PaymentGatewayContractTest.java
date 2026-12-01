package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.example.service.port.PaymentGateway;
import org.example.service.port.PaymentResult;
import org.junit.jupiter.api.Test;

/**
 * The contract of {@link PaymentGateway} written as a test (Liskov Substitution Principle):
 * every implementation must pass these tests, so it can replace any other implementation.
 */
abstract class PaymentGatewayContractTest {

    protected abstract PaymentGateway createGateway();

    @Test
    void chargeNeverReturnsNull() {
        assertTrue(createGateway().charge(1L, new BigDecimal("10.00")) != null);
    }

    @Test
    void aSuccessfulChargeHasATransactionIdAndThePaidAmountEqualsTheRequestedAmount() {
        PaymentGateway gateway = createGateway();
        BigDecimal amount = new BigDecimal("125.50");
        boolean sawSuccess = false;
        for (int i = 0; i < 200; i++) {
            PaymentResult result = gateway.charge((long) i, amount);
            if (result.isSuccess()) {
                sawSuccess = true;
                assertFalse(result.getTransactionId() == null || result.getTransactionId().isBlank());
                assertEquals(0, amount.compareTo(result.getPaidAmount()));
            }
        }
        assertTrue(sawSuccess);
    }
}
