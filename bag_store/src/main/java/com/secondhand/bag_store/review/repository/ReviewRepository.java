package com.secondhand.bag_store.review.repository;
import com.secondhand.bag_store.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long>{
    // Public product page: only ever show approved reviews.
    Page<Review> findByProductIdAndApprovedTrue(Long productId, Pageable pageable);

    // Admin moderation queue.
    Page<Review> findByApprovedFalse(Pageable pageable);

    // Enforces "one review per user per product" (matches the
    // uk_review_user_product constraint) before insert.
    boolean existsByUserIdAndProductId(Long userId, Long productId);

    Optional<Review> findByUserIdAndProductId(Long userId, Long productId);
}
