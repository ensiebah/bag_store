package com.secondhand.bag_store.product.repository;

import com.secondhand.bag_store.product.entity.Product;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<Product> isActive() {
        return (root, query, cb) ->
                cb.isTrue(root.get("active"));
    }

    public static Specification<Product> category(Long categoryId) {

        if (categoryId == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.equal(
                        root.get("category").get("id"),
                        categoryId
                );
    }

    public static Specification<Product> search(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        String value =
                "%" + keyword.trim().toLowerCase() + "%";

        return (root, query, cb) ->
                cb.or(
                        cb.like(
                                cb.lower(root.get("name")),
                                value
                        ),
                        cb.like(
                                cb.lower(root.get("description")),
                                value
                        ),
                        cb.like(
                                cb.lower(root.get("brand")),
                                value
                        )
                );
    }

    public static Specification<Product> brand(String brand) {

        if (brand == null || brand.isBlank()) {
            return null;
        }

        return (root, query, cb) ->
                cb.equal(
                        cb.lower(root.get("brand")),
                        brand.trim().toLowerCase()
                );
    }

    public static Specification<Product> color(String color) {

        if (color == null || color.isBlank()) {
            return null;
        }

        String needle = color.trim().toLowerCase();

        /*
         * A product's colors can live in two places: the product's own
         * "color" field (single-color products) or its variants (a bag
         * offered in brown AND black). Matching only the former meant
         * multi-color products were unfindable by their variant colors,
         * so this matches either. distinct() prevents a product with
         * several matching variants from appearing twice.
         */
        return (root, query, cb) -> {

            if (query != null) {
                query.distinct(true);
            }

            var variants = root.join("variants", jakarta.persistence.criteria.JoinType.LEFT);

            return cb.or(
                    cb.equal(cb.lower(root.get("color")), needle),
                    cb.and(
                            cb.isTrue(variants.get("active")),
                            cb.equal(cb.lower(variants.get("color")), needle)
                    )
            );
        };
    }

    public static Specification<Product> featured(Boolean featured) {

        if (featured == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.equal(
                        root.get("featured"),
                        featured
                );
    }

    public static Specification<Product> priceGreaterThanOrEqual(
            BigDecimal minPrice
    ) {

        if (minPrice == null) {
            return null;
        }

        /*
         * Effective price:
         *
         * discountedPrice when available,
         * otherwise regular price.
         *
         * COALESCE(discountedPrice, price)
         */
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(
                        cb.coalesce(
                                root.get("discountedPrice"),
                                root.get("price")
                        ),
                        minPrice
                );
    }

    public static Specification<Product> priceLessThanOrEqual(
            BigDecimal maxPrice
    ) {

        if (maxPrice == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.lessThanOrEqualTo(
                        cb.coalesce(
                                root.get("discountedPrice"),
                                root.get("price")
                        ),
                        maxPrice
                );
    }
    public static Specification<Product> categoryName(
            String categoryName
    ) {

        if (categoryName == null
                || categoryName.isBlank()) {
            return null;
        }

        String value =
                "%" + categoryName.trim().toLowerCase() + "%";

        return (root, query, cb) ->
                cb.like(
                        cb.lower(
                                root.get("category").get("name")
                        ),
                        value
                );
    }
    public static Specification<Product> material(
            String material
    ) {

        if (material == null
                || material.isBlank()) {

            return null;
        }

        String value =
                "%" + material.trim().toLowerCase() + "%";

        return (root, query, cb) ->
                cb.like(
                        cb.lower(
                                root.get("material")
                        ),
                        value
                );
    }
}