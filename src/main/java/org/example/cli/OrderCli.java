package org.example.cli;

import java.util.List;
import org.example.model.Address;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.service.AddressService;
import org.example.service.OrderService;
import org.example.service.PaymentService;

/** Console screens for checkout, payment and the order history of the logged-in customer. */
public class OrderCli {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final AddressService addressService;
    private final ConsoleIO io;
    private final ConsoleFormatter formatter;

    public OrderCli(OrderService orderService, PaymentService paymentService, AddressService addressService,
                    ConsoleIO io, ConsoleFormatter formatter) {
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.addressService = addressService;
        this.io = io;
        this.formatter = formatter;
    }

    public void startCheckout() {
        Order order = orderService.startCheckout();
        io.println("Order #" + order.getId() + " was created and waits for payment.");
        io.println(formatter.formatOrderDetails(order));
        io.println("Next: choose a shipping address, check the final amount and pay.");
    }

    public void chooseShippingAddress() {
        long orderId = io.readLong("Order id: ");
        List<Address> addresses = addressService.listMyAddresses();
        if (addresses.isEmpty()) {
            io.println("You have no saved address. Add one in 'Profile and addresses' first.");
            return;
        }
        for (Address address : addresses) {
            io.println(formatter.formatAddress(address));
        }
        long addressId = io.readLong("Address id: ");
        orderService.selectShippingAddress(orderId, addressId);
        io.println("The shipping address was saved in the order.");
    }

    public void showFinalAmount() {
        long orderId = io.readLong("Order id: ");
        io.println("Amount to pay: " + formatter.formatMoney(orderService.getFinalAmount(orderId)));
    }

    public void payOrder() {
        long orderId = io.readLong("Order id: ");
        Payment payment = paymentService.payForOrder(orderId);
        if (payment.isSuccessful()) {
            io.println("Payment successful. Transaction id: " + payment.getTransactionId());
            io.println("Your order is paid and will be processed.");
        } else {
            io.println("The payment failed. Your order is still unpaid; you can try again.");
        }
    }

    public void showPaymentStatus() {
        long orderId = io.readLong("Order id: ");
        PaymentStatus status = paymentService.getPaymentStatus(orderId);
        io.println("Payment status of order #" + orderId + ": " + status);
    }

    public void showMyOrders() {
        List<Order> orders = orderService.listMyOrders();
        if (orders.isEmpty()) {
            io.println("You have no orders yet.");
            return;
        }
        for (Order order : orders) {
            io.println(formatter.formatOrderRow(order));
        }
    }

    public void showOrderDetails() {
        long orderId = io.readLong("Order id: ");
        io.println(formatter.formatOrderDetails(orderService.getMyOrderDetails(orderId)));
    }

    public void cancelOrder() {
        long orderId = io.readLong("Order id to cancel: ");
        orderService.cancelOrder(orderId);
        io.println("The order was cancelled.");
    }
}
