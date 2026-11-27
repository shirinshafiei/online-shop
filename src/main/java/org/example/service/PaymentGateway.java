package org.example.service;

import java.math.BigDecimal;

public interface PaymentGateway {

    PaymentResult charge(Long orderId, BigDecimal amount);
}
