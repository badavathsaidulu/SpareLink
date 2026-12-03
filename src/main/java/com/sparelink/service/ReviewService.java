package com.sparelink.service;

import com.sparelink.dto.CreateReviewRequest;
import com.sparelink.model.Product;
import com.sparelink.model.Review;
import com.sparelink.model.User;
import com.sparelink.repository.ProductRepository;
import com.sparelink.repository.ReviewRepository;
import com.sparelink.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         ProductRepository productRepository,
                         UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Review addReview(CreateReviewRequest req) {
        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        User customer = userRepository.findById(req.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        User seller = product.getSeller();

        int clampedRating = req.getRating() != null ? Math.max(1, Math.min(5, req.getRating())) : 5;

        Review review = new Review();
        review.setProduct(product);
        review.setCustomer(customer);
        review.setSeller(seller);
        review.setRating(clampedRating);
        review.setProductReview(req.getProductReview());
        review.setSellerReview(req.getSellerReview());
        review.setCreatedAt(LocalDateTime.now());

        Review saved = reviewRepository.save(review);

        // Update seller average rating
        Double avgRating = reviewRepository.calculateAverageRatingForSeller(seller.getId());
        if (avgRating != null) {
            seller.setRating(Math.round(avgRating * 10.0) / 10.0);
            seller.setTotalRatingsCount(seller.getTotalRatingsCount() + 1);
            userRepository.save(seller);
        }

        return saved;
    }

    public List<Review> getProductReviews(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    public List<Review> getSellerReviews(Long sellerId) {
        return reviewRepository.findBySellerIdOrderByCreatedAtDesc(sellerId);
    }

    public List<Review> getCustomerReviews(Long customerId) {
        return reviewRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }
}
