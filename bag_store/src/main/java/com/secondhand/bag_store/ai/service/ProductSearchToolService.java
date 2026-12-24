package com.secondhand.bag_store.ai.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secondhand.bag_store.product.entity.Product;
import com.secondhand.bag_store.product.entity.ProductVariant;
import com.secondhand.bag_store.product.repository.ProductRepository;
import com.secondhand.bag_store.product.repository.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductSearchToolService {

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    public ProductSearchToolService(
            ProductRepository productRepository,
            ObjectMapper objectMapper
    ) {
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
    }

    public String searchProducts(
            String keyword,
            String category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String brand,
            String color,
            Integer limit
    ) {

        int safeLimit = limit == null
                ? 8
                : Math.min(Math.max(limit, 1), 12);

        Specification<Product> specification =
                ProductSpecification.isActive();

        if (keyword != null && !keyword.isBlank()) {
            specification = specification.and(
                    ProductSpecification.search(keyword)
            );
        }

        if (category != null && !category.isBlank()) {
            specification = specification.and(
                    ProductSpecification.categoryName(category)
            );
        }

        if (brand != null && !brand.isBlank()) {
            specification = specification.and(
                    ProductSpecification.brand(brand)
            );
        }

        if (color != null && !color.isBlank()) {
            specification = specification.and(
                    ProductSpecification.color(color)
            );
        }

        if (minPrice != null) {
            specification = specification.and(
                    ProductSpecification.priceGreaterThanOrEqual(
                            minPrice
                    )
            );
        }

        if (maxPrice != null) {
            specification = specification.and(
                    ProductSpecification.priceLessThanOrEqual(
                            maxPrice
                    )
            );
        }

        Page<Product> products =
                productRepository.findAll(
                        specification,
                        PageRequest.of(
                                0,
                                safeLimit,
                                Sort.by(
                                        Sort.Direction.DESC,
                                        "featured"
                                ).and(
                                        Sort.by(
                                                Sort.Direction.DESC,
                                                "averageRating"
                                        )
                                )
                        )
                );

        List<ProductSearchResult> results =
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
                    "Could not serialize product search results",
                    exception
            );
        }
    }

    private ProductSearchResult mapProduct(
            Product product
    ) {

        BigDecimal finalPrice =
                product.getDiscountedPrice() != null
                        ? product.getDiscountedPrice()
                        : product.getPrice();

        List<ProductVariantResult> variants =
                new ArrayList<>();

        for (ProductVariant variant :
                product.getVariants()) {

            if (!variant.isActive()) {
                continue;
            }

            variants.add(
                    new ProductVariantResult(
                            variant.getSku(),
                            variant.getColor(),
                            variant.getSize(),
                            variant.getStock()
                    )
            );
        }

        return new ProductSearchResult(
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
                variants
        );
    }

    public record ProductSearchResult(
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
            List<ProductVariantResult> variants
    ) {
    }

    public record ProductVariantResult(
            String sku,
            String color,
            String size,
            Integer stock
    ) {
    }
}