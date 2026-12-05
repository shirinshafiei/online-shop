package org.example.service.port;

import org.example.model.Order;

/** Lets the payment flow reduce the stock of every product of a paid order. */
public interface StockDeduction {

    void deductStockForOrder(Order order);
}
