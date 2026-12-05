package org.example.service;

import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.service.port.PaymentRepository;
import org.example.service.port.PaymentResult;

import java.util.Optional;

/** The rules that decide whether a payment result from the gateway may be accepted. */
public class PaymentVerifier {

    private final PaymentRepository payments;

    public PaymentVerifier(PaymentRepository payments) {
        this.payments = payments;
    }

    /** Returns the reason why the result must be rejected, or an empty Optional when it is acceptable. */
    public Optional<String> findProblem(Order order, PaymentResult result) {
        if (result.getTransactionId() == null || result.getTransactionId().isBlank()) {
            return Optional.of("The gateway did not return a transaction id.");
        }
        if (result.getPaidAmount() == null || result.getPaidAmount().compareTo(order.getTotalAmount()) != 0) {
            return Optional.of("The paid amount does not match the order amount.");
        }
        if (isTransactionRecorded(result.getTransactionId())) {
            return Optional.of("This transaction has already been recorded.");
        }
        if (!order.isPayable()) {
            return Optional.of("This order can no longer be paid.");
        }
        for (OrderItem item : order.getItems()) {
            if (!item.getProduct().isAvailable(item.getQuantity())) {
                return Optional.of("'" + item.getProduct().getName()
                        + "' is no longer available in the requested quantity.");
            }
        }
        return Optional.empty();
    }

    private boolean isTransactionRecorded(String transactionId) {
        return payments.findAll().stream()
                .anyMatch(payment -> payment.isSuccessful() && transactionId.equals(payment.getTransactionId()));
    }
}
