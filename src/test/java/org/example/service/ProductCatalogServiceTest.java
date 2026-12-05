package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import org.example.model.Product;
import org.example.model.ProductSortOption;
import org.example.service.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductCatalogServiceTest {

    private TestShop shop;
    private Product cheap;
    private Product expensive;

    @BeforeEach
    void setUp() {
        shop = new TestShop();
        shop.loginAsAdmin();
        cheap = shop.productService.createProduct("Mouse", "wireless mouse", new BigDecimal("20.00"), 5,
                shop.laptop.getCategory().getId(), "TechBrand");
        expensive = shop.productService.createProduct("Monitor", "big screen", new BigDecimal("500.00"), 0,
                shop.laptop.getCategory().getId(), "ViewCo");
        shop.session.logout();
    }

    @Test
    void everySortOptionOrdersTheProducts() {
        List<Product> all = shop.catalogService.listActiveProducts();
        assertEquals(cheap.getId(), shop.catalogService.sort(all, ProductSortOption.CHEAPEST).get(0).getId());
        assertEquals(expensive.getId(), shop.catalogService.sort(all, ProductSortOption.MOST_EXPENSIVE).get(0).getId());
        assertEquals(expensive.getId(), shop.catalogService.sort(all, ProductSortOption.NEWEST).get(0).getId());
    }

    @Test
    void filterCombinesAllCriteria() {
        List<Product> all = shop.catalogService.listActiveProducts();
        ProductFilter filter = new ProductFilter(null, new BigDecimal("10"), new BigDecimal("600"), null, null, true);
        List<Product> result = shop.catalogService.filter(all, filter);
        assertEquals(2, result.size());   // laptop (100) and mouse (20); the monitor is out of stock
        ProductFilter brandFilter = new ProductFilter(null, null, null, "viewco", null, false);
        assertEquals(1, shop.catalogService.filter(all, brandFilter).size());
    }

    @Test
    void filterRejectsMinPriceAboveMaxPrice() {
        assertThrows(ValidationException.class,
                () -> new ProductFilter(null, new BigDecimal("50"), new BigDecimal("10"), null, null, false));
    }

    @Test
    void searchFindsByNameAndRejectsTooLongPhrases() {
        assertEquals(1, shop.catalogService.search("monitor").size());
        assertEquals(0, shop.catalogService.search("zzz").size());
        assertThrows(ValidationException.class, () -> shop.catalogService.search("x".repeat(101)));
    }
}
