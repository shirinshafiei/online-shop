package org.example.cli;

import java.math.BigDecimal;
import java.util.List;
import org.example.model.Category;
import org.example.model.Product;
import org.example.model.ProductSortOption;
import org.example.service.CategoryService;
import org.example.service.ProductCatalogService;
import org.example.service.ProductFilter;
import org.example.service.ReviewService;

/** Console screens for browsing categories and products. */
public class CatalogCli {

    private final ProductCatalogService productService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final ConsoleIO io;
    private final ConsoleFormatter formatter;

    public CatalogCli(ProductCatalogService productService, CategoryService categoryService,
                      ReviewService reviewService, ConsoleIO io, ConsoleFormatter formatter) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.reviewService = reviewService;
        this.io = io;
        this.formatter = formatter;
    }

    public void showProducts() {
        printProducts(productService.listActiveProducts());
    }

    public void showProductDetails() {
        long productId = io.readLong("Product id: ");
        Product product = productService.getProductDetails(productId);
        io.println(formatter.formatProductDetails(product, reviewService.getProductReviews(productId)));
    }

    public void searchProducts() {
        String query = io.readLine("Search for (max 100 characters): ");
        printProducts(productService.search(query));
    }

    public void filterProducts() {
        io.println("Leave a filter empty to skip it.");
        Long categoryId = io.readOptionalLong("Category id: ");
        BigDecimal minPrice = io.readOptionalMoney("Minimum price: ");
        BigDecimal maxPrice = io.readOptionalMoney("Maximum price: ");
        String brand = io.readLine("Brand: ");
        Integer minRating = io.readOptionalInt("Minimum rating (1-5): ");
        boolean inStockOnly = io.readYesNo("Only products in stock?");
        ProductFilter filter = new ProductFilter(categoryId, minPrice, maxPrice, brand, minRating, inStockOnly);
        List<Product> result = productService.filter(productService.listActiveProducts(), filter);
        printProducts(result);
    }

    public void sortProducts() {
        ProductSortOption[] options = ProductSortOption.values();
        for (int i = 0; i < options.length; i++) {
            io.println((i + 1) + ". " + options[i]);
        }
        int choice = io.readInt("Sort by: ");
        if (choice < 1 || choice > options.length) {
            io.printError("Please choose one of the listed options.");
            return;
        }
        printProducts(productService.sort(productService.listActiveProducts(), options[choice - 1]));
    }

    public void showCategories() {
        List<Category> categories = categoryService.listActiveCategories();
        if (categories.isEmpty()) {
            io.println("There are no categories yet.");
            return;
        }
        for (Category category : categories) {
            io.println("[" + category.getId() + "] " + category.getName());
        }
    }

    public void showCategoryProducts() {
        showCategories();
        long categoryId = io.readLong("Category id: ");
        printProducts(productService.getProductsByCategory(categoryId));
    }

    private void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            io.println("No products found.");
            return;
        }
        for (Product product : products) {
            io.println(formatter.formatProductRow(product));
        }
    }
}
