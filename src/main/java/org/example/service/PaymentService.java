package org.example.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.model.User;
import org.example.service.exception.AccessDeniedException;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;

public class PaymentService {

    private final Map<Long, Payment> payments = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();
    private final OrderService orderService;
    private final InventoryService inventoryService;
    private final CartService cartService;
    private final PaymentGateway gateway;
    private final SessionContext session;

    public PaymentService(OrderService orderService, InventoryService inventoryService,
                          CartService cartService, PaymentGateway gateway, SessionContext session) {
        this.orderService = orderService;
        this.inventoryService = inventoryService;
        this.cartService = cartService;
        this.gateway = gateway;
        this.session = session;
    }

    public Payment payForOrder(Long orderId) {
        User user = session.requireLogin();
        Order order = orderService.findById(orderId);
        if (!order.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("This order does not belong to you.");
        }
        requirePayable(order);
        Payment payment = new Payment(idSequence.incrementAndGet(), order, order.getTotalAmount());
        payments.put(payment.getId(), payment);
        PaymentResult result = gateway.charge(order.getId(), payment.getAmount());
        return confirmPayment(payment.getId(), result);
    }


    public Payment confirmPayment(Long paymentId, PaymentResult result) {
        Payment payment = findPayment(paymentId);
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ValidationException("This payment has already been processed.");
        }
        if (result == null || !result.isSuccess()) {
            payment.markAsFailed();
            return payment;
        }
        Order order = payment.getOrder();
        String problem = findProblem(order, result);
        if (problem != null) {
            payment.markAsFailed();
            throw new ValidationException(problem);
        }
        payment.markAsSuccessful(result.getTransactionId());
        orderService.markOrderAsPaid(order.getId());
        inventoryService.deductStockForOrder(order);
        for (OrderItem item : order.getItems()) {
            item.getProduct().increaseSoldCount(item.getQuantity());
        }
        cartService.clearCartOfUser(order.getUser().getId());
        return payment;
    }

    public PaymentStatus getPaymentStatus(Long orderId) {
        User user = session.requireLogin();
        Order order = orderService.findById(orderId);
        if (!user.isAdmin() && !order.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("This order does not belong to you.");
        }
        Payment latest = null;
        for (Payment payment : payments.values()) {
            if (payment.getOrder().getId().equals(orderId)) {
                latest = payment;
            }
        }
        if (latest == null) {
            throw new NotFoundException("No payment has been attempted for this order yet.");
        }
        return latest.getStatus();
    }

    private void requirePayable(Order order) {
        if (order.getStatus() == OrderStatus.PAID || order.getStatus() == OrderStatus.PROCESSING) {
            throw new ValidationException("This order has already been paid.");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new ValidationException("This order was cancelled and cannot be paid.");
        }
        if (!order.isPayable()) {
            throw new ValidationException("Please choose a shipping address before paying.");
        }
    }

    private String findProblem(Order order, PaymentResult result) {
        if (result.getTransactionId() == null || result.getTransactionId().isBlank()) {
            return "The gateway did not return a transaction id.";
        }
        if (result.getPaidAmount() == null || result.getPaidAmount().compareTo(order.getTotalAmount()) != 0) {
            return "The paid amount does not match the order amount.";
        }
        if (isTransactionRecorded(result.getTransactionId())) {
            return "This transaction has already been recorded.";
        }
        if (!order.isPayable()) {
            return "This order can no longer be paid.";
        }
        for (OrderItem item : order.getItems()) {
            if (!item.getProduct().isAvailable(item.getQuantity())) {
                return "'" + item.getProduct().getName() + "' is no longer available in the requested quantity.";
            }
        }
        return null;
    }

    private boolean isTransactionRecorded(String transactionId) {
        return payments.values().stream()
                .anyMatch(payment -> payment.isSuccessful() && transactionId.equals(payment.getTransactionId()));
    }

    private Payment findPayment(Long paymentId) {
        Payment payment = payments.get(paymentId);
        if (payment == null) {
            throw new NotFoundException("Payment not found.");
        }
        return payment;
    }
}
