package org.example.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Review {

    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;

    private final Long id;
    private final User user;
    private String text;
    private int rating;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Review(Long id, User user, String text, int rating) {
        this.id = Objects.requireNonNull(id, "id");
        this.user = Objects.requireNonNull(user, "user");
        Guard.requireText(text, "Review text");
        requireValidRating(rating);
        this.text = text;
        this.rating = rating;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public void editText(String newText) {
        Guard.requireText(newText, "Review text");
        this.text = newText;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateRating(int newRating) {
        requireValidRating(newRating);
        this.rating = newRating;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isValid() {
        return text != null && !text.isBlank() && rating >= MIN_RATING && rating <= MAX_RATING;
    }

    private static void requireValidRating(int rating) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getText() {
        return text;
    }

    public int getRating() {
        return rating;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
