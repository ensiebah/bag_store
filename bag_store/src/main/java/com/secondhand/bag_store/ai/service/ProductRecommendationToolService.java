package com.secondhand.bag_store.ai.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secondhand.bag_store.product.entity.Product;
import com.secondhand.bag_store.product.entity.ProductVariant;
import com.secondhand.bag_store.product.repository.ProductRepository;
import com.secondhand.bag_store.product.repository.ProductSpecification;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductRecommendationToolService {

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    public ProductRecommendationToolService(
            ProductRepository productRepository,
            ObjectMapper objectMapper
    ) {
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
    }

    public String recommendProducts(
            String category,
            String color,
            String material,
            BigDecimal maxPrice,
            Integer limit
    ) {

        int safeLimit =
                limit == null
                        ? 5
                        : Math.min(
                        Math.max(limit, 1),
                        8
                );

        Specification<Product> specification =
                ProductSpecification.isActive();

        if (category != null
                && !category.isBlank()) {

            specification =
                    specification.and(
                            ProductSpecification.categoryName(
                                    category
                            )
                    );
        }

        if (color != null
                && !color.isBlank()) {

            specification =
                    specification.and(
                            ProductSpecification.color(
                                    color
                            )
                    );
        }

        if (material != null
                && !material.isBlank()) {

            specification =
                    specification.and(
                            ProductSpecification.material(
                                    material
                            )
                    );
        }

        if (maxPrice != null) {

            specification =
                    specification.and(
                            ProductSpecification
                                    .priceLessThanOrEqual(
                                            maxPrice
                                    )
                    );
        }

        var products =
                productRepository.findAll(
                        specification,
                        PageRequest.of(
                                0,
                                safeLimit,
                                Sort.by(
                                        Sort.Direction.DESC,
                                        "averageRating"
                                ).and(
                                        Sort.by(
                                                Sort.Direction.DESC,
                                                "reviewCount"
                                        )
                                )
                        )
                );

        List<RecommendationResult> results =
                products.getContent()
                        .stream()
                        .map(this::mapProduct)
                        .toList();

        try {

            return objectMapper.writeValueAsString(
                    results
            );

        } catch (JsonProcessingException exception) {

            throw new IllegalStateException(
                    "Could not serialize recommendation results",
                    exception
            );
        }
    }

    private RecommendationResult mapProduct(
            Product product
    ) {

        BigDecimal finalPrice =
                product.getDiscountedPrice() != null
                        ? product.getDiscountedPrice()
                        : product.getPrice();

        int availableStock =
                product.getVariants()
                        .stream()
                        .filter(
                                ProductVariant::isActive
                        )
                        .mapToInt(
                                ProductVariant::getStock
                        )
                        .sum();

        return new RecommendationResult(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getCategory() == null
                        ? null
                        : product.getCategory().getName(),
                finalPrice,
                product.getPrice(),
                product.getBrand(),
                product.getMaterial(),
                product.getColor(),
                product.getAverageRating(),
                product.getReviewCount(),
                availableStock
        );
    }

    public record RecommendationResult(
            long id,
            String name,
            String slug,
            String category,
            BigDecimal price,
            BigDecimal originalPrice,
            String brand,
            String material,
            String color,
            double averageRating,
            Integer reviewCount,
            int availableStock
    ) {
    }
}