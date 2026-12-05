package org.example.service.adapter;


import org.example.model.Order;
import org.example.service.port.OrderRepository;

/** In-memory storage of Order objects. */
public class InMemoryOrderRepository extends InMemoryRepository<Order> implements OrderRepository {

    public InMemoryOrderRepository() {
        super(Order::getId);
    }
}
