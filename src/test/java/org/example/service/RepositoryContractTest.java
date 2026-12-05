package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.example.model.Category;
import org.example.model.Product;
import org.example.service.adapter.InMemoryCategoryRepository;
import org.example.service.adapter.InMemoryProductRepository;
import org.example.service.port.CategoryRepository;
import org.example.service.port.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The contract of {@code Repository}: any implementation (memory today, database tomorrow) must pass it. */
class RepositoryContractTest {

    private ProductRepository products;
    private Category category;

    @BeforeEach
    void setUp() {
        CategoryRepository categories = new InMemoryCategoryRepository();
        category = new Category(categories.nextId(), "Books");
        products = new InMemoryProductRepository();
    }

    private Product newProduct(String name) {
        return new Product(products.nextId(), name, "d", new BigDecimal("1.00"), 1, category, "b", List.of());
    }

    @Test
    void nextIdNeverRepeats() {
        assertNotEquals(products.nextId(), products.nextId());
    }

    @Test
    void savedEntityCanBeFoundAndUnknownIdGivesEmptyOptional() {
        Product product = newProduct("A");
        products.save(product);
        assertTrue(products.findById(product.getId()).isPresent());
        assertFalse(products.findById(999L).isPresent());
    }

    @Test
    void savingTwiceReplacesInsteadOfDuplicating() {
        Product product = newProduct("A");
        products.save(product);
        products.save(product);
        assertEquals(1, products.findAll().size());
    }

    @Test
    void findAllKeepsInsertionOrderAndReturnsACopy() {
        Product first = newProduct("A");
        Product second = newProduct("B");
        products.save(first);
        products.save(second);
        List<Product> all = products.findAll();
        assertEquals(first.getId(), all.get(0).getId());
        all.clear();
        assertEquals(2, products.findAll().size());
    }
}
