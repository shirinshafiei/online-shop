package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.example.service.exception.AccessDeniedException;
import org.example.service.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CartAndInventoryTest {

    private TestShop shop;

    @BeforeEach
    void setUp() {
        shop = new TestShop();
        shop.loginAsCustomer();
    }

    @Test
    void cannotAddMoreThanTheStock() {
        assertThrows(ValidationException.class, () -> shop.cartService.addToCart(shop.laptop.getId(), 6));
    }

    @Test
    void addingTheSameProductTwiceIncreasesTheQuantity() {
        shop.cartService.addToCart(shop.laptop.getId(), 2);
        shop.cartService.addToCart(shop.laptop.getId(), 1);
        assertEquals(1, shop.cartService.getMyCart().getItems().size());
        assertEquals(3, shop.cartService.getMyCart().getItems().get(0).getQuantity());
        assertEquals(0, new BigDecimal("300.00").compareTo(shop.cartService.calculateMyCartTotal()));
    }

    @Test
    void quantityCannotExceedStockOrBeZero() {
        shop.cartService.addToCart(shop.laptop.getId(), 1);
        assertThrows(ValidationException.class, () -> shop.cartService.updateQuantity(shop.laptop.getId(), 9));
        assertThrows(ValidationException.class, () -> shop.cartService.updateQuantity(shop.laptop.getId(), 0));
    }

    @Test
    void clearingTheCartGivesZeroTotal() {
        shop.cartService.addToCart(shop.laptop.getId(), 2);
        shop.cartService.clearMyCart();
        assertTrue(shop.cartService.getMyCart().isEmpty());
        assertEquals(0, BigDecimal.ZERO.compareTo(shop.cartService.calculateMyCartTotal()));
    }

    @Test
    void inactiveProductCannotBeBought() {
        shop.loginAsAdmin();
        shop.productService.deactivateProduct(shop.laptop.getId());
        shop.loginAsCustomer();
        assertThrows(ValidationException.class, () -> shop.cartService.addToCart(shop.laptop.getId(), 1));
    }

    @Test
    void customerCannotChangeStock() {
        assertThrows(AccessDeniedException.class,
                () -> shop.inventoryService.adjustStock(shop.laptop.getId(), 5, "gift"));
    }

    @Test
    void stockCanNeverBecomeNegativeAndEveryChangeIsLogged() {
        shop.loginAsAdmin();
        assertThrows(ValidationException.class,
                () -> shop.inventoryService.adjustStock(shop.laptop.getId(), -6, "typo"));
        shop.inventoryService.adjustStock(shop.laptop.getId(), -2, "damaged");
        assertEquals(3, shop.laptop.getStock());
        assertEquals(1, shop.inventoryService.getStockHistory(shop.laptop.getId()).size());
    }
}
