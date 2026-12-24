package com.secondhand.bag_store.review.service;

import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.order.entity.Order;
import com.secondhand.bag_store.order.entity.OrderItem;
import com.secondhand.bag_store.order.entity.OrderStatus;
import com.secondhand.bag_store.order.repository.OrderRepository;
import com.secondhand.bag_store.product.entity.Product;
import com.secondhand.bag_store.product.repository.ProductRepository;
import com.secondhand.bag_store.review.dto.ReviewRequest;
import com.secondhand.bag_store.review.dto.ReviewResponse;
import com.secondhand.bag_store.review.entity.Review;
import com.secondhand.bag_store.review.repository.ReviewRepository;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getApprovedReviews(
            Long productId,
            Pageable pageable
    ) {

        productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "محصول پیدا نشد"
                        )
                );

        return reviewRepository
                .findByProductIdAndApprovedTrue(
                        productId,
                        pageable
                )
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getPendingReviews(
            Pageable pageable
    ) {

        return reviewRepository
                .findByApprovedFalse(pageable)
                .map(this::mapToResponse);
    }

    public ReviewResponse create(
            Long userId,
            ReviewRequest request
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کاربر پیدا نشد"
                                )
                        );

        Product product =
                productRepository.findById(
                        request.getProductId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "محصول پیدا نشد"
                        )
                );

        if (!product.isActive()) {
            throw new BadRequestException(
                    "محصول قابل دسترسی نیست"
            );
        }

        if (reviewRepository
                .existsByUserIdAndProductId(
                        userId,
                        product.getId()
                )) {

            throw new BadRequestException(
                    "شما قبلا برای این محصول نظر ثبت کرده اید"
            );
        }

        if (!hasPurchasedProduct(
                userId,
                product.getId()
        )) {

            throw new BadRequestException(
                    "شما تنها در صورتی میتوانید برای این محصول نظر ثبت کنید که با موفقیت آن را خریداری کرده باشید"
            );
        }

        Review review =
                new Review();

        review.setRating(
                request.getRating()
        );

        review.setTitle(
                request.getTitle()
        );

        review.setComment(
                request.getComment()
        );

        review.setVerifiedPurchase(true);
        review.setApproved(false);

        review.setUser(user);
        review.setProduct(product);

        Review saved =
                reviewRepository.save(review);

        return mapToResponse(saved);
    }

    public ReviewResponse approve(
            Long reviewId
    ) {

        Review review =
                reviewRepository.findById(reviewId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "نظر پیدا نشد"
                                )
                        );

        review.setApproved(true);

        Review saved =
                reviewRepository.save(review);

        updateProductRating(
                review.getProduct().getId()
        );

        return mapToResponse(saved);
    }

    public ReviewResponse reject(
            Long reviewId
    ) {

        Review review =
                reviewRepository.findById(reviewId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "نظر پیدا نشد"
                                )
                        );

        review.setApproved(false);

        Review saved =
                reviewRepository.save(review);

        updateProductRating(
                review.getProduct().getId()
        );

        return mapToResponse(saved);
    }

    private boolean hasPurchasedProduct(
            Long userId,
            Long productId
    ) {

        Page<Order> orders =
                orderRepository.findByUserId(
                        userId,
                        Pageable.unpaged()
                );

        return orders.getContent()
                .stream()

                .filter(order ->
                        order.getStatus()
                                == OrderStatus.PAID
                                || order.getStatus()
                                == OrderStatus.PROCESSING
                                || order.getStatus()
                                == OrderStatus.SHIPPED
                                || order.getStatus()
                                == OrderStatus.DELIVERED
                )

                .flatMap(order ->
                        order.getItems().stream()
                )

                .map(OrderItem::getVariant)

                .filter(Objects::nonNull)

                .anyMatch(variant ->
                        variant.getProduct().getId()
                                == productId
                );
    }

    private void updateProductRating(
            Long productId
    ) {

        Page<Review> reviews =
                reviewRepository
                        .findByProductIdAndApprovedTrue(
                                productId,
                                Pageable.unpaged()
                        );

        Product product =
                productRepository.findById(productId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "محصول پیدا نشد"
                                )
                        );

        if (reviews.isEmpty()) {

            product.setAverageRating(0.0);
            product.setReviewCount(0);

            return;
        }

        double average =
                reviews.getContent()
                        .stream()
                        .mapToInt(Review::getRating)
                        .average()
                        .orElse(0.0);

        product.setAverageRating(
                Math.round(
                        average * 10.0
                ) / 10.0
        );

        product.setReviewCount(
                reviews.getContent().size()
        );
    }

    private ReviewResponse mapToResponse(
            Review review
    ) {

        User user =
                review.getUser();

        String fullName =
                user.getFirstName()
                        + " "
                        + user.getLastName();

        ReviewResponse response =
                new ReviewResponse();

        response.setId(
                review.getId()
        );

        response.setRating(
                review.getRating()
        );

        response.setTitle(
                review.getTitle()
        );

        response.setComment(
                review.getComment()
        );

        response.setVerifiedPurchase(
                review.isVerifiedPurchase()
        );

        response.setApproved(
                review.isApproved()
        );

        response.setUserId(
                user.getId()
        );

        response.setUserFullName(
                fullName
        );

        response.setCreatedAt(
                review.getCreatedAt()
        );

        return response;
    }
}