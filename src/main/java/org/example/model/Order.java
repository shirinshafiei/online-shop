package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Order {

    private final Long id;
    private final User user;
    private final List<OrderItem> items = new ArrayList<>();
    private AddressSnapshot shippingAddress;
    private OrderStatus status;
    private final LocalDateTime createdAt;
    private BigDecimal totalAmount;

    public Order(Long id, User user) {
        this.id = Objects.requireNonNull(id, "id");
        this.user = Objects.requireNonNull(user, "user");
        this.status = OrderStatus.PENDING_PAYMENT;
        this.createdAt = LocalDateTime.now();
        this.totalAmount = BigDecimal.ZERO;
    }

    public BigDecimal calculateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            total = total.add(item.calculateSubtotal());
        }
        return total;
    }

    public void addItem(OrderItem item) {
        Objects.requireNonNull(item, "item");
        requireStatus(OrderStatus.PENDING_PAYMENT, "Items can only be added before payment.");
        items.add(item);
        this.totalAmount = calculateTotal();
    }

    public void setShippingAddress(AddressSnapshot address) {
        Objects.requireNonNull(address, "address");
        requireStatus(OrderStatus.PENDING_PAYMENT, "The address can only be chosen before payment.");
        this.shippingAddress = address;
    }

    public void markAsPaid() {
        requireStatus(OrderStatus.PENDING_PAYMENT, "Only an order waiting for payment can be paid.");
        this.status = OrderStatus.PAID;
    }

    public void startProcessing() {
        requireStatus(OrderStatus.PAID, "Only a paid order can be processed.");
        this.status = OrderStatus.PROCESSING;
    }

    public void cancel() {
        requireStatus(OrderStatus.PENDING_PAYMENT, "Only an unpaid order can be cancelled.");
        this.status = OrderStatus.CANCELLED;
    }

    public boolean isPayable() {
        return status == OrderStatus.PENDING_PAYMENT && shippingAddress != null && !items.isEmpty();
    }

    private void requireStatus(OrderStatus expected, String message) {
        if (status != expected) {
            throw new IllegalStateException(message);
        }
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public AddressSnapshot getShippingAddress() {
        return shippingAddress;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}
