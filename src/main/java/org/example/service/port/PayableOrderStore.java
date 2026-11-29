package org.example.service.port;

import org.example.model.Order;

/** The two things the payment flow needs from the order use cases. */
public interface PayableOrderStore {

    /** Throws NotFoundException when the order does not exist. */
    Order findById(Long orderId);

    void markOrderAsPaid(Long orderId);
}
