package org.example.cli;

import org.example.service.ReviewService;

public class ReviewCli {

    private final ReviewService reviewService;
    private final ConsoleIO io;
    private final ConsoleFormatter formatter;

    public ReviewCli(ReviewService reviewService, ConsoleIO io, ConsoleFormatter formatter) {
        this.reviewService = reviewService;
        this.io = io;
        this.formatter = formatter;
    }

    public void addReview() {
        long productId = io.readLong("Product id: ");
        String text = io.readLine("Your comment (max 500 characters): ");
        int rating = io.readInt("Your rating (1-5): ");
        reviewService.addReview(productId, text, rating);
        io.println("Thank you! Your review was saved.");
    }

    public void showProductReviews() {
        long productId = io.readLong("Product id: ");
        io.println(formatter.formatReviews(reviewService.getProductReviews(productId)));
    }
}
