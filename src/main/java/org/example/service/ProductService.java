package org.example.service;

import java.math.BigDecimal;
import java.util.List;
import org.example.model.Category;
import org.example.model.Product;
import org.example.service.exception.NotFoundException;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.ProductLookup;
import org.example.service.port.ProductRepository;

/** Use cases for managing products (admin). Browsing is done by {@link ProductCatalogService}. */
public class ProductService implements ProductLookup {

    private final ProductRepository products;
    private final CategoryService categoryService;
    private final CurrentUserProvider session;

    public ProductService(ProductRepository products, CategoryService categoryService, CurrentUserProvider session) {
        this.products = products;
        this.categoryService = categoryService;
        this.session = session;
    }

    /** Admin only. */
    public Product createProduct(String name, String description, BigDecimal price, int stock,
                                 Long categoryId, String brand) {
        session.requireAdmin();
        validateProductFields(name, price);
        Validator.requireNonNegative(stock, "Stock");
        Category category = categoryService.findActiveById(categoryId);
        Product product = new Product(products.nextId(), name.trim(), description, price,
                stock, category, brand, List.of());
        products.save(product);
        return product;
    }

    /** Admin only. */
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
        products.save(product);
        return product;
    }

    /** Admin only. The product stays in old orders but can no longer be bought. */
    public void deactivateProduct(Long productId) {
        session.requireAdmin();
        Product product = findById(productId);
        product.deactivate();
        products.save(product);
    }

    @Override
    public Product findById(Long productId) {
        return products.findById(productId).orElseThrow(() -> new NotFoundException("Product not found."));
    }

    private void validateProductFields(String name, BigDecimal price) {
        Validator.requireNotBlank(name, "Product name");
        Validator.requireNonNegative(price, "Price");
    }
}
