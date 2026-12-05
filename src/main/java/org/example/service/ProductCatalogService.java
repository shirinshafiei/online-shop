package org.example.service;

import org.example.model.Product;
import org.example.model.ProductSortOption;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.ProductRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Read-only use cases for customers: list, details, search, filter, sort and browse by category. */
public class ProductCatalogService {

    private static final int MAX_SEARCH_LENGTH = 100;

    private final ProductRepository products;
    private final CategoryService categoryService;
    private final CurrentUserProvider session;

    public ProductCatalogService(ProductRepository products, CategoryService categoryService,
                                 CurrentUserProvider session) {
        this.products = products;
        this.categoryService = categoryService;
        this.session = session;
    }

    public List<Product> listActiveProducts() {
        return products.findAll().stream()
                .filter(Product::isActive)
                .collect(Collectors.toList());
    }

    /** Customers cannot see inactive products; admins can. */
    public Product getProductDetails(Long productId) {
        Product product = products.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found."));
        if (!product.isActive() && !isCurrentUserAdmin()) {
            throw new NotFoundException("Product not found.");
        }
        return product;
    }

    public List<Product> search(String query) {
        Validator.requireNotBlank(query, "Search phrase");
        Validator.requireMaxLength(query, MAX_SEARCH_LENGTH, "Search phrase");
        String phrase = query.trim().toLowerCase(Locale.ROOT);
        return listActiveProducts().stream()
                .filter(product -> matchesPhrase(product, phrase))
                .collect(Collectors.toList());
    }

    /** Keeps the active products that satisfy the filter. */
    public List<Product> filter(List<Product> candidates, ProductFilter filter) {
        if (filter.getCategoryId() != null) {
            categoryService.findActiveById(filter.getCategoryId());
        }
        return candidates.stream()
                .filter(Product::isActive)
                .filter(filter)
                .collect(Collectors.toList());
    }

    public List<Product> sort(List<Product> candidates, ProductSortOption option) {
        if (option == null) {
            throw new ValidationException("Please choose a valid sort option.");
        }
        List<Product> sorted = new ArrayList<>(candidates);
        sorted.sort(option.comparator());
        return sorted;
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        categoryService.findActiveById(categoryId);
        return listActiveProducts().stream()
                .filter(product -> product.getCategory().getId().equals(categoryId))
                .collect(Collectors.toList());
    }

    private boolean isCurrentUserAdmin() {
        return session.isLoggedIn() && session.getCurrentUser().isAdmin();
    }

    private boolean matchesPhrase(Product product, String phrase) {
        return contains(product.getName(), phrase)
                || contains(product.getDescription(), phrase)
                || contains(product.getBrand(), phrase)
                || contains(product.getCategory().getName(), phrase);
    }

    private boolean contains(String text, String phrase) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(phrase);
    }
}
