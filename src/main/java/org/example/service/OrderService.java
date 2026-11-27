package org.example.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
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

public class OrderService {

    private final Map<Long, Order> orders = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();
    private final CartService cartService;
    private final UserService userService;
    private final SessionContext session;

    public OrderService(CartService cartService, UserService userService, SessionContext session) {
        this.cartService = cartService;
        this.userService = userService;
        this.session = session;
    }

    public Order startCheckout() {
        User user = session.requireLogin();
        Cart cart = cartService.getMyCart();
        if (cart.isEmpty()) {
            throw new ValidationException("Your cart is empty.");
        }
        for (CartItem item : cart.getItems()) {
            if (!item.getProduct().isAvailable(item.getQuantity())) {
                throw new ValidationException("'" + item.getProduct().getName()
                        + "' is no longer available in the requested quantity.");
            }
        }
        Order order = new Order(idSequence.incrementAndGet(), user);
        for (CartItem item : cart.getItems()) {
            order.addItem(new OrderItem(item.getProduct(), item.getQuantity(), order));
        }
        orders.put(order.getId(), order);
        return order;
    }

    public Order selectShippingAddress(Long orderId, Long addressId) {
        Order order = requireOwnedOrder(orderId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ValidationException("The address of this order can no longer be changed.");
        }
        Address address = userService.listMyAddresses().stream()
                .filter(candidate -> candidate.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Address not found."));
        order.setShippingAddress(address.toSnapshot());
        return order;
    }

    public BigDecimal getFinalAmount(Long orderId) {
        return requireOwnedOrder(orderId).getTotalAmount();
    }

    public List<Order> listMyOrders() {
        User user = session.requireLogin();
        return orders.values().stream()
                .filter(order -> order.getUser().getId().equals(user.getId()))
                .sorted(Comparator.comparing(Order::getId).reversed())
                .collect(Collectors.toList());
    }

    public Order getMyOrderDetails(Long orderId) {
        return requireOwnedOrder(orderId);
    }

    public List<Order> listAllOrders(OrderStatus status) {
        session.requireAdmin();
        return orders.values().stream()
                .filter(order -> status == null || order.getStatus() == status)
                .sorted(Comparator.comparing(Order::getId).reversed())
                .collect(Collectors.toList());
    }

    public void cancelOrder(Long orderId) {
        Order order = requireOwnedOrder(orderId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ValidationException("Only an unpaid order can be cancelled.");
        }
        order.cancel();
    }

    public void markOrderAsPaid(Long orderId) {
        findById(orderId).markAsPaid();
    }

    public boolean hasUserPurchased(Long userId, Long productId) {
        return orders.values().stream()
                .filter(order -> order.getUser().getId().equals(userId))
                .filter(order -> order.getStatus() == OrderStatus.PAID || order.getStatus() == OrderStatus.PROCESSING)
                .flatMap(order -> order.getItems().stream())
                .anyMatch(item -> item.getProduct().getId().equals(productId));
    }

    public Order findById(Long orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new NotFoundException("Order not found.");
        }
        return order;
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
