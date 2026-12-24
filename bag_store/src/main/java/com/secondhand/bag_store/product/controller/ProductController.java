package com.secondhand.bag_store.product.controller;

import com.secondhand.bag_store.product.dto.ProductResponse;
import com.secondhand.bag_store.product.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(
            ProductService productService
    ) {
        this.productService = productService;
    }

    /*
     * Main catalog endpoint.
     *
     * Examples:
     *
     * /api/products
     *
     * /api/products?search=leather
     *
     * /api/products?categoryId=2
     *
     * /api/products?minPrice=1000000&maxPrice=5000000
     *
     * /api/products?brand=Zara&color=Black
     *
     * /api/products?featured=true
     */
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> findProducts(

            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            Long categoryId,

            @RequestParam(required = false)
            BigDecimal minPrice,

            @RequestParam(required = false)
            BigDecimal maxPrice,

            @RequestParam(required = false)
            String brand,

            @RequestParam(required = false)
            String color,

            @RequestParam(required = false)
            String material,

            @RequestParam(required = false)
            Boolean featured,

            @PageableDefault(
                    size = 20,
                    sort = "createdAt"
            )
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                productService.findProducts(
                        search,
                        categoryId,
                        minPrice,
                        maxPrice,
                        brand,
                        color,
                        material,
                        featured,
                        pageable
                )
        );
    }

    /*
     * Distinct filter values across active products, for populating
     * dropdowns on the frontend (colors/materials/brands actually in
     * stock, instead of a hardcoded list that drifts from reality).
     */
    @GetMapping("/filters")
    public ResponseEntity<java.util.Map<String, Object>> getFilterOptions() {

        return ResponseEntity.ok(
                productService.getFilterOptions()
        );
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ProductResponse> getBySlug(
            @PathVariable String slug
    ) {

        return ResponseEntity.ok(
                productService.getBySlug(slug)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                productService.getById(id)
        );
    }
}