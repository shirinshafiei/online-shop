package org.example.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.example.model.Category;
import org.example.model.Product;
import org.example.model.ProductSortOption;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;

public class ProductService {

    private static final int MAX_SEARCH_LENGTH = 100;

    private final Map<Long, Product> products = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();
    private final CategoryService categoryService;
    private final SessionContext session;

    public ProductService(CategoryService categoryService, SessionContext session) {
        this.categoryService = categoryService;
        this.session = session;
    }

    public List<Product> listActiveProducts() {
        return products.values().stream()
                .filter(Product::isActive)
                .collect(Collectors.toList());
    }

    public List<Product> listAllProducts() {
        session.requireAdmin();
        return new ArrayList<>(products.values());
    }

    /** Customers cannot see inactive products; admins can. */
    public Product getProductDetails(Long productId) {
        Product product = findById(productId);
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

    public List<Product> filter(List<Product> products, Long categoryId, BigDecimal minPrice,
                                BigDecimal maxPrice, String brand, Integer minRating, boolean inStockOnly) {
        if (minPrice != null) {
            Validator.requireNonNegative(minPrice, "Minimum price");
        }
        if (maxPrice != null) {
            Validator.requireNonNegative(maxPrice, "Maximum price");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ValidationException("Minimum price must not be greater than maximum price.");
        }
        if (minRating != null) {
            Validator.requireRatingInRange(minRating);
        }
        if (categoryId != null) {
            categoryService.findActiveById(categoryId);
        }
        return products.stream()
                .filter(Product::isActive)
                .filter(product -> categoryId == null || product.getCategory().getId().equals(categoryId))
                .filter(product -> minPrice == null || product.getPrice().compareTo(minPrice) >= 0)
                .filter(product -> maxPrice == null || product.getPrice().compareTo(maxPrice) <= 0)
                .filter(product -> brand == null || brand.isBlank() || brand.trim().equalsIgnoreCase(product.getBrand()))
                .filter(product -> minRating == null || product.getAverageRating() >= minRating)
                .filter(product -> !inStockOnly || product.getStock() > 0)
                .collect(Collectors.toList());
    }

    public List<Product> sort(List<Product> products, ProductSortOption option) {
        if (option == null) {
            throw new ValidationException("Please choose a valid sort option.");
        }
        List<Product> sorted = new ArrayList<>(products);
        sorted.sort(comparatorFor(option));
        return sorted;
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        categoryService.findActiveById(categoryId);
        return listActiveProducts().stream()
                .filter(product -> product.getCategory().getId().equals(categoryId))
                .collect(Collectors.toList());
    }

    public Product createProduct(String name, String description, BigDecimal price, int stock,
                                 Long categoryId, String brand) {
        session.requireAdmin();
        validateProductFields(name, price);
        Validator.requireNonNegative(stock, "Stock");
        Category category = categoryService.findActiveById(categoryId);
        Product product = new Product(idSequence.incrementAndGet(), name.trim(), description, price,
                stock, category, brand, List.of());
        products.put(product.getId(), product);
        return product;
    }

    public Product updateProduct(Long productId, String name, String description, BigDecimal price,
                                 String brand, Long categoryId) {
        session.requireAdmin();
        Product product = findById(productId);
        validateProductFields(name, price);
        Category category = categoryService.findActiveById(categoryId);
        product.updateName(name.trim());
        product.updateDescription(description);
        product.updatePrice(price);
        product.updateBrand(brand);
        if (!product.getCategory().getId().equals(category.getId())) {
            product.changeCategory(category);
        }
        return product;
    }

    public void deactivateProduct(Long productId) {
        session.requireAdmin();
        findById(productId).deactivate();
    }

    public Product findById(Long productId) {
        Product product = products.get(productId);
        if (product == null) {
            throw new NotFoundException("Product not found.");
        }
        return product;
    }

    private void validateProductFields(String name, BigDecimal price) {
        Validator.requireNotBlank(name, "Product name");
        Validator.requireNonNegative(price, "Price");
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

    private Comparator<Product> comparatorFor(ProductSortOption option) {
        switch (option) {
            case CHEAPEST:
                return Comparator.comparing(Product::getPrice);
            case MOST_EXPENSIVE:
                return Comparator.comparing(Product::getPrice).reversed();
            case NEWEST:
                return Comparator.comparing(Product::getCreatedAt).thenComparing(Product::getId).reversed();
            case MOST_POPULAR:
                return Comparator.comparingInt(Product::getSoldCount).reversed();
            case HIGHEST_RATED:
                return Comparator.comparingDouble(Product::getAverageRating).reversed();
            default:
                throw new ValidationException("Please choose a valid sort option.");
        }
    }
}
