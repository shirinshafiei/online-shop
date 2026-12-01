package org.example.service;

import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.OrderRepository;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Use cases of the admin about all orders of the shop. */
public class OrderAdminService {

    private final OrderRepository orders;
    private final CurrentUserProvider session;

    public OrderAdminService(OrderRepository orders, CurrentUserProvider session) {
        this.orders = orders;
        this.session = session;
    }

    /** Admin only. A null status means "all orders". */
    public List<Order> listAllOrders(OrderStatus status) {
        session.requireAdmin();
        return orders.findAll().stream()
                .filter(order -> status == null || order.getStatus() == status)
                .sorted(Comparator.comparing(Order::getId).reversed())
                .collect(Collectors.toList());
    }
}
