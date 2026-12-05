package org.example.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.User;
import org.example.service.exception.AccessDeniedException;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;
import org.example.service.port.AddressLookup;
import org.example.service.port.CartProvider;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.OrderRepository;
import org.example.service.port.PayableOrderStore;
import org.example.service.port.PurchaseChecker;

/** Use cases about orders of the logged-in customer: checkout, shipping address, history, cancel. */
public class OrderService implements PayableOrderStore, PurchaseChecker {

    private final OrderRepository orders;
    private final CartProvider carts;
    private final AddressLookup addresses;
    private final CurrentUserProvider session;

    public OrderService(OrderRepository orders, CartProvider carts, AddressLookup addresses,
                        CurrentUserProvider session) {
        this.orders = orders;
        this.carts = carts;
        this.addresses = addresses;
        this.session = session;
    }

    /** Turns the cart into an order that waits for payment. Prices are copied from the products. */
    public Order startCheckout() {
        User user = session.requireLogin();
        Cart cart = carts.getMyCart();
        if (cart.isEmpty()) {
            throw new ValidationException("Your cart is empty.");
        }
        for (CartItem item : cart.getItems()) {
            if (!item.getProduct().isAvailable(item.getQuantity())) {
                throw new ValidationException("'" + item.getProduct().getName()
                        + "' is no longer available in the requested quantity.");
            }
        }
        Order order = new Order(orders.nextId(), user);
        for (CartItem item : cart.getItems()) {
            order.addItem(new OrderItem(item.getProduct(), item.getQuantity(), order));
        }
        orders.save(order);
        return order;
    }

    /** The address must belong to the logged-in user; a snapshot of it is stored in the order. */
    public Order selectShippingAddress(Long orderId, Long addressId) {
        Order order = requireOwnedOrder(orderId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ValidationException("The address of this order can no longer be changed.");
        }
        Address address = addresses.findMyAddress(addressId);
        order.setShippingAddress(address.toSnapshot());
        orders.save(order);
        return order;
    }

    public BigDecimal getFinalAmount(Long orderId) {
        return requireOwnedOrder(orderId).getTotalAmount();
    }

    public List<Order> listMyOrders() {
        User user = session.requireLogin();
        return orders.findAll().stream()
                .filter(order -> order.getUser().getId().equals(user.getId()))
                .sorted(Comparator.comparing(Order::getId).reversed())
                .collect(Collectors.toList());
    }

    public Order getMyOrderDetails(Long orderId) {
        return requireOwnedOrder(orderId);
    }

    public void cancelOrder(Long orderId) {
        Order order = requireOwnedOrder(orderId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ValidationException("Only an unpaid order can be cancelled.");
        }
        order.cancel();
        orders.save(order);
    }

    /** Called by the payment flow after a payment was confirmed (no login needed). */
    @Override
    public void markOrderAsPaid(Long orderId) {
        Order order = findById(orderId);
        order.markAsPaid();
        orders.save(order);
    }

    /** True when the user has a paid order (PAID or PROCESSING) that contains the product. */
    @Override
    public boolean hasUserPurchased(Long userId, Long productId) {
        return orders.findAll().stream()
                .filter(order -> order.getUser().getId().equals(userId))
                .filter(order -> order.getStatus() == OrderStatus.PAID || order.getStatus() == OrderStatus.PROCESSING)
                .flatMap(order -> order.getItems().stream())
                .anyMatch(item -> item.getProduct().getId().equals(productId));
    }

    @Override
    public Order findById(Long orderId) {
        return orders.findById(orderId).orElseThrow(() -> new NotFoundException("Order not found."));
    }

    private Order requireOwnedOrder(Long orderId) {
        User user = session.requireLogin();
        Order order = findById(orderId);
        if (!order.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("This order does not belong to you.");
        }
        return order;
    }
}
