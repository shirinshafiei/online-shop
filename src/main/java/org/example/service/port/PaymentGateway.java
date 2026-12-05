package org.example.service.port;

import java.math.BigDecimal;

/**
 * The outside payment provider. The shop only talks to it through this interface.
 *
 * <p>Contract for every implementation (Liskov Substitution Principle): {@code charge} never returns null;
 * a successful result has a non-blank transaction id and a paid amount equal to the requested amount;
 * a failed result has {@code isSuccess() == false}.
 */
public interface PaymentGateway {

    PaymentResult charge(Long orderId, BigDecimal amount);
}
