package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.service.exception.AccessDeniedException;
import org.example.service.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PaymentFlowTest {

    private TestShop shop;

    @BeforeEach
    void setUp() {
        shop = new TestShop();
    }

    @Test
    void successfulPaymentMarksOrderPaidDeductsStockAndClearsCart() {
        Order order = shop.checkoutWithAddress(2);
        Payment payment = shop.paymentService.payForOrder(order.getId());
        assertTrue(payment.isSuccessful());
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(3, shop.laptop.getStock());
        assertEquals(2, shop.laptop.getSoldCount());
        assertTrue(shop.cartService.getMyCart().isEmpty());
    }

    @Test
    void failedPaymentKeepsTheOrderUnpaidAndAllowsARetry() {
        Order order = shop.checkoutWithAddress(1);
        shop.gateway.succeed = false;
        Payment failed = shop.paymentService.payForOrder(order.getId());
        assertEquals(PaymentStatus.FAILED, failed.getStatus());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(5, shop.laptop.getStock());

        shop.gateway.succeed = true;
        Payment retry = shop.paymentService.payForOrder(order.getId());
        assertTrue(retry.isSuccessful());
        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void aPaidOrderCannotBePaidTwice() {
        Order order = shop.checkoutWithAddress(1);
        shop.paymentService.payForOrder(order.getId());
        assertThrows(ValidationException.class, () -> shop.paymentService.payForOrder(order.getId()));
        assertEquals(4, shop.laptop.getStock());
    }

    @Test
    void aPaymentWithTheWrongAmountIsRejected() {
        Order order = shop.checkoutWithAddress(1);
        shop.gateway.amountOverride = new BigDecimal("1.00");
        assertThrows(ValidationException.class, () -> shop.paymentService.payForOrder(order.getId()));
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(PaymentStatus.FAILED, shop.paymentService.getPaymentStatus(order.getId()));
    }

    @Test
    void orderWithoutShippingAddressCannotBePaid() {
        shop.loginAsCustomer();
        shop.cartService.addToCart(shop.laptop.getId(), 1);
        Order order = shop.orderService.startCheckout();
        assertThrows(ValidationException.class, () -> shop.paymentService.payForOrder(order.getId()));
    }

    @Test
    void checkoutWithAnEmptyCartFails() {
        shop.loginAsCustomer();
        assertThrows(ValidationException.class, () -> shop.orderService.startCheckout());
    }

    @Test
    void orderKeepsThePriceFromCheckoutTime() {
        Order order = shop.checkoutWithAddress(1);
        shop.loginAsAdmin();
        shop.productService.updateProduct(shop.laptop.getId(), "Laptop", "A laptop",
                new BigDecimal("999.00"), "Brand", shop.laptop.getCategory().getId());
        assertEquals(0, new BigDecimal("100.00").compareTo(order.getTotalAmount()));
    }

    @Test
    void aUserCannotReadAnotherUsersOrder() {
        Order order = shop.checkoutWithAddress(1);
        User other = shop.userService.createUser("Omid", "omid@test.com", null,
                shop.hasher.hash("secret1"), UserRole.CUSTOMER);
        shop.session.login(other);
        assertThrows(AccessDeniedException.class, () -> shop.orderService.getMyOrderDetails(order.getId()));
        assertThrows(AccessDeniedException.class, () -> shop.paymentService.payForOrder(order.getId()));
    }

    @Test
    void onlyAdminsCanListAllOrdersAndFilterByStatus() {
        Order order = shop.checkoutWithAddress(1);
        assertThrows(AccessDeniedException.class, () -> shop.orderAdminService.listAllOrders(null));
        shop.loginAsAdmin();
        assertEquals(1, shop.orderAdminService.listAllOrders(null).size());
        assertEquals(1, shop.orderAdminService.listAllOrders(OrderStatus.PENDING_PAYMENT).size());
        assertEquals(0, shop.orderAdminService.listAllOrders(OrderStatus.PAID).size());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
    }

    @Test
    void onlyBuyersCanReviewAndEachUserHasOneReviewPerProduct() {
        shop.loginAsCustomer();
        assertThrows(AccessDeniedException.class,
                () -> shop.reviewService.addReview(shop.laptop.getId(), "Great", 5));

        Order order = shop.checkoutWithAddress(1);
        shop.paymentService.payForOrder(order.getId());
        shop.reviewService.addReview(shop.laptop.getId(), "Great", 5);
        shop.reviewService.addReview(shop.laptop.getId(), "Good, but pricey", 4);
        assertEquals(1, shop.reviewService.getProductReviews(shop.laptop.getId()).size());
        assertEquals(4.0, shop.laptop.getAverageRating());
        assertThrows(ValidationException.class,
                () -> shop.reviewService.addReview(shop.laptop.getId(), "Bad rating", 6));
        assertFalse(shop.reviewService.getProductReviews(shop.laptop.getId()).isEmpty());
    }
}
