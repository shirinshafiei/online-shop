package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Payment {

    private final Long id;
    private final Order order;
    private final BigDecimal amount;
    private PaymentStatus status;
    private String transactionId;
    private final LocalDateTime createdAt;
    private LocalDateTime paidAt;

    public Payment(Long id, Order order, BigDecimal amount) {
        this.id = Objects.requireNonNull(id, "id");
        this.order = Objects.requireNonNull(order, "order");
        Guard.requireNonNegative(amount, "Amount");
        this.amount = amount;
        this.status = PaymentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void markAsSuccessful(String transactionId) {
        Guard.requireText(transactionId, "Transaction id");
        requirePending();
        this.status = PaymentStatus.SUCCESSFUL;
        this.transactionId = transactionId;
        this.paidAt = LocalDateTime.now();
    }

    public void markAsFailed() {
        requirePending();
        this.status = PaymentStatus.FAILED;
    }

    public boolean isSuccessful() {
        return status == PaymentStatus.SUCCESSFUL;
    }

    private void requirePending() {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException("The payment has already been processed.");
        }
    }

    public Long getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
