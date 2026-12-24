package com.secondhand.bag_store.category.controller;

import com.secondhand.bag_store.category.dto.CategoryResponse;
import com.secondhand.bag_store.category.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(
            CategoryService categoryService
    ) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getActive() {

        return ResponseEntity.ok(
                categoryService.getActiveCategories()
        );
    }

    @GetMapping("/root")
    public ResponseEntity<List<CategoryResponse>> getRoot() {

        return ResponseEntity.ok(
                categoryService.getRootCategories()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                categoryService.getById(id)
        );
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<CategoryResponse> getBySlug(
            @PathVariable String slug
    ) {

        return ResponseEntity.ok(
                categoryService.getBySlug(slug)
        );
    }

    @GetMapping("/{parentId}/children")
    public ResponseEntity<List<CategoryResponse>> getChildren(
            @PathVariable Long parentId
    ) {

        return ResponseEntity.ok(
                categoryService.getChildren(parentId)
        );
    }
}