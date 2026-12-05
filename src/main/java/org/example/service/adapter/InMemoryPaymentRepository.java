package org.example.service.adapter;

import org.example.model.Payment;
import org.example.service.port.PaymentRepository;

import java.util.List;
import java.util.stream.Collectors;

/** In-memory storage of Payment objects. */
public class InMemoryPaymentRepository extends InMemoryRepository<Payment> implements PaymentRepository {

    public InMemoryPaymentRepository() {
        super(Payment::getId);
    }

    @Override
    public List<Payment> findByOrderId(Long orderId) {
        return findAll().stream()
                .filter(payment -> payment.getOrder().getId().equals(orderId))
                .collect(Collectors.toList());
    }
}
