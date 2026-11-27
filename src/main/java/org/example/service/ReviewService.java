package org.example.service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.example.model.Product;
import org.example.model.Review;
import org.example.model.User;
import org.example.service.exception.AccessDeniedException;

public class ReviewService {

    private static final int MAX_REVIEW_LENGTH = 500;

    private final AtomicLong idSequence = new AtomicLong();
    private final ProductService productService;
    private final OrderService orderService;
    private final SessionContext session;

    public ReviewService(ProductService productService, OrderService orderService, SessionContext session) {
        this.productService = productService;
        this.orderService = orderService;
        this.session = session;
    }


    public Review addReview(Long productId, String text, int rating) {
        User user = session.requireLogin();
        Product product = productService.findById(productId);
        Validator.requireNotBlank(text, "Review text");
        Validator.requireMaxLength(text, MAX_REVIEW_LENGTH, "Review text");
        Validator.requireRatingInRange(rating);
        if (!orderService.hasUserPurchased(user.getId(), productId)) {
            throw new AccessDeniedException("Only customers who bought this product can review it.");
        }
        Optional<Review> existing = product.getReviews().stream()
                .filter(review -> review.getUser().getId().equals(user.getId()))
                .findFirst();
        if (existing.isPresent()) {
            existing.get().editText(text.trim());
            existing.get().updateRating(rating);
            return existing.get();
        }
        Review review = new Review(idSequence.incrementAndGet(), user, text.trim(), rating);
        product.addReview(review);
        return review;
    }

    public List<Review> getProductReviews(Long productId) {
        return productService.getProductDetails(productId).getReviews();
    }
}
