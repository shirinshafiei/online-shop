package org.example.service.port;

import org.example.model.Payment;

import java.util.List;

/** Storage of payment attempts. */
public interface PaymentRepository extends Repository<Payment> {

    List<Payment> findByOrderId(Long orderId);
}
