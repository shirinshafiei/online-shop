package org.example.service.adapter;

import org.example.service.port.PaymentGateway;
import org.example.service.port.PaymentResult;

import java.math.BigDecimal;
import java.util.Random;
import java.util.UUID;

/** A fake gateway for the console app: most payments succeed, some fail so retrying can be tried. */
public class SimulatedPaymentGateway implements PaymentGateway {

    private static final double SUCCESS_PROBABILITY = 0.75;

    private final Random random = new Random();

    @Override
    public PaymentResult charge(Long orderId, BigDecimal amount) {
        if (random.nextDouble() < SUCCESS_PROBABILITY) {
            return new PaymentResult("TX-" + UUID.randomUUID(), true, amount);
        }
        return new PaymentResult(null, false, BigDecimal.ZERO);
    }
}
