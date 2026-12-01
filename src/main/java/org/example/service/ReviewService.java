package org.example.service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.example.model.Product;
import org.example.model.Review;
import org.example.model.User;
import org.example.service.exception.AccessDeniedException;
import org.example.service.exception.NotFoundException;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.ProductRepository;
import org.example.service.port.PurchaseChecker;

/** Use cases about product reviews (comment + rating together). */
public class ReviewService {

    private static final int MAX_REVIEW_LENGTH = 500;

    private final AtomicLong idSequence = new AtomicLong();
    private final ProductRepository products;
    private final PurchaseChecker purchases;
    private final CurrentUserProvider session;

    public ReviewService(ProductRepository products, PurchaseChecker purchases, CurrentUserProvider session) {
        this.products = products;
        this.purchases = purchases;
        this.session = session;
    }

    /**
     * Only customers who bought the product may review it. Each user has one review per product:
     * calling this again updates the existing review.
     */
    public Review addReview(Long productId, String text, int rating) {
        User user = session.requireLogin();
        Product product = requireProduct(productId);
        Validator.requireNotBlank(text, "Review text");
        Validator.requireMaxLength(text, MAX_REVIEW_LENGTH, "Review text");
        Validator.requireRatingInRange(rating);
        if (!purchases.hasUserPurchased(user.getId(), productId)) {
            throw new AccessDeniedException("Only customers who bought this product can review it.");
        }
        Optional<Review> existing = product.getReviews().stream()
                .filter(review -> review.getUser().getId().equals(user.getId()))
                .findFirst();
        Review review;
        if (existing.isPresent()) {
            review = existing.get();
            review.editText(text.trim());
            review.updateRating(rating);
        } else {
            review = new Review(idSequence.incrementAndGet(), user, text.trim(), rating);
            product.addReview(review);
        }
        products.save(product);
        return review;
    }

    /** Returns the reviews of a product. The CLI shows only a masked author name. */
    public List<Review> getProductReviews(Long productId) {
        return requireProduct(productId).getReviews();
    }

    private Product requireProduct(Long productId) {
        return products.findById(productId).orElseThrow(() -> new NotFoundException("Product not found."));
    }
}
