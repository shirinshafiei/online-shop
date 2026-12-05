package org.example.service;

import java.util.List;
import java.util.Optional;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.model.User;
import org.example.service.exception.AccessDeniedException;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;
import org.example.service.port.CartCleaner;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.PayableOrderStore;
import org.example.service.port.PaymentGateway;
import org.example.service.port.PaymentRepository;
import org.example.service.port.PaymentResult;
import org.example.service.port.StockDeduction;

/** Use cases about paying for an order and confirming the payment result from the gateway. */
public class PaymentService {

    private final PaymentRepository payments;
    private final PaymentGateway gateway;
    private final PayableOrderStore orders;
    private final StockDeduction stock;
    private final CartCleaner carts;
    private final PaymentVerifier verifier;
    private final CurrentUserProvider session;

    public PaymentService(PaymentRepository payments, PaymentGateway gateway, PayableOrderStore orders,
                          StockDeduction stock, CartCleaner carts, PaymentVerifier verifier,
                          CurrentUserProvider session) {
        this.payments = payments;
        this.gateway = gateway;
        this.orders = orders;
        this.stock = stock;
        this.carts = carts;
        this.verifier = verifier;
        this.session = session;
    }

    /**
     * Pays the order. The amount is always the order total, never user input.
     * After a failed attempt the same method can be called again to retry.
     */
    public Payment payForOrder(Long orderId) {
        User user = session.requireLogin();
        Order order = orders.findById(orderId);
        if (!order.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("This order does not belong to you.");
        }
        requirePayable(order);
        Payment payment = new Payment(payments.nextId(), order, order.getTotalAmount());
        payments.save(payment);
        PaymentResult result = gateway.charge(order.getId(), payment.getAmount());
        return confirmPayment(payment.getId(), result);
    }

    /**
     * Checks the gateway result with the {@link PaymentVerifier}. Only an accepted payment changes
     * the order to PAID, reduces the stock and empties the cart.
     */
    public Payment confirmPayment(Long paymentId, PaymentResult result) {
        Payment payment = payments.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Payment not found."));
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ValidationException("This payment has already been processed.");
        }
        if (result == null || !result.isSuccess()) {
            payment.markAsFailed();
            payments.save(payment);
            return payment;
        }
        Order order = payment.getOrder();
        Optional<String> problem = verifier.findProblem(order, result);
        if (problem.isPresent()) {
            payment.markAsFailed();
            payments.save(payment);
            throw new ValidationException(problem.get());
        }
        payment.markAsSuccessful(result.getTransactionId());
        payments.save(payment);
        orders.markOrderAsPaid(order.getId());
        stock.deductStockForOrder(order);
        for (OrderItem item : order.getItems()) {
            item.getProduct().increaseSoldCount(item.getQuantity());
        }
        carts.clearCartOfUser(order.getUser().getId());
        return payment;
    }

    /** Status of the latest payment attempt of the order (owner or admin only). */
    public PaymentStatus getPaymentStatus(Long orderId) {
        User user = session.requireLogin();
        Order order = orders.findById(orderId);
        if (!user.isAdmin() && !order.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("This order does not belong to you.");
        }
        List<Payment> attempts = payments.findByOrderId(orderId);
        if (attempts.isEmpty()) {
            throw new NotFoundException("No payment has been attempted for this order yet.");
        }
        return attempts.get(attempts.size() - 1).getStatus();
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
}
